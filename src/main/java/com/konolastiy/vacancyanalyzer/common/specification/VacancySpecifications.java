package com.konolastiy.vacancyanalyzer.common.specification;

import com.konolastiy.vacancyanalyzer.entity.Source;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.Locale;
import java.util.stream.Stream;
import org.springframework.data.jpa.domain.Specification;

public class VacancySpecifications {

  private static final char LIKE_ESCAPE = '\\';

  public static Specification<Vacancy> hasTextInAttributes(String searchText) {
    return (root, query, builder) -> {
      if (isBlank(searchText)) return null;
      String pattern = "%" + escapeLike(searchText.strip().toLowerCase(Locale.ROOT)) + "%";
      return builder.or(
          Stream.of("vacancyName", "cityName", "companyName", "shortDescription", "experienceLevel")
              .map(field -> builder.like(builder.lower(root.get(field)), pattern, LIKE_ESCAPE))
              .toArray(Predicate[]::new));
    };
  }

  public static Specification<Vacancy> hasExperienceLevel(String experienceLevel) {
    return (root, query, builder) ->
        isBlank(experienceLevel)
            ? null
            : builder.equal(root.get("experienceLevel"), experienceLevel);
  }

  public static Specification<Vacancy> hasPlatformName(String platformName) {
    return (root, query, builder) -> {
      if (isBlank(platformName)) return null;
      Join<Vacancy, Source> sourceJoin = root.join("source");
      return builder.equal(sourceJoin.get("name"), platformName);
    };
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}
