package com.observability.backend.controller;

import com.observability.backend.dto.ApiResponse;
import com.observability.backend.dto.ChatRequest;
import com.observability.backend.entity.Message;
import com.observability.backend.service.ChatService;
import com.observability.backend.service.ConversationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final ConversationService conversationService;

    public ChatController(ChatService chatService, ConversationService conversationService) {
        this.chatService = chatService;
        this.conversationService = conversationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Message>> sendMessage(
            HttpServletRequest request,
            @Valid @RequestBody ChatRequest body) throws Exception {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        String conversationId = body.getConversationId();
        if (conversationId == null || conversationId.trim().isEmpty()) {
            conversationId = conversationService.createConversation(userId, null, null).getId();
        }

        Message message = chatService.sendMessage(conversationId, body.getPrompt());
        return ApiResponse.success("Message sent", message);
    }
}
