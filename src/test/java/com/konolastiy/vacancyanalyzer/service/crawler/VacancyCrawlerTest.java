package com.konolastiy.vacancyanalyzer.service.crawler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.common.exception.SiteBlockedException;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.repository.VacancyRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@ActiveProfiles("local")
@SpringBootTest
@Transactional
class VacancyCrawlerTest {

  @Autowired private VacancyCrawler crawler;
  @Autowired private VacancyRepository vacancyRepository;

  private final List<Integer> requested = new ArrayList<>();

  @Test
  void stopsWhenTheSiteRepeatsAPage() {
    crawl(page -> List.of(vacancy("a"), vacancy("b")));

    assertEquals(List.of(1, 2), requested);
    assertEquals(2, vacancyRepository.count());
  }

  @Test
  void collectingAgainUpdatesInsteadOfDuplicating() {
    crawl(page -> page == 1 ? List.of(vacancy("a")) : List.of());
    crawl(
        page -> {
          VacancyDto changed = vacancy("a");
          changed.setSalary("$5000");
          return page == 1 ? List.of(changed) : List.of();
        });

    List<Vacancy> stored = vacancyRepository.findAll();
    assertEquals(1, stored.size());
    assertEquals("$5000", stored.get(0).getSalary());
  }

  @Test
  void stopsAtOnceWhenBlocked() {
    crawl(
        page -> {
          throw new SiteBlockedException("blocked");
        });

    assertEquals(List.of(1), requested);
  }

  @Test
  void skipsAFailedPageButGivesUpAfterThreeInARow() {
    crawl(
        page -> {
          if (page == 2) return List.of(vacancy("a"));
          throw new IllegalStateException("broken page " + page);
        });

    assertEquals(List.of(1, 2, 3, 4, 5), requested);
    assertEquals(1, vacancyRepository.count());
  }

  @Test
  void fillsDefaultsAndTrimsLongText() {
    VacancyDto vacancy = vacancy("a");
    vacancy.setShortDescription("x".repeat(1000));
    crawl(page -> page == 1 ? List.of(vacancy) : List.of());
    vacancyRepository.flush();

    Vacancy stored = vacancyRepository.findAll().get(0);
    assertEquals(400, stored.getShortDescription().length());
    assertEquals("0", stored.getSalary());
    assertEquals("Java", stored.getProgrammingLanguage());
    assertEquals("Senior", stored.getExperienceLevel());
    assertEquals(Platform.DOU, stored.getSource().getName());
  }

  private void crawl(VacancyPageSource pages) {
    crawler.crawl(
        Platform.DOU,
        10,
        source ->
            page -> {
              requested.add(page);
              return pages.fetchPage(page);
            });
  }

  private static VacancyDto vacancy(String id) {
    return VacancyDto.builder()
        .urlVacancy("https://example.com/" + id)
        .vacancyName("Senior Java Developer")
        .build();
  }
}
