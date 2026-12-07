# AI-Enhanced Selenium Regression Framework

Stage A: core framework + SauceDemo regression suite (Java 21, Selenium, TestNG, Maven).

## Run
    mvn clean test                                                  # full regression
    mvn test -DsuiteXmlFile=src/test/resources/testng-smoke.xml     # smoke only
    mvn test -Dheadless=true                                        # headless
    mvn test -Dchromedriver.path=C:/tools/chromedriver.exe          # admin-approved local driver

Logs: `logs/execution.log`
