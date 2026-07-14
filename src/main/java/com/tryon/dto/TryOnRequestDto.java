package com.tryon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TryOnRequestDto {
    private String personImageB64;
    private String garmentImageB64;
    private String garmentDescription;
    private Integer denoiseSteps = 30;
    private Integer seed = 42;
}
