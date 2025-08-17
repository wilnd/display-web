package com.linkwall.controller;

import com.linkwall.service.OgMetadataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class OgController {

    private final OgMetadataService ogMetadataService;

    public OgController(OgMetadataService ogMetadataService) {
        this.ogMetadataService = ogMetadataService;
    }

    @GetMapping("/og")
    public ResponseEntity<Map<String, Object>> getOgMetadata(@RequestParam String url) {
        try {
            Map<String, String> metadata = ogMetadataService.getOgMetadata(url);
            return ResponseEntity.ok(Map.of("success", true, "data", metadata));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "error", e.getMessage()));
        }
    }
}