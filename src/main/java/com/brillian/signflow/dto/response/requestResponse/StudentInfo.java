package com.brillian.signflow.dto.response.requestResponse;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentInfo {
    private UUID id;
    private String name;
    private StudyProgramInfo studyProgram; 
}

