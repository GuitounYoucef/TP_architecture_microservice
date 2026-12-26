package com.example.esb_service.processors;

import com.example.esb_service.dto.ProductDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component
public class ProductProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        ProductDto product = exchange.getMessage().getBody(ProductDto.class);
        if (product == null || product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire.");
        }
        if (product.getPrice() == null || !Double.isFinite(product.getPrice()) || product.getPrice() <= 0) {
            throw new IllegalArgumentException("Le prix du produit doit être présent et strictement positif.");
        }
    }
}
