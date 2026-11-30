package io.casehub.life.app.engine;

import io.casehub.api.engine.CaseHub;
import io.casehub.api.engine.CaseHubRuntime;
import io.casehub.api.model.CaseStatus;
import io.casehub.api.model.event.CaseHubEventType;
import io.casehub.engine.common.spi.cache.CaseInstanceCache;
import io.casehub.engine.runtime.engine.QuiescenceTracker;
import io.casehub.work.runtime.model.WorkItemEntity;
import io.casehub.work.api.WorkItemStatus;
import io.casehub.work.runtime.service.WorkItemService;
import io.quarkus.narayana.jta.QuarkusTransaction;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertNotNull;

final class CaseIntegrationTestSupport {

    static final Duration TIMEOUT = Duration.ofSeconds(15);
    static final Duration POLL_INTERVAL = Duration.ofMillis(100);

    private CaseIntegrationTestSupport() {}

    static Set<String> scheduledWorkerNames(CaseHubRuntime runtime, UUID caseId) {
        return runtime.eventLog(caseId, Set.of(CaseHubEventType.WORKER_SCHEDULED))
                
                .stream()
                .filter(r -> r.metadata() != null && r.metadata().has("workerName"))
                .map(r -> r.metadata().get("workerName").asText())
                .collect(Collectors.toSet());
    }

    static UUID startCase(CaseHub caseHub, CaseHubRuntime runtime, Map<String, Object> input) {
        UUID caseId = caseHub.startCase(input);
        assertNotNull(caseId);
        await().atMost(Duration.ofSeconds(5)).pollInterval(POLL_INTERVAL).until(() ->
                !scheduledWorkerNames(runtime, caseId).isEmpty());
        return caseId;
    }

    static void awaitWorker(CaseHubRuntime runtime, UUID caseId, String workerName) {
        await().atMost(TIMEOUT).pollInterval(POLL_INTERVAL).until(() ->
                scheduledWorkerNames(runtime, caseId).contains(workerName));
    }

    static WorkItemEntity findPendingHumanTask(UUID caseId) {
        String callerRefPrefix = "case:" + caseId;
        var ref = new AtomicReference<WorkItemEntity>();
        await().atMost(TIMEOUT).pollInterval(POLL_INTERVAL).until(() ->
                QuarkusTransaction.requiringNew().call(() -> {
                    var cem = io.quarkus.arc.Arc.container().instance(jakarta.persistence.EntityManager.class).get();
                    WorkItemEntity wi = cem.createQuery("FROM WorkItemEntity WHERE callerRef like ?1 and status = ?2", WorkItemEntity.class)
                            .setParameter(1, callerRefPrefix + "%").setParameter(2, WorkItemStatus.PENDING)
                            .getResultStream().findFirst().orElse(null);
                    if (wi != null) {
                        ref.set(wi);
                        return true;
                    }
                    return false;
                }));
        return ref.get();
    }

    static void completeHumanTask(WorkItemService workItemService, UUID caseId, String output) {
        WorkItemEntity wi = findPendingHumanTask(caseId);
        QuarkusTransaction.requiringNew().run(() ->
                workItemService.completeFromSystem(wi.id, "test-actor", output));
    }

    static void awaitCaseCompleted(CaseInstanceCache cache, UUID caseId) {
        awaitCaseCompleted(cache, caseId, null);
    }

    static void awaitCaseCompleted(CaseInstanceCache cache, UUID caseId,
                                   QuiescenceTracker quiescenceTracker) {
        if (quiescenceTracker != null) {
            CompletableFuture<Void> future = quiescenceTracker.register(caseId);
            try {
                future.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                throw new AssertionError("Case " + caseId + " did not reach quiescence within " + TIMEOUT, e);
            }
            var ci = cache.get(caseId);
            if (ci != null && ci.getState() == CaseStatus.COMPLETED) {
                return;
            }
        }
        await().atMost(TIMEOUT).pollInterval(POLL_INTERVAL).until(() -> {
            var ci = cache.get(caseId);
            return ci != null && ci.getState() == CaseStatus.COMPLETED;
        });
    }
}
