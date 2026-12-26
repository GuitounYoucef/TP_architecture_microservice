package com.example.esb_service.routes;

import com.example.esb_service.dto.ProductDto;
import com.example.esb_service.processors.ProductProcessor;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
public class ProductRoute extends RouteBuilder {

    private final ProductProcessor processor;

    public ProductRoute(ProductProcessor processor) {
        this.processor = processor;
    }

    @Override
    public void configure() {

        // Adresse des routes exposees par l'ESB
        String source = "platform-http:/api/products";

        // Adresse du service Produit
        String target = "{{services.product.url}}/api/products";

        // Options de communication HTTP
        String options = "&bridgeEndpoint=true&throwExceptionOnFailure=false";

        // En-tetes HTTP a supprimer avant la transmission
        String headers = "(?i)CamelHttp.*|Content-Length|Host";

        // POST : ajouter un produit
        from(source + "/add?httpMethodRestrict=POST")
                .routeId("add-product")
                .unmarshal().json(JsonLibrary.Jackson, ProductDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .to(target + "/add?httpMethod=POST" + options);

        // GET : consulter tous les produits
        from(source + "/all?httpMethodRestrict=GET")
                .routeId("get-all-products")
                .removeHeaders(headers)
                .to(target + "/all?httpMethod=GET" + options);

        // GET : rechercher un produit par son identifiant
        from(source + "/{id}?httpMethodRestrict=GET")
                .routeId("get-product-by-id")
                .removeHeaders(headers)
                .toD(target + "/${header.id}?httpMethod=GET" + options);

        // PUT : modifier un produit
        from(source + "/update/{id}?httpMethodRestrict=PUT")
                .routeId("update-product")
                .unmarshal().json(JsonLibrary.Jackson, ProductDto.class)
                .process(processor)
                .marshal().json(JsonLibrary.Jackson)
                .removeHeaders(headers)
                .toD(target + "/update/${header.id}?httpMethod=PUT" + options);

        // DELETE : supprimer un produit
        from(source + "/delete/{id}?httpMethodRestrict=DELETE")
                .routeId("delete-product")
                .removeHeaders(headers)
                .toD(target + "/delete/${header.id}?httpMethod=DELETE" + options);
    }
}
