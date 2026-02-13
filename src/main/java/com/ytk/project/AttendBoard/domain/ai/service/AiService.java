package com.ytk.project.AttendBoard.domain.ai.service;

import com.ytk.project.AttendBoard.global.exception.ExternalServerException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * AI 응답 및 재시도 로직을 처리합니다.
 * */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {
    private final ChatClient chatClient;

    @Value("classpath:prompts/system_date.st")
    private Resource systemDatePrompt;



    @Retryable(
            retryFor = {Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 1.5)
    )
    public String chat(String message, String conversationId) {
        log.debug("AI 호출 시작 - conversationId: {}", conversationId);
        // 1. 대화 ID 관리 (Session Management)
        // 클라이언트가 ID를 보내지 않으면 서버가 임시로 생성합니다.
        // (실제 서비스에서는 클라이언트가 UUID를 생성해서 보내는 것이 권장됩니다.)
        String currentConversationId = (conversationId != null) ? conversationId : UUID.randomUUID().toString();

        // 2. AI 호출 (Prompting)
        String response = chatClient.prompt()
                .system(getSystemMessage())
                .user(message)
                // [핵심] Advisor에게 이 대화의 ID를 알려줍니다.
                // ChatMemoryAdvisor는 이 ID를 키(Key)로 사용하여 DB에서 이전 대화 기록을 불러옵니다.
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, currentConversationId))
                .call()
                .content();
        log.debug("AI 응답 성공 - conversationId: {}", currentConversationId);
        return response;
    }

    /**
     * 10번 재시도 후에도 실패하면 호출됩니다.
     */
    @Recover
    public String recover(Exception e, String message, String conversationId) {
        log.error("AI 호출 10번 실패 - conversationId: {}, message: {}, error: {}",
                conversationId, message, e.getMessage());
        throw new ExternalServerException(
                "AI 서비스가 일시적으로 불안정합니다. 잠시 후 다시 시도해주세요."
        );
    }


    private String getSystemMessage(){
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemDatePrompt);
        String currentDateWithDay = LocalDate.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd (E요일)", Locale.KOREAN)
        );

        String result = systemPromptTemplate.render(
                Map.of("current_date", currentDateWithDay)
        );
        return result;
    }

}
