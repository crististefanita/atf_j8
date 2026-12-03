package com.atf.selenium;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.http.Filter;
import org.openqa.selenium.remote.http.HttpHandler;
import org.openqa.selenium.remote.http.HttpMethod;
import org.openqa.selenium.remote.http.HttpResponse;

/** Bounds only the terminal W3C command. The SDK keeps ownership of service shutdown. */
final class SessionQuitFilter implements Filter {
    private static final Pattern SESSION = Pattern.compile("/session/[^/?#]+");
    private final Duration budget;

    SessionQuitFilter(Duration budget) { this.budget = budget; }

    @Override public HttpHandler apply(HttpHandler handler) {
        return request -> {
            if (request.getMethod() != HttpMethod.DELETE || !SESSION.matcher(request.getUri()).matches())
                return handler.execute(request);
            var response = new FutureTask<HttpResponse>(() -> handler.execute(request));
            Thread.startVirtualThread(response);
            try { return response.get(budget.toNanos(), TimeUnit.NANOSECONDS); }
            catch (TimeoutException failure) {
                response.cancel(true);
                throw new org.openqa.selenium.TimeoutException("Local ChromeDriver quit response exceeded " + budget.toMillis() + " ms", failure);
            } catch (InterruptedException failure) {
                response.cancel(true);
                Thread.currentThread().interrupt();
                throw new WebDriverException("Local ChromeDriver quit was interrupted", failure);
            } catch (ExecutionException failed) {
                if (failed.getCause() instanceof RuntimeException failure) throw failure;
                if (failed.getCause() instanceof Error failure) throw failure;
                throw new WebDriverException("Local ChromeDriver quit failed", failed.getCause());
            }
        };
    }
}
