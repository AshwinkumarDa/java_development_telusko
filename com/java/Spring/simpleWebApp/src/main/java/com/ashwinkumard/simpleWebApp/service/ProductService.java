package com.ashwinkumard.simpleWebApp.service;

import com.ashwinkumard.simpleWebApp.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

///
@Service
public class ProductService {
    List<Product> products = new ArrayList<>(Arrays.asList(
            new Product(101, "iPhone", 50000),
            new Product(102, "Canon Camera", 70000),
            new Product(103, "Shure Mic", 10000)
    ));

    public List<Product> getProducts() {
        return products;
    }

    public Product getProductById(int prodId) {
        return products.stream()
                .filter(p -> p.getProdId() == prodId)
                .findFirst()
                .get();
    }

    // Jackson library convert object to json and vice versa
    public boolean addProduct(Product product) {
        return products.add(product);
    }

    public boolean updateProduct(Product product) {
        int index = getProductIndex(product.getProdId());

        if (index != -1) {
            products.set(index, product);
            return true;
        }
        return false;
    }

    public boolean deleteProduct(int prodId) {
        System.out.println("2 Deleting product " + prodId);
        int index = getProductIndex(prodId);
        if (index != -1) {
            products.remove(index);
            return true;
        }
        return false;
    }

    private int getProductIndex(int prodId) {
        int index = -1;
        for(int i=0; i<products.size(); i++) {
            if(products.get(i).getProdId() == prodId) {
                index = i;
            }
        }
        return index;
    }
}
