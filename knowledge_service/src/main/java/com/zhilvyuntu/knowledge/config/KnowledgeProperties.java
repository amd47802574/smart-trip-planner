package com.zhilvyuntu.knowledge.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "knowledge")
public class KnowledgeProperties {

    private String userDataDir = "../ai_service/user_data";
    private String builtinDataDir = "../ai_service/data";
    private String pythonBackendUrl = "http://localhost:9000";
}
