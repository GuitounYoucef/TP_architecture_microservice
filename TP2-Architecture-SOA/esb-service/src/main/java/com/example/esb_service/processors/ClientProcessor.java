package com.example.esb_service.processors;

import java.util.regex.Pattern;

import com.example.esb_service.dto.ClientDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@Component
public class ClientProcessor implements Processor {

    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+");

    @Override
    public void process(Exchange exchange) {
        ClientDto client = exchange.getMessage().getBody(ClientDto.class);
        if (client == null || client.getName() == null || client.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'adresse email est obligatoire.");
        }
        if (!EMAIL.matcher(client.getEmail()).matches()) {
            throw new IllegalArgumentException("Le format de l'adresse email est invalide.");
        }
    }
}
