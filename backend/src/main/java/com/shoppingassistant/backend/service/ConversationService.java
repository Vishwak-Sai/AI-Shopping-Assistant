package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.entity.Conversation;
import com.shoppingassistant.backend.entity.ConversationMessage;
import com.shoppingassistant.backend.repository.AppUserRepository;
import com.shoppingassistant.backend.repository.ConversationRepository;
import com.shoppingassistant.backend.repository.ConversationMessageRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationMessageRepository conversationMessageRepository;
    private final AppUserRepository appUserRepository;

    public ConversationService(
            ConversationRepository conversationRepository,
            ConversationMessageRepository conversationMessageRepository,
            AppUserRepository appUserRepository) {
        this.conversationRepository = conversationRepository;
        this.conversationMessageRepository = conversationMessageRepository;
        this.appUserRepository = appUserRepository;
    }

    // Create new conversation
    public Conversation createConversation(Long userId, String title) {
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Conversation conversation = new Conversation();
        conversation.setUser(user);
        conversation.setTitle(title != null ? title : "New Conversation");
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());

        return conversationRepository.save(conversation);
    }

    // Get user conversations
    public List<Conversation> getUserConversations(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    // Get conversation by ID
    public Optional<Conversation> getConversation(Long conversationId) {
        return conversationRepository.findById(conversationId);
    }

    // Add message to conversation
    public ConversationMessage addMessage(
            Long conversationId,
            ConversationMessage.MessageSender sender,
            String content) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        ConversationMessage message = new ConversationMessage();
        message.setConversation(conversation);
        message.setSender(sender);
        message.setContent(content);
        message.setCreatedAt(LocalDateTime.now());

        ConversationMessage savedMessage = conversationMessageRepository.save(message);

        // Update conversation's updatedAt timestamp
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return savedMessage;
    }

    // Get conversation messages
    public List<ConversationMessage> getConversationMessages(Long conversationId) {
        return conversationMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }

    // Delete conversation
    public void deleteConversation(Long conversationId) {
        conversationRepository.deleteById(conversationId);
    }
}
