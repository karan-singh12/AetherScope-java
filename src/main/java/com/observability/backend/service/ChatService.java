package com.observability.backend.service;

import com.observability.backend.entity.Conversation;
import com.observability.backend.entity.Message;
import com.observability.backend.repository.ConversationRepository;
import com.observability.backend.repository.MessageRepository;
import com.observability.backend.sdk.LLMProvider;
import com.observability.backend.sdk.LLMWrapper;
import com.observability.backend.sdk.ProviderFactory;
import com.observability.backend.sdk.ProviderOptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final LLMWrapper llmWrapper;

    public ChatService(ConversationRepository conversationRepository,
                       MessageRepository messageRepository,
                       LLMWrapper llmWrapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.llmWrapper = llmWrapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public Message sendMessage(String conversationId, String prompt) throws Exception {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

        Message userMessage = new Message();
        userMessage.setConversationId(conversationId);
        userMessage.setRole("user");
        userMessage.setContent(prompt);
        messageRepository.save(userMessage);

        String providerKey = conversation.getProvider();
        if (providerKey == null || providerKey.trim().isEmpty()) {
            providerKey = "gemini";
        }
        
        LLMProvider provider = ProviderFactory.createProvider(providerKey);
        
        ProviderOptions opts = new ProviderOptions();
        opts.setModel(conversation.getModel());

        String responseText = llmWrapper.generate(provider, conversationId, prompt, opts);

        Message assistantMessage = new Message();
        assistantMessage.setConversationId(conversationId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(responseText);
        Message savedAssistantMessage = messageRepository.save(assistantMessage);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return savedAssistantMessage;
    }
}
