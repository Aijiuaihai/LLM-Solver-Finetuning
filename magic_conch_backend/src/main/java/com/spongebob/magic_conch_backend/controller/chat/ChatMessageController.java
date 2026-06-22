package com.spongebob.magic_conch_backend.controller.chat;

import com.spongebob.magic_conch_backend.entity.ChatMessage;
import com.spongebob.magic_conch_backend.service.impl.chat.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatMessageController {

    @Autowired
    private ChatMessageService chatMessageService;

    // 获取当前登录用户聊天记录
    @GetMapping("/messages")
    public ResponseEntity<List<ChatMessage>> getUserMessages() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            return ResponseEntity.status(401).build();
        }
        String username = authentication.getName();
        List<ChatMessage> messages = chatMessageService.getMessagesByUsername(username);
        return ResponseEntity.ok(messages);
    }
    @PostMapping("/save")
    public ResponseEntity<Void> saveMessage(@RequestBody ChatMessage chatMessage) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            String username = authentication.getName();
            chatMessageService.saveMessage(chatMessage, username);
        }
        return ResponseEntity.ok().build();
    }
}
