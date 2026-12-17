/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package enums;


public class Enums {
    public enum EventType {
        CONFERENCE("Conference", "📊","Multi-day event with multiple sessions"),
        CONCERT("Concert", "🎵","Musical Performance"), 
        WORKSHOP("Workshop", "🔧","Hands-on learning session"), 
        SEMINAR("Seminar", "📝","Educational presentation");
        
        private final String eventDisplayName;
        private final String icon;
        private final String eventDescription;
        
        EventType(String eventDisplayName, String icon, String eventDescription){
            this.eventDisplayName = eventDisplayName;
            this.icon = icon;
            this.eventDescription = eventDescription;
        }
        
        public String getDisplayName(){ return eventDisplayName;}
        public String getIcon(){return icon;}
        public String getDescription(){ return eventDescription;}
                
        public static EventType fromString(String text) {
            for (EventType type : EventType.values()) {
                if (type.name().equalsIgnoreCase(text) || 
                    type.eventDisplayName.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            return CONFERENCE; // default
        }
        @Override
        public String toString(){
            return icon + " " + eventDisplayName;
        }
    }
    
    public enum TicketClassType {
        VIP("VIP", "Premium experience with exclusive perks", 299.99, 0), 
        EARLY_BIRD("Early Bird", "Discounted price for early purchase", 99.99, 0), 
        STANDARD("Standard", "General admission ticket", 149.99, 0);
        
        private final String displayName;
        private final String description;
        private final double basePrice;
        private final int defaultMaxQuantity;
        
        TicketClassType(String displayName, String description, double basePrice, int defaultMaxQuantity){
            this.displayName = displayName;
            this.description = description;
            this.basePrice = basePrice;
            this.defaultMaxQuantity = defaultMaxQuantity;
        }
        
        public String getDisplayName(){return displayName;}
        public String getDescription(){return description;}
        public double getBasePrice(){return basePrice;}
        public int getDefaultMaxQuantity(){return defaultMaxQuantity;}
        public String getFormattedPrice(){
            return String.format("$%.2f",basePrice);
        }
        
        public static TicketClassType fromString(String text) {
            for (TicketClassType type : TicketClassType.values()) {
                if (type.name().equalsIgnoreCase(text) || 
                    type.displayName.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            return STANDARD;
        }
        
        @Override
        public String toString(){
            return displayName + " - " + getFormattedPrice();
        }
    }
    
    public enum TicketStatus {
        PURCHASED("Purchased", "🔵"),
        CHECKED_IN("Checked In", "✅"),
        CANCELLED("Cancelled", "❌");
        
        private final String displayName;
        private final String symbol;
        
        TicketStatus(String displayName, String symbol){
            this.displayName = displayName;
            this.symbol = symbol;
        }
        
        public String getDisplayName(){ return displayName;}
        public String getSymbol(){ return symbol;}
        
        @Override
        public String toString(){
            return displayName;
        }
    }
    
    public enum UserRole {
        ORGANIZER("Organizer", "🎪"), 
        ATTENDEE("Attendee", "👤"), 
        SPEAKER("Speaker", "🎤");

        private final String displayName;
        private final String icon;

        UserRole(String displayName, String icon){
            this.displayName = displayName;
            this.icon = icon;
        }

        public String getDisplayName(){return displayName;}
        public String getIcon(){return icon;}
        
        public String toString(){
            return icon + " " + displayName;
        }
    }
    public enum SessionStatus {
        SCHEDULED("Scheduled", "Session is confirmed on the schedule"),
        COMPLETED("Completed", "Session has finished");

        private final String displayName;
        private final String description;

        SessionStatus(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() { return displayName; }
        public String getDescription(){return description;}
    }

    public enum PaymentMethod{
        CARD("Card", "💳","Pay with credit or debit card"),
        CASH("Cash", "💵", "Pay with cash at the venue"),
        BANK_IN("Bank In", "🏦", "Direct bank transfer / ATM transfer");

        private final String displayName;
        private final String icon;
        private final String description;

        PaymentMethod(String displayName, String icon, String description){
            this.displayName = displayName;
            this.icon = icon;
            this.description = description;
        }

        public String getDisplayName(){return displayName;}
        public String getIcon(){return icon;}
        public String getDescription(){return description;}

        public boolean isOnline(){
            return this == CARD || this == BANK_IN;
        }

        public static PaymentMethod fromString(String text){
            for(PaymentMethod method: PaymentMethod.values()){
                if(method.name().equalsIgnoreCase(text)||method.displayName.equalsIgnoreCase(text)){
                    return method;
                }
            }
            return CARD; // default
        }
        public String toString(){
            return icon + " " + displayName;
        }
    }
}
