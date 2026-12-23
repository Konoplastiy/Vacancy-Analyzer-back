package com.konolastiy.vacancyanalyzer.service.collector;

import static com.konolastiy.vacancyanalyzer.common.ApplicationConstants.UrlConstants.DOU_FEED_URL;

import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.SiteHttpClient;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyPageSource;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;

/** Reads the RSS feed of DOU, which holds the 50 newest vacancies and has no further pages. */
@RequiredArgsConstructor
public class DouUaVacanciesCollector implements VacancyPageSource {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("uk"));

  /** "Name в Company, $1000–1500, Київ, віддалено"; the salary and the cities are optional. */
  private static final Pattern TITLE =
      Pattern.compile(
          "(?<name>.+) в (?<company>[^,]+(?:, (?:Inc|LLC|Ltd|LLP|Corp|GmbH|ТОВ|ФОП)\\b\\.?)?)"
              + "(?:, (?<salary>[^,]*[$€₴]\\s*\\d[^,]*|[^,]*\\d\\s*(?:[$€₴]|грн)[^,]*))?"
              + "(?:, (?<cities>.+))?");

  private final SiteHttpClient httpClient;

  @Override
  public List<VacancyDto> fetchPage(int page) throws IOException, InterruptedException {
    List<VacancyDto> vacancies = new ArrayList<>();
    for (Element item : httpClient.getXml(DOU_FEED_URL).select("item")) {
      vacancies.add(toDto(item));
    }
    if (vacancies.isEmpty()) {
      throw new IOException("No vacancies in the DOU feed");
    }
    return vacancies;
  }

  private static VacancyDto toDto(Element item) {
    // The feed escapes the title twice ("&amp;amp;").
    String title =
        Parser.unescapeEntities(childText(item, "title"), false).replace('\u00a0', ' ').strip();
    VacancyDto vacancy =
        VacancyDto.builder()
            .urlVacancy(withoutQuery(childText(item, "link")))
            .vacancyName(title)
            .companyName("")
            .cityName("")
            .salary("0")
            .shortDescription(parseDescription(childText(item, "description")))
            .date(parseDate(childText(item, "pubDate")))
            .build();

    Matcher matcher = TITLE.matcher(title);
    if (matcher.matches()) {
      vacancy.setVacancyName(matcher.group("name").strip());
      vacancy.setCompanyName(matcher.group("company").strip());
      if (matcher.group("salary") != null) {
        vacancy.setSalary(matcher.group("salary").strip());
      }
      if (matcher.group("cities") != null) {
        vacancy.setCityName(matcher.group("cities").strip());
      }
    }
    return vacancy;
  }

  private static String childText(Element item, String tag) {
    Element child = item.selectFirst("> " + tag);
    return child == null ? "" : child.text();
  }

  private static String parseDescription(String html) {
    Document description = Jsoup.parse(html);
    description.select("a[href$=#reply-btn-id]").remove();
    return description.text().strip();
  }

  private static String parseDate(String date) {
    return date.isEmpty()
        ? ""
        : ZonedDateTime.parse(date, DateTimeFormatter.RFC_1123_DATE_TIME).format(DATE_FORMAT);
  }

  /** Drops the "?utm_source=jobsrss" tracking part. */
  private static String withoutQuery(String url) {
    int query = url.indexOf('?');
    return query < 0 ? url : url.substring(0, query);
  }
}
