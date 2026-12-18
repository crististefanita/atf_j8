package com.atf.ui;

import java.util.List;

/** Monotonic time and outcome for one attempted browser release step. */
public record ReleasePhase(String phase, double elapsedMillis, Status status) {
    public enum Status { COMPLETED, FAILED }

    /** Keep timing independent of the caller's cleanup and failure policy. */
    public static AutoCloseable measure(List<ReleasePhase> phases, String name, AutoCloseable operation) {
        return () -> {
            long start = System.nanoTime();
            Status status = Status.FAILED;
            try {
                operation.close();
                status = Status.COMPLETED;
            } finally {
                phases.add(new ReleasePhase(name, (System.nanoTime() - start) / 1e6, status));
            }
        };
    }
}
