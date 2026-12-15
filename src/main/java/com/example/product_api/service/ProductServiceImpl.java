package com.example.product_api.service;

import com.example.product_api.entity.Produc;
import com.example.product_api.exception.ProductNotFoundException;
import com.example.product_api.repository.ProductRepository;

import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    // Inyección de dependencias por constructor
    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // Consultar todos los productos   get
    @Override
    @Transactional(readOnly = true)
    public List<Produc> findAll() {
        return repository.findAll();
    }

    // Buscar un producto por ID
    @Override
    @Transactional(readOnly = true)
    public Produc findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(id));
    }



    // Guardar o crear un producto   POST
    @Override
    @Transactional
    public Produc save(Produc product) {
        return repository.save(product);
    }

    // Actualizar un producto   PUT
    @Override
    @Transactional
    public Produc update(Long id, @Valid
    @org.jetbrains.annotations.UnknownNullability Produc product) {

        Produc existingProduct = findById(id);

        existingProduct.setName(product.getName());
        existingProduct.setPrecio(product.getPrecio());
        existingProduct.setStock(product.getStock());

        return repository.save(existingProduct);
    }

    // Eliminar un producto   DELETE
    @Override
    @Transactional
    public void delete(Long id) {

        Produc product = findById(id);

        repository.delete(product);
    }
}