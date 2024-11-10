package com.example.cliq;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class EnrollEvent extends AppCompatActivity {

    TextView tv_event_title, tv_event_description, tv_event_venue, tv_event_date, tv_seats_available;
    Toolbar toolbar_enroll_event;
    Button btn_enroll_event, btn_unenroll_event;
    ProgressBar progressBar;

    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    private int availableSeats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_enroll_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tv_event_title = findViewById(R.id.tv_event_title);
        tv_event_description = findViewById(R.id.tv_event_description);
        tv_event_venue = findViewById(R.id.tv_event_venue);
        tv_event_date = findViewById(R.id.tv_event_date);
        tv_seats_available = findViewById(R.id.tv_seats_available);
        btn_enroll_event = findViewById(R.id.btn_enroll_event);
        btn_unenroll_event = findViewById(R.id.btn_unenroll_event);

        toolbar_enroll_event = findViewById(R.id.toolbar_enroll_event);
        progressBar = findViewById(R.id.progressBar);

        String eventTitle = App.event.getTitle();
        toolbar_enroll_event.setTitle(eventTitle);
        setSupportActionBar(toolbar_enroll_event);

        tv_event_title.setText(App.event.getTitle());
        tv_event_description.setText(App.event.getDescription());
        tv_event_venue.setText(App.event.getVenue());
        tv_event_date.setText(App.event.getDate());
        tv_seats_available.setText(App.event.getSeats());

        availableSeats = Integer.parseInt(tv_seats_available.getText().toString());

        // Initialize Firebase Authentication and Database reference
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        databaseReference = FirebaseDatabase.getInstance().getReference("Events");


        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar_enroll_event.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        // Check if the student is already enrolled in the event before showing the button
        String studentUID = currentUser.getUid();
        checkIfStudentIsInEvent(eventTitle, studentUID);

        btn_enroll_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String event_title = App.event.getTitle();

                progressBar.setVisibility(View.VISIBLE);

                // Get the current logged-in user's UID
                String studentUID = currentUser.getUid();

                // Add the student to the event's list of members
                addStudentToEvent(event_title, studentUID);

                // Add the event to the student's list of events
                addEventToStudent(studentUID, event_title);

                progressBar.setVisibility(View.GONE);
                Toast.makeText(EnrollEvent.this, "Event joined successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btn_unenroll_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String event_title = App.event.getTitle();

                progressBar.setVisibility(View.VISIBLE);

                // Get the current logged-in user's UID
                String studentUID = currentUser.getUid();

                // Remove the student from the event's list of members
                removeStudentFromEvent(event_title, studentUID);

                // Remove the event from the student's list of events
                removeEventFromStudent(studentUID, event_title);

                progressBar.setVisibility(View.GONE);
                Toast.makeText(EnrollEvent.this, "Left the club successfully", Toast.LENGTH_SHORT).show();
                finish();
            }

        });
    }

    // Method to check if the student is already in the event
    private void checkIfStudentIsInEvent(String eventTitle, String studentUID) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("Events").child(eventTitle).child("members");
        // Check if the student is already a member
        eventRef.child(studentUID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Student is already a member, hide the enroll button and show the unenroll button
                    btn_enroll_event.setVisibility(View.GONE);
                    btn_unenroll_event.setVisibility(View.VISIBLE);
                } else {
                    // Student is not a member, handle button visibility based on available seats
                    if (availableSeats > 0) {
                        btn_enroll_event.setVisibility(View.VISIBLE);
                        btn_unenroll_event.setVisibility(View.GONE);
                    } else {
                        // If seats are 0 and the student is not enrolled, hide both buttons
                        btn_enroll_event.setVisibility(View.GONE);
                        btn_unenroll_event.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(EnrollEvent.this, "Failed to check membership", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // Method to add the event to the student's list of events
    private void addEventToStudent(String studentUID, String eventTitle) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("Students");
        eventRef.child(studentUID).child("events").child(eventTitle).setValue(true)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(EnrollEvent.this, "Student event membership updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(EnrollEvent.this, "Failed to update student event membership", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Method to add the student to the event's list of members
    private void addStudentToEvent(String eventTitle, String studentUID) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("Events").child(eventTitle);
        eventRef.child("members").child(studentUID).setValue(true)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Update available seats
                        eventRef.child("seats").setValue(String.valueOf(availableSeats - 1))
                                .addOnCompleteListener(seatTask -> {
                                    if (seatTask.isSuccessful()) {
                                        Toast.makeText(EnrollEvent.this, "Student added to event's member list", Toast.LENGTH_SHORT).show();
                                        availableSeats--;  // Update local available seats
                                        tv_seats_available.setText(String.valueOf(availableSeats));
                                    } else {
                                        Toast.makeText(EnrollEvent.this, "Failed to update available seats", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(EnrollEvent.this, "Failed to add student to event", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    // Method to remove the event from the student's list of events
    private void removeEventFromStudent(String studentUID, String eventTitle) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("Students");
        eventRef.child(studentUID).child("events").child(eventTitle).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(EnrollEvent.this, "Student event membership removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(EnrollEvent.this, "Failed to remove student from event", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Method to remove the student from the event's list of members
    private void removeStudentFromEvent(String eventTitle, String studentUID) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("Events").child(eventTitle);
        eventRef.child("members").child(studentUID).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Update available seats
                        eventRef.child("seats").setValue(String.valueOf(availableSeats + 1))
                                .addOnCompleteListener(seatTask -> {
                                    if (seatTask.isSuccessful()) {
                                        Toast.makeText(EnrollEvent.this, "Student removed from event's member list", Toast.LENGTH_SHORT).show();
                                        availableSeats++;  // Update local available seats
                                        tv_seats_available.setText(String.valueOf(availableSeats));
                                    } else {
                                        Toast.makeText(EnrollEvent.this, "Failed to update available seats", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(EnrollEvent.this, "Failed to remove student from event", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}