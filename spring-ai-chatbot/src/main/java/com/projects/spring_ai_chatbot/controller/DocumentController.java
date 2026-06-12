package com.projects.spring_ai_chatbot.controller;

import com.projects.spring_ai_chatbot.service.DocumentService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/docs")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService){
        this.documentService = documentService;
    }

    @PostMapping("/ingest/text")
    public Map<String, Object> ingestText(@RequestParam String content){
        int chunks = documentService.ingestText(content);
        return Map.of(
                "status", "success",
                "chunksIngested", chunks,
                "message", "Document ingested successfully"
        );
    }

    @PostMapping(value = "/ingest/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)

    public Map<String, Object> ingestFile(
            @RequestParam("file") MultipartFile file) {
        try {
            int chunks = documentService.ingestFile(file);
            return Map.of(
                    "status", "success",
                    "filename", file.getOriginalFilename(),
                    "chunksIngested", chunks
            );
        } catch (Exception e) {
            return Map.of(
                    "status", "error",
                    "message", e.getMessage()
            );
        }
    }

    @GetMapping("/ask")
    public Map<String, String> ask(@RequestParam String question){
        return Map.of(
                "question", question,
                "answer", documentService.askDocument(question)
        );
    }
}
