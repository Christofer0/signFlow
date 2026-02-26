package com.brillian.signflow.mapper;

import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

import com.brillian.signflow.dto.response.NotificationResponse;
import com.brillian.signflow.model.entities.Notification;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationResponse toResponse(Notification notification);

    default Page<NotificationResponse> toPageResponse(Page<Notification> notifications) {
        return notifications.map(this::toResponse);
    }
    
}


