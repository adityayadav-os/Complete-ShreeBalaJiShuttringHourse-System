package com.adi.ShreeBalaJiSettringHouseApp.service;

import com.adi.ShreeBalaJiSettringHouseApp.entity.ProductEntity;
import com.adi.ShreeBalaJiSettringHouseApp.exception.ResourceNotFoundException;
import com.adi.ShreeBalaJiSettringHouseApp.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepo productRepo;

    public List<ProductEntity> findByAll() {
        return productRepo.findAll();
    }

    public ProductEntity findById(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id = " + id));
    }

    public ProductEntity addProduct(ProductEntity product) {
        product.setId(null);
        return productRepo.save(product);
    }

    public ProductEntity updateProduct(Long id, ProductEntity update) {
        ProductEntity existing = findById(id);
        existing.setProductName(update.getProductName());
        existing.setPatree(update.getPatree());
        existing.setBally(update.getBally());
        existing.setChahali(update.getChahali());
        existing.setPhrma(update.getPhrma());
        existing.setTotalPrice(update.getTotalPrice());
        return productRepo.save(existing);
    }

    public void deleteProduct(Long id) {
        ProductEntity existing = findById(id);
        productRepo.delete(existing);
    }
}
