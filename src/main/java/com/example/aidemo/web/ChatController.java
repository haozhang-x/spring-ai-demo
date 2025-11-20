package com.example.aidemo.web;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    private static final String DEFAULT_SYSTEM = "你是一个友好、专业的智能助手，请用中文回答。";


    public ChatController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder
                .defaultSystem(DEFAULT_SYSTEM)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultOptions(DashScopeChatOptions.builder()
                        .withTopP(0.7)
                        .build())
                .build();
        this.vectorStore = vectorStore;
    }


    // 1) 阻塞式对话
    @GetMapping("/chat")
    public String chat(@RequestParam(value = "q", defaultValue = "你好，请做自我介绍") String q) {
        return chatClient.prompt(q).call().content();
    }

    // 2) 流式对话（SSE）
    @GetMapping(value = "/chat/stream", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> chatStream(@RequestParam(value = "q", defaultValue = "请用中文介绍一下人工智能") String q,
                                   HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        return chatClient.prompt(q).stream().content();
    }


    /**
     * RAG（阻塞式对话）
     */
    @GetMapping("/doc/chat")
    public String chat(@RequestParam String q, @RequestParam(defaultValue = "3") int topK) {
        var docs = vectorStore.similaritySearch(
                org.springframework.ai.vectorstore.SearchRequest.builder().query(q).topK(topK).build()
        );
        var ctx = docs.stream().map(Document::getText).reduce("", (a, b) -> a + "\n\n" + b);
        var prompt = "基于以下知识库内容回答问题：\n" + ctx + "\n\n问题：" + q;
        return chatClient.prompt(prompt).call().content();
    }

    /**
     *RAG（流式对话（SSE））
     */
    @GetMapping(value = "/doc/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String q, @RequestParam(defaultValue = "3") int topK,HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        var docs = vectorStore.similaritySearch(
                org.springframework.ai.vectorstore.SearchRequest.builder().query(q).topK(topK).build()
        );
        var ctx = docs.stream().map(Document::getText).reduce("", (a, b) -> a + "\n\n" + b);
        var prompt = "基于以下知识库内容回答问题：\n" + ctx + "\n\n问题：" + q;
        return chatClient.prompt(prompt).stream().content();
    }

    @Bean
    public ChatClient chatClientWithMemory(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(
                                MessageWindowChatMemory.builder().maxMessages(20).build()
                        ).build(),
                        new SimpleLoggerAdvisor()
                )
                .build();
    }
}
