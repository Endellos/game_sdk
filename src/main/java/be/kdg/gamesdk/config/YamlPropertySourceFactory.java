package be.kdg.gamesdk.config;

import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertySourceFactory;

import java.util.Optional;
import java.util.Properties;
import java.util.Objects;

import static org.springframework.beans.factory.config.YamlProcessor.MatchStatus.*;

@Slf4j
public class YamlPropertySourceFactory implements PropertySourceFactory {

    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource encodedResource) {
//        System.out.println("System Properties: " + System.getProperties());
        System.out.println("Environment Variables: " + System.getenv());
        // Get the active profile (either from environment variable or system property)
        String activeProfile = Optional.ofNullable(System.getenv("SPRING_PROFILES_ACTIVE"))
                .orElse(Optional.ofNullable(System.getProperty("spring.profiles.active"))
                        .orElse("dev"));






        log.info("SDK active profile: " + activeProfile);
        assert activeProfile != null;

        // Create the YAML properties factory bean to read the YAML file
        YamlPropertiesFactoryBean yamlFactory = new YamlPropertiesFactoryBean();

        // Filter properties by active profile
        yamlFactory.setDocumentMatchers(properties -> {
            String profileProperty = properties.getProperty("spring.profiles");

            if (StringUtils.isEmpty(profileProperty)) {
                return ABSTAIN;  // Let Spring handle it if no profile is specified
            }

            // If the profile in the YAML matches the active profile, include it
            return profileProperty.contains(activeProfile) ? FOUND : NOT_FOUND;
        });

        // Load the custom YAML configuration file
        yamlFactory.setResources(encodedResource.getResource());

        // Get the properties from the YAML file
        Properties properties = yamlFactory.getObject();

        assert properties != null;
        return new PropertiesPropertySource(Objects.requireNonNull(encodedResource.getResource().getFilename()), properties);
    }
}
