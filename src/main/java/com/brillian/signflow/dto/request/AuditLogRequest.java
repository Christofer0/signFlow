package com.brillian.signflow.dto.request;

import lombok.Data;

@Data
public class AuditLogRequest {

    private String nomorInduk;
    private String action;
    private String description;
    private String ipAddress;
    private String endpoint;
    private String method;

}
