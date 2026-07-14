package com.tryon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QualityCheckDto {
    private boolean acceptable;
    private List<String> warnings = new ArrayList<>();
}
