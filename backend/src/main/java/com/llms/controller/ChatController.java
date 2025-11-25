package com.llms.controller;

import com.llms.config.JwtUtil;
import com.llms.entity.Chat;
import com.llms.entity.Message;
import com.llms.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ChatService chatService;

    private Long getUserId(String token) {
        return jwtUtil.extractUserId(token);
    }

    @PostMapping("/new")
    public ResponseEntity<?> newChat(@RequestHeader("Authorization") String token) {
        Long uid = getUserId(token);
        return ResponseEntity.ok(chatService.createChat(uid));
    }

    @PostMapping("/message")
    public ResponseEntity<?> saveMessage(@RequestHeader("Authorization") String token,
                                         @RequestBody Message msg) {
        Long uid = getUserId(token);
        return ResponseEntity.ok(chatService.saveMessage(msg));
    }

    @GetMapping("/list")
    public ResponseEntity<?> getChats(@RequestHeader("Authorization") String token) {
        Long uid = getUserId(token);
        return ResponseEntity.ok(chatService.getChats(uid));
    }

    @GetMapping("/{chatId}")
    public ResponseEntity<?> getChatMessages(@PathVariable Long chatId) {
        return ResponseEntity.ok(chatService.getChatMessages(chatId));
    }
}
