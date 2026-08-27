package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DomesticConsumerRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(DomesticConsumerRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:orders.domestic")
                .routeId("domestic-consumer")
                .unmarshal().json()
                .log("[DOMESTIC] Processing order: ${body[orderId]} - Amount: ${body[amount]}");
    }
}
