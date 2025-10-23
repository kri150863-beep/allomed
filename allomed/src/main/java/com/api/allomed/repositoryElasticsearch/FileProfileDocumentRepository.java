package com.api.allomed.repositoryElasticsearch;

import java.util.List;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.api.allomed.documents.FileProfileDocument;

public interface FileProfileDocumentRepository extends ElasticsearchRepository<FileProfileDocument, String> {

    List<FileProfileDocument> findByUserId(String userId);
}
