package com.api.allomed.repositoryElasticsearch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.api.allomed.documents.UserDocument;

public interface UserDocumentRepository extends ElasticsearchRepository<UserDocument, String> {

    Page<UserDocument> findByRoleDocumentNameAndEnabledTrue(String name, Pageable pageable);

    UserDocument findByUsername(String username);

    @Query("""
            {
              "bool": {
                "must": [
                  {
                    "term": {
                      "roleDocument.name.keyword": "DOCTOR"
                    }
                  },
                  {
                    "term": {
                      "enabled": true
                    }
                  },
                  {
                    "bool": {
                      "should": [
                        {"match": {"firstName": "?0"}},
                        {"match": {"lastName": "?0"}},
                        {"match": {"gender": "?0"}},
                        {"match": {"address": "?0"}},
                        {"match": {"city": "?0"}},
                        {"match": {"country": "?0"}},
                        {"match": {"specialityDocument.name": "?0"}}
                      ],
                      "minimum_should_match": 1
                    }
                  }
                ]
              }
            }
            """)
    Page<UserDocument> findDoctorsBySearchCriteria(String searchTerm, Pageable pageable);
}
