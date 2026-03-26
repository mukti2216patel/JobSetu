package com.jobsetu.profileservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobsetu.profileservice.DTO.CandidateResumeDTO;
import com.jobsetu.profileservice.entities.JobSeekerEducationEntity;
import com.jobsetu.profileservice.entities.JobSeekerEntity;
import com.jobsetu.profileservice.entities.JobSeekerExperienceEntity;
import com.jobsetu.profileservice.repositories.JobSeekerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.ResponseFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final OpenAiChatModel openAiChatModel;
    private final ObjectMapper objectMapper;
    private final JobSeekerRepository jobSeekerRepository;

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) throws Exception {

        log.info("Starting resume text extraction. File name: {}, Size: {} bytes",
                file.getOriginalFilename(), file.getSize());

        String text = tika.parseToString(file.getInputStream());

        log.info("Resume text extraction completed.");
        log.debug("Extracted text length: {}", text.length());

        return text;
    }

    public CandidateResumeDTO parseResumeAndSummary(String resumeText) {

        log.info("Starting resume parsing + summary generation using AI.");

        if (resumeText == null || resumeText.isBlank()) {
            throw new RuntimeException("Resume text is empty");
        }

        if (resumeText.length() > 6000) {
            log.warn("Resume too long. Truncating to 6000 chars.");
            resumeText = resumeText.substring(0, 6000);
        }

        String promptText = """
You are a resume parser.
Return ONLY a valid JSON object.
No markdown.
No explanation.
No extra text.
JSON structure must be exactly:
{
  "fullName": "",
  "email": "",
  "phone": "",
  "skills": [],
  "totalExperienceYears": 0,
  "currentJobTitle": "",
  "currentRole": "",
  "education": [
    { "degree": "", "institution": "", "fromDate": "", "toDate": "" }
  ],
  "experiences": [
    { "company": "", "position": "", "fromDate": "", "toDate": "", "description": "" }
  ],
  "languages": [],
  "certifications": [],
  "profileSummary": ""
}
Rules:
- Do not omit any key
- If missing, return "" or [] or 0
- experiences.description: max 150 characters
- profileSummary: Exactly 2-3 sentences, first-person.
IMPORTANT CALCULATION RULE:
- totalExperienceYears MUST be calculated using experiences.fromDate and experiences.toDate.
- If toDate is "Present", calculate till today.
- If multiple experiences exist, sum durations.
- If overlapping periods exist, do NOT double count overlap.
- Return totalExperienceYears as a decimal number (example: 1.5).must calculate this logically using current Date.
Resume:
%s
""".formatted(resumeText);

        try {

            OpenAiChatOptions options = OpenAiChatOptions.builder()
                    .model("gpt-4o-mini")
                    .temperature(0.1)
                    .maxTokens(2000)
                    .streamUsage(false)
                    .responseFormat(new ResponseFormat(ResponseFormat.Type.JSON_OBJECT, (String) null))
                    .build();

            Prompt prompt = new Prompt(promptText, options);

            String response = openAiChatModel.call(prompt)
                    .getResult()
                    .getOutput()
                    .getText();

            log.debug("AI raw response: {}", response);
            log.info("res : {}" , response);

            if (response == null || response.isBlank()) {
                throw new RuntimeException("AI returned empty response");
            }

            response = response.trim();

            int start = response.indexOf("{");
            int end = response.lastIndexOf("}");

            if (start == -1 || end == -1 || end <= start) {
                throw new RuntimeException("AI did not return valid JSON object");
            }

            response = response.substring(start, end + 1);

            return objectMapper.readValue(response, CandidateResumeDTO.class);

        } catch (Exception e) {
            log.error("AI resume+summary parsing failed.", e);
            throw new RuntimeException("Resume parsing failed");
        }
    }

    @Transactional
    public CandidateResumeDTO parseAndSaveResume(Long userId, MultipartFile file) throws Exception {

        log.info("Starting parseAndSaveResume for userId: {}", userId);

        JobSeekerEntity jobSeeker = jobSeekerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("JobSeeker profile not found"));

        String resumeText = extractText(file);

        CandidateResumeDTO resumeDto = parseResumeAndSummary(resumeText);

        if (resumeDto == null) {
            throw new RuntimeException("AI parsing returned null DTO");
        }

        jobSeeker.setResumeText(resumeText);

        jobSeeker.setProfileSummary(resumeDto.getProfileSummary() != null ? resumeDto.getProfileSummary() : "");
        jobSeeker.setHeadline(resumeDto.getCurrentJobTitle() != null ? resumeDto.getCurrentJobTitle() : "");
        jobSeeker.setCurrentRole(resumeDto.getCurrentRole() != null ? resumeDto.getCurrentRole() : "");

        if (resumeDto.getSkills() != null)
            jobSeeker.setSkills(resumeDto.getSkills());

        if (resumeDto.getTotalExperienceYears() != null)
            jobSeeker.setTotalExperience(resumeDto.getTotalExperienceYears());

        if (resumeDto.getLanguages() != null)
            jobSeeker.setLanguages(resumeDto.getLanguages());

        if (resumeDto.getCertifications() != null)
            jobSeeker.setCertifications(resumeDto.getCertifications());

        if (jobSeeker.getEducationList() != null)
            jobSeeker.getEducationList().clear();

        if (resumeDto.getEducation() != null && !resumeDto.getEducation().isEmpty()) {

            List<JobSeekerEducationEntity> eduEntities = resumeDto.getEducation().stream()
                    .map(e -> {
                        JobSeekerEducationEntity edu = new JobSeekerEducationEntity();
                        edu.setDegree(e.getDegree() != null ? e.getDegree() : "");
                        edu.setInstitution(e.getInstitution() != null ? e.getInstitution() : "");
                        edu.setFromDate(e.getFromDate() != null ? e.getFromDate() : "");
                        edu.setToDate(e.getToDate() != null ? e.getToDate() : "");
                        edu.setJobSeeker(jobSeeker);
                        return edu;
                    })
                    .collect(Collectors.toList());

            jobSeeker.getEducationList().clear();
            jobSeeker.getEducationList().addAll(eduEntities);
        }


        if (resumeDto.getExperiences() != null && !resumeDto.getExperiences().isEmpty()) {

            List<JobSeekerExperienceEntity> expEntities = resumeDto.getExperiences().stream()
                    .map(e -> {
                        JobSeekerExperienceEntity exp = new JobSeekerExperienceEntity();
                        exp.setCompany(e.getCompany() != null ? e.getCompany() : "");
                        exp.setPosition(e.getPosition() != null ? e.getPosition() : "");
                        exp.setFromDate(e.getFromDate() != null ? e.getFromDate() : "");
                        exp.setToDate(e.getToDate() != null ? e.getToDate() : "");
                        exp.setDescription(e.getDescription() != null ? e.getDescription() : "");
                        exp.setJobSeeker(jobSeeker);
                        return exp;
                    })
                    .collect(Collectors.toList());

            jobSeeker.getExperienceList().clear();
            jobSeeker.getExperienceList().addAll(expEntities);
        }

        jobSeekerRepository.save(jobSeeker);
        log.info("Resume parsed + saved successfully for userId: {}", userId);
        return resumeDto;
    }

}
