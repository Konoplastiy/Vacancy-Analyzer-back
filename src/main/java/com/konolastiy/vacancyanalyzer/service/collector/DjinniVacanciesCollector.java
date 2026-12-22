package com.konolastiy.vacancyanalyzer.service.collector;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.DJINNI_HOME_PAGE_URL;

import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyPageSource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

@RequiredArgsConstructor
public class DjinniVacanciesCollector implements VacancyPageSource {

  private final String link;
  private final SiteHttpClient httpClient;

  @Override
  public List<VacancyDto> fetchPage(int page) throws IOException, InterruptedException {
    return parse(httpClient.getHtml(link + page));
  }

  private static List<VacancyDto> parse(Document page) throws IOException {
    List<VacancyDto> vacancies = new ArrayList<>();
    for (Element card : page.select(".job-item[id^=job-item-]")) {
      Element link = card.selectFirst("a.job_item__header-link");
      Element name = card.selectFirst(".job-item__position");
      if (link == null || name == null) {
        continue;
      }
      vacancies.add(
          VacancyDto.builder()
              .urlVacancy(DJINNI_HOME_PAGE_URL + link.attr("href"))
              .vacancyName(name.text().strip())
              .companyName(card.select("header span.text-secondary").text().strip())
              .cityName(card.select(".location-text").text().strip())
              .shortDescription(card.select(".js-truncated-text").text().strip())
              .date(parseDate(card))
              .salary(parseSalary(card))
              .build());
    }
    if (vacancies.isEmpty()) {
      // Djinni answers any page number with listings, so none means that the markup has changed.
      throw new IOException("No vacancies recognised on the Djinni page; check the selectors");
    }
    return vacancies;
  }

  /** The tooltip holds the exact time ("22:05 22.12.2026"); the text is only "19m ago". */
  private static String parseDate(Element card) {
    String tooltip = card.select("[title~=^\\d{2}:\\d{2} \\d{2}\\.\\d{2}\\.\\d{4}$]").attr("title");
    return tooltip.isEmpty() ? "" : tooltip.substring(tooltip.indexOf(' ') + 1);
  }

  /** Most jobs only show a relative "1711$" mark, which is not a salary. */
  private static String parseSalary(Element card) {
    String salary = card.select("header .fs-4.lh-1").text().strip();
    return salary.matches(".*\\d.*") ? salary : "0";
  }
}
