package com.jobsetu.aimatchingservice.component;

import com.jobsetu.events.JobVectorEvent;
import org.springframework.stereotype.Component;
@Component
public class JobTextBuilder {

    public String build(JobVectorEvent event) {

        StringBuilder sb = new StringBuilder();

        sb.append("Job Title: ")
                .append(event.getTitle())
                .append(". ");

        if (event.getDescription() != null) {
            sb.append("Description: ")
                    .append(event.getDescription())
                    .append(". ");
        }

        if (event.getSkills() != null && !event.getSkills().isEmpty()) {
            sb.append("Required Skills: ")
                    .append(String.join(", ", event.getSkills()))
                    .append(". ");
        }

        sb.append("Minimum Experience Required: ")
                .append(event.getMinExperience())
                .append(" years. ");

        sb.append("Status: ")
                .append(event.getStatus())
                .append(".");

        return sb.toString();
    }
}