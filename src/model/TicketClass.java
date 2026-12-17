package model;

import enums.Enums.TicketClassType;

public class TicketClass {
    private int classId;
    private int eventId;
    private TicketClassType type;
    private double price;
    private int maxQuantity;
    private int soldCount;
    private boolean isActive;
    
    // Constructor
    public TicketClass(int classId, int eventId, TicketClassType type, double price, 
                       int maxQuantity, int soldCount, boolean isActive) {
        this.classId = classId;
        this.eventId = eventId;
        this.type = type;
        this.price = price;
        this.maxQuantity = maxQuantity;
        this.soldCount = soldCount;
        this.isActive = isActive;
    }

    // Simplified constructor using enum defaults
    public TicketClass(int classId, int eventId, TicketClassType type) {
        this(classId, eventId, type, type.getBasePrice(), 
             type.getDefaultMaxQuantity(), 0, true);
    }

    // Factory methods (consistent - all use enum defaults)
    public static TicketClass createVIP(int classId, int eventId) {
        return new TicketClass(classId, eventId, TicketClassType.VIP);
    }
    
    public static TicketClass createEarlyBird(int classId, int eventId) {
        return new TicketClass(classId, eventId, TicketClassType.EARLY_BIRD);
    } 

    public static TicketClass createStandard(int classId, int eventId) {
        return new TicketClass(classId, eventId, TicketClassType.STANDARD);
    }
    
    // Alternative factory methods with custom values
    public static TicketClass createCustomVIP(int classId, int eventId, double price, 
                                                int maxQuantity) {
        return new TicketClass(classId, eventId, TicketClassType.VIP, 
                               price, maxQuantity, 0, true);
    }

    // Business Methods
    public boolean isAvailable() {
        return isActive && soldCount < maxQuantity;
    }

    public void sellTicket() {
       if (soldCount < maxQuantity) {
            soldCount++;
        } else {
            throw new IllegalStateException("No tickets available");
        }
    }

    public boolean sellTickets(int quantity) {
        if (quantity <= 0) {
            System.out.println("sellTickets() - Invalid quantity: " + quantity);
            return false;
        }
        if (isActive && (soldCount + quantity) <= maxQuantity) {
            soldCount += quantity;
            System.out.println("sellTickets() - " + type + ": soldCount increased by " + quantity + " to " + soldCount);
            return true;
        }
        System.out.println("sellTickets() - Cannot sell " + quantity + " tickets. Current: " + soldCount + "/" + maxQuantity);
        return false;
    }

    public int getAvailableCount() {
        int available = maxQuantity - soldCount;
        return Math.max(available, 0); // Never return negative
    }

    public boolean cancelTicket(int quantity) {
        if (quantity <= 0) return false;
        if (soldCount >= quantity) {
            soldCount -= quantity;
            return true;
        }
        return false;
    }

    public void disable() { this.isActive = false; }
    public void enable() { this.isActive = true; }

    public void incrementSoldCount(){
        if(soldCount < maxQuantity){
            soldCount++;
        }
    }

    // File Storage
    public String toFileString() {
        return String.join("|",
            String.valueOf(classId),
            String.valueOf(eventId),
            type.name(),
            String.valueOf(price),
            String.valueOf(maxQuantity),
            String.valueOf(soldCount),
            String.valueOf(isActive)
        );
    }

    public static TicketClass fromFileString(String fileString) {
        String[] parts = fileString.split("\\|", -1);
        
        return new TicketClass(
            Integer.parseInt(parts[0]), 
            Integer.parseInt(parts[1]), 
            TicketClassType.valueOf(parts[2]), 
            Double.parseDouble(parts[3]), 
            Integer.parseInt(parts[4]), 
            Integer.parseInt(parts[5]), 
            Boolean.parseBoolean(parts[6])
        );
    }

    // Display
    @Override
    public String toString() {
        String status = isActive ? "🟢" : "🔴";
        return String.format("%s %s - RM%.2f (%d/%d sold)", 
                             status, type.getDisplayName(), price, soldCount, maxQuantity);
    }

    // Getters & Setters
    public int getClassId() { return classId; }
    public int getEventId() { return eventId; }
    public TicketClassType getType() { return type; }
    public double getPrice() { return price; }
    public int getMaxQuantity() { return maxQuantity; }
    public int getSoldCount() { return soldCount; }
    public boolean isActive() { return isActive; }

    public void setPrice(double price) { this.price = price; }
    public void setMaxQuantity(int maxQuantity) { this.maxQuantity = maxQuantity; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }
    public void setActive(boolean active) { isActive = active; }
}