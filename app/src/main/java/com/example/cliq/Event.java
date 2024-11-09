package com.example.cliq;

public class Event {
    private String title;
    private String description;
    private String venue;
    private String date;
    private String seats;

    public Event() {
        // Default constructor required for calls to DataSnapshot.getValue(Item.class)
    }

    public Event(String title, String description, String venue, String date, String seats) {
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.date = date;
        this.seats = seats;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getVenue() {
        return venue;
    }

    public String getDate() {
        return date;
    }

    public String getSeats() {
        return seats;
    }

}
