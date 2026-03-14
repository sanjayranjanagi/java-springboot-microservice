package com.microservices.product_service.service;

import com.microservices.product_service.dto.ProductRequest;
import com.microservices.product_service.dto.ProductResponse;
import com.microservices.product_service.model.Product;
import com.microservices.product_service.repository.ProductRepository;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public void createProduct(ProductRequest productRequest){
        Product product=Product.builder()
                .name(productRequest.getName())
                .description((productRequest.getDescription()))
                .price((productRequest.getPrice()))
                .build();
        productRepository.save(product);

        log.info("Product {} is saved",product.getId());
    }
    public void deleteProductById(String id) {
        productRepository.deleteById(id);
        log.info("Product {} is deleted", id);
    }

    public List<ProductResponse>getAllProducts(){
        List<Product>products=productRepository.findAll();
        return products.stream().map(this::mapToProductResponse).toList();
    }

    public ProductResponse mapToProductResponse(Product product){
        return ProductResponse.builder()
                .Id(product.getId())
                .description((product.getDescription()))
                .name(product.getName())
                .price(product.getPrice())
                .build();
    }
}
