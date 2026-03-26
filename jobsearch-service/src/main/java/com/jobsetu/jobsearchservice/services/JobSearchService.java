package com.jobsetu.jobsearchservice.services;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import com.jobsetu.jobsearchservice.criteria.JobSearchCriteria;
import com.jobsetu.jobsearchservice.document.JobDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobSearchService {

    private final ElasticsearchOperations operations;

    public Page<JobDocument> search(JobSearchCriteria criteria) {

        log.debug("Searching with criteria: {}", criteria);

        int page = Math.max(criteria.getPage(), 0);
        int size = Math.max(criteria.getSize(), 10);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        if (isNotBlank(criteria.getKeyword())) {

            String keyword = criteria.getKeyword().trim();

            boolQuery.should(s -> s.multiMatch(mm -> mm
                    .query(keyword)
                    .fields(
                            "jobTitle^6",
                            "jobTitle.autocomplete^8",
                            "companyName^4"
                    )
            ));

            boolQuery.minimumShouldMatch("1");
        }

        applyFilters(boolQuery, criteria);

        NativeQuery nativeQuery = NativeQuery.builder()
                .withQuery(q -> q.bool(boolQuery.build()))
                .withPageable(pageable)
                .build();

        log.info("DEBUG: Elasticsearch Query: {}", nativeQuery.getQuery());

        SearchHits<JobDocument> hits =
                operations.search(nativeQuery, JobDocument.class);

        log.info("DEBUG: Found total hits: {}", hits.getTotalHits());

        List<JobDocument> content = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageImpl<>(content, pageable, hits.getTotalHits());
    }

    private void applyFilters(BoolQuery.Builder boolQuery, JobSearchCriteria criteria) {

        // Tags
        if (criteria.getTags() != null && !criteria.getTags().isEmpty()) {

            List<FieldValue> values = criteria.getTags()
                    .stream()
                    .map(t -> FieldValue.of(t.trim()))
                    .toList();

            boolQuery.filter(f -> f.terms(t -> t
                    .field("tags")
                    .terms(ts -> ts.value(values))
            ));
        }

        // Location filters

        if (isNotBlank(criteria.getCountry()))
            boolQuery.filter(f -> f.term(t -> t
                    .field("country")
                    .value(criteria.getCountry().trim())
            ));

        if (isNotBlank(criteria.getState()))
            boolQuery.filter(f -> f.term(t -> t
                    .field("state")
                    .value(criteria.getState().trim())
            ));

        if (isNotBlank(criteria.getCity()))
            boolQuery.filter(f -> f.term(t -> t
                    .field("city")
                    .value(criteria.getCity().trim())
            ));

        // Metadata filters

        if (isNotBlank(criteria.getWorkMode()))
            boolQuery.filter(f -> f.term(t -> t
                    .field("workMode")
                    .value(criteria.getWorkMode().trim())
            ));

        if (isNotBlank(criteria.getJobType()))
            boolQuery.filter(f -> f.term(t -> t
                    .field("jobType")
                    .value(criteria.getJobType().trim())
            ));

        // Experience

        if (criteria.getMinExperience() != null) {
            boolQuery.filter(f -> f.range(r -> r
                    .number(n -> n
                            .field("minExperience")
                            .lte(criteria.getMinExperience().doubleValue())
                    )
            ));
        }

        // Salary

        if (criteria.getSalaryMin() != null) {
            boolQuery.filter(f -> f.range(r -> r
                    .number(n -> n
                            .field("salaryMin")
                            .gte(criteria.getSalaryMin())
                    )
            ));
        }
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }
}