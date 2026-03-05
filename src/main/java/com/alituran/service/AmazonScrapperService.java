package com.alituran.service;

import com.alituran.dto.ProductDto;
import com.alituran.dto.SearchResponse;
import com.alituran.dto.SelectionResponse;
import com.alituran.enums.Platform;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AmazonScrapperService {


    private final WebDriver webDriver;

    public SearchResponse searchProduct(String title){

        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));

        webDriver.get("https://www.amazon.com.tr");

        clickBotButton();

        List<ProductDto> products = null;
        try {
            WebElement click = wait.until(ExpectedConditions.elementToBeClickable(By.id("twotabsearchtextbox")));
            click.click();

            click.sendKeys(title, Keys.ENTER);

            String pageSource = webDriver.getPageSource();

            Document document = Jsoup.parse(pageSource);

            Elements productCards = document.select(".puis-card-container");

            products = new ArrayList<>();

            int sayac =0;
            for (Element productCard : productCards) {
                if(sayac>3){
                    break;
                }
                String productName = productCard.select("h2").text();

                Element priceElem = productCard.selectFirst(".a-price-whole");
                String price = (priceElem != null) ? priceElem.text().toString().replaceAll("[^0-9,.]", "").replace(",", "")
                        : "Fiyat bulunamadı";


                String productLink = "https://www.amazon.com.tr" + productCard.select(".a-link-normal").attr("href");

                products.add(new ProductDto(null,productName,price,productLink, Platform.AMAZON, LocalDateTime.now()));
            }
        } catch (Exception e) {
            System.out.println("error");
        }

        return new  SearchResponse(null,products);
    }


    public SelectionResponse searchByUrl(String url){

        webDriver.get(url);
        clickBotButton();
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        String pageSource = webDriver.getPageSource();

        Document doc = Jsoup.parse(pageSource);

        String productName = doc.select(".a-size-large .product-title-word-break").text();

        String price = doc.select(".a-price-whole").first().text().replace(",","");

        return new SelectionResponse(null,productName,price,url);
    }


    private void clickBotButton(){
        List<WebElement> continueButtons = webDriver.findElements(By.cssSelector("button.a-button-text"));
        if (!continueButtons.isEmpty()) {
            continueButtons.get(0).click();
        }
    }

}
