package demo.wrappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.Duration;

public class Wrappers {
    public static void clickOnElement(WebDriver driver, By locator) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).click();
        Thread.sleep(2000);
    }

    public static void scraped(WebDriver driver, String year) throws InterruptedException {
        WebElement yearElement = driver.findElement(By.id(year));
        String yearText = yearElement.getText();

        clickOnElement(driver, By.id(year));

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//table[@class='table']")));

        ArrayList<HashMap<String, Object>> movieList = new ArrayList<>();

        List<WebElement> topMovies = driver.findElements(By.xpath("//tr[@class='film']"));
        int count = 1;
        for (WebElement topMovie : topMovies) {
            String titleName = topMovie.findElement(By.xpath("./td[@class='film-title']")).getText();
            String nomination = topMovie.findElement(By.xpath("./td[@class='film-nominations']")).getText();
            String awards = topMovie.findElement(By.xpath("./td[@class='film-awards']")).getText();
            boolean isWinner = (count == 1);

            long epoch = System.currentTimeMillis() / 1000;

            HashMap<String, Object> movieMap = new HashMap<>();
            movieMap.put("epochTime", epoch);
            movieMap.put("year", yearText);
            movieMap.put("movieName", titleName);
            movieMap.put("nomination", nomination);
            movieMap.put("awards", awards);
            movieMap.put("isWinner", isWinner);

            movieList.add(movieMap);

            count++;
        }

        for (HashMap<String, Object> movieData : movieList) {
            System.out.println("Epoch time " + movieData.get("epochTime") + ", Year " + movieData.get("year")
                    + ", MovieName " + movieData.get("movieName") + ", Nomination " + movieData.get("nomination")
                    + ", Awards " + movieData.get("awards") + ", Best Picture " + movieData.get("isWinner"));
        }

        try{
            ObjectMapper om = new ObjectMapper();
            String userDir = System.getProperty("user.dir");
            File jsonFile = new File(userDir+"/src/test/resources/"+year+"oscar-winner-data.json");
            om.writerWithDefaultPrettyPrinter().writeValue(jsonFile, movieList);
            System.out.println("JASON filepath " + jsonFile.getAbsolutePath());
            Assert.assertTrue(jsonFile.length()!=0);
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
