package qa

import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.OutputType
import org.openqa.selenium.WebDriver
import org.openqa.selenium.Keys
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration
import java.nio.file.Files

class Browser implements Closeable {
    WebDriver driver
    WebDriverWait wait
    Browser() {
        String configured = System.getenv('QA_CHROMEDRIVER') ?: Support.config().chromeDriver
        File localDriver = new File(Support.projectDir(), '.local/drivers/chromedriver.exe')
        if (!configured && localDriver.exists()) configured = localDriver.absolutePath
        if (configured) System.setProperty('webdriver.chrome.driver',configured)
        ChromeOptions options = new ChromeOptions()
        if (Support.config().headless != false) options.addArguments('--headless=new')
        options.addArguments('--window-size=1440,1000','--disable-notifications')
        driver = new ChromeDriver(options)
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45))
        wait = new WebDriverWait(driver,Duration.ofSeconds(Support.timeout()))
        if (!System.getProperty('qa.standalone')) {
            // Register the isolated driver so Katalon WebUI keywords can also reuse it.
            com.kms.katalon.core.webui.driver.DriverFactory.changeWebDriver(driver)
        }
    }
    void visit(String route) {
        try { driver.get(Support.web()+route) }
        catch (org.openqa.selenium.WebDriverException failure) {
            if (failure.message?.contains('ERR_CONNECTION_REFUSED'))
                throw new PreconditionMissing('Frontend local is not reachable; restart it and rerun this UI case. See ENV-002 in docs/FINDINGS.md.')
            throw failure
        }
        wait.until { ((JavascriptExecutor)driver).executeScript('return document.readyState') == 'complete' }
        Support.check(driver.windowHandles.size() <= 10, 'Browser tab limit of 10 was exceeded.')
    }
    def element(String selector) {
        wait.until { driver.findElements(By.cssSelector(selector)).find { it.displayed } }
    }
    void fill(String selector, Object value) {
        def input = element(selector)
        input.sendKeys(Keys.chord(Keys.CONTROL,'a'))
        input.sendKeys(value.toString())
    }
    void click(String selector) {
        def target = element(selector)
        wait.until { target.enabled }
        ((JavascriptExecutor)driver).executeScript('arguments[0].scrollIntoView({block:"center"})',target)
        target.click()
    }
    void text(String expected) {
        try { wait.until { driver.findElement(By.tagName('body')).text.contains(expected) } }
        catch (org.openqa.selenium.TimeoutException ignored) { Support.check(false,'Expected visible text was not found: '+expected) }
    }
    void path(String expected) {
        try { wait.until { new URI(driver.currentUrl).path == expected } }
        catch (org.openqa.selenium.TimeoutException ignored) { Support.check(false,'Expected application route '+expected+'; actual path '+new URI(driver.currentUrl).path) }
    }
    void login(String role) {
        visit('/login')
        Map account = Support.account(role)
        fill('#username',account.username)
        fill('#password',account.password)
        click('#kc-login')
        try {
            wait.until {
                String url = driver.currentUrl
                url.startsWith(Support.web()) && new URI(url).path != '/login' &&
                    ((JavascriptExecutor)driver).executeScript('return Object.keys(sessionStorage).some(k=>k.startsWith("oidc.user:"))')
            }
        } catch (org.openqa.selenium.TimeoutException ignored) { Support.check(false,'UI login did not return to an authenticated application page for role '+role) }
    }
    void screenshot(String id) {
        File directory = new File(Support.projectDir(), '.local/screenshots')
        directory.mkdirs()
        try {
            byte[] bytes = driver.getScreenshotAs(OutputType.BYTES)
            Files.write(new File(directory,id+'.png').toPath(),bytes)
        } catch (Exception ignored) { }
    }
    void close() {
        if (driver != null) {
            try {
                // Navigate away first so application/HMR sockets close gracefully before Chrome exits.
                try { driver.get('about:blank') } catch (Exception ignored) { }
                driver.quit()
            } finally { driver=null }
        }
    }
}
