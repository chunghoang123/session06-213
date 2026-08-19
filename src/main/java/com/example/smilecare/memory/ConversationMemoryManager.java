package com.example.smilecare.memory;

import com.example.smilecare.dto.ChatMessageDto;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ConversationMemoryManager {

    private final ChatMemory chatMemory;

    public ConversationMemoryManager(ChatMemory chatMemory) {
        this.chatMemory = chatMemory;
    }

    public void addMessage(Long conversationId, String role, String content) {
        String key = String.valueOf(conversationId);
        if ("user".equalsIgnoreCase(role)) {
            chatMemory.add(key, new UserMessage(content));
        } else {
            chatMemory.add(key, new AssistantMessage(content));
        }
    }

    public List<ChatMessageDto> getHistory(Long conversationId) {
        return chatMemory.get(String.valueOf(conversationId)).stream()
                .map(m -> new ChatMessageDto(m.getMessageType().getValue(), m.getText()))
                .toList();
    }

    public void clearHistory(Long conversationId) {
        chatMemory.clear(String.valueOf(conversationId));
    }
}