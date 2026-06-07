package com.observability.backend.controller;

import com.observability.backend.dto.ApiResponse;
import com.observability.backend.dto.ConversationRequest;
import com.observability.backend.entity.Conversation;
import com.observability.backend.service.ConversationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Conversation>> createConversation(
            HttpServletRequest request,
            @RequestBody(required = false) ConversationRequest body) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        String provider = (body != null) ? body.getProvider() : null;
        String model = (body != null) ? body.getModel() : null;

        Conversation conversation = conversationService.createConversation(userId, provider, model);
        return ApiResponse.success("Conversation created", conversation);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Conversation>>> listConversations(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        List<Conversation> list = conversationService.listConversations(userId);
        return ApiResponse.success("Conversations retrieved", list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Conversation>> getConversation(
            HttpServletRequest request,
            @PathVariable String id) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ApiResponse.unauthorized("Unauthorized");
        }

        Conversation conversation = conversationService.getConversationById(id, userId).orElse(null);
        if (conversation == null) {
            return ApiResponse.notFound("Conversation not found");
        }

        return ApiResponse.success("Conversation retrieved", conversation);
    }
}
