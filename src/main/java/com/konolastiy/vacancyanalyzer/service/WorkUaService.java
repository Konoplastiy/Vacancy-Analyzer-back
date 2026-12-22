package com.konolastiy.vacancyanalyzer.service;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.config.application.CollectorProperties;
import com.konolastiy.vacancyanalyzer.service.collector.WorkUaVacanciesCollector;
import com.konolastiy.vacancyanalyzer.service.crawler.RequestThrottler;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyCrawler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkUaService {

  private static final int MAX_PAGES = 45;

  private final VacancyCrawler crawler;
  private final RequestThrottler throttler;
  private final CollectorProperties properties;

  @Async
  public void getAllVacanciesWorkUa() {
    crawler.crawl(
        Platform.WORKUA,
        MAX_PAGES,
        source ->
            new WorkUaVacanciesCollector(
                source.getLink(), throttler, properties.chromeDriverPath()));
  }
}
