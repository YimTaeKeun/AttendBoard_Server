package com.ytk.project.AttendBoard.domain.admin.entity;

public enum RequestType {
    CHANGE_ROLE_TO_TEACHER, // 선생으로 변경
    CHANGE_ROLE_TO_CENTER_DIRECTOR, // 센터장으로 변경

    CHANGE_CENTER_INFO, // 센터 정보 변경
    REGISTER_NEW_CENTER, // 센터 등록 요청

    CHANGE_USER_CENTER, // 유저 소속 센터 변경
}
