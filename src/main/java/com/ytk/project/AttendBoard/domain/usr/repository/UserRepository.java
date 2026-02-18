package com.ytk.project.AttendBoard.domain.usr.repository;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 소셜 아이디와 가입 서비스를 기준으로 유저를 찾아냄
    Optional<User> findBySocialUniqueIdAndRegisterService(String socialUniqueId, String registerService);
    Optional<User> findBySocialUniqueId(String socialUniqueId);
    List<User> findAllByCenter_Id(Long centerId);

}
