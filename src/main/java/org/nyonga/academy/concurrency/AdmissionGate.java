package org.nyonga.academy.concurrency;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Educational, in-process admission gate. Not a distributed lease or production API.
 *
 * <p>The same lock protects authorization, accounting and condition signaling.
 * The timeout bounds the condition wait, not time spent acquiring the lock.
 */
public final class AdmissionGate {

    public enum DrainOutcome { DRAINED, TIMED_OUT }

    private final ReentrantLock admissionLock = new ReentrantLock();
    private final Condition allDrained = admissionLock.newCondition();
    private boolean admissionsOpen = true;
    private int inFlightCount;

    public Optional<Permit> tryAdmit() {
        admissionLock.lock();
        try {
            if (!admissionsOpen) {
                return Optional.empty();
            }
            inFlightCount++;
            return Optional.of(new Permit(this));
        } finally {
            admissionLock.unlock();
        }
    }

    public DrainOutcome closeAndAwaitDrain(Duration timeout)
            throws InterruptedException {
        Objects.requireNonNull(timeout, "timeout");
        if (timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must not be negative");
        }

        // The example intentionally does not include lock acquisition in this budget.
        long remainingNanos = timeout.toNanos();
        admissionLock.lockInterruptibly();
        try {
            admissionsOpen = false;
            while (inFlightCount > 0) {
                if (remainingNanos <= 0) {
                    return DrainOutcome.TIMED_OUT;
                }
                // awaitNanos releases the lock and reacquires it before returning.
                remainingNanos = allDrained.awaitNanos(remainingNanos);
            }
            return DrainOutcome.DRAINED;
        } finally {
            admissionLock.unlock();
        }
    }

    public int inFlightCount() {
        admissionLock.lock();
        try {
            return inFlightCount;
        } finally {
            admissionLock.unlock();
        }
    }

    private void releasePermit() {
        admissionLock.lock();
        try {
            if (inFlightCount <= 0) {
                throw new IllegalStateException("No admission left to release");
            }
            inFlightCount--;
            if (inFlightCount == 0) {
                allDrained.signalAll();
            }
        } finally {
            admissionLock.unlock();
        }
    }

    public static final class Permit implements AutoCloseable {
        private final AdmissionGate owner;
        private final AtomicBoolean closed = new AtomicBoolean();

        private Permit(AdmissionGate owner) {
            this.owner = owner;
        }

        @Override
        public void close() {
            if (closed.compareAndSet(false, true)) {
                owner.releasePermit();
            }
        }
    }
}
