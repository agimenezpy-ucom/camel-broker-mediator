package org.example.routes;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MediatorRoute extends RouteBuilder {
    private static final Logger log = LoggerFactory.getLogger(MediatorRoute.class);

    @Override
    public void configure() throws Exception {
        from("jms:queue:mediator.work")
                .routeId("mediator-orchestrator")
                //.unmarshal().json()
                .log("Mediator received order request: ${jsonpath($.orderId)}")
                .setHeader("orderId").jsonpath("$.orderId")
                .multicast()
                    .aggregationStrategy((oldExchange, newExchange) -> {
                        if (oldExchange == null) {
                            return newExchange;
                        }
                        oldExchange.getIn().setHeader("pricingResult",
                            newExchange.getIn().getBody(String.class));
                        return oldExchange;
                    })
                    .parallelProcessing(false)
                    .to("jms:queue:pricing.service?exchangePattern=InOut",
                        "jms:queue:inventory.service?exchangePattern=InOut")
                .end()
                .log("Mediator completed orchestration with results: ${body}")
                .marshal().json();
    }
}
