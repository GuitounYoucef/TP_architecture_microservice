package com.example.esb_service.processors;


import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import com.example.esb_service.dto.OrderRequest;

@Component
public class OrderProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {
        OrderRequest order =
            exchange.getMessage().getBody(OrderRequest.class);

        if (order == null) {
            throw new IllegalArgumentException("La commande est obligatoire.");
        }

        if (order.getClientId() == null
                || order.getClientId().isBlank()) {
            throw new IllegalArgumentException(
                "L'identifiant du client est obligatoire."
            );
        }

        if (order.getProductIds() == null
                || order.getProductIds().isEmpty()) {
            throw new IllegalArgumentException(
                "La commande doit contenir au moins un produit."
            );
        }

        for (String productId : order.getProductIds()) {
            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException(
                    "Un identifiant de produit est vide."
                );
            }
        }
    }
}
