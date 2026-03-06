package com.jobsetu.aimatchingservice.component;

import com.jobsetu.events.JobApplicationCreatedEvent;
import org.springframework.stereotype.Component;

@Component
public class ApplicationTextBuilder {

    public String build(JobApplicationCreatedEvent event) {

        StringBuilder sb = new StringBuilder();

        if (event.getSkills() != null && !event.getSkills().isEmpty()) {
            sb.append("Skills: ")
                    .append(String.join(", ", event.getSkills()))
                    .append(". ");
        }

        if (event.getTotalExperience() != null) {
            sb.append("Total Experience: ")
                    .append(event.getTotalExperience())
                    .append(" years. ");
        }

        if (event.getProfileSummary() != null && !event.getProfileSummary().isEmpty()) {
            sb.append("Profile Summary: ")
                    .append(event.getProfileSummary())
                    .append(". ");
        }

        return sb.toString().trim();
    }
}