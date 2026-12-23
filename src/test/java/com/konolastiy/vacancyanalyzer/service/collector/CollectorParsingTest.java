package com.konolastiy.vacancyanalyzer.service.collector;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.junit.jupiter.api.Test;

/** Runs the collectors against trimmed copies of real responses. */
class CollectorParsingTest {

  private final SiteHttpClient httpClient = mock(SiteHttpClient.class);

  @Test
  void readsRobotaUaApi() throws Exception {
    when(httpClient.getJson(endsWith("&page=0")))
        .thenReturn(new ObjectMapper().readTree(resource("robotaua.json")));

    List<VacancyDto> vacancies = new RobotaUaVacanciesCollector(httpClient).fetchPage(1);

    assertEquals(3, vacancies.size());
    VacancyDto first = vacancies.get(0);
    assertEquals("https://robota.ua/company100/vacancy200", first.getUrlVacancy());
    assertEquals("Intern front-end developer", first.getVacancyName());
    assertEquals("Company 1", first.getCompanyName());
    assertEquals("Київ", first.getCityName());
    assertEquals("22.12.2026", first.getDate());
    assertEquals("22 000 ₴", first.getSalary());
    assertTrue(first.getShortDescription().startsWith("Опис вакансії текст текст"));
    assertEquals(200, first.getShortDescription().length());
    assertEquals("21.12.2026", vacancies.get(1).getDate());
    assertEquals("120 000 – 200 000 ₴", vacancies.get(1).getSalary());
    assertEquals("0", vacancies.get(2).getSalary());
  }

  @Test
  void rejectsUnexpectedRobotaUaResponse() throws Exception {
    when(httpClient.getJson(endsWith("&page=0"))).thenReturn(new ObjectMapper().readTree("{}"));

    assertThrows(IOException.class, () -> new RobotaUaVacanciesCollector(httpClient).fetchPage(1));
  }

  @Test
  void readsDjinniPage() throws Exception {
    when(httpClient.getHtml("https://djinni.co/jobs/?page=1"))
        .thenReturn(Jsoup.parse(resource("djinni.html"), "UTF-8", ""));

    List<VacancyDto> vacancies =
        new DjinniVacanciesCollector("https://djinni.co/jobs/?page=", httpClient).fetchPage(1);

    assertEquals(2, vacancies.size());
    VacancyDto first = vacancies.get(0);
    assertEquals("https://djinni.co/jobs/1-sample/", first.getUrlVacancy());
    assertEquals("Senior Java Developer", first.getVacancyName());
    assertEquals("Company 1", first.getCompanyName());
    assertEquals("Worldwide", first.getCityName());
    assertEquals("22.12.2026", first.getDate());
    assertEquals("0", first.getSalary());
    assertTrue(first.getShortDescription().startsWith("Sample description"));
    assertEquals("$2000-3000", vacancies.get(1).getSalary());
  }

  @Test
  void reportsChangedDjinniMarkup() throws Exception {
    when(httpClient.getHtml("x1")).thenReturn(Jsoup.parse("<html><body></body></html>"));

    assertThrows(
        IOException.class, () -> new DjinniVacanciesCollector("x", httpClient).fetchPage(1));
  }

  @Test
  void readsDouFeed() throws Exception {
    when(httpClient.getXml("https://jobs.dou.ua/vacancies/feeds/"))
        .thenReturn(Jsoup.parse(resource("dou.xml"), "UTF-8", "", Parser.xmlParser()));

    List<VacancyDto> vacancies = new DouUaVacanciesCollector(httpClient).fetchPage(1);

    assertEquals(3, vacancies.size());
    VacancyDto first = vacancies.get(0);
    assertEquals("https://jobs.dou.ua/companies/sample/vacancies/1/", first.getUrlVacancy());
    assertEquals("Media Buyer (Meta & TikTok)", first.getVacancyName());
    assertEquals("Sample Company", first.getCompanyName());
    assertEquals("від $3500", first.getSalary());
    assertEquals("за кордоном, віддалено", first.getCityName());
    assertEquals("22 грудня", first.getDate());
    assertEquals("Опис вакансії", first.getShortDescription());

    VacancyDto commaInCompany = vacancies.get(1);
    assertEquals("P-Product, Inc.", commaInCompany.getCompanyName());
    assertEquals("Київ, Варшава (Польща)", commaInCompany.getCityName());
    assertEquals("0", commaInCompany.getSalary());
    assertEquals("1 січня", commaInCompany.getDate());

    VacancyDto withoutCity = vacancies.get(2);
    assertEquals("Фахівець в сфері IT", withoutCity.getVacancyName());
    assertEquals("ТОВ \"Сімпл-Кіт\"", withoutCity.getCompanyName());
    assertEquals("", withoutCity.getCityName());
  }

  private InputStream resource(String name) {
    return getClass().getResourceAsStream("/collector/" + name);
  }
}
