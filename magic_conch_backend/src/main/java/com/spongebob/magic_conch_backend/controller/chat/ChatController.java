package com.spongebob.magic_conch_backend.controller.chat;

import com.spongebob.magic_conch_backend.common.enums.ResultCode;
import com.spongebob.magic_conch_backend.common.vo.Result;
import com.spongebob.magic_conch_backend.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
@CrossOrigin
public class ChatController {

    @Autowired
    private ChatService chatService;


    @PostMapping("/message")
    public Result sendMessage(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");
        if (prompt == null || prompt.isBlank()) {
            return Result.error(ResultCode.PARAM_INVALID, "prompt 不能为空");
        }

        String reply = chatService.callAiForOneReply(prompt);
        return Result.success(reply);
    }


    @GetMapping("/generate")
    public Result generate(@RequestParam String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return Result.error(ResultCode.PARAM_INVALID, "prompt 不能为空");
        }
        try {
            String res = chatService.callAiForOneReply(prompt);
            return Result.success(res);
        } catch (Exception e) {
            return Result.error();
        }
    }
}
