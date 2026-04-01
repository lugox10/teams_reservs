package com.lugo.teams.reservs.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String projectDir = System.getProperty("user.dir");
        Path uploadDir = Paths.get(projectDir, "uploads");
        String uploadPath = uploadDir.toAbsolutePath().toString();

        System.out.println("📁 Sirviendo uploads desde: " + uploadPath);

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");

        // Si tienes recursos estáticos en classpath, mantén esto
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}