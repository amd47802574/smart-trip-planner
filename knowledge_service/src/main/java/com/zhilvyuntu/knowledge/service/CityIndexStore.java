package com.zhilvyuntu.knowledge.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.zhilvyuntu.knowledge.config.KnowledgeProperties;
import com.zhilvyuntu.knowledge.exception.KnowledgeException;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class CityIndexStore {

    private static final String INDEX_FILE = "city_index.json";

    private final Path userDir;
    private Path indexPath;
    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public CityIndexStore(KnowledgeProperties properties) {
        this.userDir = Path.of(properties.getUserDataDir()).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(userDir);
        this.indexPath = userDir.resolve(INDEX_FILE);
        if (!Files.exists(indexPath)) {
            save(new LinkedHashMap<>());
        }
    }

    public synchronized Map<String, String> loadAll() {
        try {
            if (!Files.exists(indexPath)) {
                return new LinkedHashMap<>();
            }
            return objectMapper.readValue(indexPath.toFile(), new TypeReference<LinkedHashMap<String, String>>() {});
        } catch (IOException ex) {
            throw new KnowledgeException("读取城市索引失败: " + ex.getMessage());
        }
    }

    public synchronized void upsert(String city, String filename) {
        Map<String, String> index = loadAll();
        index.put(city, filename);
        save(index);
    }

    public synchronized Optional<String> findFilename(String city) {
        return Optional.ofNullable(loadAll().get(city));
    }

    public synchronized void remove(String city) {
        Map<String, String> index = loadAll();
        index.remove(city);
        save(index);
    }

    private void save(Map<String, String> index) {
        try {
            objectMapper.writeValue(indexPath.toFile(), index);
        } catch (IOException ex) {
            throw new KnowledgeException("写入城市索引失败: " + ex.getMessage());
        }
    }

}
