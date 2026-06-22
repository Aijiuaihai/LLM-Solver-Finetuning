package com.spongebob.magic_conch_backend.service.impl.chat;

import com.spongebob.magic_conch_backend.entity.ChatMessage;
import com.spongebob.magic_conch_backend.model.User;
import com.spongebob.magic_conch_backend.repository.ChatMessageRepository;
import com.spongebob.magic_conch_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ChatMessageService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    public List<ChatMessage> getMessagesByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(user -> chatMessageRepository.findByUserIdOrderByTimestampAsc(user.getId()))
                .orElse(List.of());
    }
    public void saveMessage(ChatMessage message, String username) {
        if (username != null) {
            Optional<User> optionalUser = userRepository.findByUsername(username);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get(); // 安全地取出
                message.setUser(user);
            }
        }
        message.setTimestamp(LocalDateTime.now());
        chatMessageRepository.save(message);
    }

}
