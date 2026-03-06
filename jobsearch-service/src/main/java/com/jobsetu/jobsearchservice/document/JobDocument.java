package com.jobsetu.jobsearchservice.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.List;

@Document(indexName = "jobs", createIndex = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setting(settingPath = "/es-settings.json", shards = 1, replicas = 0)
public class JobDocument {

    @Id
    private String id;

    @MultiField(
            mainField = @Field(type = FieldType.Text, analyzer = "standard"),
            otherFields = {
                    @InnerField(suffix = "keyword", type = FieldType.Keyword),
                    @InnerField(
                            suffix = "autocomplete",
                            type = FieldType.Text,
                            analyzer = "autocomplete_analyzer",
                            searchAnalyzer = "autocomplete_search_analyzer"
                    )
            }
    )
    private String jobTitle;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String jobDescription;

    @Field(type = FieldType.Text)
    private String department;

    @Field(type = FieldType.Keyword)
    private List<String> tags;

    @MultiField(
            mainField = @Field(type = FieldType.Text, analyzer = "standard"),
            otherFields = {
                    @InnerField(suffix = "keyword", type = FieldType.Keyword),
                    @InnerField(
                            suffix = "autocomplete",
                            type = FieldType.Text,
                            analyzer = "autocomplete_analyzer",
                            searchAnalyzer = "autocomplete_search_analyzer"
                    )
            }
    )
    private String companyName;

    @Field(type = FieldType.Keyword)
    private String country;

    @Field(type = FieldType.Keyword)
    private String state;

    @Field(type = FieldType.Keyword)
    private String city;

    @Field(type = FieldType.Keyword)
    private String workMode;

    @Field(type = FieldType.Keyword)
    private String jobType;

    @Field(type = FieldType.Integer)
    private Integer minExperience;

    @Field(type = FieldType.Double)
    private Double salaryMin;

    @Field(type = FieldType.Double)
    private Double salaryMax;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Date)
    private Long createdAt;
}
