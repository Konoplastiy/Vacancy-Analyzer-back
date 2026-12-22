package com.konolastiy.vacancyanalyzer.repository;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import com.konolastiy.vacancyanalyzer.entity.Source;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<Source, Integer> {

  Optional<Source> findByName(Platform name);
}
