package com.andrejzhurba.aqa.api;

/**
 * Builder pattern: fluent construction of the object payload
 * so tests read as business scenarios, not JSON plumbing.
 */
public final class ObjectPayloadBuilder {

    private String name = "QA Test Widget";
    private int price = 10;
    private int stock = 5;

    public ObjectPayloadBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ObjectPayloadBuilder price(int price) {
        this.price = price;
        return this;
    }

    public ObjectPayloadBuilder stock(int stock) {
        this.stock = stock;
        return this;
    }

    public String toJson() {
        return String.format(
            "{\"name\":\"%s\",\"data\":{\"price\":%d,\"stock\":%d}}",
            name, price, stock);
    }
}
