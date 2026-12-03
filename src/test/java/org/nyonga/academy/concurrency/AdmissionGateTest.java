package org.nyonga.academy.concurrency;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AdmissionGateTest {

    @Test
    void shouldRefuseNewAdmissionsAfterClosure() throws Exception {
        AdmissionGate gate = new AdmissionGate();

        assertEquals(AdmissionGate.DrainOutcome.DRAINED,
                gate.closeAndAwaitDrain(Duration.ZERO));
        assertTrue(gate.tryAdmit().isEmpty());
        assertEquals(0, gate.inFlightCount());
    }

    @Test
    void shouldReturnTimeoutWithoutDiscardingAnActivePermit() throws Exception {
        AdmissionGate gate = new AdmissionGate();
        AdmissionGate.Permit permit = gate.tryAdmit().orElseThrow();

        assertEquals(AdmissionGate.DrainOutcome.TIMED_OUT,
                gate.closeAndAwaitDrain(Duration.ofMillis(30)));
        assertTrue(gate.tryAdmit().isEmpty());
        assertEquals(1, gate.inFlightCount());

        permit.close(); // A late release still counts.
        assertEquals(0, gate.inFlightCount());
    }

    @Test
    void shouldDrainAfterTheFinalPermitIsReleased() throws Exception {
        AdmissionGate gate = new AdmissionGate();
        AdmissionGate.Permit permit = gate.tryAdmit().orElseThrow();
        ExecutorService workers = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);

        try {
            Future<AdmissionGate.DrainOutcome> drain = workers.submit(() -> {
                started.countDown();
                return gate.closeAndAwaitDrain(Duration.ofSeconds(5));
            });

            assertTrue(started.await(5, TimeUnit.SECONDS));
            // While the permit is active, the drain cannot complete as DRAINED.
            permit.close();

            assertEquals(AdmissionGate.DrainOutcome.DRAINED,
                    drain.get(5, TimeUnit.SECONDS));
            assertEquals(0, gate.inFlightCount());
            assertTrue(gate.tryAdmit().isEmpty());
        } finally {
            permit.close();
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldCloseSamePermitOnlyOnceWhenCalledByTwoThreads() throws Exception {
        AdmissionGate gate = new AdmissionGate();
        AdmissionGate.Permit shared = gate.tryAdmit().orElseThrow();
        AdmissionGate.Permit other = gate.tryAdmit().orElseThrow();
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<?> first = workers.submit(() -> {
                await(start);
                shared.close();
            });
            Future<?> second = workers.submit(() -> {
                await(start);
                shared.close();
            });
            start.countDown();
            first.get(5, TimeUnit.SECONDS);
            second.get(5, TimeUnit.SECONDS);

            assertEquals(1, gate.inFlightCount(),
                    "Closing the same permit twice must release only once");
            other.close();
            assertEquals(0, gate.inFlightCount());
        } finally {
            start.countDown();
            shared.close();
            other.close();
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(5, TimeUnit.SECONDS));
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Worker start timeout");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Worker interrupted", e);
        }
    }
}
