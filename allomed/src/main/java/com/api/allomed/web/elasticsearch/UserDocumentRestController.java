package com.api.allomed.web.elasticsearch;

import com.api.allomed.documents.UserDocument;
import com.api.allomed.services.elasticsearch.UserDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user-document")
public class UserDocumentRestController {

    @Autowired
    private UserDocumentService userDocumentService;

    @GetMapping("/doctors")
    public Page<UserDocument> getAllDoctorsDocuments(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userDocumentService.getAllDoctorsDocuments("DOCTOR", PageRequest.of(page, size));
    }

    @GetMapping("/profile/{username}")
    public UserDocument getUserDocument(@PathVariable String username) {
        return userDocumentService.getUserDocument(username);
    }

    @GetMapping("/search")
    public Page<UserDocument> searchWithCriteria(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userDocumentService.searchWithCriteria(query, PageRequest.of(page, size));
    }
}
