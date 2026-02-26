package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;

import com.brillian.signflow.dto.response.RequestLogResponse;
import com.brillian.signflow.model.entities.RequestLog;

@Mapper(
    componentModel = "spring"
)
public interface RequestLogMapper {
    RequestLogResponse toResponse(RequestLog requestLog);
}
