package com.api.allomed.services.elasticsearch;

import com.api.allomed.repositoryElasticsearch.UserDocumentRepository;

import jakarta.transaction.Transactional;

import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.api.allomed.documents.UserDocument;
import com.api.allomed.entities.User;
import com.api.allomed.mappers.elasticsearch.UserDocumentMapper;

@Service
@Transactional
public class UserDocumentService {

    private final UserDocumentRepository userDocumentRepository;

    private final ElasticsearchOperations elasticsearchOperations;

    private final UserDocumentMapper userDocumentMapper;

    public UserDocumentService(UserDocumentRepository userDocumentRepository,
            ElasticsearchOperations elasticsearchOperations, UserDocumentMapper userDocumentMapper) {
        this.userDocumentRepository = userDocumentRepository;
        this.elasticsearchOperations = elasticsearchOperations;
        this.userDocumentMapper = userDocumentMapper;
    }

    public Page<UserDocument> getAllDoctorsDocuments(String role, Pageable pageable) {
        return userDocumentRepository.findByRoleDocumentNameAndEnabledTrue(role, pageable);
    }

    public void saveUserDocument(User saveUser) {
        userDocumentRepository.save(userDocumentMapper.fromUserToUserDocument(saveUser));
    }

    public UserDocument getUserDocument(String username) {
        return userDocumentRepository.findByUsername(username);
    }

    public void deleteUserDocument(String id) {
        userDocumentRepository.deleteById(id);
    }

    public Page<UserDocument> searchWithCriteria(String searchTerm, Pageable pageable) {

        Criteria criteria = new Criteria()
                .or(new Criteria("firstName").contains(searchTerm.toUpperCase()))
                .or(new Criteria("lastName").contains(searchTerm.toUpperCase()))
                .or(new Criteria("gender").contains(searchTerm.toUpperCase()))
                .or(new Criteria("address").contains(searchTerm.toUpperCase()))
                .or(new Criteria("city").contains(searchTerm.toUpperCase()))
                .or(new Criteria("state").contains(searchTerm.toUpperCase()))
                .or(new Criteria("country").contains(searchTerm.toUpperCase()))
                .or(new Criteria("zipCode").contains(searchTerm.toUpperCase()))
                .or(new Criteria("specialityDocument.name").contains(searchTerm.toUpperCase()))
                .and(new Criteria("roleDocument.name").is("DOCTOR"))
                .and(new Criteria("enabled").is(true))
                ;

        Query query = new CriteriaQuery(criteria).setPageable(pageable);

        // Add IndexCoordinates
        SearchHits<UserDocument> searchHits = elasticsearchOperations.search(query, UserDocument.class);

        List<UserDocument> userDocuments = searchHits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());

        return new PageImpl<>(
                userDocuments,
                pageable,
                searchHits.getTotalHits());

    }

}
