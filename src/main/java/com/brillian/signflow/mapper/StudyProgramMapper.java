package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.brillian.signflow.dto.response.StudyProgramResponse;
import com.brillian.signflow.model.entities.StudyProgram;

@Mapper(componentModel = "spring")
public interface StudyProgramMapper {

    @Mapping(source = "faculty.id", target = "facultyId")
    StudyProgramResponse toResponse(StudyProgram sp);
}
