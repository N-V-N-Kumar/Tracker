import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.awt.Toolkit;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;

public class TheatreTracker {
    Scanner scanner = new Scanner(System.in);
      final String MOVIE_URL = scanner.next();
    // CONFIGURATION BASED ON YOUR DOM SCREENSHOT
      final String TARGET_DAY_NUMBER = scanner.next(); // The numeric date to track (sc-h5edv-2 span)

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        final String MOVIE_URL = scanner.next();
        // CONFIGURATION BASED ON YOUR DOM SCREENSHOT
        final String TARGET_DAY_NUMBER = scanner.next(); // The numeric date to track (sc-h5edv-2 span)

        // Clear unnecessary verbose web alerts from printing to terminal
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("io.github.bonigarcia").setLevel(java.util.logging.Level.SEVERE);
        System.setProperty("webdriver.chrome.silentOutput", "true");

        WebDriverManager.chromedriver().setup();

        Random random = new Random();
        boolean trackingComplete = false;

        System.out.println("🛡️ Monitoring BookMyShow Layout via Tabindex & Span Node Tracking for Day: " + TARGET_DAY_NUMBER);

        while (!trackingComplete) {
            WebDriver driver = null;
            try {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                options.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36");
                options.addArguments("--disable-blink-features=AutomationControlled");
                options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-automation"));

                driver = new ChromeDriver(options);
                JavascriptExecutor js = (JavascriptExecutor) driver;

                driver.get(MOVIE_URL);
                Thread.sleep(4500); // Wait for structural components to finish painting on screen

                // JAVASCRIPT INJECTION: Targets the precise span class and tracks parent tabindex state
                String jsScript =
                        "var spans = document.querySelectorAll('span[class*=\"sc-h5edv-2\"]');" +
                                "var targetParentDiv = null;" +
                                "for (var i = 0; i < spans.length; i++) {" +
                                "    if (spans[i].innerText.trim() === '" + TARGET_DAY_NUMBER + "') {" +
                                "        targetParentDiv = spans[i].closest('div[role=\"button\"]');" +
                                "        break;" +
                                "    }" +
                                "}" +
                                "if (!targetParentDiv) { return 'NOT_FOUND'; }" +

                                // Pull runtime property attributes
                                "var tabIndexValue = targetParentDiv.getAttribute('tabindex') || '-1';" +
                                "var ariaDisabledValue = targetParentDiv.getAttribute('aria-disabled') || 'false';" +
                                "return 'tabindex:' + tabIndexValue + ' | aria:' + ariaDisabledValue;";

                Object executionResult = js.executeScript(jsScript);

                if (executionResult == null || executionResult.toString().equals("NOT_FOUND")) {
                    System.out.println("⚠️ STATUS: Day element \"" + TARGET_DAY_NUMBER + "\" with target span class was not found on screen layout.");
                } else {
                    String structuralProfile = executionResult.toString().toLowerCase();
                    System.out.println("🔍 STRUCTURAL STATE VALUE -> " + structuralProfile);

                    // If tabindex is -1 or aria-disabled is true, booking access remains blocked
                    if (structuralProfile.contains("tabindex:-1") || structuralProfile.contains("aria:true")) {
                        System.out.println("❌ STATUS: Date " + TARGET_DAY_NUMBER + " is INACTIVE (Element has tabindex=-1).");
                    } else {
                        // When tickets open, tabindex switches to 0, granting layout focus permissions
                        System.out.println("🚨 ALERT VERIFIED LIVE: Date " + TARGET_DAY_NUMBER + " is AVAILABLE! Tabindex has shifted to 0.");

                        // Execute an automated background click to load the active schedule map view
                        try {
                            js.executeScript(
                                    "var spans = document.querySelectorAll('span[class*=\"sc-h5edv-2\"]');" +
                                            "for (var i = 0; i < spans.length; i++) {" +
                                            "    if (spans[i].innerText.trim() === '" + TARGET_DAY_NUMBER + "') {" +
                                            "        var btn = spans[i].closest('div[role=\"button\"]');" +
                                            "        if (btn) btn.click();" +
                                            "        break;" +
                                            "    }" +
                                            "}"
                            );
                        } catch (Exception ignored) {}

                        trackingComplete = true;
                        triggerSystemBeepAlarm();
                        break;
                    }
                }

            } catch (InterruptedException e) {
                System.out.println("Tracking execution thread interrupted framework layer.");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Processing Engine Iteration Exception: " + e.getMessage());
            } finally {
                // Instantly clean up driver processes if tracking loop hasn't triggered success gates
                if (driver != null && !trackingComplete) {
                    driver.quit();
                    System.out.println("🔌 Session safely recycled.");
                }
            }

            if (!trackingComplete) {
                int dynamicDelay = 12000 + random.nextInt(6000);
                System.out.println("Poller resting for " + (dynamicDelay / 1000) + " seconds...\n");
                try {
                    Thread.sleep(dynamicDelay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Triggers the system sound buzzer exactly 3 times with 1-second gaps and exits.
     */
    private static void triggerSystemBeepAlarm() {
        System.out.println("📣 VERIFIED BOOKING GATEWAY DETECTED! Sounding system alerts.");
        for (int i = 0; i < 30; i++) {
            Toolkit.getDefaultToolkit().beep();
            if (i < 2) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
