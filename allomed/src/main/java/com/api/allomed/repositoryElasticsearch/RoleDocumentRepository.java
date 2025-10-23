package com.api.allomed.repositoryElasticsearch;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.api.allomed.documents.RoleDocument;

public interface RoleDocumentRepository extends ElasticsearchRepository<RoleDocument, String> {

}
