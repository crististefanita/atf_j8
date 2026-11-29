package com.atf.core;

/** Close every owned resource, preserving the first failure and distinct suppressed causes. */
public final class Closeables {
    private Closeables() { }

    public static void closeAll(AutoCloseable... resources) {
        Throwable primary = null;
        for (var resource : resources) {
            if (resource == null) continue;
            try { resource.close(); }
            catch (Throwable failure) {
                if (primary == null) primary = failure;
                else if (primary != failure) primary.addSuppressed(failure);
            }
        }
        if (primary instanceof RuntimeException failure) throw failure;
        if (primary instanceof Error failure) throw failure;
        if (primary != null) throw new IllegalStateException("Resource cleanup failed", primary);
    }

    public static void suppress(Throwable primary, AutoCloseable resource) {
        if (resource == null) return;
        try { resource.close(); }
        catch (Throwable failure) { if (failure != primary) primary.addSuppressed(failure); }
    }
}
