package com.jobsetu.jobsearchservice.controllers;

import com.jobsetu.jobsearchservice.DTO.SearchResponseDTO;
import com.jobsetu.jobsearchservice.criteria.JobSearchCriteria;
import com.jobsetu.jobsearchservice.document.JobDocument;
import com.jobsetu.jobsearchservice.services.JobSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/jobsearch")
@RequiredArgsConstructor
public class JobSearchController {

    private final JobSearchService jobSearchService;

    @PostMapping("/search")
    public ResponseEntity<SearchResponseDTO> searchJobs(@RequestBody JobSearchCriteria criteria) {

        Page<JobDocument> pageResult = jobSearchService.search(criteria);

        SearchResponseDTO responseDTO = new SearchResponseDTO(
                pageResult.getContent(),
                pageResult.getTotalElements()
        );

        return ResponseEntity.ok(responseDTO);
    }

}
