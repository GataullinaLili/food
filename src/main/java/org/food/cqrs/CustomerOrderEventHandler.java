package org.food.cqrs;
interface CustomerOrderEventHandler {
    void handle(CustomerOrderEvent event);
}