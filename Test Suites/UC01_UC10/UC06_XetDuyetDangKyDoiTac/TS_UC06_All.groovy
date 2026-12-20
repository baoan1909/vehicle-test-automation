import com.kms.katalon.core.annotation.SetUp
import com.kms.katalon.core.annotation.SetupTestCase
import com.kms.katalon.core.annotation.TearDown
import com.kms.katalon.core.annotation.TearDownTestCase

/** Optional suite setup. Test cases prepare their own browser and data. */
@SetUp(skipped = true)
def setUp() {
}

/** Optional suite cleanup. Each test case performs its cleanup in finally. */
@TearDown(skipped = true)
def tearDown() {
}

/** Optional setup before each test case. */
@SetupTestCase(skipped = true)
def setUpTestCase() {
}

/** Optional cleanup after each test case. */
@TearDownTestCase(skipped = true)
def tearDownTestCase() {
}
