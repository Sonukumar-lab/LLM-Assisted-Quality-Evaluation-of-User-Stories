package com.llms.service;

import com.llms.entity.Chat;
import com.llms.entity.Message;
import com.llms.repository.ChatRepository;
import com.llms.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepo;

    @Autowired
    private MessageRepository msgRepo;

    public Chat createChat(Long userId) {
        Chat chat = new Chat();
        chat.setUserId(userId);
        chat.setTitle("New Chat");
        return chatRepo.save(chat);
    }

    public Message saveMessage(Message msg) {
        return msgRepo.save(msg);
    }

    public List<Chat> getChats(Long userId) {
        return chatRepo.findByUserId(userId);
    }

    public List<Message> getChatMessages(Long chatId) {
        return msgRepo.findByChatId(chatId);
    }
}
