package io.casehub.life.app.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import io.casehub.life.api.avatar.AvatarEvent;
import io.casehub.life.app.engine.agent.LifeAvatarDescriptorProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class LifeCognitiveAgentServiceTest {

    private ChatModel chatModel;
    private LifeAvatarDescriptorProvider descriptorProvider;
    private LifeDomainContextProvider contextProvider;
    private LifeCognitiveAgentService service;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        descriptorProvider = new LifeAvatarDescriptorProvider(
            "Life", "278776f9-e1b0-46fb-9032-8bddebdcf9ce", "GB");
        contextProvider = mock(LifeDomainContextProvider.class);

        when(contextProvider.buildContextSummary()).thenReturn("## Current Life State\nActive items: 2");
        when(contextProvider.isDirty()).thenReturn(false);

        var reflexDispatcher = mock(ReflexDispatcher.class);
        when(reflexDispatcher.dispatch(anyString(), anyString()))
                .thenReturn(new ReflexResult.Fallthrough());

        service = new LifeCognitiveAgentService(chatModel, descriptorProvider, contextProvider, reflexDispatcher);
    }

    @Test
    void sendMessageStreamsAvatarEvents() {
        when(chatModel.chat(any(ChatRequest.class))).thenReturn(
            ChatResponse.builder().aiMessage(AiMessage.from("Hello! How can I help?")).build());

        List<AvatarEvent> events = service.sendMessage("user-1", "Hi there")
            .collect().asList()
            .await().atMost(Duration.ofSeconds(5));

        assertFalse(events.isEmpty());
        assertInstanceOf(AvatarEvent.TextDelta.class, events.get(0));
    }

    @Test
    void sendMessageCreatesSessionOnFirstCall() {
        when(chatModel.chat(any(ChatRequest.class))).thenReturn(
            ChatResponse.builder().aiMessage(AiMessage.from("Hi")).build());

        service.sendMessage("user-1", "Hello").collect().asList()
            .await().atMost(Duration.ofSeconds(5));

        verify(chatModel).chat(any(ChatRequest.class));
    }

    @Test
    void sendMessageReusesExistingSession() {
        when(chatModel.chat(any(ChatRequest.class))).thenReturn(
            ChatResponse.builder().aiMessage(AiMessage.from("Hi")).build());

        service.sendMessage("user-1", "Hello").collect().asList()
            .await().atMost(Duration.ofSeconds(5));
        service.sendMessage("user-1", "What's next?").collect().asList()
            .await().atMost(Duration.ofSeconds(5));

        verify(chatModel, times(2)).chat(any(ChatRequest.class));
    }

    @Test
    void closeSessionRemovesSession() {
        when(chatModel.chat(any(ChatRequest.class))).thenReturn(
            ChatResponse.builder().aiMessage(AiMessage.from("Hi")).build());

        service.sendMessage("user-1", "Hello").collect().asList()
            .await().atMost(Duration.ofSeconds(5));
        service.closeSession("user-1");

        // After close, next sendMessage creates a fresh session
        service.sendMessage("user-1", "Hello again").collect().asList()
            .await().atMost(Duration.ofSeconds(5));
        verify(chatModel, times(2)).chat(any(ChatRequest.class));
    }

    @Test
    void closeNonExistentSessionIsNoOp() {
        service.closeSession("unknown-user");
    }

    @Test
    void differentUsersGetDifferentSessions() {
        when(chatModel.chat(any(ChatRequest.class))).thenReturn(
            ChatResponse.builder().aiMessage(AiMessage.from("Hi")).build());

        service.sendMessage("user-1", "Hello").collect().asList()
            .await().atMost(Duration.ofSeconds(5));
        service.sendMessage("user-2", "Hello").collect().asList()
            .await().atMost(Duration.ofSeconds(5));

        verify(chatModel, times(2)).chat(any(ChatRequest.class));
    }
}
