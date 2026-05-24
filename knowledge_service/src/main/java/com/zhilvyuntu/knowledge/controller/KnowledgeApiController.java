package com.zhilvyuntu.knowledge.controller;

import com.zhilvyuntu.knowledge.model.KnowledgeFileInfo;
import com.zhilvyuntu.knowledge.service.KnowledgeFileService;
import com.zhilvyuntu.knowledge.service.PythonKnowledgeClient;
import com.zhilvyuntu.knowledge.util.CitySlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeApiController {

    private final KnowledgeFileService knowledgeFileService;
    private final PythonKnowledgeClient pythonKnowledgeClient;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("city") String city
    ) throws IOException {
        KnowledgeFileInfo saved = knowledgeFileService.upload(city, file);
        Map<String, Object> ingestResult = pythonKnowledgeClient.ingestCity(city);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "攻略上传成功，向量库已增量更新");
        body.put("file", saved);
        body.put("ingest", ingestResult);
        return ResponseEntity.ok(body);
    }

    @DeleteMapping("/{city}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String city) throws IOException {
        String normalizedCity = CitySlugUtil.normalizeCity(city);
        Map<String, Object> vectorResult = pythonKnowledgeClient.deleteVectors(normalizedCity);
        knowledgeFileService.deleteByCity(normalizedCity);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "已删除城市「" + normalizedCity + "」的攻略文件");
        body.put("vector", vectorResult);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/rebuild")
    public ResponseEntity<Map<String, Object>> rebuild() {
        Map<String, Object> result = pythonKnowledgeClient.rebuildAll();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("message", "已触发全量向量重建");
        body.put("detail", result);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list() throws IOException {
        List<KnowledgeFileInfo> files = knowledgeFileService.listAll();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        body.put("files", files);
        body.put("user_data_dir", knowledgeFileService.getUserDataDir().toString());
        return ResponseEntity.ok(body);
    }
}
