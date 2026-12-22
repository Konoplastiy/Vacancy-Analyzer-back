package com.konolastiy.vacancyanalyzer.controller;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.entity.Source;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import com.konolastiy.vacancyanalyzer.repository.SourceRepository;
import com.konolastiy.vacancyanalyzer.repository.VacancyRepository;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@ActiveProfiles("local")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VacancyApiTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private VacancyRepository vacancyRepository;
  @Autowired private SourceRepository sourceRepository;

  @BeforeEach
  void setUp() {
    Source dou = source(Platform.DOU);
    Source djinni = source(Platform.DJINNI);
    save(dou, "Senior Java Developer", "Senior");
    save(dou, "Intern Python Developer", "Trainee");
    save(djinni, "QA Engineer", "Others");
  }

  @Test
  void searchTextIgnoresCase() throws Exception {
    expectTotal("?searchText=java", 1);
  }

  @Test
  void searchTextTreatsLikeWildcardsLiterally() throws Exception {
    expectTotal("?searchText=%25", 0);
  }

  @Test
  void filtersByPlatformName() throws Exception {
    expectTotal("?platformName=DOU", 2);
  }

  @Test
  void unknownPlatformNameMatchesNothing() throws Exception {
    expectTotal("?platformName=NOPE", 0);
  }

  @Test
  void blankFiltersAreIgnored() throws Exception {
    expectTotal("?searchText=&experienceLevel=&platformName=", 3);
  }

  @Test
  void platformCountsIncludeEveryVacancy() throws Exception {
    mockMvc
        .perform(get("/api/v1/platforms"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.namePlatform=='DOU')].senior").value(1))
        .andExpect(jsonPath("$[?(@.namePlatform=='DOU')].others").value(1));
  }

  @Test
  void duplicateSubscriberIsBadRequest() throws Exception {
    String body = "{\"email\":\"reader@example.com\"}";
    subscribe(body).andExpect(status().isCreated());
    subscribe(body).andExpect(status().isBadRequest());
  }

  @Test
  void missingSubscriberEmailIsBadRequest() throws Exception {
    subscribe("{}").andExpect(status().isBadRequest());
  }

  private ResultActions subscribe(String body) throws Exception {
    return mockMvc.perform(
        post("/api/v1/subscribers").contentType(MediaType.APPLICATION_JSON).content(body));
  }

  private void expectTotal(String query, int total) throws Exception {
    mockMvc
        .perform(get(URI.create("/api/v1/vacancies" + query)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements", is(total)));
  }

  private Source source(Platform platform) {
    return sourceRepository.findAll().stream()
        .filter(s -> s.getName() == platform)
        .findFirst()
        .orElseThrow();
  }

  private void save(Source source, String name, String level) {
    vacancyRepository.save(
        Vacancy.builder().vacancyName(name).experienceLevel(level).source(source).build());
  }
}
