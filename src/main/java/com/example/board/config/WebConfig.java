package com.example.board.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // ▼▼▼ 본인의 프로젝트 실제 경로와 일치하는지 마지막으로 확인! ▼▼▼
    private String uploadDirectory = "file:///C:/Users/user/Desktop/NewBoard/src/main/resources/static/uploads/";

    // 웹에서 "/uploads/..."로 시작하는 모든 요청을 처리할 패턴
    private String uploadPath = "/uploads/**";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(uploadPath)
                .addResourceLocations(uploadDirectory);
    }
}

//WebConfig 파일은 "웹 세상의 주소(URL)와 실제 컴퓨터 속 파일의 위치를 연결해주는 이정표" 역할을 합니다.