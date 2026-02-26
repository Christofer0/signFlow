package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;

import com.brillian.signflow.dto.response.DocumentResponse;
import com.brillian.signflow.model.entities.Document;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    DocumentResponse toResponse(Document document);

}

