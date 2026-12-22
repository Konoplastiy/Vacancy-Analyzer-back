package com.konolastiy.vacancyanalyzer.service;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.service.collector.DouUaVacanciesCollector;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyCrawler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DouService {

  private static final int MAX_PAGES = 1;

  private final VacancyCrawler crawler;
  private final SiteHttpClient httpClient;

  @Async
  public void getAllVacanciesDouUa() {
    crawler.crawl(
        Platform.DOU,
        MAX_PAGES,
        source -> new DouUaVacanciesCollector(source.getLink(), httpClient));
  }
}
