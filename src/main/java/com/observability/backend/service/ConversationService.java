package com.observability.backend.service;

import com.observability.backend.entity.Conversation;
import com.observability.backend.repository.ConversationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;

    public ConversationService(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    public Conversation createConversation(String userId, String provider, String model) {
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        if (provider != null && !provider.trim().isEmpty()) {
            conversation.setProvider(provider.trim());
        }
        if (model != null && !model.trim().isEmpty()) {
            conversation.setModel(model.trim());
        }
        return conversationRepository.save(conversation);
    }

    public List<Conversation> listConversations(String userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public Optional<Conversation> getConversationById(String id, String userId) {
        return conversationRepository.findByIdAndUserId(id, userId);
    }
}
