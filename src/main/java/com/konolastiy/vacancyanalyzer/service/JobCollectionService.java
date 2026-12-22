package com.konolastiy.vacancyanalyzer.service;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.config.application.CollectorProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobCollectionService {

  private final CollectorProperties properties;
  private final DjinniService djinniService;
  private final DouService douService;
  private final RobotaUaService robotaUaService;
  private final WorkUaService workUaService;

  /** Starts collecting in the background, one task per enabled platform. */
  public void fetchAllVacanciesFromAllPlatforms() {
    for (Platform platform : properties.platforms()) {
      switch (platform) {
        case ROBOTAUA -> robotaUaService.getAllVacanciesRobotaUa();
        case DJINNI -> djinniService.getAllVacanciesDjinni();
        case DOU -> douService.getAllVacanciesDouUa();
        case WORKUA -> workUaService.getAllVacanciesWorkUa();
      }
    }
  }
}
