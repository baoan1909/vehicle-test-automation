package qa
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

class UiScenarios {
    static void dismissGuide(Browser browser) {
        def skip=browser.driver.findElements(By.cssSelector('button')).find { it.displayed && it.enabled && it.text.trim()=='Bỏ qua' }
        if(skip) skip.click()
    }
    static void run(Map spec,Browser browser,Fixtures fixtures) {
        Map context=[unique:Support.unique(),uuid:Support.nonexistent()]
        Map qaSubscription=[:]
        if(spec.requiresActiveFixture==true) {
            try { qaSubscription=UseCaseScenarios.activeOwnedSubscription() }
            catch(Throwable failure) { throw new PreconditionMissing('ACTIVE QA subscription is unavailable for this UI scenario: '+Support.redact(failure.message ?: failure.class.simpleName)) }
        }
        if(spec.role!='anonymous') browser.login(spec.role.toString())
        String route=Support.expand(spec.route,context)
        browser.visit(route)
        try {
            def skip=new WebDriverWait(browser.driver,Duration.ofSeconds(2)).until {
                browser.driver.findElements(By.cssSelector('button')).find { it.displayed && it.enabled && it.text.trim()=='Bỏ qua' }
            }
            skip.click()
        } catch(org.openqa.selenium.TimeoutException ignored) { }
        if(spec.expectDenied==true) {
            String protectedPath=new URI(Support.web()+route).path
            browser.wait.until {
                new URI(browser.driver.currentUrl).path!=protectedPath ||
                    browser.driver.findElement(By.tagName('body')).text.contains('Chưa có quyền truy cập')
            }
            (spec.deniedSelectors ?: []).each { selector ->
                Support.check(browser.driver.findElements(By.cssSelector(selector.toString())).findAll { it.displayed }.isEmpty(),'Protected management controls must not be exposed to this role.')
            }
            return
        }
        if(spec.expectedPath) browser.path(Support.expand(spec.expectedPath,context))
        else browser.path(new URI(Support.web()+route).path)
        (spec.texts ?: []).each { browser.text(it.toString()) }
        (spec.selectors ?: []).each { browser.element(it.toString()) }
        (spec.actions ?: []).each { Map action ->
            dismissGuide(browser)
            String selector=action.selector?.toString()
            Object value=Support.expand(action.value,context)
            switch(action.op) {
                case 'fill':browser.fill(selector,value);break
                case 'click':browser.click(selector);break
                case 'openQaSubscriptionActions':
                    String plate=qaSubscription.vehicle.data.licensePlate.toString().replaceAll('[^A-Za-z0-9]','').toUpperCase(Locale.ROOT)
                    def article=browser.wait.until {
                        browser.driver.findElements(By.cssSelector('article[aria-label^="Xem chi tiết vé "]')).find {
                            it.displayed && it.text.replaceAll('[^A-Za-z0-9]','').toUpperCase(Locale.ROOT).contains(plate)
                        }
                    }
                    article.click()
                    def ticket=browser.element('article[aria-label="Thông tin vé tháng"]')
                    def summary=ticket.findElement(By.cssSelector('details > summary'))
                    ((JavascriptExecutor)browser.driver).executeScript('arguments[0].scrollIntoView({block:"center"})',summary)
                    summary.click();break
                case 'text':browser.text(value.toString());break
                case 'clickText':
                    String target=action.value.toString()
                    def element=browser.wait.until {
                        browser.driver.findElements(By.cssSelector(action.css ?: 'button,a,[role=tab]')).find {
                            it.displayed && it.enabled && it.text.trim()==target
                        }
                    }
                    ((JavascriptExecutor)browser.driver).executeScript('arguments[0].scrollIntoView({block:"center"})',element)
                    element.click();break
                case 'nativeInvalid':
                    boolean valid=((JavascriptExecutor)browser.driver).executeScript('return arguments[0].checkValidity()',browser.element(selector))
                    Support.check(!valid,'Required/invalid input must fail browser form validity: '+selector);break
                case 'notPresent':
                    Support.check(browser.driver.findElements(By.cssSelector(selector)).findAll { it.displayed }.isEmpty(),'Unauthorized control is visible: '+selector);break
                case 'path':browser.path(value.toString());break
                default: throw new IllegalArgumentException('Unsupported UI action '+action.op)
            }
        }
        if(spec.searchSelector) {
            browser.fill(spec.searchSelector.toString(),'qa_no_results_'+context.unique)
            browser.text(spec.emptyText.toString())
        }
        (spec.finalTexts ?: []).each { browser.text(it.toString()) }
        (spec.finalSelectors ?: []).each { browser.element(it.toString()) }
    }
}
