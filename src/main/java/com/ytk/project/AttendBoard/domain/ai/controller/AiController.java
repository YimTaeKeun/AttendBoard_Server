package com.ytk.project.AttendBoard.domain.ai.controller;

import com.ytk.project.AttendBoard.domain.ai.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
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
    public String chat(@RequestBody Map<String, String> requestBody,
                       @RequestHeader(value = "ConversationId", required = false) String conversationId) {
        String userMessage = requestBody.get("message");
        return aiService.chat(userMessage, conversationId);
    }
}
