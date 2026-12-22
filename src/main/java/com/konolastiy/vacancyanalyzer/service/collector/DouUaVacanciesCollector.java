package com.konolastiy.vacancyanalyzer.service.collector;

import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyPageSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jsoup.nodes.Element;

/** DOU has no page numbers in its URL, so every page is the first one. */
@RequiredArgsConstructor
public class DouUaVacanciesCollector implements VacancyPageSource {

  private final String link;
  private final SiteHttpClient httpClient;

  @Override
  public List<VacancyDto> fetchPage(int page) throws IOException, InterruptedException {
    List<VacancyDto> vacancies = new ArrayList<>();
    for (Element card : httpClient.getHtml(link).select(".l-vacancy")) {
      Element title = card.selectFirst("div.title > a.vt");
      if (title == null) {
        continue;
      }
      String salary = card.select(".salary").text();
      vacancies.add(
          VacancyDto.builder()
              .urlVacancy(withoutQuery(title.attr("href")))
              .vacancyName(title.text().strip())
              .companyName(card.select("a.company").text().strip())
              .cityName(card.select(".cities").text().strip())
              .shortDescription(card.select("div.sh-info").text())
              .date(card.select(".date").text())
              .salary(salary.isEmpty() ? "0" : salary)
              .build());
    }
    if (vacancies.isEmpty()) {
      throw new IOException("No vacancies recognised on the DOU page; check the selectors");
    }
    return vacancies;
  }

  /** Drops "?from=list_hot", which would make one vacancy look like two. */
  private static String withoutQuery(String url) {
    int query = url.indexOf('?');
    return query < 0 ? url : url.substring(0, query);
  }
}
