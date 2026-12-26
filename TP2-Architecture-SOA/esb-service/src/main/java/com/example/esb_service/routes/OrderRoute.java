package com.example.esb_service.routes;

import com.example.esb_service.dto.OrderDto;
import com.example.esb_service.processors.OrderProcessor;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class OrderRoute extends RouteBuilder {

    private final OrderProcessor processor;

    public OrderRoute(OrderProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void configure() {

        // Adresse des routes exposees par l'ESB
        String source = "platform-http:/api/orders";

        // Adresse du service Commande
        String target = "{{services.order.url}}/api/orders";

        // Options de communication HTTP
        String options = "&bridgeEndpoint=true&throwExceptionOnFailure=false";

        // En-tetes HTTP a supprimer avant la transmission
        String headers = "(?i)CamelHttp.*|Content-Length|Host";

        // POST : ajouter une commande
        from(source + "/add?httpMethodRestrict=POST")
                .routeId("add-order")
                .unmarshal().json(JsonLibrary.Jackson, OrderDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .to(target + "/add?httpMethod=POST" + options);

        // GET : consulter toutes les commandes
        from(source + "/all?httpMethodRestrict=GET")
                .routeId("get-all-orders")
                .removeHeaders(headers)
                .to(target + "/all?httpMethod=GET" + options);

        // GET : rechercher une commande par son identifiant
        from(source + "/{id}?httpMethodRestrict=GET")
                .routeId("get-order-by-id")
                .removeHeaders(headers)
                .toD(target + "/${header.id}?httpMethod=GET" + options);

        // PUT : modifier une commande
        from(source + "/update/{id}?httpMethodRestrict=PUT")
                .routeId("update-order")
                .unmarshal().json(JsonLibrary.Jackson, OrderDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .toD(target + "/update/${header.id}?httpMethod=PUT" + options);

        // DELETE : supprimer une commande
        from(source + "/delete/{id}?httpMethodRestrict=DELETE")
                .routeId("delete-order")
                .removeHeaders(headers)
                .toD(target + "/delete/${header.id}?httpMethod=DELETE" + options);
    }
}