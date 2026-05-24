package com.zhilvyuntu.knowledge.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeFileInfo {

    private String city;
    private String filename;
    private String source;
    private boolean userUploaded;
    private long sizeBytes;
    private String updatedAt;
}
