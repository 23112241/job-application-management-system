package com.jobportal.dto;

public record LoginResponse (
    String message,
    String token,
    String tokenType
 ){
}
