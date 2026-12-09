package com.atf.reporting;

import com.atf.core.audit.UiAuditEvent;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

/** Source-authored observations complement HTML inspection; screenshots are referenced by digest. */
final class AuditProjection {
    private AuditProjection() { }

    static Map<String,Object> event(UiAuditEvent event) {
        var result = new LinkedHashMap<String,Object>();
        result.put("kind", event.kind().name()); result.put("title", event.title()); result.put("target", event.target());
        result.put("elapsedNanos", event.elapsedNanos()); result.put("comparisons", event.comparisons());
        result.put("exchanges", event.exchanges());
        result.put("failureType", event.failure() == null ? "" : event.failure().getClass().getName());
        try { result.put("screenshotSha256", event.screenshot().length == 0 ? "" : HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(event.screenshot()))); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        return result;
    }
}
