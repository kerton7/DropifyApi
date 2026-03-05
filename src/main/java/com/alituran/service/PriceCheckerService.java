package com.alituran.service;


import com.alituran.dto.ProductDto;
import com.alituran.dto.SelectionResponse;
import com.alituran.entity.Product;
import com.alituran.enums.Platform;
import com.alituran.repository.ProductRepository;
import com.alituran.utils.RabbitMQConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PriceCheckerService {


    private final TrendyolScrapperService trendyolScrapperService;

    private final HepsiburadaScrapperService hepsiburadaScrapperService;

    private final EmailService emailService;

    private final ProductRepository productRepository;
    private final AmazonScrapperService amazonScrapperService;


    @Transactional
    @RabbitListener(queues = RabbitMQConstants.PRODUCT_QUEUE_NAME)
    public void checkPrice(ProductDto productDto) {

        Product product = productRepository.findById(productDto.getId()).orElseThrow();

        if (product.getPlatform().equals(Platform.TRENDYOL)) {
            SelectionResponse selectionResponse = trendyolScrapperService.searchByUrl(product.getSecretUrl());
            if(selectionResponse.getPrice().trim().isEmpty() || selectionResponse.getPrice()==null){
                System.out.println("error");
                return;
            }
            String str =  selectionResponse.getPrice();
            str =str.replaceAll("[^0-9,.]", "");
            str = str.replace(",",".");

            BigDecimal newPrice = new BigDecimal(str);
            if (newPrice.compareTo(product.getCurrentPrice()) < 0) {
                emailService.sendPriceDropAlert(product.getUser().getEmail(), product.getName(),
                        product.getCurrentPrice(),newPrice,product.getSecretUrl());
            }
        }

        if(product.getPlatform().equals(Platform.HEPSIBURADA)){
            SelectionResponse selectionResponse = hepsiburadaScrapperService.searchByUrl(product.getSecretUrl());
            String str =  selectionResponse.getPrice().replaceAll("[^\\d.,]", "");
            String strFinal = str.replace(".", "").replace(",", ".");
            /*str =str.replaceAll("[^0-9,.]", "");
            str = str.replace(",",".");*/
            System.out.println(selectionResponse.getPrice());

            System.out.println(strFinal);
            System.out.println(product.getCurrentPrice());

            BigDecimal newPrice = new BigDecimal(strFinal);

            if (newPrice.compareTo(product.getCurrentPrice()) < 0) {
                emailService.sendPriceDropAlert(product.getUser().getEmail(), product.getName(),
                        product.getCurrentPrice(),newPrice,product.getSecretUrl());
            }
        }

        if(product.getPlatform().equals(Platform.AMAZON)){
                SelectionResponse selectionResponse = amazonScrapperService.searchByUrl(product.getSecretUrl());
                BigDecimal newPrice = new BigDecimal(selectionResponse.getPrice().replace(",", "."));
                if (newPrice.compareTo(product.getCurrentPrice()) < 0) {
                    emailService.sendPriceDropAlert(product.getUser().getEmail(), product.getName(),
                            product.getCurrentPrice(),newPrice,product.getSecretUrl());
                }

        }

    }


}
