package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InternationalConsumerRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(InternationalConsumerRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:orders.international")
                .routeId("international-consumer")
                .unmarshal().json()
                .log("[INTERNATIONAL] Processing order: ${body[orderId]} - Requires customs, Amount: ${body[amount]}");
    }
}
