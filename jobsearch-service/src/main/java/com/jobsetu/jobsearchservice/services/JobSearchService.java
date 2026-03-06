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

        int page = Math.max(criteria.getPage(), 0);
        int size = Math.max(criteria.getSize(), 10);

        // ---------------- SORTING ----------------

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
                "ASC".equalsIgnoreCase(sortOrder)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Sort sort = Sort.by(direction, sortBy);

        if (!"createdAt".equals(sortBy)) {
            sort = sort.and(Sort.by(Sort.Direction.DESC, "createdAt"));
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        // ---------------- CHECK IF CRITERIA IS EMPTY ----------------

        boolean isKeywordPresent =
                criteria.getKeyword() != null && !criteria.getKeyword().isBlank();

        boolean hasFilters =
                isKeywordPresent
                        || (criteria.getTags() != null && !criteria.getTags().isEmpty())
                        || (criteria.getCountry() != null && !criteria.getCountry().isBlank())
                        || (criteria.getState() != null && !criteria.getState().isBlank())
                        || (criteria.getCity() != null && !criteria.getCity().isBlank())
                        || (criteria.getWorkMode() != null && !criteria.getWorkMode().isBlank())
                        || (criteria.getJobType() != null && !criteria.getJobType().isBlank())
                        || criteria.getMinExperience() != null
                        || (criteria.getSalaryMin() != null && criteria.getSalaryMax() != null);

        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        // Always filter ACTIVE jobs
        boolQuery.filter(f -> f.term(t -> t.field("status").value("ACTIVE")));

        // ---------------- IF NO OTHER FILTERS → RETURN ALL ACTIVE ----------------

        if (!hasFilters) {

            NativeQuery query = NativeQuery.builder()
                    .withQuery(q -> q.bool(boolQuery.build()))
                    .withPageable(pageable)
                    .build();

            SearchHits<JobDocument> hits =
                    operations.search(query, JobDocument.class);

            List<JobDocument> content = hits.getSearchHits()
                    .stream()
                    .map(SearchHit::getContent)
                    .toList();

            return new PageImpl<>(content, pageable, hits.getTotalHits());
        }

        // ---------------- KEYWORD SEARCH ----------------

        if (isKeywordPresent) {

            String keyword = criteria.getKeyword().trim();

            boolQuery.should(s -> s.multiMatch(mm -> mm
                    .query(keyword)
                    .fields("jobTitle.autocomplete^8", "companyName.autocomplete^5")
            ));

            boolQuery.should(s -> s.multiMatch(mm -> mm
                    .query(keyword)
                    .fields("jobTitle^6", "companyName^4", "jobDescription")
            ));

            boolQuery.should(s -> s.matchPhrase(mp -> mp
                    .field("jobTitle")
                    .query(keyword)
                    .slop(1)
                    .boost(12.0f)
            ));

            boolQuery.should(s -> s.multiMatch(mm -> mm
                    .query(keyword)
                    .fields("jobTitle^4", "companyName^2", "jobDescription")
                    .fuzziness("AUTO")
                    .prefixLength(2)
            ));

            boolQuery.minimumShouldMatch("1");
        }

        // ---------------- TAGS ----------------

        if (criteria.getTags() != null && !criteria.getTags().isEmpty()) {

            List<FieldValue> values = criteria.getTags()
                    .stream()
                    .map(String::trim)
                    .map(FieldValue::of)
                    .toList();

            boolQuery.filter(f -> f.terms(t -> t.field("tags")
                    .terms(ts -> ts.value(values))));
        }

        // ---------------- LOCATION ----------------

        if (criteria.getCountry() != null && !criteria.getCountry().isBlank()) {
            boolQuery.filter(f -> f.term(t ->
                    t.field("country").value(criteria.getCountry().trim())));
        }

        if (criteria.getState() != null && !criteria.getState().isBlank()) {
            boolQuery.filter(f -> f.term(t ->
                    t.field("state").value(criteria.getState().trim())));
        }

        if (criteria.getCity() != null && !criteria.getCity().isBlank()) {
            boolQuery.filter(f -> f.term(t ->
                    t.field("city").value(criteria.getCity().trim())));
        }

        if (criteria.getWorkMode() != null && !criteria.getWorkMode().isBlank()) {
            boolQuery.filter(f -> f.term(t ->
                    t.field("workMode").value(criteria.getWorkMode().trim())));
        }

        if (criteria.getJobType() != null && !criteria.getJobType().isBlank()) {
            boolQuery.filter(f -> f.term(t ->
                    t.field("jobType").value(criteria.getJobType().trim())));
        }

        // ---------------- EXECUTE FINAL QUERY ----------------

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(boolQuery.build()))
                .withPageable(pageable)
                .build();

        SearchHits<JobDocument> hits =
                operations.search(query, JobDocument.class);

        List<JobDocument> content = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();

        log.info(content.toString());

        return new PageImpl<>(content, pageable, hits.getTotalHits());
    }
}