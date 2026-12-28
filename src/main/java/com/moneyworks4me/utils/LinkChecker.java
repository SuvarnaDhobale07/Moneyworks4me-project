package com.moneyworks4me.utils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Checks a URL's HTTP status without a browser.
 * The site rate-limits fast requests (HTTP 429), so callers should check links one at a time;
 * a 429 is retried with a growing pause.
 */
public final class LinkChecker {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    private LinkChecker() { }

    public record Result(String url, int status, String finalUrl, String contentType) {
        public boolean ok() {
            return status >= 200 && status < 400;
        }

        @Override
        public String toString() {
            return status + " " + url + (finalUrl.equals(url) ? "" : " -> " + finalUrl);
        }
    }

    public static Result check(String url, String userAgent) {
        for (int attempt = 1; ; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                        .timeout(Duration.ofSeconds(30))
                        .header("User-Agent", userAgent)
                        .GET()
                        .build();
                HttpResponse<Void> response = CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() == 429 && attempt < 4) {
                    sleep(3000L * attempt);
                    continue;
                }
                return new Result(url, response.statusCode(), response.uri().toString(),
                        response.headers().firstValue("content-type").orElse(""));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new Result(url, -1, url, "");
            } catch (Exception e) {
                if (attempt < 3) {
                    sleep(2000);
                    continue;
                }
                return new Result(url, -1, url + " (" + e.getClass().getSimpleName() + ")", "");
            }
        }
    }

    public static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
