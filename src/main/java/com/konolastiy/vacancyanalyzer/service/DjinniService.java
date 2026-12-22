package com.konolastiy.vacancyanalyzer.service;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.service.collector.DjinniVacanciesCollector;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyCrawler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DjinniService {

  private static final int MAX_PAGES = 40;

  private final VacancyCrawler crawler;
  private final SiteHttpClient httpClient;

  @Async
  public void getAllVacanciesDjinni() {
    crawler.crawl(
        Platform.DJINNI,
        MAX_PAGES,
        source -> new DjinniVacanciesCollector(source.getLink(), httpClient));
  }
}
