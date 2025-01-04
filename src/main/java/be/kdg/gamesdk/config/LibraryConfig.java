package be.kdg.gamesdk.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@Slf4j
@PropertySource(value = "classpath:sdk-application.yml", factory = YamlPropertySourceFactory.class)
public class LibraryConfig {
    // This class will load the sdk-application.yaml file
    @PostConstruct
    public void checkProperties() {
        log.info("Library configuration loaded.");
    }
}
