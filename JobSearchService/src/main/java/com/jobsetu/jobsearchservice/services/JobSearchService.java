package com.jobsetu.jobsearchservice.services;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import com.jobsetu.jobsearchservice.criteria.JobSearchCriteria;
import com.jobsetu.jobsearchservice.document.JobDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobSearchService {

    private final ElasticsearchOperations operations;

    public Page<JobDocument> search(JobSearchCriteria criteria) {

        int page = Math.max(criteria.getPage(), 0);
        int size = Math.max(criteria.getSize(), 10);

        String sortBy = criteria.getSortBy();
        String sortOrder = criteria.getSortOrder();

        if (sortBy == null || sortBy.isBlank()) sortBy = "createdAt";
        if (sortOrder == null || sortOrder.isBlank()) sortOrder = "DESC";

        List<String> allowedSortFields = List.of(
                "createdAt", "salaryMin", "salaryMax", "minExperience"
        );

        if (!allowedSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }

        Sort.Direction direction =
                "ASC".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, sortBy);

        // tie-breaker for stable paging
        if (!"createdAt".equals(sortBy)) {
            sort = sort.and(Sort.by(Sort.Direction.DESC, "createdAt"));
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        // =========================
        // QUERY BUILD
        // =========================
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        // STATUS FILTER
        boolQuery.filter(f -> f.term(t -> t.field("status").value("ACTIVE")));

        // KEYWORD SEARCH
        if (criteria.getKeyword() != null && !criteria.getKeyword().isBlank()) {
            boolQuery.must(m -> m.multiMatch(mm -> mm
                    .query(criteria.getKeyword())
                    .fields("jobTitle", "jobDescription", "companyName")
            ));
        }

        // TAGS FILTER
        if (criteria.getTags() != null && !criteria.getTags().isEmpty()) {
            List<FieldValue> values = criteria.getTags()
                    .stream()
                    .map(FieldValue::of)
                    .toList();

            boolQuery.filter(f -> f.terms(t -> t.field("tags")
                    .terms(ts -> ts.value(values))));
        }

        // LOCATION FILTERS
        if (criteria.getCountry() != null && !criteria.getCountry().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("country").value(criteria.getCountry())));
        }

        if (criteria.getState() != null && !criteria.getState().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("state").value(criteria.getState())));
        }

        if (criteria.getCity() != null && !criteria.getCity().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("city").value(criteria.getCity())));
        }

        // WORK MODE FILTER
        if (criteria.getWorkMode() != null && !criteria.getWorkMode().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("workMode").value(criteria.getWorkMode())));
        }

        // JOB TYPE FILTER
        if (criteria.getJobType() != null && !criteria.getJobType().isBlank()) {
            boolQuery.filter(f -> f.term(t -> t.field("jobType").value(criteria.getJobType())));
        }

        if (criteria.getMinExperience() != null) {

            BoolQuery.Builder expBool = new BoolQuery.Builder();

            // Case 1: job.minExperience <= userExperience
            expBool.should(s -> s.range(r -> r.number(n -> n
                    .field("minExperience")
                    .lte(criteria.getMinExperience().doubleValue())
            )));

            // Case 2: minExperience missing → still include
            expBool.should(s -> s.bool(b -> b
                    .mustNot(m -> m.exists(e -> e.field("minExperience")))
            ));

            expBool.minimumShouldMatch("1");

            boolQuery.filter(f -> f.bool(expBool.build()));
        }


        // SALARY OVERLAP FILTER
        // (also keeps salary-null jobs in results)
        if (criteria.getSalaryMin() != null && criteria.getSalaryMax() != null) {

            BoolQuery.Builder salaryBool = new BoolQuery.Builder();

            // Overlap condition
            salaryBool.should(s -> s.bool(b -> b
                    .filter(ff -> ff.range(r -> r.number(n -> n
                            .field("salaryMax")
                            .gte(criteria.getSalaryMin())
                    )))
                    .filter(ff -> ff.range(r -> r.number(n -> n
                            .field("salaryMin")
                            .lte(criteria.getSalaryMax())
                    )))
            ));

            // Salary missing condition → include those jobs too
            salaryBool.should(s -> s.bool(b -> b
                    .mustNot(m -> m.exists(e -> e.field("salaryMin")))
                    .mustNot(m -> m.exists(e -> e.field("salaryMax")))
            ));

            salaryBool.minimumShouldMatch("1");

            boolQuery.filter(f -> f.bool(salaryBool.build()));
        }

        // =========================
        // FINAL QUERY
        // =========================
        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(boolQuery.build()))
                .withPageable(pageable)
                .build();

        SearchHits<JobDocument> hits = operations.search(query, JobDocument.class);

        List<JobDocument> content = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        return new PageImpl<>(content, pageable, hits.getTotalHits());
    }
}
