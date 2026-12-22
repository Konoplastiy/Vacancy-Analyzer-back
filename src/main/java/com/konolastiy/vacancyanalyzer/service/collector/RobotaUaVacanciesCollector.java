package com.konolastiy.vacancyanalyzer.service.collector;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.ErrorMessageConstants.NO_DESCRIPTION_FOUND_MESSAGE;
import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.ROBOTA_HOME_PAGE_URL;
import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.ROBOTA_SEARCH_API_URL;

import com.fasterxml.jackson.databind.JsonNode;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyPageSource;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;

/** Reads the public robota.ua search API (spec: https://api.robota.ua/swagger/docs/v1). */
@RequiredArgsConstructor
public class RobotaUaVacanciesCollector implements VacancyPageSource {

  private static final int MAX_DESCRIPTION_LENGTH = 200;
  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

  private final SiteHttpClient httpClient;

  @Override
  public List<VacancyDto> fetchPage(int page) throws IOException, InterruptedException {
    // The API numbers its pages from 0.
    JsonNode response = httpClient.getJson(ROBOTA_SEARCH_API_URL + (page - 1));
    JsonNode documents = response.path("documents");
    if (!documents.isArray()) {
      throw new IOException("Unexpected robota.ua response: " + response.path("errorMessage"));
    }
    List<VacancyDto> vacancies = new ArrayList<>();
    documents.forEach(document -> vacancies.add(toDto(document)));
    return vacancies;
  }

  private static VacancyDto toDto(JsonNode document) {
    return VacancyDto.builder()
        .urlVacancy(
            "%s/company%d/vacancy%d"
                .formatted(
                    ROBOTA_HOME_PAGE_URL,
                    document.path("notebookId").asLong(),
                    document.path("id").asLong()))
        .vacancyName(document.path("name").asText("").strip())
        .companyName(document.path("companyName").asText("").strip())
        .cityName(document.path("cityName").asText("").strip())
        .date(formatDate(document.path("date").asText("")))
        .salary(formatSalary(document))
        .shortDescription(formatDescription(document.path("shortDescription").asText("")))
        .build();
  }

  /** Only the date part is used: the time comes both with and without a trailing "Z". */
  private static String formatDate(String date) {
    return date.isBlank() ? "" : LocalDate.parse(date.substring(0, 10)).format(DATE_FORMAT);
  }

  private static String formatSalary(JsonNode document) {
    long exact = document.path("salary").asLong();
    long from = document.path("salaryFrom").asLong();
    long to = document.path("salaryTo").asLong();
    if (exact > 0) {
      from = exact;
      to = exact;
    }
    if (from <= 0 && to <= 0) {
      return "0";
    }
    if (from <= 0 || to <= 0 || from == to) {
      return formatAmount(Math.max(from, to)) + " ₴";
    }
    return formatAmount(from) + " – " + formatAmount(to) + " ₴";
  }

  private static String formatAmount(long amount) {
    DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
    symbols.setGroupingSeparator(' ');
    return new DecimalFormat("#,###", symbols).format(amount);
  }

  private static String formatDescription(String description) {
    String text = description.replaceAll("[\\s\\u00a0]+", " ").strip();
    if (text.isEmpty()) {
      return NO_DESCRIPTION_FOUND_MESSAGE;
    }
    return text.substring(0, Math.min(text.length(), MAX_DESCRIPTION_LENGTH));
  }
}
