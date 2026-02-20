package com.kce.UserMgmtService.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.kce.UserMgmtService.dto.DocumentUploadResponse;

import java.io.IOException;

@Component
public class DocumentClient {

    private final WebClient webClient;

    @Value("${document.service.url}")
    private String documentBaseUrl;

    @Value("${app.internal.key}")
    private String internalKey;

    public DocumentClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public DocumentUploadResponse uploadIdProof(MultipartFile file,
                                               String idType,
                                               String idNumber,
                                               String ownerEmail,
                                               String ownerRole) {

        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        try {
            builder.part("file", new ByteArrayResource(file.getBytes()) {
                        @Override
                        public String getFilename() {
                            return file.getOriginalFilename();
                        }
                    })
                    .contentType(MediaType.parseMediaType(
                            file.getContentType() == null ? "application/octet-stream" : file.getContentType()
                    ));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file bytes", e);
        }

        builder.part("idType", idType);
        builder.part("idNumber", idNumber);
        builder.part("ownerEmail", ownerEmail);
        builder.part("ownerRole", ownerRole);

        return webClient.post()
                .uri(documentBaseUrl + "/api/documents/id-proof")
                .header("X-INTERNAL-KEY", internalKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .retrieve()
                .bodyToMono(DocumentUploadResponse.class)
                .block();
    }
}
