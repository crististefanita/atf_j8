package com.atf.core;

@FunctionalInterface
public interface UiAuditSink {
    void accept(UiAuditEvent event);

    default byte[] capture(java.util.function.Supplier<byte[]> observation) { return observation.get(); }
}
