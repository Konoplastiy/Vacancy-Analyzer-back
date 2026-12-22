package com.konolastiy.vacancyanalyzer.service.crawler;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.ErrorMessageConstants.SOURCE_NOT_FOUND_MESSAGE;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.common.exception.SiteBlockedException;
import com.konolastiy.vacancyanalyzer.common.exception.SourceNotFoundException;
import com.konolastiy.vacancyanalyzer.entity.Source;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.repository.SourceRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Walks a site's pages one at a time and stops as soon as going on is pointless or unwelcome. */
@Component
@Slf4j
@RequiredArgsConstructor
public class VacancyCrawler {

  private static final int MAX_CONSECUTIVE_FAILURES = 3;

  private final SourceRepository sourceRepository;
  private final VacancyStorageService storageService;
  private final Set<Platform> running = ConcurrentHashMap.newKeySet();

  public void crawl(
      Platform platform, int maxPages, Function<Source, VacancyPageSource> pageSourceFactory) {
    if (!running.add(platform)) {
      log.info("{}: a collection is already running", platform);
      return;
    }
    try {
      Source source =
          sourceRepository
              .findByName(platform)
              .orElseThrow(
                  () -> new SourceNotFoundException(SOURCE_NOT_FOUND_MESSAGE.formatted(platform)));
      try (VacancyPageSource pages = pageSourceFactory.apply(source)) {
        crawlPages(source, maxPages, pages);
      }
    } finally {
      running.remove(platform);
    }
  }

  private void crawlPages(Source source, int maxPages, VacancyPageSource pages) {
    Set<String> seenUrls = new HashSet<>();
    int failures = 0;

    for (int page = 1; page <= maxPages && failures < MAX_CONSECUTIVE_FAILURES; page++) {
      try {
        List<VacancyDto> fresh =
            pages.fetchPage(page).stream()
                .filter(vacancy -> seenUrls.add(vacancy.getUrlVacancy()))
                .toList();
        if (fresh.isEmpty()) {
          log.info("{}: no new vacancies on page {}, stopping", source.getName(), page);
          break;
        }
        storageService.saveAll(source, fresh);
        failures = 0;
      } catch (SiteBlockedException e) {
        log.warn("{}: stopped at page {}: {}", source.getName(), page, e.getMessage());
        break;
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("{}: interrupted at page {}", source.getName(), page);
        break;
      } catch (Exception e) {
        failures++;
        log.warn("{}: page {} failed", source.getName(), page, e);
      }
    }
    log.info("{}: collected {} vacancies", source.getName(), seenUrls.size());
  }
}
