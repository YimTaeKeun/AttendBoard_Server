package com.ytk.project.AttendBoard.domain.center.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class CenterDTOs {
    /**
     * DB에 있는 센터 정보를 알려줄 때 사용하는 Response DTO
     * */
    public record CenterDTO(
            @Schema(description = "Center PK")
            Long id,
            @Schema(description = "Center Name")
            String name,
            @Schema(description = "Center Address")
            String address
    ){}

    public record CreateCenterDTO(
            @Schema(description = "Center Name")
            String name,
            @Schema(description = "Center Address")
            String address
    ){}

    public record UpdateCenterDTO(
            @Schema(description = "Center Name을 의미하며, 입력하지 않아도 됩니다.")
            String name,
            @Schema(description = "Center Address을 의미하며, 입력하지 않아도 됩니다.")
            String address
    ){}

    public record FindOrDeleteCenterDTO(
            @Schema(description = "센터 아이디를 의미합니다.")
            Long centerId
    ){}
}
