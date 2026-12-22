package com.konolastiy.vacancyanalyzer.config.application;

import com.konolastiy.vacancyanalyzer.common.enums.Platform;
import java.time.Duration;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "collector")
public record CollectorProperties(
    @DefaultValue("false") boolean runOnStartup,
    @DefaultValue({"ROBOTAUA", "DJINNI", "DOU", "WORKUA"}) Set<Platform> platforms,
    @DefaultValue("3s") Duration minDelay,
    @DefaultValue("2s") Duration maxJitter,
    @DefaultValue("1h") Duration blockCooldown,
    String chromeDriverPath) {}
