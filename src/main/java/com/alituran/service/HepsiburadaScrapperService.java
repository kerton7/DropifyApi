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
import org.openqa.selenium.WebDriver;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class HepsiburadaScrapperService {

    private final WebDriver webDriver;



    public SearchResponse searchProduct(String title){

        webDriver.get("https://www.hepsiburada.com/ara?q="+title);

        String pageSource = webDriver.getPageSource();

        Document document = Jsoup.parse(pageSource);

        Elements productCards = document.select(".productCard-module_productCardRoot__Yf7qs");

        List<ProductDto> products = new ArrayList<>();

        int sayac=0;
        for(Element productCard : productCards){
            if(sayac>3){
                break;
            }
            Element linkElement = productCard.select("a").first();
            String url = "https://www.hepsiburada.com" + linkElement.attr("href");
            String productName = linkElement.attr("title");
            String price = productCard.select(".price-module_finalPrice__LtjvY").text();
            String priceFinal = price.toString().replaceAll("[^0-9,.]", "").replace(".", "").replace(",", ".");
            ProductDto productDto = new ProductDto(null,productName,priceFinal,url, Platform.HEPSIBURADA, LocalDateTime.now());
            products.add(productDto);
            sayac++;
        }
        return new SearchResponse(null,products);
    }


    public SelectionResponse searchByUrl(String searchUrl){
        webDriver.get(searchUrl);
        String pageSource = webDriver.getPageSource();
        Document doc = Jsoup.parse(pageSource);
        String newPrice = doc.select("[data-test-id='default-price']").text();
        String productName = doc.select("[data-test-id='title-area']").text();
        return new SelectionResponse(null,productName,newPrice,searchUrl);
    }
}
