package com.civicconnect.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.upload.dir}") private String uploadDir;
    @Value("${app.storage.provider:local}") private String storageProvider;
    @Override public void addResourceHandlers(@NonNull ResourceHandlerRegistry r){
        if("local".equalsIgnoreCase(storageProvider)){
            r.addResourceHandler("/uploads/**").addResourceLocations("file:"+uploadDir+"/");
        }
    }
}
