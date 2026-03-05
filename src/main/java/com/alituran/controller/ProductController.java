package com.alituran.controller;

import com.alituran.dto.SearchResponse;
import com.alituran.dto.SelectionRequest;
import com.alituran.dto.SelectionResponse;
import com.alituran.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProductController {


    private final ProductService productService;


    @PostMapping("/searchproduct")
    public ResponseEntity<SearchResponse> searchProduct(@RequestParam String title){
        return ResponseEntity.ok(productService.searchProduct(title));
    }

    @PostMapping("/selectproduct")
    public ResponseEntity<SelectionResponse> selectProduct(@RequestBody SelectionRequest request,
                                                           @AuthenticationPrincipal Jwt jwt){

        System.out.println("AGA İSTEK CONTROLLER'A GELDİ! İçeri girdik.");
        return ResponseEntity.ok(productService.selectProduct(request,jwt));
    }


}
