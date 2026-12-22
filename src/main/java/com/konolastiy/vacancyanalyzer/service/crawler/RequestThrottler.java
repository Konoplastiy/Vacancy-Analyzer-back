package com.konolastiy.vacancyanalyzer.service.crawler;

import com.konolastiy.vacancyanalyzer.common.exception.SiteBlockedException;
import com.konolastiy.vacancyanalyzer.config.application.CollectorProperties;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Spaces out requests per host and keeps away from hosts that have refused us. */
@Component
@RequiredArgsConstructor
public class RequestThrottler {

  private final CollectorProperties properties;
  private final Map<String, Instant> nextRequestAt = new ConcurrentHashMap<>();
  private final Map<String, Instant> blockedUntil = new ConcurrentHashMap<>();

  /** Waits for this caller's turn. Must be called before every request to the host. */
  public void acquire(String host) throws InterruptedException {
    checkNotBlocked(host);
    Instant now = Instant.now();
    Duration delay = properties.minDelay().plus(jitter());
    Instant next =
        nextRequestAt.merge(
            host,
            now.plus(delay),
            (reserved, ignored) -> (reserved.isAfter(now) ? reserved : now).plus(delay));
    Duration wait = Duration.between(now, next.minus(delay));
    if (!wait.isNegative() && !wait.isZero()) {
      Thread.sleep(wait.toMillis());
      checkNotBlocked(host);
    }
  }

  /** Records a refusal; retryAfter may be null when the site did not name a time. */
  public SiteBlockedException block(String host, int status, Duration retryAfter) {
    Duration cooldown = properties.blockCooldown();
    if (retryAfter != null && retryAfter.compareTo(cooldown) > 0) {
      cooldown = retryAfter;
    }
    Instant until = Instant.now().plus(cooldown);
    blockedUntil.put(host, until);
    return new SiteBlockedException(
        "%s answered %d; no further requests until %s".formatted(host, status, until));
  }

  private void checkNotBlocked(String host) {
    Instant until = blockedUntil.get(host);
    if (until != null && Instant.now().isBefore(until)) {
      throw new SiteBlockedException("%s is on cooldown until %s".formatted(host, until));
    }
  }

  private Duration jitter() {
    long max = properties.maxJitter().toMillis();
    return Duration.ofMillis(max > 0 ? ThreadLocalRandom.current().nextLong(max + 1) : 0);
  }
}
