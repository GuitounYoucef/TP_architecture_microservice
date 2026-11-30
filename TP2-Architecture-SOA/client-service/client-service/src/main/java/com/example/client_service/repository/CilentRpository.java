package com.example.client_service.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.client_service.models.Client;


public interface CilentRpository extends MongoRepository<Client, String> {

}
