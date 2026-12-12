package com.example.shopcore.common.api;

import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public  class ErrorResponse  {
    private String type;
    private String message;
    private HttpStatus status;
    private String detail;
}
