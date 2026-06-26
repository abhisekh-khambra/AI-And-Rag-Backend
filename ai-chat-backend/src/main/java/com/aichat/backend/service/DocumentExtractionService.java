package com.aichat.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Slf4j
public class DocumentExtractionService {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) {
        try {
            return tika.parseToString(file.getInputStream());
        } catch (IOException | TikaException ex) {
            log.error("Document extraction failed for file {}", file.getOriginalFilename(), ex);
            throw new IllegalArgumentException("Unable to extract text from uploaded document");
        }
    }
}
