package com.example.cliq;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RemoveEvent extends AppCompatActivity {

    TextInputEditText et_event_title, et_event_description, et_event_venue, et_available_seats;
    TextView tv_selected_date;
    Toolbar toolbar;
    Button btn_delete_event, btn_save_event, btn_pick_date;
    ProgressBar progressBar;


    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_remove_event);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et_event_title = findViewById(R.id.et_event_title);
        et_event_description = findViewById(R.id.et_event_description);
        et_event_venue = findViewById(R.id.et_event_venue);
        et_available_seats = findViewById(R.id.et_available_seats);
        tv_selected_date = findViewById(R.id.tv_selected_date);
        toolbar = findViewById(R.id.toolbar_remove_event);
        btn_delete_event = findViewById(R.id.btn_delete_event);
        btn_save_event = findViewById(R.id.btn_save_event);
        progressBar = findViewById(R.id.progressBar);
        btn_pick_date = findViewById(R.id.btn_pick_date);

        String eventName = App.event.getTitle();
        toolbar.setTitle(eventName);
        setSupportActionBar(toolbar);

        et_event_title.setText(App.event.getTitle());
        et_event_description.setText(App.event.getDescription());
        et_event_venue.setText(App.event.getVenue());
        et_available_seats.setText(App.event.getSeats());
        tv_selected_date.setText(App.event.getDate());

        databaseReference = FirebaseDatabase.getInstance().getReference("Events").child(eventName);

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        btn_pick_date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // on below line we are getting
                // the instance of our calendar.
                final Calendar c = Calendar.getInstance();

                // on below line we are getting
                // our day, month and year.
                int year = c.get(Calendar.YEAR);
                int month = c.get(Calendar.MONTH);
                int day = c.get(Calendar.DAY_OF_MONTH);

                // on below line we are creating a variable for date picker dialog.
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        // on below line we are passing context.
                        RemoveEvent.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {
                                // on below line we are setting date to our text view.
                                tv_selected_date.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);

                            }
                        },
                        // on below line we are passing year,
                        // month and day for selected date in our date picker.
                        year, month, day);
                // at last we are calling show to
                // display our date picker dialog.
                datePickerDialog.show();
            }
        });


        btn_delete_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String eventName = App.event.getTitle();

                if (eventName != null && !eventName.isEmpty()) {
                    progressBar.setVisibility(View.VISIBLE);

                    // Delete the event from the database
                    databaseReference.removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            // Club deleted successfully
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(RemoveEvent.this, "Event deleted successfully", Toast.LENGTH_SHORT).show();
                            finish(); // Close activity or navigate back
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            // Handle any error during deletion
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(RemoveEvent.this, "Failed to delete event: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    // If event name is invalid or empty
                    Toast.makeText(RemoveEvent.this, "Invalid event title", Toast.LENGTH_SHORT).show();
                }
            }
        });


        btn_save_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String event_title, event_description, venue, date, seats;
                event_title = et_event_title.getText().toString();
                event_description = et_event_description.getText().toString();
                venue = et_event_venue.getText().toString();
                date = tv_selected_date.getText().toString();
                seats = et_available_seats.getText().toString();

                if (event_title.isEmpty()) {
                    et_event_title.setError("Event Title is Required");
                    et_event_title.requestFocus();
                } else if (event_description.isEmpty()) {
                    et_event_description.setError("Event Description is Required");
                    et_event_description.requestFocus();
                } else if (venue.isEmpty()) {
                    et_event_venue.setError("Event Venue is Required");
                    et_event_venue.requestFocus();
                } else if (date.equals("")) {
                    tv_selected_date.setError("Date Required");
                    tv_selected_date.requestFocus();
                } else if (seats.isEmpty()) {
                    et_available_seats.setError("Available Seats Required");
                    et_available_seats.requestFocus();
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                    // Get the current event name, which is the key in Firebase
                    String currentEventTitle = App.event.getTitle();

                    FirebaseDatabase db = FirebaseDatabase.getInstance();
                    DatabaseReference ref = db.getReference("Events").child(currentEventTitle);

                    // Create update event object
//                    Event updatedEvent = new Event(event_title, event_description, venue, date, seats);

                    // Create a map with updated values
                    Map<String, Object> updatedFields = new HashMap<>();
                    updatedFields.put("title", event_title);
                    updatedFields.put("description", event_description);
                    updatedFields.put("venue", venue);
                    updatedFields.put("date", date);
                    updatedFields.put("seats", seats);

                    // Delete the old event node
                    ref.removeValue().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            // Once the old event is deleted, create a new node under the updated event title
                            DatabaseReference newRef = FirebaseDatabase.getInstance().getReference("Events").child(event_title);
                            newRef.setValue(updatedFields).addOnCompleteListener(newTask -> {
                                progressBar.setVisibility(View.GONE);
                                if (newTask.isSuccessful()) {
                                    Toast.makeText(RemoveEvent.this, "Event updated successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // Close activity or navigate back
                                } else {
                                    Toast.makeText(RemoveEvent.this, "Failed to update event", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(RemoveEvent.this, "Failed to delete old event", Toast.LENGTH_SHORT).show();
                        }
                    });

                }
            }

        });


    }

}