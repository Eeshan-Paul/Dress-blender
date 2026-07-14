package com.tryon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobStatusDto {
    private String status;
    private String jobId;
    private String resultUrl;
    private String resultDriveId;
    private String errorMessage;
}
