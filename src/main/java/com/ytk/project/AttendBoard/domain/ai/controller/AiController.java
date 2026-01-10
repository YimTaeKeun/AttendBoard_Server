package com.ytk.project.AttendBoard.domain.ai.controller;

import com.ytk.project.AttendBoard.domain.ai.dto.AiRequestDTOs;
import com.ytk.project.AttendBoard.domain.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Tag(name = "AI", description = "AI Chatting Endpoints")
public class AiController {
    private final AiService aiService;
    /**
     * AI 에이전트와의 대화 엔드포인트
     * * @param requestBody 사용자 메시지 (JSON: {"message": "안녕하세요"})
     * @param conversationId 대화 세션 ID (헤더: Conversation-Id)
     * - 이 ID가 같아야 AI가 이전 대화를 기억합니다
     * @return AI의 응답 메시지 (String)
     */
    @PostMapping
    @Operation(
            summary = "ai 채팅",
            description = "AI 채팅을 지원하는 엔드포인트 입니다. 해당 엔드포인트를 통해 아이들 정보를 관리할 수 있습니다."
    )
    public String chat(@RequestBody AiRequestDTOs.ControllerDTO dto,
                       @RequestHeader(value = "ConversationId", required = false) String conversationId) {
        String userMessage = dto.message();
        return aiService.chat(userMessage, conversationId);
    }
}
