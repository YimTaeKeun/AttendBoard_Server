package com.ytk.project.AttendBoard.domain.center.controller;

import com.ytk.project.AttendBoard.domain.center.dto.CenterDTOs;
import com.ytk.project.AttendBoard.domain.center.dto.CenterMapper;
import com.ytk.project.AttendBoard.domain.center.entity.Center;
import com.ytk.project.AttendBoard.domain.center.service.CenterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/center")
@Tag(name = "센터", description = "센터와 관련된 모든 API")
public class CenterController {
    private final CenterService service;
    private final CenterMapper mapper;

    @SecurityRequirements // BearerAuth 토큰 권장 제거
    @Operation(
            summary = "DB에 등록된 모든 센터 가져오기",
            description = "모든 센터 정보를 가져옵니다."
    )
    @GetMapping("")
    public ResponseEntity<List<CenterDTOs.CenterDTO>> findAll(){
        // 모든 센터 조회
        List<Center> responseRaw = service.findAllCenter();
        List<CenterDTOs.CenterDTO> response = mapper.toDTO(responseRaw);
        return ResponseEntity.ok(response);
    }

    @SecurityRequirements
    @Operation(
            summary = "센터 정보 가져오기",
            description = "특정 센터의 정보를 가져옵니다."
    )
    @GetMapping("/{centerId}")
    public ResponseEntity<CenterDTOs.CenterDTO> findById(@PathVariable Long centerId){
        Center responseRaw = service.findCenterById(centerId);
        CenterDTOs.CenterDTO response = mapper.toDTO(responseRaw);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "새로운 센터 등록",
            description = "센터를 등록합니다. 관리자 이상의 권한만 접근 가능합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PostMapping("")
    public ResponseEntity<CenterDTOs.CenterDTO> registerCenter(
            @RequestBody CenterDTOs.CreateCenterDTO dto
    ){
        Center responseRaw = service.createCenter(dto.name(), dto.address());
        CenterDTOs.CenterDTO responseDto = mapper.toDTO(responseRaw);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @Operation(
            summary = "센터 정보 수정",
            description = "센터 정보를 수정합니다. 관리자 이상의 권한만 접근 가능합니다.",
            responses = {@ApiResponse(responseCode = "201")}
    )
    @PutMapping("/{centerId}")
    public ResponseEntity<CenterDTOs.CenterDTO> updateCenter(@PathVariable Long centerId,
                                                             @RequestBody CenterDTOs.UpdateCenterDTO dto){
        Center responseRaw = service.modifyCenter(centerId, dto.name(), dto.address());
        CenterDTOs.CenterDTO responseDto = mapper.toDTO(responseRaw);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @Operation(
            summary = "센터 삭제",
            description = "센터를 삭제합니다. 관리자 이상의 권한만 접근 가능합니다."
    )
    @DeleteMapping("/{centerId}")
    public ResponseEntity<?> deleteCenter(@PathVariable Long centerId){
        service.deleteCenter(centerId);
        return ResponseEntity.noContent().build();
    }

}
