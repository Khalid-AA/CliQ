package com.example.cliq;

public class Club {
    public String club_name;
    public String club_email;
    public String objective;
    public String venue;
    public String time_from;
    public String time_to;
    public String days;

    public Club() {
        // Default constructor required for calls to DataSnapshot.getValue(Club.class)
    }

    public Club(String club_name, String club_email, String objective, String venue, String time_from, String time_to, String days) {
        this.club_name = club_name;
        this.club_email = club_email;
        this.objective = objective;
        this.venue = venue;
        this.time_from = time_from;
        this.time_to = time_to;
        this.days = days;
    }

    public String getClub_name() {
        return club_name;
    }

    public String getClub_email() {
        return club_email;
    }

    public String getObjective() {
        return objective;
    }

    public String getVenue() {
        return venue;
    }

    public String getTime_from() {
        return time_from;
    }

    public String getTime_to() {
        return time_to;
    }

    public String getDays() {
        return days;
    }
}
