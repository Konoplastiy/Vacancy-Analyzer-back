package com.konolastiy.vacancyanalyzer.service.collector;

import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import com.konolastiy.vacancyanalyzer.service.crawler.RequestThrottler;
import com.konolastiy.vacancyanalyzer.service.crawler.VacancyPageSource;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Work.ua has no public search API and challenges plain HTTP clients, so it needs a browser. */
@RequiredArgsConstructor
public class WorkUaVacanciesCollector implements VacancyPageSource {

  private static final Duration PAGE_TIMEOUT = Duration.ofSeconds(20);

  private final String link;
  private final RequestThrottler throttler;
  private final String chromeDriverPath;
  private WebDriver driver;

  @Override
  public List<VacancyDto> fetchPage(int page) throws InterruptedException {
    String host = URI.create(link).getHost();
    throttler.acquire(host);
    if (driver == null) {
      driver = createDriver();
    }
    driver.get(link + page);
    try {
      new WebDriverWait(driver, PAGE_TIMEOUT)
          .until(ExpectedConditions.presenceOfElementLocated(By.className("card-hover")));
    } catch (TimeoutException e) {
      if (driver.getPageSource().contains("challenge-platform")) {
        throw throttler.block(host, 403, null);
      }
      throw e;
    }

    List<VacancyDto> vacancies = new ArrayList<>();
    for (WebElement card : driver.findElements(By.className("card-hover"))) {
      WebElement title = card.findElement(By.cssSelector("h2 a"));
      vacancies.add(
          VacancyDto.builder()
              .urlVacancy(title.getAttribute("href"))
              .vacancyName(title.getText())
              .companyName(text(card, "span > span.strong-600"))
              .date(text(card, "span.mt-lg"))
              .shortDescription(text(card, ".ellipsis"))
              .cityName("Kyiv, Remote")
              .build());
    }
    return vacancies;
  }

  /** A missing detail must not cost us the rest of the page. */
  private static String text(WebElement card, String selector) {
    return card.findElements(By.cssSelector(selector)).stream()
        .findFirst()
        .map(WebElement::getText)
        .orElse("");
  }

  private WebDriver createDriver() {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless");
    ChromeDriverService.Builder service = new ChromeDriverService.Builder();
    if (chromeDriverPath != null && !chromeDriverPath.isBlank()) {
      service.usingDriverExecutable(new java.io.File(chromeDriverPath));
    }
    return new ChromeDriver(service.build(), options);
  }

  @Override
  public void close() {
    if (driver != null) {
      driver.quit();
    }
  }
}
