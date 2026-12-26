package com.example.product_service.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.product_service.models.Product;
import com.example.product_service.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {


    @Autowired 
    private ProductService productService;


    @PostMapping("/add")
    public Product addProduct(@RequestBody Product product) { 
        return this.productService.addProduct(product);
    } 


    @GetMapping("/all")
    public List<Product> getAllProducts() {
        // Logic to retrieve all products
        return productService.getAllProducts();
    }

    @GetMapping({"/{id}", "/by-id/{id}"})
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        return ResponseEntity.ofNullable(productService.getProductById(id));
    }

    @PutMapping ("/update/{id}")
    public Product updateProduct(@PathVariable String id, @RequestBody Product product) {   
        Product existingProduct = productService.getProductById(id);
        if (existingProduct != null) {
            existingProduct.setName(product.getName());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setDescription(product.getDescription());
            existingProduct.setCategory(product.getCategory());
            return productService.addProduct(existingProduct);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable.");
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
    }

}
