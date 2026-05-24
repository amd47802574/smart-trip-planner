package com.zhilvyuntu.knowledge.service;

import com.zhilvyuntu.knowledge.config.KnowledgeProperties;
import com.zhilvyuntu.knowledge.exception.KnowledgeException;
import com.zhilvyuntu.knowledge.util.CitySlugUtil;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PythonKnowledgeClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PythonKnowledgeClient(RestTemplate restTemplate, KnowledgeProperties properties) {
        this.restTemplate = restTemplate;
        this.baseUrl = properties.getPythonBackendUrl().replaceAll("/$", "");
    }

    public Map<String, Object> ingestCity(String city) {
        String normalizedCity = CitySlugUtil.normalizeCity(city);
        Map<String, String> body = Map.of("city", normalizedCity);
        return post("/api/knowledge/ingest", body);
    }

    public Map<String, Object> rebuildAll() {
        return post("/api/knowledge/rebuild", Map.of());
    }

    public Map<String, Object> deleteVectors(String city) {
        String normalizedCity = CitySlugUtil.normalizeCity(city);
        String url = baseUrl + "/api/knowledge/" + normalizedCity;
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    HttpEntity.EMPTY,
                    new ParameterizedTypeReference<>() {}
            );
            return response.getBody() == null ? Map.of("success", true) : response.getBody();
        } catch (RestClientException ex) {
            throw new KnowledgeException("调用 Python 向量删除失败: " + ex.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    private Map<String, Object> post(String path, Object body) {
        String url = baseUrl + path;
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(body),
                    new ParameterizedTypeReference<>() {}
            );
            if (response.getBody() != null) {
                return response.getBody();
            }
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("success", true);
            return fallback;
        } catch (RestClientException ex) {
            throw new KnowledgeException("调用 Python 向量服务失败: " + ex.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }
}
