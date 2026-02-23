package com.ytk.project.AttendBoard.domain.admin.entity;

import com.ytk.project.AttendBoard.domain.usr.entity.User;
import com.ytk.project.AttendBoard.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;


@Entity
@Getter
@Setter
@NoArgsConstructor
@SQLDelete(sql = "UPDATE request_message SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class RequestMessage extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;

    @Enumerated(EnumType.STRING)
    private RequestType requestType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User requestUser;

    @Enumerated(EnumType.STRING)
    private RequestStatus requestStatus;

    // 거절 사유 등등...
    @Lob
    private String memo;

    public RequestMessage(
            RequestType requestType,
            User requestUser,
            RequestStatus requestStatus,
            String memo
    ) {
        this.requestType = requestType;
        this.requestUser = requestUser;
        this.requestStatus = requestStatus;
        this.memo = memo;
    }

}
