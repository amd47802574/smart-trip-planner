package com.zhilvyuntu.knowledge.service;

import com.zhilvyuntu.knowledge.config.KnowledgeProperties;
import com.zhilvyuntu.knowledge.exception.KnowledgeException;
import com.zhilvyuntu.knowledge.model.KnowledgeFileInfo;
import com.zhilvyuntu.knowledge.util.CitySlugUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class KnowledgeFileService {

    private static final DateTimeFormatter DISPLAY_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private final Path userDataDir;
    private final Path builtinDataDir;
    private final CityIndexStore cityIndexStore;

    public KnowledgeFileService(KnowledgeProperties properties, CityIndexStore cityIndexStore) throws IOException {
        this.userDataDir = Path.of(properties.getUserDataDir()).toAbsolutePath().normalize();
        this.builtinDataDir = Path.of(properties.getBuiltinDataDir()).toAbsolutePath().normalize();
        this.cityIndexStore = cityIndexStore;
        Files.createDirectories(userDataDir);
    }

    public KnowledgeFileInfo upload(String city, MultipartFile file) throws IOException {
        String normalizedCity = CitySlugUtil.normalizeCity(city);
        if (normalizedCity.isBlank()) {
            throw new KnowledgeException("城市名称不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new KnowledgeException("请上传 Markdown 攻略文件");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase(Locale.ROOT).endsWith(".md")) {
            throw new KnowledgeException("仅支持 .md 格式的 Markdown 攻略文件");
        }

        String slug;
        try {
            slug = CitySlugUtil.resolveSlug(normalizedCity, originalName);
        } catch (IllegalArgumentException ex) {
            throw new KnowledgeException(ex.getMessage());
        }

        String filename = CitySlugUtil.toGuideFilename(slug);
        Path target = userDataDir.resolve(filename);

        // 同一城市先删后插（upsert）
        cityIndexStore.findFilename(normalizedCity).ifPresent(oldName -> {
            try {
                if (!oldName.equals(filename)) {
                    Files.deleteIfExists(userDataDir.resolve(oldName));
                }
            } catch (IOException ex) {
                throw new KnowledgeException("删除旧攻略文件失败: " + ex.getMessage());
            }
        });
        Files.deleteIfExists(target);

        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        if (content.isBlank()) {
            throw new KnowledgeException("攻略文件内容不能为空");
        }
        Files.writeString(target, content, StandardCharsets.UTF_8);
        cityIndexStore.upsert(normalizedCity, filename);

        return buildInfo(normalizedCity, filename, true);
    }

    public void deleteByCity(String city) throws IOException {
        String normalizedCity = CitySlugUtil.normalizeCity(city);
        String filename = cityIndexStore.findFilename(normalizedCity)
                .orElseThrow(() -> new KnowledgeException(
                        "未找到城市「" + normalizedCity + "」的上传记录",
                        HttpStatus.NOT_FOUND
                ));
        Files.deleteIfExists(userDataDir.resolve(filename));
        cityIndexStore.remove(normalizedCity);
    }

    public List<KnowledgeFileInfo> listAll() throws IOException {
        List<KnowledgeFileInfo> result = new ArrayList<>();
        Map<String, String> index = cityIndexStore.loadAll();

        for (Map.Entry<String, String> entry : index.entrySet()) {
            Path file = userDataDir.resolve(entry.getValue());
            if (Files.exists(file)) {
                result.add(buildInfo(entry.getKey(), entry.getValue(), true));
            }
        }

        if (Files.isDirectory(builtinDataDir)) {
            try (Stream<Path> paths = Files.list(builtinDataDir)) {
                paths.filter(path -> path.getFileName().toString().endsWith("_guide.md"))
                        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                        .forEach(path -> {
                            String filename = path.getFileName().toString();
                            String slug = CitySlugUtil.slugFromFilename(filename);
                            String cityLabel = slug == null ? filename : slug;
                            boolean alreadyListed = result.stream()
                                    .anyMatch(info -> filename.equals(info.getFilename()));
                            if (!alreadyListed) {
                                try {
                                    result.add(buildInfo(cityLabel + "（内置）", filename, false));
                                } catch (IOException ignored) {
                                    // skip unreadable builtin file
                                }
                            }
                        });
            }
        }

        result.sort(Comparator.comparing(KnowledgeFileInfo::getCity));
        return result;
    }

    public Path getUserDataDir() {
        return userDataDir;
    }

    private KnowledgeFileInfo buildInfo(String city, String filename, boolean userUploaded) throws IOException {
        Path file = userUploaded ? userDataDir.resolve(filename) : builtinDataDir.resolve(filename);
        long size = Files.exists(file) ? Files.size(file) : 0L;
        String updatedAt = Files.exists(file)
                ? DISPLAY_TIME.format(Files.getLastModifiedTime(file).toInstant())
                : "-";
        return KnowledgeFileInfo.builder()
                .city(city)
                .filename(filename)
                .source(filename)
                .userUploaded(userUploaded)
                .sizeBytes(size)
                .updatedAt(updatedAt)
                .build();
    }
}
