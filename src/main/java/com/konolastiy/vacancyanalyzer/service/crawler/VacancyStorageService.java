package com.konolastiy.vacancyanalyzer.service.crawler;

import com.konolastiy.vacancyanalyzer.common.mapper.VacancyMapper;
import com.konolastiy.vacancyanalyzer.entity.Source;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.repository.VacancyRepository;
import com.konolastiy.vacancyanalyzer.service.VacancyService;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VacancyStorageService {

  private static final int MAX_DESCRIPTION_LENGTH = 400;
  private static final int MAX_COLUMN_LENGTH = 255;
  private static final String NO_SALARY = "0";

  private final VacancyRepository vacancyRepository;
  private final VacancyMapper vacancyMapper;
  private final VacancyService vacancyService;

  /** Saves one page of listings, updating those already stored under the same URL. */
  @Transactional(rollbackFor = Exception.class)
  public void saveAll(Source source, Collection<VacancyDto> listings) throws IOException {
    Map<String, Vacancy> byUrl = new LinkedHashMap<>();
    for (VacancyDto listing : listings) {
      byUrl.putIfAbsent(listing.getUrlVacancy(), toVacancy(source, listing));
    }

    Map<String, Vacancy> stored =
        vacancyRepository.findBySourceAndUrlVacancyIn(source, byUrl.keySet()).stream()
            .collect(Collectors.toMap(Vacancy::getUrlVacancy, Function.identity(), (a, b) -> a));
    byUrl.forEach(
        (url, vacancy) -> {
          if (stored.containsKey(url)) {
            vacancy.setId(stored.get(url).getId());
          }
        });

    vacancyRepository.saveAll(byUrl.values());
  }

  private Vacancy toVacancy(Source source, VacancyDto listing) throws IOException {
    listing.setSourceId(source);
    listing.setExperienceLevel(vacancyService.vacancySetExperience(listing));
    listing.setProgrammingLanguage(vacancyService.vacancySetProgramingLanguage(listing));
    if (listing.getSalary() == null || listing.getSalary().isBlank()) {
      listing.setSalary(NO_SALARY);
    }
    listing.setVacancyName(truncate(listing.getVacancyName(), MAX_COLUMN_LENGTH));
    listing.setCityName(truncate(listing.getCityName(), MAX_COLUMN_LENGTH));
    listing.setCompanyName(truncate(listing.getCompanyName(), MAX_COLUMN_LENGTH));
    listing.setSalary(truncate(listing.getSalary(), MAX_COLUMN_LENGTH));
    listing.setShortDescription(truncate(listing.getShortDescription(), MAX_DESCRIPTION_LENGTH));
    return vacancyMapper.vacancyFromDto(listing);
  }

  private static String truncate(String value, int max) {
    return value == null || value.length() <= max ? value : value.substring(0, max);
  }
}
