package com.konolastiy.vacancyanalyzer.service;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.service.collector.RobotaUaVacanciesCollector;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyCrawler;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RobotaUaService {

  private static final int MAX_PAGES = 100;

  private final VacancyCrawler crawler;
  private final SiteHttpClient httpClient;

  @Async
  public void getAllVacanciesRobotaUa() {
    crawler.crawl(
        Platform.ROBOTAUA, MAX_PAGES, source -> new RobotaUaVacanciesCollector(httpClient));
  }
}
