package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;

import com.brillian.signflow.dto.response.FacultyResponse;
import com.brillian.signflow.model.entities.Faculty;

@Mapper(componentModel = "spring", uses = StudyProgramMapper.class)
public interface FacultyMapper {
    
    FacultyResponse toResponse(Faculty faculty);

}
