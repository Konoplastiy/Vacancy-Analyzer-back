package com.konolastiy.vacancyanalyzer.service.crawler;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.GOOGLE_HOME_URL;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;
import org.springframework.stereotype.Component;

/** Fetches pages and JSON from job sites, paced by {@link RequestThrottler}. */
@Component
@RequiredArgsConstructor
public class SiteHttpClient {

  private static final Set<Integer> REFUSED_STATUSES = Set.of(403, 429, 503);
  private static final int TIMEOUT_MILLIS = 25_000;
  private static final String USER_AGENT =
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)"
          + " Chrome/123.0.0.0 Safari/537.36";

  private final RequestThrottler throttler;
  private final ObjectMapper objectMapper;

  public Document getHtml(String url) throws IOException, InterruptedException {
    return get(url).parse();
  }

  public Document getXml(String url) throws IOException, InterruptedException {
    return Jsoup.parse(get(url).body(), url, Parser.xmlParser());
  }

  public JsonNode getJson(String url) throws IOException, InterruptedException {
    return objectMapper.readTree(get(url).body());
  }

  private Connection.Response get(String url) throws IOException, InterruptedException {
    String host = URI.create(url).getHost();
    throttler.acquire(host);
    Connection.Response response =
        Jsoup.connect(url)
            .ignoreContentType(true)
            .ignoreHttpErrors(true)
            .referrer(GOOGLE_HOME_URL)
            .header("Accept-Encoding", "gzip")
            .userAgent(USER_AGENT)
            .maxBodySize(0)
            .timeout(TIMEOUT_MILLIS)
            .execute();
    int status = response.statusCode();
    if (REFUSED_STATUSES.contains(status)) {
      throw throttler.block(host, status, parseRetryAfter(response.header("Retry-After")));
    }
    if (status >= 400) {
      throw new IOException("%s answered %d".formatted(url, status));
    }
    return response;
  }

  private static Duration parseRetryAfter(String header) {
    return header != null && header.matches("\\d{1,9}")
        ? Duration.ofSeconds(Long.parseLong(header))
        : null;
  }
}
