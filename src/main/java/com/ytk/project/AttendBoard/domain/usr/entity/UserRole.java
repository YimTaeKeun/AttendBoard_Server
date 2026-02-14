package com.ytk.project.AttendBoard.domain.usr.entity;
/**
 *     ADMIN, // 모든 걸 통제할 수 있는 관리인
 *     <br/>
 *     ADMIN_TEACHER, // ADMIN과 같은 권한이면서 선생님 (나)
 *     <br/>
 *     CENTER_DIRECTOR, // 센터의 기관장 선생님. 아이들 등하원 체크 가능
 *     <br/>
 *     TEACHER, // 아이들의 등하원을 체크할 수 있는 관리인
 *     <br/>
 *     CUSTOMER // 일반 고객: 선생님으로 승인 나지 않은 사람
 *     <br/>
 *     이 중 선생님과 같이 센터를 직접 관리할 수 있는 역할은 <b>ADMIN_TEACHER</b>, <b>CENTER_DIRECTOR</b>,<b>TEACHER</b> 뿐입니다.
 * */
public enum UserRole {
    ADMIN, // 모든 걸 통제할 수 있는 관리인
    ADMIN_TEACHER, // ADMIN권한 + 센터를 관리할 수 있는 선생님 (나)
    CENTER_DIRECTOR, // 센터의 기관장 선생님. 아이들 등하원 체크 가능
    TEACHER, // 아이들의 등하원을 체크할 수 있는 관리인
    CUSTOMER // 일반 고객: 선생님으로 승인 나지 않은 사람
}
