package com.example.client_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.client_service.models.Client;

import com.example.client_service.service.ClientService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;




@RestController
@RequestMapping("/api/clients")
public class ClientController {


    @Autowired 
    private ClientService clientService;

    @PostMapping("add")
    public String addClient(@RequestBody Client client) {
        clientService.addClient(client);
        return "Client added successfully";
    }

    @GetMapping("/all")
    public List<Client> getAllClients() {
        // Logic to retrieve all clients
        return clientService.getAllClients();
    }

    @GetMapping({"/{id}", "/by-id/{id}"})
    public ResponseEntity<Client> getClientById(@PathVariable String id) {
        return ResponseEntity.ofNullable(clientService.getClientById(id));
    }

    @PutMapping("/update/{id}")
    public Client updateClient(@PathVariable String id, @RequestBody Client client) {
        if (clientService.getClientById(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable.");
        }
        client.setId(id);
        return clientService.addClient(client);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteClient(@PathVariable String id) {
        clientService.deleteClient(id);
    }
    
    
    



}
