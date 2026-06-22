package com.spongebob.magic_conch_backend.service.impl.chat;

import com.spongebob.magic_conch_backend.config.AiServiceConfig;
import com.spongebob.magic_conch_backend.entity.ChatMessage;
import com.spongebob.magic_conch_backend.model.User;
import com.spongebob.magic_conch_backend.repository.ChatMessageRepository;
import com.spongebob.magic_conch_backend.repository.UserRepository;
import com.spongebob.magic_conch_backend.service.ChatService;
import com.spongebob.magic_conch_backend.service.impl.chat.model.GenerateResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AiServiceConfig aiServiceConfig;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;


    @Override
    @Transactional
    public String callAiForOneReply(String prompt) {

        String baseUrl = aiServiceConfig.getBaseUrl();
        String url = String.format("%s/generate?prompt=%s", baseUrl, prompt);
        GenerateResponse response = restTemplate.getForObject(url, GenerateResponse.class);
        String reply = response != null ? response.getGenerated_text() : "";

        // 获取当前认证用户
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String username = auth.getName();
            userRepository.findByUsername(username).ifPresent(user -> {
                // 保存用户提问
                ChatMessage question = new ChatMessage();
                question.setContent(prompt);
                question.setTimestamp(LocalDateTime.now());
                question.setUser(user);
                chatMessageRepository.save(question);

                ChatMessage answer = new ChatMessage();
                answer.setContent(reply);
                answer.setTimestamp(LocalDateTime.now());
                answer.setUser(user);
                chatMessageRepository.save(answer);
            });
        }
        return reply;
    }
}
