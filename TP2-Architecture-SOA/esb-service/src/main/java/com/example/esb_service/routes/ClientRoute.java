package com.example.esb_service.routes;

import com.example.esb_service.dto.ClientDto;
import com.example.esb_service.processors.ClientProcessor;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class ClientRoute extends RouteBuilder {

    private final ClientProcessor processor;

    public ClientRoute(ClientProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void configure() {

        // Adresse des routes exposees par l'ESB
        String source = "platform-http:/api/clients";

        // Adresse du service Client
        String target = "{{services.client.url}}/api/clients";

        // Options de communication HTTP
        String options = "&bridgeEndpoint=true&throwExceptionOnFailure=false";

        // En-tetes HTTP a supprimer avant la transmission
        String headers = "(?i)CamelHttp.*|Content-Length|Host";

        // POST : ajouter un client
        from(source + "/add?httpMethodRestrict=POST")
                .routeId("add-client")
                .unmarshal().json(JsonLibrary.Jackson, ClientDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .to(target + "/add?httpMethod=POST" + options);

        // GET : consulter tous les clients
        from(source + "/all?httpMethodRestrict=GET")
                .routeId("get-all-clients")
                .removeHeaders(headers)
                .to(target + "/all?httpMethod=GET" + options);

        // GET : rechercher un client par son identifiant
        from(source + "/{id}?httpMethodRestrict=GET")
                .routeId("get-client-by-id")
                .removeHeaders(headers)
                .toD(target + "/${header.id}?httpMethod=GET" + options);

        // PUT : modifier un client
        from(source + "/update/{id}?httpMethodRestrict=PUT")
                .routeId("update-client")
                .unmarshal().json(JsonLibrary.Jackson, ClientDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .toD(target + "/update/${header.id}?httpMethod=PUT" + options);

        // DELETE : supprimer un client
        from(source + "/delete/{id}?httpMethodRestrict=DELETE")
                .routeId("delete-client")
                .removeHeaders(headers)
                .toD(target + "/delete/${header.id}?httpMethod=DELETE" + options);
    }
}