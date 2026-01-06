package com.ytk.project.AttendBoard.global.config;

import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.repository.CenterRepository;
import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.domain.usr.entity.UserRole;
import com.ytk.project.AttendBoard.domain.usr.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * DB 시작 시 테스트 센터 정보를 등록합니다.
 * */
@Component
@Slf4j
@RequiredArgsConstructor
public class JpaDataLoader implements CommandLineRunner {

    private final CenterRepository centerRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // Test 센터 정보 등록
        Center center;
        if(centerRepository.count() == 0){
            center = centerRepository.save(
                    new Center(
                            "아산시 다함께 돌봄센터 6호점",
                    "충남 아산시 음봉면 음봉로 515-36 1층"));
        }
        else center = centerRepository.findById(1L).get();
        log.debug("Get Test Entity Center");

        // Test 유저 정보 등록
        if(userRepository.count() == 0){
            User user = new User(
                    UserRole.TEACHER,
                    "YTK",
                    "UniqueId",
                    "kakaoWeb"
            );
            user.setCenter(center);
            userRepository.save(user);
        }
        log.debug("Add Test Entity User - Center Name: " + center.getCenterName());

    }
}
