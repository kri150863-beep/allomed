package com.api.allomed.repositoryElasticsearch;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.api.allomed.documents.SpecialityDocument;

public interface SpecialityDocumentRepository extends ElasticsearchRepository<SpecialityDocument, String> {

}
