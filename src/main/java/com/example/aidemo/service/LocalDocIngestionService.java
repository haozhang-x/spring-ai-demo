package com.example.aidemo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.List;

@Service
@Slf4j
public class LocalDocIngestionService {
    private final VectorStore vectorStore;
    private final TokenTextSplitter splitter = new TokenTextSplitter();

    public LocalDocIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // 应用启动时将本地 classpath 文档导入向量库
    @PostConstruct
    public void init() throws IOException {
        ClassPathResource resource = new ClassPathResource("Java开发手册(黄山版).pdf");
            var reader = new TikaDocumentReader( resource);
            List<Document> docs = reader.read();
            var chunks = splitter.apply(docs);
            vectorStore.add(chunks);
            log.info("已导入文档分块数量：{}", chunks.size());
    }
}
