package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.brillian.signflow.dto.response.LecturerResponse;
import com.brillian.signflow.model.entities.Lecturer;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface LecturerMapper {
    
    @Mapping(source = "user.nomorInduk", target = "nomorInduk")
    @Mapping(source = "user.email", target = "email")
    LecturerResponse toResponse(Lecturer lecturer);
}
