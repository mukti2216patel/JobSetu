package com.jobsetu.profileservice.DTO;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;
@Data
public class UploadJobseekerDocDTO {

    MultipartFile file;
    FileType type;

}
