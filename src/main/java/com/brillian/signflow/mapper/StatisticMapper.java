package com.brillian.signflow.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;

import com.brillian.signflow.dto.response.requestResponse.RequestResponse;
import com.brillian.signflow.model.entities.Request;
import com.brillian.signflow.model.enums.RequestStatus;

@Mapper(componentModel = "spring")
public interface StatisticMapper {

    default Map<String, Long> mapResult(List<Object[]> stats){
        Map<String, Long> summary = new HashMap<>();

        for(Object[] row : stats){
            RequestStatus status = (RequestStatus) row[0];
            Long count = (Long) row[1];

            summary.put(status.name(), count);
        }

        return summary;
    }

    List<RequestResponse> toResponseList(List<Request> requests);
}
