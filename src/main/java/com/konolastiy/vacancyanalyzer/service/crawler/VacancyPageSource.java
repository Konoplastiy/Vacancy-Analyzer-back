package com.konolastiy.vacancyanalyzer.service.crawler;

import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import java.util.List;

/** Reads one page of listings from a site. */
public interface VacancyPageSource extends AutoCloseable {

  /**
   * @param page page number, starting at 1
   * @return the listings on the page, empty when there are no more pages
   */
  List<VacancyDto> fetchPage(int page) throws Exception;

  @Override
  default void close() {}
}
