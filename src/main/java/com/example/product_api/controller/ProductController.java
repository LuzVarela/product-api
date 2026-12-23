package com.example.product_api.controller;

import com.example.product_api.entity.Produc;
import com.example.product_api.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/products", "/api/product"})
public class ProductController {

    private final ProductService service;


    // Inyección de dependencias por constructor
    public ProductController(ProductService service) {
        this.service = service;
    }


    // Consultar todos los productos
    @GetMapping
    public ResponseEntity<List<Produc>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    // Consultar un producto por ID
    @GetMapping("/{id}")
    public ResponseEntity<Produc> findById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(service.findById(id));
    }

    // Crear un producto
    @PostMapping({"", "/"})
    public ResponseEntity<Produc> save(
            @Valid @RequestBody Produc product) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.save(product));
    }

    // Actualizar un producto
    @PutMapping({"", "/"})
    public ResponseEntity<?> updateByBody(@Valid @RequestBody Produc product) {
        if (product.getId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error",
                    "Indica el id en la ruta /api/products/{id} o en el cuerpo JSON."));
        }
        return update(product.getId(), product);
    }

    @PutMapping({"/{id}", "/{id}/"})
    public ResponseEntity<Produc> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody Produc product) {

        return ResponseEntity.ok(
                service.update(id, product));
    }

    // Eliminar un producto
    @DeleteMapping({"", "/"})
    public ResponseEntity<?> deleteByQuery(@RequestParam(value = "id", required = false) Long id) {
        if (id == null) {
            return ResponseEntity.badRequest().body(Map.of("error",
                    "Indica el id en /api/products/{id} o en /api/products?id={id}."));
        }
        return delete(id);
    }

    @DeleteMapping({"/{id}", "/{id}/"})
    public ResponseEntity<Void> delete(
            @PathVariable("id") Long id) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}
