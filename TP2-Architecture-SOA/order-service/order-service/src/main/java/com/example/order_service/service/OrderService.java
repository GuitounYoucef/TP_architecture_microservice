package com.example.order_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.order_service.models.Order;
import com.example.order_service.repository.OrderRepository;

@Service 
public class OrderService {

    @Autowired 
    private OrderRepository orderRepository;



    public Order addOrder(Order order) {
        
        return orderRepository.save(order);
    }

    public Order addOrderwithValidation(Order order) {



        return orderRepository.save(
            new Order(order.getClientId(), order.getProductIds(), order.getTotalAmount())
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
