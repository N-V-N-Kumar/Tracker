import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.awt.Toolkit;
import java.util.Collections;
import java.util.Random;

public class BookMyShowTracker {

    private static final String MOVIE_URL = "https://in.bookmyshow.com/movies/chennai/jana-nayagan/buytickets/ET00430817/20260723";
    private static final String TARGET_DATE_ID = "20260726";

    public static void main(String[] args) {
        // --- CLEAN LOGGING ENGINE FILTERS ---
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);
        java.util.logging.Logger.getLogger("io.github.bonigarcia").setLevel(java.util.logging.Level.SEVERE);
        System.setProperty("webdriver.chrome.silentOutput", "true");

        WebDriverManager.chromedriver().setup();

        Random random = new Random();
        boolean trackingComplete = false;

        System.out.println("🛡️ Launching Computed CSS Cursor Validation Engine for ID: " + TARGET_DATE_ID);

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
                Thread.sleep(4000);

                String jsScript =
                        "var el = document.getElementById('" + TARGET_DATE_ID + "');" +
                                "if (!el) { return 'NOT_FOUND'; }" +
                                "var targetCursor = window.getComputedStyle(el).cursor || '';" +
                                "var parentCursor = '';" +
                                "if (el.parentElement) {" +
                                "    parentCursor = window.getComputedStyle(el.parentElement).cursor || '';" +
                                "}" +
                                "return 'target:' + targetCursor + ' | parent:' + parentCursor;";

                Object executionResult = js.executeScript(jsScript);

                if (executionResult == null || executionResult.toString().equals("NOT_FOUND")) {
                    System.out.println("⚠️ STATUS: Target layout ID \"" + TARGET_DATE_ID + "\" not found on screen template.");
                } else {
                    String cursorProfile = executionResult.toString().toLowerCase();
                    System.out.println("🔍 RUNTIME CURSOR ATTRIBUTE PROFILE -> " + cursorProfile);

                    if (cursorProfile.contains("not-allowed")) {
                        System.out.println("❌ STATUS: Date " + TARGET_DATE_ID + " is INACTIVE (Cursor is marked 'not-allowed').");
                    } else {
                        System.out.println("🚨 ALERT VERIFIED LIVE: Date " + TARGET_DATE_ID + " cursor is ALLOWED / POINTER! Booking is open.");
                        try {
                            js.executeScript("document.getElementById('" + TARGET_DATE_ID + "').click();");
                        } catch (Exception ignored) {}

                        trackingComplete = true;
                        triggerSystemBeepAlarm();
                        break;
                    }
                }

            } catch (InterruptedException e) {
                System.out.println("Tracking iteration process interrupted.");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Cursor Processing Module Catch: " + e.getMessage());
            } finally {
                if (driver != null) {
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

        System.out.println("🏁 Tracking session closed automatically. Goodbye!");
    }

    private static void triggerSystemBeepAlarm() {
        System.out.println("📣 VERIFIED SELECTION GATEWAY DETECTED! Sounding system alerts.");
        for (int i = 0; i < 3; i++) {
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
