package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginCheckInterceptor loginCheckInterceptor;

    public WebConfig(LoginCheckInterceptor loginCheckInterceptor) {
        this.loginCheckInterceptor = loginCheckInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginCheckInterceptor)
                .addPathPatterns("/todos/**")  // /todos 하위 모든 경로에 인터셉터 적용
                .excludePathPatterns(
                        "/login",
                        "/signup",
                        "/logout",
                        "/h2-console/**",  // H2 콘솔 제외
                        "/css/**",         // 정적 리소스 제외
                        "/js/**",
                        "/images/**"
                );
    }
}
