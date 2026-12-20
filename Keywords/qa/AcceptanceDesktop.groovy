package qa

import com.kms.katalon.core.testobject.ConditionType
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

class AcceptanceDesktop {
    static TestObject css(String name, String selector) {
        return element(name, 'css', selector)
    }

    static TestObject xpath(String name, String selector) {
        return element(name, 'xpath', selector)
    }

    private static TestObject element(String name, String attribute, String selector) {
        TestObject object = new TestObject(name)
        object.addProperty(attribute, ConditionType.EQUALS, selector)
        return object
    }

    static void waitForText(String value) {
        TestObject text = xpath(value, '//*[normalize-space(.)=' + Support.JSON.toJson(value) + ']')
        Support.check(WebUI.waitForElementVisible(text, Support.timeout()), 'Expected visible text: ' + value)
    }
    static String selectOption(String label) {
        return '//button[contains(concat(" ",normalize-space(@class)," ")," vm-select-menu-option ")][.//span[normalize-space(.)=' +
            Support.JSON.toJson(label) + ']]'
    }
    static Map priceAt(List rules, String localTime) {
        java.time.LocalTime point = java.time.LocalTime.parse(localTime)
        List<Map> matches = rules.findAll { rule ->
            if (!rule.isActive || !rule.timeFrom || !rule.timeTo) return false
            def from = java.time.LocalTime.parse(rule.timeFrom)
            def to = java.time.LocalTime.parse(rule.timeTo)
            return from < to ? point >= from && point < to : point >= from || point < to
        }.sort { it.priority }
        Support.check(matches, 'The QA lot needs a published visitor price for '+localTime)
        return matches.first()
    }

    static String checkoutFeeXPath(BigDecimal amount) {
        String digits = amount.toBigIntegerExact().toString()
        return '//span[normalize-space(.)="Phí cần thu"]/following-sibling::strong['+
            'translate(normalize-space(.),". ,₫'+(char)160+(char)8239+'","")="'+digits+'"]'
    }

}
