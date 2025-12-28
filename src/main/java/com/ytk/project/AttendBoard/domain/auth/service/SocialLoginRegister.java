package com.ytk.project.AttendBoard.domain.auth.service;

import com.ytk.project.AttendBoard.domain.auth.dto.AuthDTOs;

public interface SocialLoginRegister {
    AuthDTOs.UserServiceResponse fetchUserInfo(AuthDTOs.SocialLoginRequest request);
}
