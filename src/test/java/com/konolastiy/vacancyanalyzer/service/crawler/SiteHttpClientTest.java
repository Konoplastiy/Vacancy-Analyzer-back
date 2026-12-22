package com.konolastiy.vacancyanalyzer.service.crawler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konolastiy.vacancyanalyzer.common.exception.SiteBlockedException;
import com.konolastiy.vacancyanalyzer.config.application.CollectorProperties;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SiteHttpClientTest {

  private final AtomicInteger requests = new AtomicInteger();
  private volatile int status = 200;
  private HttpServer server;
  private String url;

  @BeforeEach
  void startServer() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/",
        exchange -> {
          requests.incrementAndGet();
          byte[] body = "{\"ok\":true}".getBytes();
          exchange.sendResponseHeaders(status, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    url = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
  }

  @AfterEach
  void stopServer() {
    server.stop(0);
  }

  @ParameterizedTest
  @ValueSource(ints = {403, 429, 503})
  void sendsNothingMoreAfterBeingRefused(int refusal) {
    SiteHttpClient client = client(Duration.ZERO);
    status = refusal;

    assertThrows(SiteBlockedException.class, () -> client.getJson(url));
    status = 200;
    assertThrows(SiteBlockedException.class, () -> client.getJson(url));

    assertEquals(1, requests.get());
  }

  @Test
  void serverErrorDoesNotBlockTheSite() throws Exception {
    SiteHttpClient client = client(Duration.ZERO);
    status = 500;
    assertThrows(IOException.class, () -> client.getJson(url));

    status = 200;
    assertTrue(client.getJson(url).path("ok").asBoolean());
  }

  @Test
  void spacesRequestsToTheSameHost() throws Exception {
    SiteHttpClient client = client(Duration.ofMillis(200));
    Instant start = Instant.now();
    for (int i = 0; i < 3; i++) {
      client.getJson(url);
    }

    assertTrue(Duration.between(start, Instant.now()).toMillis() >= 400);
  }

  private static SiteHttpClient client(Duration delay) {
    CollectorProperties properties =
        new CollectorProperties(false, Set.of(), delay, Duration.ZERO, Duration.ofHours(1), null);
    return new SiteHttpClient(new RequestThrottler(properties), new ObjectMapper());
  }
}
