package com.ashwinkumard.simpleWebApp.service;

import com.ashwinkumard.simpleWebApp.model.Product;
import com.ashwinkumard.simpleWebApp.repository.IProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

///
@Service
public class ProductService {
    @Autowired
    IProductRepo repo;

//    List<Product> products = new ArrayList<>(Arrays.asList(
//            new Product(101, "iPhone", 50000),
//            new Product(102, "Canon Camera", 70000),
//            new Product(103, "Shure Mic", 10000)
//    ));

    public List<Product> getProducts() {
        return repo.findAll();
    }

    public Product getProductById(int prodId) {
        return repo.findById(prodId)
                .orElse(new Product());
    }

    // Jackson library convert object to json and vice versa
    public boolean addProduct(Product product) {
        Product savedProduct = repo.save(product);
        return true;
    }

    public boolean updateProduct(Product product) {
        Product updatedProduct = repo.save(product);
        return  true;
    }

    public boolean deleteProduct(int prodId) {
        repo.deleteById(prodId);
        return true;
    }
}
