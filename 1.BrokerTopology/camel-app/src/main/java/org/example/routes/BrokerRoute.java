package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BrokerRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(BrokerRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:orders.inbound")
                .routeId("broker-router")
                .log("Broker received order:  ${jsonpath($.orderId)}")
                .choice()
                    .when().jsonpath("$.[?(@.orderType == 'domestic')]")
                        .log("Routing to DOMESTIC queue")
                        .to("jms:queue:orders.domestic")
                    .when().jsonpath("$.[?(@.orderType == 'international')]")
                        .log("Routing to INTERNATIONAL queue")
                        .to("jms:queue:orders.international")
                    .when().jsonpath("$.[?(@.orderType == 'priority')]")
                        .log("Routing to PRIORITY queue")
                        .to("jms:queue:orders.priority")
                    .otherwise()
                        .log("Unknown orderType, routing to DEFAULT")
                        .to("jms:queue:orders.default");
    }
}
