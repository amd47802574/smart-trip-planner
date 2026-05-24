package com.zhilvyuntu.backend.controller;

import com.zhilvyuntu.backend.model.dto.TripDetailResponse;
import com.zhilvyuntu.backend.service.AiService;
import com.zhilvyuntu.backend.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ExportController {

    private final AiService aiService;
    private final TripService tripService;

    @GetMapping("/{tripId}/markdown")
    public ResponseEntity<String> exportMarkdown(@PathVariable String tripId) {
        TripDetailResponse detail = tripService.getTripDetail(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        
        String content = aiService.exportMarkdown(detail);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(tripId + ".md", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                .body(content);
    }

    @GetMapping("/{tripId}/pdf")
    public ResponseEntity<byte[]> exportPdf(@PathVariable String tripId) {
        TripDetailResponse detail = tripService.getTripDetail(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found: " + tripId));
        
        byte[] content = aiService.exportPdf(detail);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(tripId + ".pdf", StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }
}
