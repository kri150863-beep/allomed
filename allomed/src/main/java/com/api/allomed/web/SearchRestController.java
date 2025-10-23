package com.api.allomed.web;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.allomed.dtos.search.MedicalDTO;
import com.api.allomed.dtos.search.SearchRequest;
import com.api.allomed.entities.Speciality;
import com.api.allomed.services.interfaces.SearchService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/search")
@CrossOrigin
public class SearchRestController {
    
    private final SearchService searchService;

    public SearchRestController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/medicals")
    public List<MedicalDTO> searchMedical(@RequestBody SearchRequest request) {
        return searchService.searchMedical(request);
    }

    @GetMapping("/specialities")
    public List<Speciality> getAllSpecialities() {
        return searchService.allSpecialities();
    }
    
}
