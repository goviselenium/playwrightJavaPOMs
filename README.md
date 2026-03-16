# Playwright Java Automation Framework

A robust, production-grade test automation framework built with **Playwright**, **Java 11**, **TestNG**, **Extent Reports**, and **Maven** using the **Page Object Model (POM)** pattern.

---

## 📁 Project Structure

```
playwright-automation/
├── pom.xml
├── run.sh                          ← Linux/Mac runner
├── run.bat                         ← Windows runner
│
├── src/
│   ├── main/
│   │   ├── java/com/framework/
│   │   │   ├── base/
│   │   │   │   ├── BasePage.java          ← All page objects extend this
│   │   │   │   ├── BaseTest.java          ← All test classes extend this
│   │   │   │   ├── BrowserFactory.java    ← Browser/context creation
│   │   │   │   └── PlaywrightManager.java ← ThreadLocal Playwright resources
│   │   │   ├── config/
│   │   │   │   ├── ConfigManager.java     ← Singleton config loader
│   │   │   │   └── EnvironmentConfig.java ← POJO for JSON config
│   │   │   ├── pages/
│   │   │   │   ├── LoginPage.java
│   │   │   │   └── DashboardPage.java
│   │   │   ├── listeners/
│   │   │   │   ├── RetryAnalyzer.java     ← Auto-retry on failure
│   │   │   │   └── TestNGListener.java    ← Suite/test lifecycle events
│   │   │   ├── reports/
│   │   │   │   └── ExtentReportManager.java
│   │   │   └── utils/
│   │   │       ├── ScreenshotUtil.java    ← Full-page screenshots
│   │   │       ├── VideoUtil.java         ← Video path resolution
│   │   │       ├── VisibilityValidator.java ← Element visibility toolkit
│   │   │       └── WaitUtil.java          ← Custom wait strategies
│   │   └── resources/
│   │       ├── config/
│   │       │   ├── qa.json               ← QA environment config
│   │       │   └── staging.json          ← Staging environment config
│   │       ├── extent-config/
│   │       │   └── extent-config.xml
│   │       └── logback.xml               ← Logging configuration
│   │
│   └── test/
│       ├── java/com/framework/tests/
│       │   ├── LoginTest.java            ← Login + auth test suite
│       │   └── VisibilityTest.java       ← Dedicated visibility tests
│       └── resources/
│           ├── testng-qa.xml
│           └── testng-staging.xml
│
├── screenshots/                    ← Auto-generated
├── videos/                         ← Auto-generated
├── logs/                           ← Auto-generated
└── test-output/extent-reports/     ← Auto-generated HTML report
```

---

## 🚀 Prerequisites

| Tool        | Version  |
|-------------|----------|
| Java        | 11+      |
| Maven       | 3.8+     |
| (Optional) Chrome / Firefox already installed |          |

Playwright downloads its own browser binaries automatically on first run.

---

## ⚡ Running Tests

### Option 1 — Shell script (recommended)

```bash
# Make executable (first time)
chmod +x run.sh

# QA  (default browser: chromium, headed)
./run.sh qa

# Staging
./run.sh staging

# Staging with Firefox, headless, 3 retries, 4 threads
./run.sh staging firefox true 3 4
```

### Option 2 — Windows Batch

```cmd
run.bat qa
run.bat staging firefox true 3
```

### Option 3 — Maven directly

```bash
# QA — chromium, headed
mvn test -Pqa -Denv=qa -Dbrowser=chromium -Dheadless=false

# Staging — firefox, headless, 3 retries
mvn test -Pstaging -Denv=staging -Dbrowser=firefox -Dheadless=true -DretryCount=3

# Run only smoke tests on QA
mvn test -Pqa -Denv=qa -Dgroups=smoke

# Run only visibility tests
mvn test -Pqa -Denv=qa -Dgroups=visibility
```

---

## ⚙️ CLI Parameters

