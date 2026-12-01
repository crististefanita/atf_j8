package com.atf.playwright;

import com.atf.api.TrafficJournal;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Reads the original response as soon as its headers arrive, before later navigation. */
final class PlaywrightTraffic {
    private final Page page;
    private final TrafficJournal journal;
    private final Map<Request,TrafficJournal.Pending> pending = new IdentityHashMap<>();
    private final Consumer<Request> requested = this::request;
    private final Consumer<Response> responded = this::response;
    private final Consumer<Request> failed = pending::remove;

    PlaywrightTraffic(Page page, TrafficJournal journal) {
        this.page = page; this.journal = journal;
        page.onRequest(requested); page.onResponse(responded); page.onRequestFailed(failed);
    }

    private void request(Request request) {
        var captured = journal.request(request.method(), request.url(), request.postData());
        if (captured != null) pending.put(request, captured);
        if (pending.size() > 256) throw new IllegalStateException("Pending traffic capture exceeds its budget");
    }

    private void response(Response response) {
        var original = response.request(); var captured = pending.remove(original);
        if (captured == null) return;
        String body;
        try { body = response.text(); }
        catch (RuntimeException unavailable) { body = "{\"capture\":\"unavailable\",\"reason\":\"original-response-not-readable\"}"; }
        double ended = original.timing().responseEnd;
        journal.complete(captured, response.status(), body,
                java.util.Objects.requireNonNullElse(response.headerValue("content-type"), ""),
                ended < 0 ? 0 : (long)(ended * 1_000_000));
    }

    void detach() {
        page.offRequest(requested); page.offResponse(responded); page.offRequestFailed(failed); pending.clear();
    }
}
