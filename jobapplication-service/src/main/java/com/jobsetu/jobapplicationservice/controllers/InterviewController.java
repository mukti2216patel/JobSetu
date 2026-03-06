package com.jobsetu.jobapplicationservice.controllers;

import com.jobsetu.jobapplicationservice.DTO.InterviewResponseDTO;
import com.jobsetu.jobapplicationservice.DTO.ScheduleInterviewDTO;
import com.jobsetu.jobapplicationservice.services.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    // ---------------- GET INTERVIEWS FOR A SPECIFIC DATE ----------------
    @GetMapping
    public ResponseEntity<List<InterviewResponseDTO>> getInterviewsByDate(
            @RequestParam("date") String dateStr
    ) {
        LocalDate date = LocalDate.parse(dateStr);
        List<InterviewResponseDTO> interviews = interviewService.getInterviewsByDate(date);
        return ResponseEntity.ok(interviews);
    }

    // ---------------- CREATE NEW INTERVIEW ----------------
    @PostMapping
    public ResponseEntity<InterviewResponseDTO> createInterview(
            @RequestBody ScheduleInterviewDTO request,
            @RequestHeader("X-USER-ID") Long recruiterId
    ) {
        InterviewResponseDTO createdInterview = interviewService.scheduleInterview(request, recruiterId);
        return ResponseEntity.ok(createdInterview);
    }

    // ---------------- UPDATE EXISTING INTERVIEW ----------------
    @PatchMapping("/{interviewId}")
    public ResponseEntity<InterviewResponseDTO> updateInterview(
            @PathVariable Long interviewId,
            @RequestBody ScheduleInterviewDTO request
    ) {
        InterviewResponseDTO updatedInterview = interviewService.updateInterview(interviewId, request);
        return ResponseEntity.ok(updatedInterview);
    }

    // ---------------- DELETE INTERVIEW ----------------
    @DeleteMapping("/{interviewId}")
    public ResponseEntity<String> deleteInterview(
            @PathVariable Long interviewId
    ) {
        interviewService.deleteInterview(interviewId);
        return ResponseEntity.ok("Interview deleted successfully");
    }

    // ---------------- GET RECRUITER AVAILABILITY ----------------
    @GetMapping("/availability")
    public ResponseEntity<?> getRecruiterAvailability(
            @RequestParam("date") String dateStr,
            @RequestHeader("X-USER-ID") Long recruiterId
    ) {
        LocalDate date = LocalDate.parse(dateStr);
        return ResponseEntity.ok(interviewService.getAvailability(date, recruiterId));
    }

}