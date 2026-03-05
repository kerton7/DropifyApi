package com.alituran.service;

import com.alituran.dto.ProductDto;
import com.alituran.dto.SearchResponse;
import com.alituran.dto.SelectionRequest;
import com.alituran.dto.SelectionResponse;
import com.alituran.entity.Product;
import com.alituran.repository.ProductRepository;
import com.alituran.utils.RabbitMQConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class ProductService {


    private final HepsiburadaScrapperService hepsiburadaScrapperService;

    private final TrendyolScrapperService trendyolScrapperService;

    private final AmazonScrapperService amazonScrapperService;

    private final RedisService redisService;

    private final ProductRepository productRepository;

    private final UserService userService;

    private final RabbitTemplate rabbitTemplate;


    
    public SearchResponse searchProduct(String title){
        SearchResponse searchResponseHepsiburada = hepsiburadaScrapperService.searchProduct(title);
        SearchResponse searchResponseTrendyol = trendyolScrapperService.scrapeByTitle(title);
        SearchResponse searchResponseAmazon = amazonScrapperService.searchProduct(title);
        List<ProductDto> productDtoList = new ArrayList<>();
        for(ProductDto productDto : searchResponseHepsiburada.getProducts()){
            productDtoList.add(productDto);
        }
        for(ProductDto productDto : searchResponseTrendyol.getProducts()){
            productDtoList.add(productDto);
        }

        for(ProductDto productDto : searchResponseAmazon.getProducts()){
            productDtoList.add(productDto);
        }
        String requestID = UUID.randomUUID().toString();
        redisService.setValue(requestID,productDtoList,10, TimeUnit.MINUTES);
        return new SearchResponse(requestID,productDtoList);
    }

    public SelectionResponse selectProduct(SelectionRequest request, Jwt jwt){

        List<ProductDto> products = (List<ProductDto>) redisService.getValue(request.getRequestId());

        if(products==null||products.size()==0){
            throw new RuntimeException("Error");
        }

        ProductDto productDto = products.get(request.getIndex() + 1);

        System.out.println(productDto.getCurrentPrice());

        String formattedPrice = productDto.getCurrentPrice().replace(".", "").replace(",", ".");
        BigDecimal currentPrice = new BigDecimal(formattedPrice);

        var currentUser =  userService.getOrCreateUser(jwt);

       Product product = Product.builder().name(productDto.getName()).currentPrice(currentPrice)
               .createdAt(productDto.getCreatedAt()).
               platform(productDto.getPlatform()).secretUrl(productDto.getSecretUrl())
               .isActive(request.getIsActive()).targetPrice(request.getTargetPrice()).user(currentUser).build();

       productRepository.save(product);

        String description ="Product selection was successful.";

        return new SelectionResponse(description,productDto.getName(),productDto.getCurrentPrice(),productDto.getSecretUrl());

    }

    @Scheduled(fixedRate = 60000)
    public void checkProducts(){
        List<Product> productsReadyForCheck = productRepository.findProductsReadyForCheck();
        for(Product product : productsReadyForCheck){
            ProductDto productDto = ProductDto.builder().secretUrl(product.getSecretUrl()).name(product.getName())
                    .createdAt(product.getCreatedAt()).id(product.getId()).currentPrice(product.getCurrentPrice()
                            .toString()).platform(product.getPlatform()).build();
            rabbitTemplate.convertAndSend
                    (RabbitMQConstants.PRODUCT_EXCHANGE_NAME,RabbitMQConstants.ROUTING_KEY_PRODUCT,productDto);
        }
    }

}
