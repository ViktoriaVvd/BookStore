package com.epam.rd.autocode.spring.project.cart;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@SessionScope
public class Cart implements Serializable {

    private final Map<String, Integer> items = new LinkedHashMap<>();

    public void add(String bookName, int quantity) {
        items.merge(bookName, quantity, Integer::sum);
    }
    public void setQuantity(String bookName, int quantity) {
        if (quantity <= 0) items.remove(bookName);
        else items.put(bookName, quantity);
    }
    public void remove(String bookName) { items.remove(bookName); }
    public void clear() { items.clear(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public Map<String, Integer> getItems() { return items; }
    public int getTotalQuantity() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }
}