package com.repolens.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

// Application configuration settings
@Configuration
public class AppConfig {

    @Value("${repolens.ai-explanations.enabled:false}")
    private boolean aiExplanationsEnabled;

    public boolean isAiExplanationsEnabled() {
        return aiExplanationsEnabled;
    }

    public void setAiExplanationsEnabled(boolean aiExplanationsEnabled) {
        this.aiExplanationsEnabled = aiExplanationsEnabled;
    }
}
