package com.app.ecom.service;

import com.app.ecom.dto.ProductRequest;
import com.app.ecom.dto.ProductResponse;
import com.app.ecom.model.Product;
import com.app.ecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ModelMapper modelMapper;
    private final ProductRepository productRepository;

    public List<ProductResponse> fetchAllProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    public ProductResponse createProduct(ProductRequest prodRequest) {
        Product product = mapToUser(prodRequest);
        productRepository.save(product);
        return mapToProductResponse(product);
    }

    public boolean updateProduct(Long id, ProductRequest productReq) {
        return productRepository.findById(id).map(product -> {

            product.setName(productReq.getName());
            product.setDescription(productReq.getDescription());
            product.setCategory(productReq.getCategory());
            product.setImageURL(productReq.getImageURL());
            product.setPrice(productReq.getPrice());
            product.setDiscountedPrice(productReq.getDiscountedPrice());
            product.setStockQuantity(productReq.getStockQuantity());
            product.setCategory(productReq.getCategory());

            productRepository.save(product);
            return true;

        }).orElse(false);
    }

    public boolean deleteProduct(Long id) {
       return productRepository.findById(id).map(product -> {
            productRepository.delete(product);
            return true;
        }).orElse(false);
    }

    public boolean disableProduct(Long id) {
        return productRepository.findById(id).map(product -> {
            product.setActive(false);
            productRepository.save(product);
            return true;
        }).orElse(false);
    }

    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword).stream().map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }


    private ProductResponse mapToProductResponse(Product product) {
        return modelMapper.map(product, ProductResponse.class);
    }

    private Product mapToUser(ProductRequest req) {
        return modelMapper.map(req, Product.class);
    }



}
