package com.demo.application.ui.view;

import org.junit.After;
import org.junit.Before;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import java.time.Duration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.junit4.SpringRunner;
import org.junit.runner.RunWith;

import com.demo.application.Application;
import com.vaadin.testbench.TestBenchTestCase;
import com.vaadin.testbench.elements.ButtonElement;
import com.vaadin.testbench.elements.ComboBoxElement;
import com.vaadin.testbench.elements.LabelElement;

/**
 * Base class for all browser-based E2E tests.
 *
 * Starts a real Spring Boot instance on port 8686 and drives Chrome headless
 * via Vaadin TestBench. Subclasses get:
 *
 *   - loginAs(username)  — opens the login popup, selects user, confirms
 *   - logout()           — clicks the toggle when logged in to log out
 *   - navigateTo(id)     — clicks a nav button by its setId() value
 *   - BASE_URL           — the root URL
 *
 * Seeded users (from MockDataGenerator):
 *   Admin / admin  (Role.ADMIN)
 *   Super / super  (Role.ADMIN)
 *   User0..User9   (Role.USER)
 *   Guest          (Role.GUEST)
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class, webEnvironment = WebEnvironment.DEFINED_PORT)
public abstract class AbstractE2ETest extends TestBenchTestCase {

    protected static final String BASE_URL = "http://localhost:8686";

    @Before
    public void setUpBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,900");
        setDriver(new ChromeDriver(options));
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        getDriver().get(BASE_URL);
    }

    @After
    public void tearDownBrowser() {
        if (getDriver() != null) {
            getDriver().quit();
        }
    }

    /**
     * Opens the login popup, selects {@code username} from the ComboBox,
     * and clicks Login.
     *
     * Locators: nav-login → nav-login-username → nav-popup-login
     */
    protected void loginAs(String username) {
        $(ButtonElement.class).id("nav-login").click();
        $(ComboBoxElement.class).id("nav-login-username").selectByText(username);
        $(ButtonElement.class).id("nav-popup-login").click();
    }

    /**
     * Logs out by clicking the toggle (which becomes a direct logout button
     * when the user is authenticated).
     *
     * Locator: nav-login (same button, different behaviour when logged in)
     */
    protected void logout() {
        $(ButtonElement.class).id("nav-login").click();
    }

    /**
     * Clicks a navigation button by its component ID.
     *
     * Known IDs: nav-hello, nav-products, nav-categories, nav-users, nav-about
     */
    protected void navigateTo(String navButtonId) {
        $(ButtonElement.class).id(navButtonId).click();
    }

    /**
     * Returns the current text of the user identity label (nav-user).
     */
    protected String getCurrentUserLabel() {
        return $(LabelElement.class).id("nav-user").getText();
    }

    /**
     * Returns true if an element with the given HTML id exists in the DOM.
     * Use this instead of $(Element.class).id(x).isDisplayed() when
     * Vaadin's setVisible(false) removes the element from the DOM entirely.
     */
    protected boolean elementExistsById(String id) {
        return !getDriver().findElements(By.id(id)).isEmpty();
    }
}
