package org.food.cqrs;

import java.util.ArrayList;
import java.util.List;

// EventBus и обработчики
class CustomerOrderEventBus {
    private final List<CustomerOrderEventHandler> handlers = new ArrayList<>();

    public void register(CustomerOrderEventHandler handler) {
        handlers.add(handler);
    }

    public void publish(CustomerOrderEvent event) {
        handlers.forEach(handler -> handler.handle(event));
    }
}



