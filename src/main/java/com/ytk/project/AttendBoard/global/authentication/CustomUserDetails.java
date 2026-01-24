package com.ytk.project.AttendBoard.global.authentication;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.util.AuthReturnType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class CustomUserDetails implements UserDetails, AuthReturnType {
    private String id;
    private String username;
    @Getter
    private Center center;

    @Getter
    private UserRole role;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }


    public boolean isAdmin() {
        return role == UserRole.ADMIN || role == UserRole.ADMIN_TEACHER;
    }

    public boolean isTeacher() {
        return role == UserRole.TEACHER
                || role == UserRole.CENTER_DIRECTOR
                || role == UserRole.ADMIN_TEACHER;
    }

    public boolean isCenterDirector() {
        return role == UserRole.CENTER_DIRECTOR;
    }

}
