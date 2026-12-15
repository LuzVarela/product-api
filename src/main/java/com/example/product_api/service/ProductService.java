package com.example.product_api.service;

import com.example.product_api.entity.Produc;

import jakarta.validation.Valid;

import java.util.List;

public interface ProductService {

    List<Produc> findAll();

    Produc findById(Long id);

    Produc save(Produc product);

    Produc update(Long id, @Valid Produc product);

    void delete(Long id);
}