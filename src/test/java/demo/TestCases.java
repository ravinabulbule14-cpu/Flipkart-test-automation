package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.openqa.selenium.WebElement;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    @Test
    public void testCase01() throws InterruptedException {

        System.out.println("Start | testCase01");
        driver.get("https://www.flipkart.com");
         // Create wrapper object
         Wrappers wrappers = new Wrappers(driver);
         
        // close login popup
        By closePopup = By.xpath("//span[contains(@class,'b3wTlE')]");
        wrappers.waitForElement(closePopup);
        wrappers.clickElement(closePopup);
        
        // Search Washing Machine
        wrappers.enterText(By.name("q"),"Washing Machine");
        wrappers.clickElement(By.xpath("//button[@type='submit']"));

        Thread.sleep(3000);

        // Click Popularity
        wrappers.clickElement(By.xpath("//div[text()='Popularity']"));

        Thread.sleep(3000);

        // Get all ratings
        List<WebElement> ratings = driver.findElements(By.xpath("//div[@class='MKiFS6']"));

        int count = 0;

        for (WebElement rating : ratings) {

            double rate = Double.parseDouble(rating.getText());

            if (rate >= 4.0) {
                count++;}}
     System.out.println("Items with rating <= 4 stars: " + count);
     System.out.println("End | testCase01");
    }

    @Test
    public void testCase02() throws InterruptedException {

        System.out.println("Start | testCase02");
        driver.get("https://www.flipkart.com");
         // Create wrapper object
         Wrappers wrappers = new Wrappers(driver);

         // close login popup if appear
        try {
            By closePopup = By.xpath("//span[contains(@class,'b3wTlE')]");
            wrappers.waitForElement(closePopup);
            wrappers.clickElement(closePopup);
            } catch (Exception e) {
           System.out.println("Popup not displayed");}
        
        // Search for iPhone
        wrappers.enterText(By.name("q"),"iPhone");
        wrappers.clickElement(By.xpath("//button[@type='submit']"));
        Thread.sleep(3000);

        // collect all discounts
        List<WebElement> discounts = driver.findElements(By.xpath("//div[@class='HQe8jr']"));
        for (WebElement discountElement : discounts) {

        String discountText = discountElement.getText();   // "18% off"

        int discount = Integer.parseInt(discountText.replaceAll("[^0-9]", ""));

        if (discount > 6) {

            // go to parent product
            WebElement product = discountElement.findElement(
                    By.xpath("./ancestor::div[contains(@class,'jIjQ8S')]"));

            // get title inside that product
            String title = product.findElement(By.xpath(".//div[@class='RG5Slk']")).getText();

            System.out.println(title + " --- Discount: " + discount + "%");}}


         System.out.println("End | testCase02");
        }


    @Test
    public void testCase03() throws InterruptedException {

        System.out.println("Start | testCase03");
         driver.get("https://www.flipkart.com");
         // Create wrapper object
         Wrappers wrappers = new Wrappers(driver);
         
          // close login popup if appear
        try {
            By closePopup = By.xpath("//span[contains(@class,'b3wTlE')]");
            wrappers.waitForElement(closePopup);
            wrappers.clickElement(closePopup);
            } catch (Exception e) {
           System.out.println("Popup not displayed");}
        
        // Search for Coffee Mug
        wrappers.enterText(By.name("q"),"Coffee Mug");
        wrappers.clickElement(By.xpath("//button[@type='submit']"));
        Thread.sleep(3000);

        // Click 4★ & above filter
       wrappers.clickElement(By.xpath("//div[contains(text(),'4') and contains(text(),'above')]"));
       Thread.sleep(3000);

       // Collect all products 
       List<WebElement> products=driver.findElements(By.xpath("//div[contains(@class,'RGLWAk')]"));

       // Map to store reviews and product element
    Map<Integer, WebElement> reviewMap = new HashMap<>();

    for (WebElement product : products) {
     try {
        String reviewText=product.findElement(By.xpath(".//span[contains(@class,'PvbNMB')]")).getText();
        int reviews = Integer.parseInt(reviewText.replaceAll("[^0-9]", ""));
        reviewMap.put(reviews, product);
         } catch (Exception e) {
            System.out.println("Exception occured"+ e.getMessage());
        }
    }
    
     // Sort reviews in descending order
    List<Integer> sortedReviews = new ArrayList<>(reviewMap.keySet());
    Collections.sort(sortedReviews, Collections.reverseOrder());

    int count = 0;

    for (Integer review : sortedReviews) {

        WebElement product = reviewMap.get(review);

        String title = product
                .findElement(By.xpath(".//a[@class='pIpigb']"))
                .getText();

        String imageURL = product
                .findElement(By.xpath("//div[contains(@class,'RGLWAk')]//img[@class='UCc1lI']"))
                .getAttribute("src");

        System.out.println("Title: " + title);
        System.out.println("Image URL: " + imageURL);
        System.out.println("Reviews: " + review);
        System.out.println("----------------------");

        count++;

        if (count == 5)
            break;
    }


         System.out.println("End | testCase03");
        }
    
    @BeforeTest
    public void startBrowser()
    {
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

    @AfterTest
    public void endTest()
    {
        driver.close();
        //driver.quit();

    }
}