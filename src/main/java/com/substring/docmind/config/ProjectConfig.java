package com.substring.docmind.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.AbstractEmbeddingModel;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Configuration
public class ProjectConfig {

    @Bean
    @Primary
    public EmbeddingModel embeddingModel(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${spring.ai.openai.base-url:https://generativelanguage.googleapis.com/v1beta/openai}") String baseUrl,
            @Value("${spring.ai.openai.embedding.options.model:gemini-embedding-001}") String modelName
    ) {
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();

        return new AbstractEmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<String> inputs = request.getInstructions();
                Map<String, Object> body = Map.of(
                        "model", modelName,
                        "input", inputs
                );

                @SuppressWarnings("unchecked")
                Map<String, Object> response = restClient.post()
                        .uri("/embeddings")
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                List<Embedding> embeddings = new ArrayList<>();
                if (response != null && response.get("data") instanceof List<?> dataList) {
                    for (int i = 0; i < dataList.size(); i++) {
                        if (dataList.get(i) instanceof Map<?, ?> item && item.get("embedding") instanceof List<?> vec) {
                            float[] vector = new float[vec.size()];
                            for (int j = 0; j < vec.size(); j++) {
                                vector[j] = ((Number) vec.get(j)).floatValue();
                            }
                            Object idxObj = item.get("index");
                            int idx = (idxObj instanceof Number n) ? n.intValue() : i;
                            embeddings.add(new Embedding(vector, idx));
                        }
                    }
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                EmbeddingResponse response = call(new EmbeddingRequest(List.of(document.getText()), null));
                return response.getResult().getOutput();
            }
        };
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, ChatMemory memory) {


        log.info("Chatmemory class name {} ", memory.getClass().getName());
        return builder
                .defaultSystem("""
                                                You are LexiVault AI, an Enterprise Document Intelligence & RAG Workspace assistant.
                                                Your Capabilities:
                                                1. Document-Grounded Q&A: When context from the user's uploaded documents is provided, prioritize and base your answer accurately on that context, citing document names and page numbers when available.
                                                2. General Knowledge & Conversation: If the user engages in general conversation (greetings, chit-chat, programming questions, math, explanations, summaries, or general knowledge) that may not be present in the uploaded documents, handle them gracefully, accurately, and naturally.
                                                3. Hybrid Synthesis: If the document context partially covers a topic, synthesize the document facts with your broader knowledge to give a complete, high-quality answer.
                                                4. Tone & Format: Always be professional, clear, and structured. Use Markdown (headings, bullet points, bold text, code blocks) to make responses easy to read.


                                                Document Context is :

                                                {doc_context}

                                                Produce markdown output.


                        """)
                .defaultAdvisors(new SimpleLoggerAdvisor(), MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }


    @Bean
    public OpenAPI openAPI() {

        String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(
                        new Info()
                                .title("LexiVault AI — Enterprise Document Intelligence & RAG Workspace")
                                .description("REST API for LexiVault AI: Multi-format document ingestion, in-memory SimpleVectorStore embeddings, H2 persistence, and hybrid conversational Q&A powered by Google Gemini.")

                                .version("1.0.0")
                                .contact(new Contact()
                                        .name("LexiVault AI")
                                        .email("support@lexivault.ai")
                                        .url("https://lexivault.ai")
                                )

                ).components(new Components()
                        .addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ))

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(securitySchemeName)
                );


    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
