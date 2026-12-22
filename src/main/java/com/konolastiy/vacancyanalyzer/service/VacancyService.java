package com.konolastiy.vacancyanalyzer.service;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.ExperienceLevelConstants.DEFAULT_EXPERIENCE_LEVEL;
import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.EXPERIENCE_LEVELS_JSON;
import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.PROGRAMMING_LANGUAGE_JSON;

import com.konolastiy.vacancyanalyzer.common.specification.VacancySpecifications;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.repository.VacancyRepository;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VacancyService {

  private final JsonFileDataService jsonFileDataService;
  private final VacancyRepository vacancyRepository;

  public String vacancySetExperience(VacancyDto vacancyDto) throws IOException {
    return classify(vacancyDto.getVacancyName(), EXPERIENCE_LEVELS_JSON);
  }

  public String vacancySetProgramingLanguage(VacancyDto vacancyDto) throws IOException {
    return classify(vacancyDto.getVacancyName(), PROGRAMMING_LANGUAGE_JSON);
  }

  private String classify(String vacancyName, String keywordsJson) throws IOException {
    String title = vacancyName.toLowerCase(Locale.ROOT);

    return jsonFileDataService.loadJsonDataAsMap(keywordsJson).entrySet().stream()
        .filter(
            entry -> Arrays.stream(entry.getValue()).anyMatch(word -> containsWord(title, word)))
        .map(Map.Entry::getKey)
        .findFirst()
        .orElse(DEFAULT_EXPERIENCE_LEVEL);
  }

  /**
   * True when the keyword is not part of a longer word: "intern" must not match "international" nor
   * "r" match every title with that letter. A trailing version number is fine ("java17").
   */
  private static boolean containsWord(String title, String word) {
    for (int start = title.indexOf(word); start >= 0; start = title.indexOf(word, start + 1)) {
      int end = start + word.length();
      boolean startsWord =
          start == 0
              || !Character.isLetterOrDigit(word.charAt(0))
              || !Character.isLetterOrDigit(title.charAt(start - 1));
      boolean endsWord = end == title.length() || !Character.isLetter(title.charAt(end));
      if (startsWord && endsWord) {
        return true;
      }
    }
    return false;
  }

  @Transactional(readOnly = true)
  public Page<Vacancy> findAllVacancies(
      final Pageable pageable,
      final String searchText,
      final String experienceLevel,
      final String platformName) {
    Specification<Vacancy> spec =
        Specification.where(VacancySpecifications.hasTextInAttributes(searchText))
            .and(VacancySpecifications.hasExperienceLevel(experienceLevel))
            .and(VacancySpecifications.hasPlatformName(platformName));

    return vacancyRepository.findAll(spec, pageable);
  }
}
