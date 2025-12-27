package com.ytk.project.AttendBoard.global.exception.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Builder
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExceptionDTO {
    public String exceptionCode;
    public String message;
    public List<StackTrace> stackTrace;

    @Override
    public String toString() {
        return "ExceptionCode: " + exceptionCode + ", Message: " + message + ", StackTrace: " + stackTrace;
    }

    @Getter
    public static class StackTrace{
        private String errorStack;
        StackTrace(String errorStack){
            this.errorStack = errorStack;
        }
    }
}
