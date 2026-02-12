package com.jobsetu.jobsearchservice.DTO;

import com.jobsetu.jobsearchservice.document.JobDocument;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SearchResponseDTO {
    private List<JobDocument> content;
    private long totalElements;
}