package org.linkdev.financecontrol;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Configuration class for loading external property files.
 * This class is responsible for loading validation messages and other
 * configuration properties from external files into the Spring context.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Configuration
@PropertySource("classpath:ValidationMessages.properties")
public class PropertiesConfig {
}
