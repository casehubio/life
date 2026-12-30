package io.casehub.life.app.engine.agent;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import io.casehub.life.app.engine.LifeAgent;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

import java.util.Map;

@Alternative
@Priority(10)
@ApplicationScoped
public class TestLifeAgentProviderFactory extends LifeAgentProviderFactory {

    private static final Map<String, String> RESPONSES = Map.ofEntries(
            // --- Health domain (health-agent) ---
            Map.entry("healthcare appointment booking",
                      "{\"appointmentId\":\"APT-MOCK\",\"provider\":\"Dr Smith\","
                      + "\"confirmed\":false,\"declined\":null,\"reason\":null,"
                      + "\"contactId\":\"CTK-MOCK-APT\","
                      + "\"calendarEventId\":\"evt_MOCK_APT\","
                      + "\"toolsUsed\":[\"search_contacts\",\"calendar_create_event\"]}"),
            Map.entry("find an alternative",
                      "{\"alternativeFound\":true,\"appointmentId\":\"APT-ALT-MOCK\","
                      + "\"provider\":\"Dr Alternative\",\"confirmed\":false,"
                      + "\"contactId\":\"CTK-MOCK-ALT\",\"placeId\":\"PLC-MOCK-ALT\","
                      + "\"calendarEventId\":\"evt_MOCK_ALT\","
                      + "\"toolsUsed\":[\"search_contacts\",\"list_contacts\",\"search_places\",\"calendar_list_events\",\"calendar_create_event\"]}"),
            Map.entry("send appointment confirmation",
                      "{\"confirmed\":true,\"reminderSent\":true,"
                      + "\"calendarEventId\":\"evt_MOCK_REM\",\"notificationMessageId\":\"msg_MOCK_CONF\","
                      + "\"toolsUsed\":[\"calendar_create_event\",\"send_chat\"]}"),
            Map.entry("pre-visit preparation",
                      "{\"checklistSent\":true,\"instructions\":\"Bring ID, insurance card\","
                      + "\"emailMessageId\":\"eml_MOCK_PREP\","
                      + "\"notificationMessageId\":\"msg_MOCK_PREP\","
                      + "\"toolsUsed\":[\"send_email\",\"send_chat\"]}"),
            Map.entry("record health decision",
                      "{\"recorded\":true,\"ledgerEntryId\":\"LEDGER-MOCK\","
                      + "\"toolsUsed\":[]}"),
            Map.entry("assess care needs",
                      "{\"careLevel\":\"moderate\",\"recommendedFrequency\":\"weekly\","
                      + "\"specialRequirements\":[\"mobility support\"],"
                      + "\"contactId\":\"CTK-MOCK-CARE\","
                      + "\"sensorReadings\":[\"movement:detected\",\"temp:36.6\"],"
                      + "\"toolsUsed\":[\"search_contacts\",\"iot_get_state\"]}"),
            Map.entry("create a care plan",
                      "{\"schedule\":[\"Mon 9am\",\"Wed 2pm\"],\"duration\":\"2 hours\","
                      + "\"tasks\":[\"medication\",\"mobility exercises\"],"
                      + "\"contactId\":\"CTK-MOCK-CPLAN\",\"documentId\":\"DOC-MOCK-CARE\","
                      + "\"calendarEventId\":\"evt_MOCK_CARE\","
                      + "\"toolsUsed\":[\"search_contacts\",\"sync_documents\",\"calendar_create_event\"]}"),
            Map.entry("periodic health check",
                      "{\"reviewed\":true,\"healthConcern\":false,\"notes\":\"Stable condition\","
                      + "\"sensorReadings\":[\"temp:36.5\",\"movement:normal\"],"
                      + "\"notificationMessageId\":null,"
                      + "\"toolsUsed\":[\"iot_get_state\"]}"),
            Map.entry("assess patient condition",
                      "{\"vitalSigns\":{\"bp\":\"120/80\",\"hr\":72,\"temp\":36.6},"
                      + "\"mobility\":\"assisted\",\"cognition\":\"alert\","
                      + "\"sensorReadings\":[\"movement:limited\",\"temp:22.1\"],"
                      + "\"toolsUsed\":[\"iot_get_state\"]}"),
            Map.entry("provide care",
                      "{\"tasksCompleted\":[\"medication\",\"mobility\"],\"duration\":\"90 min\","
                      + "\"observations\":\"Patient cooperative\","
                      + "\"notificationMessageId\":\"msg_MOCK_CARE\","
                      + "\"toolsUsed\":[\"send_chat\"]}"),

            // --- Home domain (home-agent) ---
            Map.entry("schedule a property inspection",
                      "{\"inspected\":true,\"condition\":\"good\",\"inspectionDate\":\"2026-07-01\","
                      + "\"calendarEventId\":\"evt_MOCK_001\",\"sensorReadings\":[\"temp:21.3\",\"humidity:45\"],"
                      + "\"toolsUsed\":[\"iot_get_state\",\"calendar_create_event\"]}"),
            Map.entry("gather contractor quotes",
                      "{\"quoteCount\":2,\"quotes\":[{\"contractor\":\"ABC\",\"amount\":500,"
                      + "\"available\":true},{\"contractor\":\"DEF\",\"amount\":650,\"available\":true}],"
                      + "\"contactId\":\"CTK-MOCK-001\",\"placeId\":\"PLC-MOCK-001\","
                      + "\"notificationMessageId\":\"msg_MOCK_001\","
                      + "\"toolsUsed\":[\"search_contacts\",\"list_contacts\",\"search_places\",\"send_chat\"]}"),
            Map.entry("issue a commitment to the selected contractor",
                      "{\"commitmentIssued\":true,\"channel\":\"life/contractor/mock\","
                      + "\"notificationMessageId\":\"msg_MOCK_002\","
                      + "\"toolsUsed\":[\"send_chat\"]}"),
            Map.entry("monitor job progress",
                      "{\"progress\":\"75% complete\",\"estimatedCompletion\":\"2026-07-15\","
                      + "\"sensorReadings\":[\"temp:22.0\"],\"notificationMessageId\":null,"
                      + "\"toolsUsed\":[\"iot_get_state\"]}"),
            Map.entry("record job completion",
                      "{\"recorded\":true,\"ledgerEntryId\":\"LEDGER-MOCK\","
                      + "\"documentId\":\"DOC-MOCK-003\",\"emailMessageId\":\"eml_MOCK_003\","
                      + "\"notificationMessageId\":\"msg_MOCK_003\","
                      + "\"toolsUsed\":[\"sync_documents\",\"send_email\",\"send_chat\"]}"),
            Map.entry("request a quote",
                      "{\"quoteRequested\":true,\"channel\":\"life/contractor/mock\","
                      + "\"deadlinePassed\":false,\"contactId\":\"CTK-MOCK-004\","
                      + "\"notificationMessageId\":\"msg_MOCK_004\","
                      + "\"toolsUsed\":[\"search_contacts\",\"send_chat\"]}"),
            Map.entry("escalate an overdue",
                      "{\"escalated\":true,\"reminderSent\":true,"
                      + "\"notificationMessageId\":\"msg_MOCK_005\","
                      + "\"toolsUsed\":[\"send_chat\"]}"),
            Map.entry("process a received quote",
                      "{\"quoteAmount\":500,\"contractor\":\"ABC Plumbing\","
                      + "\"validUntil\":\"2026-07-30\",\"toolsUsed\":[]}"),
            Map.entry("monitor an active contractor job",
                      "{\"progress\":\"50% complete\",\"estimatedCompletion\":\"2026-07-20\","
                      + "\"contactId\":\"CTK-MOCK-006\","
                      + "\"notificationMessageId\":\"msg_MOCK_006\","
                      + "\"toolsUsed\":[\"search_contacts\",\"send_chat\"]}"),
            Map.entry("initiate a contractor payment",
                      "{\"paymentRecorded\":true,\"amount\":500,"
                      + "\"paymentId\":\"PAY-MOCK-001\",\"paymentStatus\":\"ACCEPTED\","
                      + "\"ledgerEntryId\":\"LEDGER-MOCK\","
                      + "\"crossCaseSignal\":\"payment-complete\","
                      + "\"notificationMessageId\":\"msg_MOCK_007\","
                      + "\"toolsUsed\":[\"bank_initiate_payment\",\"bank_get_payment_status\",\"send_chat\"]}"),

            // --- Finance domain (finance-agent) ---
            Map.entry("gather financial data",
                      "{\"totalSpend\":5000,\"budgetLimit\":4500,"
                      + "\"categories\":[\"groceries\",\"utilities\",\"contractor\"],"
                      + "\"transactionSummary\":{\"totalTransactions\":42,\"period\":\"2026-07\"},"
                      + "\"toolsUsed\":[\"bank_get_transactions\",\"bank_get_balances\"]}"),
            Map.entry("analyse spending anomalies",
                      "{\"hasAnomalies\":true,\"anomalyDetails\":\"Spending exceeded budget by $500 (11%)\","
                      + "\"transactionSummary\":{\"flaggedCount\":3},"
                      + "\"toolsUsed\":[\"bank_get_transactions\"]}"),
            Map.entry("escalate anomalies",
                      "{\"escalationSent\":true,\"channel\":\"life/oversight\","
                      + "\"notificationMessageId\":\"msg_MOCK_ESC\","
                      + "\"toolsUsed\":[\"send_chat\"]}"),
            Map.entry("process oversight response",
                      "{\"approved\":true,\"comments\":\"Approved by household admin\","
                      + "\"toolsUsed\":[]}"),
            Map.entry("produce a monthly financial report",
                      "{\"reportGenerated\":true,\"summary\":\"Within budget\","
                      + "\"ledgerEntryId\":\"LEDGER-MOCK\",\"documentId\":\"DOC-MOCK-RPT\","
                      + "\"emailMessageId\":\"eml_MOCK_RPT\","
                      + "\"notificationMessageId\":\"msg_MOCK_RPT\","
                      + "\"toolsUsed\":[\"sync_documents\",\"send_email\",\"send_chat\"]}"),

            // --- Travel domain (travel-agent) ---
            Map.entry("research destination options",
                      "{\"options\":[{\"name\":\"Paris\",\"cost\":1200,\"rating\":\"4.5\","
                      + "\"address\":\"Paris, France\",\"distance\":\"344 km\",\"travelTime\":\"2h 15m\"},"
                      + "{\"name\":\"Barcelona\",\"cost\":900,\"rating\":\"4.3\","
                      + "\"address\":\"Barcelona, Spain\",\"distance\":\"1138 km\",\"travelTime\":\"6h 30m\"}],"
                      + "\"toolsUsed\":[\"search_places\",\"get_directions\",\"calendar_list_events\"]}"),
            Map.entry("search for flights",
                      "{\"flights\":[{\"airline\":\"BA\",\"price\":450,\"stops\":0},"
                      + "{\"airline\":\"RY\",\"price\":280,\"stops\":1}],"
                      + "\"toolsUsed\":[]}"),
            Map.entry("search for hotels",
                      "{\"hotels\":[{\"name\":\"Grand Hotel\",\"price\":120,\"rating\":4.5},"
                      + "{\"name\":\"Budget Inn\",\"price\":60,\"rating\":3.0}],"
                      + "\"toolsUsed\":[]}"),
            Map.entry("assess the total travel budget",
                      "{\"totalCost\":3500,\"requiresApproval\":true,\"isHighValue\":false,"
                      + "\"toolsUsed\":[]}"),
            Map.entry("book the selected flights and hotels",
                      "{\"bookingRef\":\"BK-MOCK\",\"status\":\"confirmed\","
                      + "\"declined\":null,\"reason\":null,"
                      + "\"calendarEventId\":\"evt_MOCK_TRAVEL\","
                      + "\"toolsUsed\":[\"calendar_create_event\"]}"),
            Map.entry("rebook after a declined",
                      "{\"bookingRef\":\"BK-REBK-MOCK\",\"status\":\"confirmed\","
                      + "\"alternativeDates\":true,"
                      + "\"calendarEventId\":\"evt_MOCK_REBK\","
                      + "\"toolsUsed\":[\"calendar_create_event\"]}"),
            Map.entry("confirm the travel itinerary",
                      "{\"confirmed\":true,\"itinerarySent\":true,"
                      + "\"confirmationRef\":\"CONF-MOCK\","
                      + "\"calendarEventId\":\"evt_MOCK_ITIN\",\"documentId\":\"DOC-MOCK-ITIN\","
                      + "\"emailMessageId\":\"eml_MOCK_ITIN\","
                      + "\"notificationMessageId\":\"msg_MOCK_TRAV\","
                      + "\"toolsUsed\":[\"calendar_create_event\",\"sync_documents\",\"send_email\",\"send_chat\"]}"),

            // --- Procurement domain (home-agent) ---
            Map.entry("analyse the procurement request",
                      "{\"category\":\"household-supplies\",\"itemType\":\"cleaning\","
                      + "\"intent\":\"reorder\",\"estimatedBudget\":50,\"quantity\":3,"
                      + "\"urgency\":\"normal\",\"recipientName\":null,\"occasion\":null,"
                      + "\"toolsUsed\":[]}"),
            Map.entry("search the product catalogue",
                      "{\"resultCount\":3,\"recommendedProductId\":\"PROD-MOCK-001\","
                      + "\"recommendedProductName\":\"Multi-Surface Cleaner 3-Pack\","
                      + "\"recommendedPrice\":15,\"reason\":\"Best value, previously ordered\","
                      + "\"toolsUsed\":[\"search_products\",\"list_orders\"]}"),
            Map.entry("place the approved order",
                      "{\"orderId\":\"ORD-MOCK-001\",\"orderStatus\":\"confirmed\","
                      + "\"totalAmount\":45,"
                      + "\"notificationMessageId\":\"msg_MOCK_PROC\","
                      + "\"toolsUsed\":[\"add_to_cart\",\"checkout\",\"send_chat\"]}"),
            Map.entry("check the delivery status",
                      "{\"delivered\":true,\"orderId\":\"ORD-MOCK-001\","
                      + "\"trackingStatus\":\"delivered\",\"estimatedDelivery\":\"2026-11-02\","
                      + "\"notificationMessageId\":\"msg_MOCK_DELIV\","
                      + "\"toolsUsed\":[\"list_orders\",\"send_chat\"]}"),

            // --- Coordination planner ---
            Map.entry("coordination planner",
                      "{\"plan\":{\"preTemplate\":null,\"preParams\":null,"
                      + "\"postTemplate\":null,\"postParams\":null,"
                      + "\"generatedTemplates\":[],\"workerActivation\":null}}")
    );

