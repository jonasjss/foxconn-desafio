package br.com.foxconn.desafio.config;

import org.h2.server.web.JakartaWebServlet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Configuration
public class H2ConsoleConfig {

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.driver-class-name}")
    private String datasourceDriver;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Bean
    public ServletRegistrationBean<JakartaWebServlet> h2ConsoleServletRegistration() throws IOException {
        Path h2PropertiesDirectory = createH2ConsoleProperties();

        ServletRegistrationBean<JakartaWebServlet> registration =
                new ServletRegistrationBean<>(new JakartaWebServlet(), "/h2-console/*");

        registration.setName("H2Console");
        registration.addInitParameter("properties", h2PropertiesDirectory.toString());
        registration.addInitParameter("webAllowOthers", "false");
        registration.addInitParameter("ifExists", "false");

        return registration;
    }

    private Path createH2ConsoleProperties() throws IOException {
        Path h2PropertiesDirectory = Path.of(System.getProperty("java.io.tmpdir"), "foxconn-desafio-h2");
        Files.createDirectories(h2PropertiesDirectory);

        Properties properties = new Properties();
        properties.setProperty("0", String.join("|",
                "Foxconn H2 (Em Memoria)",
                datasourceDriver,
                datasourceUrl,
                datasourceUsername
        ));

        try (OutputStream outputStream = Files.newOutputStream(h2PropertiesDirectory.resolve(".h2.server.properties"))) {
            properties.store(outputStream, "H2 Server Properties");
        }

        return h2PropertiesDirectory;
    }
}