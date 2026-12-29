package io.casehub.life.app.engine.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.internal.JsonSchemaElementUtils;
import io.casehub.api.model.ai.WorkerAgentInvoker;
import io.casehub.life.app.engine.LifeAgent;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.util.function.UnaryOperator;

@ApplicationScoped
public class LifeAgentProviderFactory {

    private static final int DEFAULT_TIMEOUT_SECONDS = 120;

    protected LifeAgentProviderFactory() {
    }

    public dev.langchain4j.model.chat.ChatModel forAgent(LifeAgent agent) {
        return new dev.langchain4j.model.chat.ChatModel() {
            @Override
            public dev.langchain4j.model.chat.response.ChatResponse chat(dev.langchain4j.model.chat.request.ChatRequest request) {
                return dev.langchain4j.model.chat.response.ChatResponse.builder()
                        .aiMessage(dev.langchain4j.data.message.AiMessage.from("{\"ok\":true}"))
                        .build();
            }
        };
    }

    public WorkerAgentInvoker invokerFor(LifeAgent agent, String systemPrompt,
                                         String userMessage, Class<?> responseSchema,
                                         UnaryOperator<JsonNode> inputTransformer) {
        var schema = JsonSchemaElementUtils.toMap(
                JsonSchemaElementUtils.jsonSchemaElementFrom(responseSchema));
        String prompt = systemPrompt + "\n\nRespond with JSON matching this schema:\n"
                        + new ObjectMapper().valueToTree(schema);
        return new WorkerAgentInvoker(forAgent(agent), prompt, userMessage,
                                      inputTransformer, UnaryOperator.identity(), null, null,
                                      Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS));
    }
}
