package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PriorityConsumerRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(PriorityConsumerRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:orders.priority")
                .routeId("priority-consumer")
                .unmarshal().json()
                .log("[PRIORITY] FAST TRACK - Processing order: ${body[orderId]} - Amount: ${body[amount]}");
    }
}
