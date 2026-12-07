package org.example.lager.model;

public class Item {

    private int id;
    private String name;
    private int quantity;
    private Storage storage;
    private int minInventory;

    public Item() {
    }

    public Item(String name, int quantity, Storage storage, int minInventory) {
        this.name = name;
        this.quantity = quantity;
        this.storage = storage;
        this.minInventory = minInventory;
    }

    public boolean isBelowMinInventory() {
        return quantity < minInventory;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Storage getStorage() {
        return storage;
    }

    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    public int getMinInventory() {
        return minInventory;
    }

    public void setMinInventory(int minInventory) {
        this.minInventory = minInventory;
    }

    @Override
    public String toString() {
        return "Item{id=" + id +
                ", name='" + name + '\'' +
                ", quantity=" + quantity +
                ", storage=" + storage +
                ", minInventory=" + minInventory + '}';
    }
}
