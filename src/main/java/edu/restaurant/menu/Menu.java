package edu.restaurant.menu;

import edu.restaurant.exception.InvalidItemException;
import edu.restaurant.exception.ItemNotFoundException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Menu {
    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    public void addItem(MenuItem item) {
        if (item == null) {
            throw new InvalidItemException("Item must not be null");
        }
        if (items.containsKey(item.getId())) {
            throw new InvalidItemException("Item already exists: " + item.getId());
        }
        items.put(item.getId(), item);
    }

    public MenuItem getItem(String id) {
        MenuItem item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException("No menu item with id: " + id);
        }
        return item;
    }

    public List<MenuItem> getItems() {
        return List.copyOf(items.values());
    }

    public List<MenuItem> getItemsByCategory(Category category) {
        return items.values().stream()
                .filter(i -> i.getCategory() == category)
                .toList();
    }
}