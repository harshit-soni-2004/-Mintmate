package com.spendsense.assistant.config;

import com.spendsense.assistant.model.ModelGateway;
import com.spendsense.assistant.model.provider.GeminiModelGateway;
import com.spendsense.assistant.model.provider.MockModelGateway;
import java.time.Clock;
import com.spendsense.assistant.tool.date.NaturalLanguageDateResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AssistantModelConfig {

    @Bean
    public Clock assistantClock() {
        return Clock.system(NaturalLanguageDateResolver.IST_ZONE);
    }

    @Bean
    @Primary
    public ModelGateway primaryModelGateway(
            AssistantProperties properties,
            GeminiModelGateway geminiModelGateway,
            MockModelGateway mockModelGateway
    ) {
        if ("gemini".equalsIgnoreCase(properties.getProvider())) {
            return geminiModelGateway;
        }
        return mockModelGateway;
    }
}
