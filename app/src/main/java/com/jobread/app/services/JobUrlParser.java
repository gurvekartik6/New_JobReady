package com.jobread.app.services;

import android.util.Patterns;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import java.net.URI;
import java.util.concurrent.TimeUnit;

public class JobUrlParser {

    public static class ParsedJob {
        public String company;
        public String role;
        public String description;
        public String location;
        public String salaryRange;
        public String domain;
        public boolean isRemote;

        public boolean hasEnoughData() {
            return (company != null && !company.isEmpty()) ||
                   (role != null && !role.isEmpty());
        }
    }

    private final OkHttpClient mClient;

    public JobUrlParser() {
        mClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .followRedirects(true)
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                        .addHeader("User-Agent", "Mozilla/5.0 (Android)")
                        .build();
                    return chain.proceed(request);
                })
                .build();
    }

    public Single<ParsedJob> parseUrl(String url) {
        return Single.fromCallable(() -> {
            if (url == null || url.isEmpty()) throw new IllegalArgumentException("Empty URL");

            // Mock parse for demo if network fails
            try {
                return fetchAndParse(url);
            } catch (Exception e) {
                return mockParseFromUrl(url);
            }
        }).subscribeOn(Schedulers.io());
    }

    private ParsedJob fetchAndParse(String url) throws Exception {
        Request request = new Request.Builder().url(url).build();
        try (Response response = mClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                return mockParseFromUrl(url);
            }
            String html = response.body().string();
            return parseHtml(html, url);
        }
    }

    private ParsedJob parseHtml(String html, String url) {
        ParsedJob job = new ParsedJob();
        Document doc = Jsoup.parse(html);

        // Extract domain
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host != null) {
                job.domain = host.startsWith("www.") ? host.substring(4) : host;
            }
        } catch (Exception ignored) {}

        // Try meta tags first (most reliable)
        job.role = getMetaContent(doc, "og:title");
        if (job.role == null) job.role = doc.title();

        // Company name from meta or domain
        job.company = getMetaContent(doc, "og:site_name");
        if (job.company == null && job.domain != null) {
            job.company = capitalizeFirst(job.domain.split("\\.")[0]);
        }

        // Description
        String desc = getMetaContent(doc, "og:description");
        if (desc == null) desc = getMetaContent(doc, "description");
        job.description = desc;

        // Location - look for common patterns
        Element locEl = doc.selectFirst("[class*=location],[class*=Location],[data-automation*=jobLocation]");
        if (locEl != null) job.location = locEl.text().trim();

        // Remote detection
        String fullText = doc.text().toLowerCase();
        job.isRemote = fullText.contains("remote") || fullText.contains("work from home");

        // Salary
        Element salEl = doc.selectFirst("[class*=salary],[class*=Salary],[class*=compensation]");
        if (salEl != null) job.salaryRange = salEl.text().trim();

        return job;
    }

    private ParsedJob mockParseFromUrl(String url) {
        ParsedJob job = new ParsedJob();
        // Try to extract company from URL
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host != null) {
                String domainPart = host.startsWith("www.") ? host.substring(4) : host;
                job.domain = domainPart;
                job.company = capitalizeFirst(domainPart.split("\\.")[0]);
            }
        } catch (Exception ignored) {}
        job.role = "Software Engineer";
        job.description = "Exciting opportunity to join a world-class engineering team. " +
                "You'll work on challenging problems at scale.";
        return job;
    }

    private String getMetaContent(Document doc, String property) {
        Element el = doc.selectFirst("meta[property=" + property + "]");
        if (el == null) el = doc.selectFirst("meta[name=" + property + "]");
        return el != null ? el.attr("content") : null;
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
