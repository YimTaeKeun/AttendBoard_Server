package com.ytk.project.AttendBoard.domain.usr.service;

import com.ytk.project.AttendBoard.domain.usr.dto.UserDTOs;
import com.ytk.project.AttendBoard.domain.usr.dto.UserMapper;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import com.ytk.project.AttendBoard.global.authentication.CustomUserDetails;
import com.ytk.project.AttendBoard.global.exception.BadRequestException;
import com.ytk.project.AttendBoard.global.exception.ObjectNotFoundException;
import com.ytk.project.AttendBoard.global.exception.UnAuthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper mapper;

    public User save(UserDTOs.saveUserDTO dto){
        return userRepository.save(
                mapper.toEntity(dto)
        );
    }

    public UserDTOs.UserServiceResponse findById(Long id){
        return mapper.toServiceDto(userRepository.findById(id).orElseThrow(
                () -> new ObjectNotFoundException("USER NOT FOUND")
        ));
    }

    public UserDTOs.UserServiceResponse getLoginUser(){
        return mapper.toServiceDto(getAuthenticatedUser());
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null
                || authentication.getPrincipal() == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails)) throw new UnAuthorizedException("Authentication Required");
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        return userRepository.findById(Long.parseLong(userDetails.getId())).orElse(null);
    }
}
