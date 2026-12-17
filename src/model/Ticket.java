package model;

import enums.Enums.TicketClassType;
import enums.Enums.TicketStatus;
import enums.Enums.PaymentMethod; // Added this import

public class Ticket {
    private int ticketId;
    private String bookingId;
    private int attendeeId;
    private int eventId;
    private int classId;
    private TicketClassType classType;
    private double price;
    private TicketStatus status;
    private boolean isPaid;
    private PaymentMethod paymentMethod;
    private String seatNumber;
    private boolean isCheckedIn;
    
    // 1. Full Constructor
    public Ticket(int ticketId, String bookingId, int attendeeId, int eventId, int classId, 
                  TicketClassType classType, double price, TicketStatus status, 
                  boolean isPaid, PaymentMethod paymentMethod, String seatNumber) {
        this.ticketId = ticketId;
        this.bookingId = bookingId != null ? bookingId : "TIX" + ticketId;
        this.attendeeId = attendeeId;
        this.eventId = eventId;
        this.classId = classId;
        this.classType = classType;
        this.price = price;
        this.status = status;
        this.isPaid = isPaid;
        this.paymentMethod = paymentMethod;
        this.seatNumber = (seatNumber != null && !seatNumber.isEmpty()) ? seatNumber : generateSeatNumber(eventId, classType);
        this.isCheckedIn = false;
    }

    // 2. Simplified Constructor
    public Ticket(int ticketId, String bookingId, int attendeeId, int eventId, 
                  int classId, TicketClassType classType, double price) {
        this(ticketId, bookingId, attendeeId, eventId, classId, classType, price, 
             TicketStatus.PURCHASED, false, null, generateSeatNumber(eventId, classType));
    }

    // Generate random seat number
    private static String generateSeatNumber(int eventId, TicketClassType classType) {
        String prefix;
        switch (classType) {
            case VIP:
                prefix = "VIP";
                break;
            case EARLY_BIRD:
                prefix = "EB";
                break;
            case STANDARD:
                prefix = "STD";
                break;
            default:
                prefix = "SEAT";
        }
        
        // Generate more varied seat numbers using event ID and timestamp
        int rowNum = (int)(Math.random() * 20) + 1;
        int seatNum = (int)(Math.random() * 30) + 1;
        int uniqueId = (int)(System.currentTimeMillis() % 1000);
        
        return prefix + "-" + rowNum + seatNum + "-" + uniqueId;
    }

    // Business Methods
    public void markAsPaid(PaymentMethod method) {
        this.isPaid = true;
        this.paymentMethod = method;
        this.status = TicketStatus.PURCHASED;
    }

    public boolean isCheckedIn(){ return isCheckedIn; }
    public void setCheckedIn(boolean checkedIn){ this.isCheckedIn = checkedIn; }

    public void checkIn() {
        if (this.status == TicketStatus.PURCHASED) {
            this.status = TicketStatus.CHECKED_IN;
            this.isCheckedIn = true;
            System.out.println("Check-in successful for Ticket ID: " + ticketId);
        } else {
            System.out.println("Cannot check in. Current status: " + status);
        }
    }

    public boolean cancel() {
        if (this.status == TicketStatus.PURCHASED) {
            this.status = TicketStatus.CANCELLED;
            System.out.println("Ticket " + ticketId + " cancelled.");
            return true;
        }
        System.out.println("Cannot cancel. Current status: " + status);
        return false;
    }

    public boolean isValidForEntry() {
        return this.status == TicketStatus.PURCHASED;
    }

    public boolean isActive() {
        return this.status == TicketStatus.PURCHASED;
    }

    public String getStatusDisplay() {
        if (this.status == null) return "❓ Unknown";
        switch (this.status) {
            case PURCHASED: return "✅ Purchased";
            case CHECKED_IN: return "🎫 Checked In";
            case CANCELLED: return "❌ Cancelled";
            default: return "❓ Unknown";
        }
    }

    public String getFormattedPrice() {
        return String.format("RM %.2f", price);
    }

    public String getMaskedBookingId() {
        if (bookingId.length() > 8) {
            return bookingId.substring(0, 4) + "..." + bookingId.substring(bookingId.length() - 4);
        }
        return bookingId;
    }

    // File Storage
    public String toFileString() {
        return ticketId + "|" + 
           bookingId + "|" + 
           attendeeId + "|" + 
           eventId + "|" + 
           classId + "|" + 
           classType.name() + "|" + 
           price + "|" + 
           status.name() + "|" + 
           isPaid + "|" + 
           (paymentMethod != null ? paymentMethod.name() : "") + "|" + 
           (seatNumber != null ? seatNumber : "") + "|" +
           isCheckedIn; 
    }

    public static Ticket fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length < 8) return null;
        
        try {
            int ticketId = Integer.parseInt(parts[0]);
            String bookingId = parts[1];
            int attendeeId = Integer.parseInt(parts[2]);
            int eventId = Integer.parseInt(parts[3]);
            int classId = Integer.parseInt(parts[4]);
            TicketClassType classType = TicketClassType.valueOf(parts[5]);
            double price = Double.parseDouble(parts[6]);
            TicketStatus status = TicketStatus.valueOf(parts[7]);
            boolean isPaid = parts.length > 8 ? Boolean.parseBoolean(parts[8]) : false;
            PaymentMethod paymentMethod = parts.length > 9 && !parts[9].isEmpty() ? PaymentMethod.valueOf(parts[9]) : null;
            String seatNumber = parts.length > 10 && !parts[10].isEmpty() ? parts[10] : "";
            boolean isCheckedIn = parts.length > 11 && Boolean.parseBoolean(parts[11]);

            Ticket ticket = new Ticket(ticketId, bookingId, attendeeId, eventId, classId, classType, price);
            ticket.setStatus(status);
            ticket.setPaid(isPaid);
            ticket.setPaymentMethod(paymentMethod);
            ticket.setSeatNumber(seatNumber);
            ticket.setCheckedIn(isCheckedIn);

            return ticket;
        } catch (Exception e) {
            System.err.println("Error parsing ticket: " + e.getMessage());
            return null;
        }
    }

    // Display
    @Override
    public String toString() {
        return String.format("Ticket %s [%s] - %s", bookingId, classType, getStatusDisplay());
    }

    public String getTicketInfo() {
        return String.format("--- Ticket Info ---\nID: %s\nEvent: %d\nClass: %s\nPrice: RM%.2f\nStatus: %s",
                bookingId, eventId, classType, price, getStatusDisplay());
    }

    // Getters
    public int getTicketId() { return ticketId; }
    public String getBookingId() { return bookingId; }
    public int getAttendeeId() { return attendeeId; }
    public int getEventId() { return eventId; }
    public int getClassId() { return classId; }
    public TicketClassType getClassType() { return classType; }
    public double getPrice() { return price; }
    public TicketStatus getStatus() { return status; }
    public boolean isPaid() { return isPaid; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public String getSeatNumber() { return seatNumber; }

    // Setters
    public void setStatus(TicketStatus status) { this.status = status; }
    public void setPaid(boolean paid) { isPaid = paid; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
}