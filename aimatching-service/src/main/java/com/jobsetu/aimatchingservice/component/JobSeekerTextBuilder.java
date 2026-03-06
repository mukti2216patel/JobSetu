package com.jobsetu.aimatchingservice.component;

import com.jobsetu.events.JobSeekerVectorEvent;
import org.springframework.stereotype.Component;
@Component
public class JobSeekerTextBuilder {

    public String build(JobSeekerVectorEvent event) {

        StringBuilder sb = new StringBuilder();

        if (event.getFullName() != null) {
            sb.append("Jobseeker Name: ")
                    .append(event.getFullName())
                    .append(". ");
        }

        if (event.getCurrentRole() != null) {
            sb.append("Current Role: ")
                    .append(event.getCurrentRole())
                    .append(". ");
        }

        if (event.getTotalExperienceYears() != null) {
            sb.append("Total Experience: ")
                    .append(event.getTotalExperienceYears())
                    .append(" years. ");
        }

        if (event.getProfileSummary() != null) {
            sb.append("Profile Summary: ")
                    .append(event.getProfileSummary())
                    .append(". ");
        }

        if (!event.getSkills().isEmpty()) {
            sb.append("Skills: ")
                    .append(String.join(", ", event.getSkills()))
                    .append(". ");
        }

        if (!event.getCertifications().isEmpty()) {
            sb.append("Certifications: ")
                    .append(String.join(", ", event.getCertifications()))
                    .append(". ");
        }

        if (!event.getLanguages().isEmpty()) {
            sb.append("Languages: ")
                    .append(String.join(", ", event.getLanguages()))
                    .append(". ");
        }

        if (event.getPreferredWorkMode() != null) {
            sb.append("Preferred Work Mode: ")
                    .append(event.getPreferredWorkMode())
                    .append(". ");
        }

        // Experiences
        if (!event.getExperiences().isEmpty()) {
            sb.append("Work Experience: ");
            event.getExperiences().forEach(exp -> {
                if (exp.getPosition() != null) {
                    sb.append(exp.getPosition()).append(" ");
                }
                if (exp.getCompany() != null) {
                    sb.append("at ").append(exp.getCompany()).append(". ");
                }
                if (exp.getDescription() != null) {
                    sb.append(exp.getDescription()).append(". ");
                }
            });
        }

        // Education
        if (!event.getEducation().isEmpty()) {
            sb.append("Education: ");
            event.getEducation().forEach(edu -> {
                if (edu.getDegree() != null) {
                    sb.append(edu.getDegree()).append(" ");
                }
                if (edu.getInstitution() != null) {
                    sb.append("from ").append(edu.getInstitution()).append(". ");
                }
            });
        }

        return sb.toString();
    }
}