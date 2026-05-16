package com.homelyhaat.aiassist;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

import com.homelyhaat.aiassist.config.AdminProperties;
import com.homelyhaat.aiassist.config.AiAssistAdminRateLimitProperties;
import com.homelyhaat.aiassist.config.AiAssistProperties;
import com.homelyhaat.aiassist.config.AiPricingProperties;
import com.homelyhaat.aiassist.config.CoreCommerceClientProperties;
import com.homelyhaat.aiassist.config.GeminiProperties;
import com.homelyhaat.aiassist.config.OpenAiProperties;
import com.homelyhaat.aiassist.config.ProviderRoutingProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        AiAssistProperties.class,
        AiPricingProperties.class,
        ProviderRoutingProperties.class,
        OpenAiProperties.class,
        GeminiProperties.class,
        CoreCommerceClientProperties.class,
        AdminProperties.class,
        AiAssistAdminRateLimitProperties.class
})
@ComponentScan(basePackages = { "com.homelyhaat.aiassist", "com.evxperio" })
public class AiAssistServiceApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        System.setProperty("user.timezone", "UTC");
        SpringApplication.run(AiAssistServiceApplication.class, args);
    }
}
