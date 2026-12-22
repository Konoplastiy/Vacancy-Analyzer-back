package com.konolastiy.vacancyanalyzer.repository;

import com.konolastiy.vacancyanalyzer.entity.Source;
import com.konolastiy.vacancyanalyzer.entity.Vacancy;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VacancyRepository
    extends JpaRepository<Vacancy, Long>, JpaSpecificationExecutor<Vacancy> {

  Integer countBySource(Source source);

  List<Vacancy> findBySourceAndUrlVacancyIn(Source source, Collection<String> urls);

  Integer countBySourceAndExperienceLevel(Source source, String experienceLevel);
}
