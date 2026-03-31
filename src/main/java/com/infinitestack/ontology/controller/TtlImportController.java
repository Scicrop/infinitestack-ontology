package com.infinitestack.ontology.controller;

import com.infinitestack.ontology.dto.TtlImportResult;
import com.infinitestack.ontology.service.TtlImportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
public class TtlImportController {

    private final TtlImportService service;

    public TtlImportController(TtlImportService service) {
        this.service = service;
    }

    @PostMapping(value = "/ttl", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TtlImportResult> importTtl(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("File is empty");
        try {
            TtlImportResult result = service.importTurtle(file.getInputStream(), file.getOriginalFilename());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("TTL parse error: " + e.getMessage());
        }
    }
}