| Parameter      | Default    | Description                                   |
|----------------|------------|-----------------------------------------------|
| `-Denv`        | `qa`       | Environment: `qa` or `staging`                |
| `-Dbrowser`    | `chromium` | Browser: `chromium`, `firefox`, `webkit`      |
| `-Dheadless`   | `false`    | Run headless: `true` or `false`               |
| `-DretryCount` | `2`        | Retry failed tests N times                    |
| `-DthreadCount`| `2`        | Parallel thread count                         |

---

## 🌍 Environment Configuration

Edit `src/main/resources/config/qa.json` or `staging.json`:

```json
{
  "environment": "QA",
  "baseUrl": "https://your-app.com",
  "username": "your_user@example.com",
  "password": "your_password",
  "defaultTimeout": 30000,
  "navigationTimeout": 60000
}
```

---

## 🔑 Key Features

### ✅ Dual Environment Support
- Config driven — JSON files per environment
- Switch via Maven profile (`-Pqa` / `-Pstaging`) or `-Denv=`

### ✅ Extent Reports (v5 Dark Theme)
- One time-stamped HTML report per run: `test-output/extent-reports/<timestamp>/`
- Embedded screenshots on failure (base64 inline)
- Video link attached on failure
- System info (env, browser, URL, OS) in header

### ✅ Screenshots
- Automatic full-page screenshot on test failure
- Embedded in Extent Report as base64
- Saved to disk: `screenshots/`

### ✅ Video Recording
- Every test context records video automatically
- Saved to `videos/<thread-name>/`
- Path linked in Extent Report on failure

### ✅ Logging (Logback)
- Coloured console output
- Rolling file logs: `logs/automation.log`
- Per-run log: `logs/test-run.log`

### ✅ Retry on Failure
- `RetryAnalyzer` applied globally to all tests
- Duplicate retried results cleaned from TestNG report
- Configurable: `-DretryCount=2`

### ✅ Visibility Testing
- `VisibilityValidator` — bulk element checks with pass/fail report
- CSS computed style checks (`display`, `visibility`, `opacity`)
- Viewport/in-view detection via JavaScript
- Element enabled state checks
- Dynamic visibility (wait for element to hide)

### ✅ Smart Waits
- `waitForVisible` / `waitForHidden` / `waitForAttached`
- `waitForPageLoad` / `waitForNetworkIdle`
- Custom polling: `WaitUtil.waitUntil(condition, description)`
- Request / response waits for API synchronisation

### ✅ Thread Safety
- `PlaywrightManager` uses `ThreadLocal` — safe for parallel test execution
- `ExtentReportManager` uses `ThreadLocal<ExtentTest>` per thread

---

## 🔧 Adding a New Page Object

```java
public class MyPage extends BasePage {
    private static final String MY_ELEMENT = "[data-testid='my-element']";

    public MyPage doSomething() {
        ExtentReportManager.logStep("Doing something");
        click(MY_ELEMENT);
        return this;
    }

    public void assertMyElement() {
        assertVisible(MY_ELEMENT, "My Element");
    }
}
```

## 🧪 Adding a New Test

```java
public class MyTest extends BaseTest {

    @Test(description = "My test", groups = {"smoke"})
    public void myTestMethod() {
        ExtentReportManager.logStep("Starting my test");
        new MyPage()
            .open(config.getBaseUrl() + "/my-page")
            .doSomething()
            .assertMyElement();
    }
}
```

---

## 📊 Reports Location

| Artifact          | Location                              |
|-------------------|---------------------------------------|
| HTML Report       | `test-output/extent-reports/<ts>/`    |
| Screenshots       | `screenshots/`                        |
| Videos            | `videos/<thread>/`                    |
| Logs              | `logs/`                               |

---

## 🏷️ Test Groups

| Group        | Description                    |
|--------------|--------------------------------|
| `smoke`      | Quick sanity checks            |
| `regression` | Full regression suite          |
| `visibility` | UI element visibility tests    |
| `negative`   | Negative / invalid input tests |

Run a specific group:
```bash
mvn test -Pqa -Denv=qa -Dgroups=smoke
```