    @SuppressWarnings("unused")
    protected TestLifeAgentProviderFactory() {
        super();
    }

    @Override
    public ChatModel forAgent(LifeAgent agent) {
        return new ChatModel() {
            @Override
            public dev.langchain4j.model.chat.response.ChatResponse chat(dev.langchain4j.model.chat.request.ChatRequest request) {
                String sysPrompt = request.messages().stream().filter(m -> m instanceof SystemMessage).map(m -> ((SystemMessage) m).text()).findFirst().orElse("").toLowerCase();
                String userPrompt = request.messages().stream().filter(m -> m instanceof UserMessage).map(m -> ((UserMessage) m).singleText()).findFirst().orElse("").toLowerCase();
                boolean decline = userPrompt.contains("unavailable");
                if (decline && sysPrompt.contains("appointment booking")) {
                    return respond("{\"appointmentId\":null,\"provider\":\"Dr Gone\","
                            + "\"confirmed\":false,\"declined\":true,"
                            + "\"reason\":\"Provider unavailable\","
                            + "\"contactId\":null,"
                            + "\"calendarEventId\":null,"
                            + "\"toolsUsed\":[\"search_contacts\"]}");
                }

                for (var entry : RESPONSES.entrySet()) {
                    if (sysPrompt.contains(entry.getKey())) {
                        return respond(entry.getValue());
                    }
                }

                return respond("{\"ok\":true}");
            }
        };
    }

    private static ChatResponse respond(String json) {
        return ChatResponse.builder().aiMessage(AiMessage.from(json)).build();
    }
}
