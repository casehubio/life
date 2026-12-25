package io.casehub.life.app.demo;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import io.quarkus.arc.profile.IfBuildProfile;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

@ApplicationScoped
@Alternative
@Priority(300)
@IfBuildProfile("demo")
public class DemoAvatarChatModel implements ChatModel {

    @Override
    public ChatResponse chat(ChatRequest request) {
        String userMessage = extractUserMessage(request);
        String response = generateResponse(userMessage);
        return ChatResponse.builder()
                .aiMessage(AiMessage.from(response))
                .build();
    }

    private static String extractUserMessage(ChatRequest request) {
        for (int i = request.messages().size() - 1; i >= 0; i--) {
            ChatMessage msg = request.messages().get(i);
            if (msg instanceof UserMessage um) return um.singleText();
        }
        return null;
    }

    private static String generateResponse(String userMessage) {
        if (userMessage == null) return "Hello! How can I help you today?";
        String lower = userMessage.toLowerCase();

        if (lower.contains("task") || lower.contains("todo"))
            return "I can see your pending tasks. You have a few items that need attention — would you like me to create a new task or check what's overdue?";
        if (lower.contains("appointment") || lower.contains("doctor") || lower.contains("dentist"))
            return "I can help with appointment management. Would you like me to check the calendar for upcoming health appointments?";
        if (lower.contains("contractor") || lower.contains("bob") || lower.contains("quote"))
            return "I can look into contractor follow-ups. Shall I check the status of any outstanding quotes or commitments?";
        if (lower.contains("calendar") || lower.contains("schedule"))
            return "Let me check the calendar. I can see your upcoming events and any conflicts that need resolving.";
        if (lower.contains("help") || lower.contains("what can you do"))
            return "I can help you manage your household: create tasks, track appointments, follow up with contractors, manage finances, and coordinate family schedules. Just tell me what you need!";

        return "I understand you're asking about \"" + truncate(userMessage, 50) + "\". I can help with tasks, appointments, contractors, calendar, and household management. What would you like to do?";
    }

    private static String truncate(String text, int maxLen) {
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}
