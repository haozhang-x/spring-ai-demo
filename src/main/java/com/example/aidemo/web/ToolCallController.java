package com.example.aidemo.web;


import com.example.aidemo.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolCallController {

    private final ChatClient chatClient;

    @Autowired
    public ToolCallController(ChatClient.Builder builder, DateTimeTools tools) {
        // 将工具注册到 ChatClient
        this.chatClient = builder
                .defaultTools(tools) // 注册本地工具
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @GetMapping("/tool/ask")
    public String ask(@RequestParam String q) {
        return chatClient.prompt(q).call().content();
    }
}