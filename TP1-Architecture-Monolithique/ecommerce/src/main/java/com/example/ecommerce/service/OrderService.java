package com.example.ecommerce.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.ecommerce.models.Order;
import com.example.ecommerce.models.Product;
import com.example.ecommerce.repository.OrderRepository;

@Service 
public class OrderService {

    @Autowired 
    private OrderRepository orderRepository;

    @Autowired 
    private ClientService clientService;
    
    @Autowired 
    private ProductService productService;

    public Order addOrder(Order order) {
        
        return orderRepository.save(order);
    }

    public Order addOrderwithValidation(Order order) {
        String clientId = order.getClientId();

        if (clientService.getClientById(clientId) == null) {
            throw new IllegalArgumentException("Client introuvable : " + clientId);
        }

        double totalAmount = 0.0;

        for (String productId : order.getProductIds()) {
            Product product = productService.getProductById(productId);

            if (product == null) {
                throw new IllegalArgumentException("Produit introuvable : " + productId);
            }

            totalAmount += product.getPrice();
        }

        return orderRepository.save(
            new Order(clientId, order.getProductIds(), totalAmount)
        );
    }

    public Order getOrderById(String id) {
        return orderRepository.findById(id).orElse(null);
    }
    



    public void deleteOrder(String id) {
        orderRepository.deleteById(id);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }



}
