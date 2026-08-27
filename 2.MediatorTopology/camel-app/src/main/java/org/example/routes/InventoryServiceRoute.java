package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryServiceRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(InventoryServiceRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:inventory.service?exchangePattern=InOut")
                .routeId("inventory-service")
                .unmarshal().json()
                .log("[Inventory Service] Received order: ${body[orderId]}, SKU: ${body[sku]}, Qty: ${body[quantity]}")
                .process(exchange -> {
                    var body = exchange.getIn().getBody(java.util.Map.class);
                    int requested = (Integer) body.get("quantity");
                    int available = 100;
                    int reserved = Math.min(requested, available);
                    body.put("available", available);
                    body.put("reserved", reserved);
                    body.put("reservationStatus", reserved == requested ? "OK" : "PARTIAL");
                    exchange.getIn().setBody(body);
                })
                .log("[Inventory Service] Reserved ${body[reserved]} units (${body[reservationStatus]})")
                .marshal().json();
    }
}
