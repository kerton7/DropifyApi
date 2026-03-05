package com.alituran.service;


import com.alituran.dto.ProductDto;
import com.alituran.dto.SearchResponse;
import com.alituran.dto.SelectionRequest;
import com.alituran.dto.SelectionResponse;
import com.alituran.enums.Platform;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class TrendyolScrapperService {


    private final WebDriver webDriver;


    public SearchResponse scrapeByTitle(String title) {
        WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));
        webDriver.get("https://www.trendyol.com/sr?q="+title);
        String pageSource = webDriver.getPageSource();

        Document doc = Jsoup.parse(pageSource);

        Elements select = doc.select(".product-card");
        List<ProductDto> productDtoList = new ArrayList<>();

        int sayac =0;
        for (Element element : select) {
            if(sayac>3){
                break;
            }
            ProductDto productDto = new ProductDto();
          String url = "https://www.trendyol.com"+ element.attr("href");
          productDto.setName(element.select(".product-name").text());
          StringBuilder text = new StringBuilder();
          if(sayac%2==0) {
              text.append(element.select("[data-testid='price-value']").text());
          }
          else{
               text.append(element.select("[data-testid='price-section']").text());
          }
            String sadeceSayi = text.toString().replaceAll("[^0-9,.]", "");
            productDto.setCurrentPrice(sadeceSayi);
            productDto.setSecretUrl(url);
            productDto.setPlatform(Platform.TRENDYOL);
            productDto.setCreatedAt(LocalDateTime.now());
            productDtoList.add(productDto);
            sayac++;
        }
        return new SearchResponse(null,productDtoList);

    }


    public SelectionResponse searchByUrl(String searchUrl) {
        try {
            WebDriverWait wait = new WebDriverWait(webDriver, Duration.ofSeconds(10));
            webDriver.get(searchUrl);
            WebElement webElement = wait.until(ExpectedConditions.
                    elementToBeClickable(By.cssSelector("button.onboarding__default-renderer-primary-button")));
            webElement.click();
        } catch (StaleElementReferenceException e) {
            System.out.println("Error stalelementexception");
        }
        catch (TimeoutException ex){
            System.out.println("error timeoutexeption");
        }
        catch (ElementClickInterceptedException ex){
            System.out.println("error elementclickinterceptedexception");
        }

        String pageSource = webDriver.getPageSource();
        Document doc = Jsoup.parse(pageSource);
        String newPrice = doc.select(".price-container").text();

        String productName = doc.select("[data-testid='product-title']").text();

        System.out.println(newPrice);
        System.out.println(productName);


        return new SelectionResponse(null,productName,newPrice,searchUrl);


    }




}
