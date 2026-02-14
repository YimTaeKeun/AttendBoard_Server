package com.ytk.project.AttendBoard.domain.admin.repository;

import com.ytk.project.AttendBoard.domain.admin.entity.RequestMessage;
import com.ytk.project.AttendBoard.domain.admin.entity.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestMessageRepository extends JpaRepository<RequestMessage, Long> {
    List<RequestMessage> findAllByRequestType(RequestType requestType);
}
