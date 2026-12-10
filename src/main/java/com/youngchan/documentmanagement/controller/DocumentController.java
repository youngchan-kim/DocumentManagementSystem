package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.DocumentCreateRequest;
import com.youngchan.documentmanagement.dto.DocumentResponse;
import com.youngchan.documentmanagement.dto.DocumentUpdateRequest;
import com.youngchan.documentmanagement.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController (DocumentService documentService)
    {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(@Valid @RequestBody DocumentCreateRequest request, Principal principal)
    {
        DocumentResponse response = documentService.createDocument(principal.getName(), request.getTitle(),request.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //문서 ID를 이용해 특정 문서를 조회
    @GetMapping("/{documentId}")
    //@PathVariable Annotation을 사용하여 URL에서 documentId를 매핑
    public ResponseEntity<DocumentResponse> getDocument(@PathVariable Long documentId, Principal principal)
    {

        DocumentResponse response = documentService.getDocument(documentId, principal.getName());
            return ResponseEntity.ok(response);

    }

    //로그인한 사용자가 작성한 문서 목록을 조회
    //Stream을 이용한 리스트 변환
    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getMyDocuments(Principal principal)
    {

        List<DocumentResponse> documentList = documentService.getMyDocuments(principal.getName());
        return ResponseEntity.ok(documentList);
    }
    @PutMapping("/{documentId}")
    public ResponseEntity<DocumentResponse> updateDocument(@PathVariable Long documentId, @Valid @RequestBody DocumentUpdateRequest request, Principal principal)
    {

            DocumentResponse response = documentService.updateDocument(
                    documentId,
                    principal.getName(),
                    request.getTitle(),
                    request.getContent());

            return ResponseEntity.ok(response);

    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long documentId, Principal principal)
    {

        documentService.deleteDocument(
                documentId,
                principal.getName());
        return ResponseEntity.noContent().build();

    }
}

