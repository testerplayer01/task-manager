package com.example.taskmanager.config;

import org.openqa.selenium.chrome.ChromeOptions;
import com.codeborne.selenide.Configuration;

public class BrowserConfig {

        public static void setup() {
            ChromeOptions options = new ChromeOptions();

            options.setBinary(
                    "C:\\Users\\danik\\AppData\\Local\\Yandex\\YandexBrowser\\Application\\browser.exe"
            );

            Configuration.browser = "chrome";
            Configuration.browserCapabilities = options;
            Configuration.timeout = 10000;
        }
}
