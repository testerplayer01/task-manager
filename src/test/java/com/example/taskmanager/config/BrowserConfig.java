
package com.example.taskmanager.config;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.chrome.ChromeOptions;

public class BrowserConfig {

    public static void setup() {
        ChromeOptions options = new ChromeOptions();

        String browserBinary = System.getenv("BROWSER_BINARY");

        if (browserBinary != null && !browserBinary.isBlank()) {
            options.setBinary(browserBinary);
        }

        boolean isCI = Boolean.parseBoolean(
                System.getenv().getOrDefault("CI", "false")
        );

        if (isCI) {
            options.addArguments(
                    "--headless=new",
                    "--no-sandbox",
                    "--disable-dev-shm-usage",
                    "--window-size=1920,1080"
            );
        }

        Configuration.browser = "chrome";
        Configuration.browserCapabilities = options;
        Configuration.timeout = 10000;
    }
}
