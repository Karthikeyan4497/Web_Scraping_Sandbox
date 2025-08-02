package demo;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in
     * instructions
     */

    /*
     * Do not change the provided methods unless necessary, they will help in
     * automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @Test(enabled = true)
    public void testCase01() throws InterruptedException {
        System.out.println("TestCase01 Started");

        driver.get("https://www.scrapethissite.com/pages/");
        Wrappers.clickOnElement(driver, By.xpath("//a[@href='/pages/forms/']"));
        ArrayList<HashMap<String, Object>> dataList = new ArrayList<>();
        Wrappers.clickOnElement(driver, By.xpath("//a[@aria-label='Next']"));
        for (int page = 1; page < 4; page++) {
            List<WebElement> allRows = driver.findElements(By.xpath("//tr[@class='team']"));
            for (WebElement row : allRows) {
                String teamName = row.findElement(By.xpath("./td[@class='name']")).getText();
                int year = Integer.parseInt(row.findElement(By.xpath("./td[@class='year']")).getText());
                double percentage = Double
                        .parseDouble(row.findElement(By.xpath("./td[contains(@class,'pct')]")).getText());
                long epoch = System.currentTimeMillis() / 1000;
                if (percentage < 0.4) {
                    HashMap<String, Object> testData1 = new HashMap<>();
                    testData1.put("epoch", epoch);
                    testData1.put("teamName", teamName);
                    testData1.put("year", year);
                    testData1.put("percentage", percentage);

                    dataList.add(testData1);
                }
            }

            if (page < 4) {
                Wrappers.clickOnElement(driver, By.xpath("//a[@aria-label='Next']"));
            }
        }

        for (HashMap<String, Object> datas : dataList) {
            System.out.println("Epoch Time of Scrape " + datas.get("epoch") + ", Team Name " + datas.get("teamName")
                    + ", Year " + datas.get("year") + ", win% " + datas.get("percentage"));
        }

        ObjectMapper op = new ObjectMapper();
        try{
            String userDir = System.getProperty("user.dir");
            File jsonFile = new File(userDir+"/src/test/resources/hockey-team-data.json");
            op.writerWithDefaultPrettyPrinter().writeValue(jsonFile, dataList);
            System.out.println("JSON data " + jsonFile.getAbsolutePath());
            Assert.assertTrue(jsonFile.length()!=0);
        }catch(Exception e){
            e.printStackTrace();
        }

        System.out.println("TestCase01 Ended");
    }

    @Test(enabled = true)
    public void testCase02() throws InterruptedException{
        System.out.println("TestCase02 Started");

        driver.get("https://www.scrapethissite.com/pages/");
        Wrappers.clickOnElement(driver, By.partialLinkText("Oscar Winning Films"));
        
        Wrappers.scraped(driver, "2015");
        Wrappers.scraped(driver, "2014");
        Wrappers.scraped(driver, "2013");
        Wrappers.scraped(driver, "2012");
        Wrappers.scraped(driver, "2011");
        Wrappers.scraped(driver, "2010");

    }


    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }
}