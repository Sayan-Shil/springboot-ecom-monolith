package com.app.ecom.controller;

import com.app.ecom.dto.ProductRequest;
import com.app.ecom.dto.ProductResponse;
import com.app.ecom.model.Product;
import com.app.ecom.service.ProductService;
import com.app.ecom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserService userService;

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getAllProducts(){
        return ResponseEntity.status(200).body(productService.fetchAllProducts());
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest product){
        return ResponseEntity.status(200).body(productService.createProduct(product));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable Long id, @RequestBody ProductRequest product){
       if(productService.updateProduct(id,product)){
           return ResponseEntity.status(HttpStatus.OK).body("Product Update Successful");
       }else{
           return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("PRODUCT NOT FOUND");
       }
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id){
        if(productService.deleteProduct(id)){
            return ResponseEntity.status(HttpStatus.OK).body("Product Delection Successful");
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("PRODUCT NOT FOUND");
        }
    }

    @PutMapping("/products/disable/{id}")
    public ResponseEntity<String> disableProduct(@PathVariable Long id){
        if(productService.disableProduct(id)){
            return ResponseEntity.status(HttpStatus.OK).body("Product Delection Successful");
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("PRODUCT NOT FOUND");
        }
    }

    @GetMapping("/products/")
    public ResponseEntity<List<ProductResponse>> searchProduct(
           @RequestParam() String keyword
    ){
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }


}
