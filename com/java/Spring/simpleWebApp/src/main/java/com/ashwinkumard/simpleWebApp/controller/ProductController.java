package com.ashwinkumard.simpleWebApp.controller;

import com.ashwinkumard.simpleWebApp.model.Product;
import com.ashwinkumard.simpleWebApp.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {

    @Autowired
    ProductService service;

    @GetMapping("/products")
    public List<Product> getProducts() {
        return service.getProducts();
    }

    @GetMapping("/products/{prodId}")
    public Product getProductById(@PathVariable int prodId) {
        return service.getProductById(prodId);
    }

    @PostMapping("/products")
    public boolean addProduct(@RequestBody Product product) {
        System.out.println("Adding product " + product);
        return service.addProduct(product);
    }

    @PutMapping("/products")
    public boolean updateProduct(@RequestBody Product product) {
        return service.updateProduct(product);
    }

    @DeleteMapping("/products/{prodId}")
    public boolean deleteProduct(@PathVariable int prodId) {
        System.out.println("1 Deleting product " + prodId);
        return service.deleteProduct(prodId);
    }

}
