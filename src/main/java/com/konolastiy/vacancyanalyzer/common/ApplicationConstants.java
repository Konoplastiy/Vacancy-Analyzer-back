package com.konolastiy.vacancyanalyzer.common;

import java.util.regex.Pattern;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ApplicationConstants {

  @UtilityClass
  public class UrlConstants {

    public static final String FRONT_URL = "http://localhost:4200";
    public static final String GOOGLE_HOME_URL = "https://www.google.com";
    public static final String ROBOTA_HOME_PAGE_URL = "https://robota.ua";
    // "програміст" across Ukraine; the API rejects large counts ("Count is too big" for 100)
    public static final String ROBOTA_SEARCH_API_URL =
        "https://api.robota.ua/vacancy/search?ukrainian=true&count=40"
            + "&keyWords=%D0%BF%D1%80%D0%BE%D0%B3%D1%80%D0%B0%D0%BC%D1%96%D1%81%D1%82&page=";
    public static final String DJINNI_HOME_PAGE_URL = "https://djinni.co";
    public static final String DOU_FEED_URL = "https://jobs.dou.ua/vacancies/feeds/";
    public static final String WORK_HOME_PAGE_URL = "https://www.work.ua";
    public static final String EXPERIENCE_LEVELS_JSON = "/json/ExperienceLevels.json";
    public static final String PROGRAMMING_LANGUAGE_JSON = "/json/ProgrammingLanguages.json";
  }

  @UtilityClass
  public class Validation {

    public static final String EMAIL_REGEX = "^[a-zA-Z0-9_!#$%&'*+/=?``{|}~^.-]+@[a-zA-Z0-9.-]+$";
    public static final Pattern EMAIL_PATTERN = Pattern.compile(Validation.EMAIL_REGEX);
  }

  @UtilityClass
  public class ConfigConstants {

    public static final String[] HTTP_METHODS = {"POST", "GET"};
  }

  @UtilityClass
  public class ErrorMessageConstants {

    public static final String NO_DESCRIPTION_FOUND_MESSAGE =
        "Unfortunately, no description was found for this vacancy.";
    public static final String SOURCE_NOT_FOUND_MESSAGE = "Source %s not found";
    public static final String SUBSCRIBER_ALREADY_EXITS_MESSAGE =
        "The subscriber already exists with email: %s";
  }

  @UtilityClass
  public class ExperienceLevelConstants {

    public static final String SENIOR = "Senior";
    public static final String MIDDLE = "Middle";
    public static final String JUNIOR = "Junior";
    public static final String DEFAULT_EXPERIENCE_LEVEL = "Others";
  }

  @UtilityClass
  public class TestConstants {

    public static final String to = "test@example.com";
    public static final String subject = "Test Subject";
    public static final String content = "Test Content";
  }
}
