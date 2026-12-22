package com.konolastiy.vacancyanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konolastiy.vacancyanalyzer.payload.vacancy.VacancyDto;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VacancyClassificationTest {

  private final VacancyService vacancyService =
      new VacancyService(new JsonFileDataService(new ObjectMapper()), null);

  @ParameterizedTest
  @CsvSource({
    "Senior Java Developer, Senior",
    "Middle+ PHP Developer, Middle",
    "Jr. QA, Junior",
    "Intern Developer, Trainee",
    "International Sales Manager, Others",
    "Internal Tools Developer, Others",
    "Middleware Engineer, Others",
    "Software Developer, Others"
  })
  void experienceLevelMatchesWholeWords(String title, String expected) throws IOException {
    assertEquals(expected, vacancyService.vacancySetExperience(dto(title)));
  }

  @ParameterizedTest
  @CsvSource({
    "Java Developer, Java",
    "Java17 Engineer, Java",
    "JavaScript Developer, JavaScript",
    "ReactJS Developer, JavaScript",
    "NodeJS Developer, JavaScript",
    "Node.js Developer, JavaScript",
    ".NET Developer, C#",
    "C# Developer, C#",
    "C++ Engineer, C++",
    "Golang Developer, Go",
    "R Developer, R",
    "Program Manager, Others",
    "MongoDB Administrator, Others",
    "Studios Coordinator, Others",
    "Trust Officer, Others"
  })
  void programmingLanguageMatchesWholeWords(String title, String expected) throws IOException {
    assertEquals(expected, vacancyService.vacancySetProgramingLanguage(dto(title)));
  }

  private static VacancyDto dto(String title) {
    return VacancyDto.builder().vacancyName(title).build();
  }
}
