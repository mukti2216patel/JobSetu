package com.jobsetu.jobapplicationservice.controllers;

import com.jobsetu.jobapplicationservice.DTO.InterviewResponseDTO;
import com.jobsetu.jobapplicationservice.DTO.ScheduleInterviewDTO;
import com.jobsetu.jobapplicationservice.DTO.UpdateInterviewDTO;
import com.jobsetu.jobapplicationservice.services.InterviewService;
import jakarta.validation.Valid;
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



    @GetMapping
    public ResponseEntity<List<InterviewResponseDTO>> getInterviewsByDate(
            @RequestParam String date,
            @RequestHeader("X-USER-ID") Long userId
    ) {

        LocalDate parsedDate = LocalDate.parse(date);

        return ResponseEntity.ok(
                interviewService.getInterviewsByDate(parsedDate, userId)
        );
    }

    @PostMapping
    public ResponseEntity<InterviewResponseDTO> createInterview(
            @Valid @RequestBody ScheduleInterviewDTO request,
            @RequestHeader("X-USER-ID") Long userId
    ) {

        return ResponseEntity.ok(
                interviewService.scheduleInterview(request, userId)
        );
    }

    @PatchMapping("/{interviewId}")
    public ResponseEntity<InterviewResponseDTO> updateInterview(
            @PathVariable Long interviewId,
            @Valid @RequestBody UpdateInterviewDTO request
    ){
        return ResponseEntity.ok(
                interviewService.updateInterview(interviewId, request)
        );
    }

    @DeleteMapping("/{interviewId}")
    public ResponseEntity<String> deleteInterview(
            @PathVariable Long interviewId
    ) {

        interviewService.deleteInterview(interviewId);

        return ResponseEntity.ok("Interview deleted successfully");
    }

    @GetMapping("/availability")
    public ResponseEntity<?> getAvailability(
            @RequestParam String date,
            @RequestHeader("X-USER-ID") Long userId
    ) {

        LocalDate parsedDate = LocalDate.parse(date);

        return ResponseEntity.ok(
                interviewService.getAvailability(parsedDate, userId)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<InterviewResponseDTO>> getMyInterviews(
            @RequestHeader("X-USER-ID") Long userId
    ) {

        return ResponseEntity.ok(
                interviewService.getInterviewsForJobSeeker(userId)
        );
    }


    @GetMapping("/count")
    public ResponseEntity<Integer> getTotalInterviews(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(
                interviewService.getTotalInterviews(userId)
        );
    }
}