package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PricingServiceRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(PricingServiceRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:pricing.service?exchangePattern=InOut")
                .routeId("pricing-service")
                .unmarshal().json()
                .log("[Pricing Service] Received order: ${body[orderId]}, Quantity: ${body[quantity]}")
                .process(exchange -> {
                    var body = exchange.getIn().getBody(java.util.Map.class);
                    int quantity = (Integer) body.get("quantity");
                    double unitPrice = 29.99;
                    double totalPrice = quantity * unitPrice;
                    body.put("unitPrice", unitPrice);
                    body.put("totalPrice", totalPrice);
                    exchange.getIn().setBody(body);
                })
                .log("[Pricing Service] Calculated price: ${body[totalPrice]}")
                .marshal().json();
    }
}
