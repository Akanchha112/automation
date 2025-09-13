package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepDefinitions", "hooks"},
        plugin = {"pretty",
                "html:target/cucumber-reports/html",
                "json:target/cucumber-reports/json/cucumber.json",
                "junit:target/cucumber-reports/xml/cucumber.xml"
        },
        monochrome = true
)

public class TestRunner {

}
