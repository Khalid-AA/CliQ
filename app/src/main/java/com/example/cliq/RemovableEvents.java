package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Objects;

public class RemovableEvents extends AppCompatActivity {

    private RecyclerView recycler;
    private ProgressBar progressBar;
    private EventAdapter eventAdapter;
    private ArrayList<Event> eventList;
    Toolbar toolbar_removable_events;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_removable_events);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recycler = findViewById(R.id.removable_events_recycler);
        progressBar = findViewById(R.id.progressBar);
        toolbar_removable_events = findViewById(R.id.toolbar_removable_events);

        toolbar_removable_events.setTitle("Removable Events");
        setSupportActionBar(toolbar_removable_events);

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar_removable_events.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Initialize the club list and adapter
        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(this, eventList);

        // Set up RecyclerView with LinearLayoutManager
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(eventAdapter);

        // Fetch the data from Firebase
        fetchEventsFromFirebase();

        // Set item click listener for adapter
        eventAdapter.setOnItemClickListener(new EventAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Event event) {
                App.event = event;
                startActivity(new Intent(RemovableEvents.this, RemoveEvent.class));
            }
        });

    }

    private void fetchEventsFromFirebase() {
        progressBar.setVisibility(ProgressBar.VISIBLE);

        // Get reference to the Events node in Firebase Realtime Database
        DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("Events");

        // Attach a listener to read the events data
        eventsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear the list to avoid duplicates when refreshing data
                eventList.clear();

                // Loop through all the clubs in the database
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    // Get the Club object for each entry
                    Event event = snapshot.getValue(Event.class);

                    // If the club is not null, add it to the list
                    if (event != null) {
                        eventList.add(event);
                    }
                }
                // Notify the adapter that data has changed and hide the progress bar
                eventAdapter.notifyDataSetChanged();
                progressBar.setVisibility(ProgressBar.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(RemovableEvents.this, "Failed to load events", Toast.LENGTH_SHORT).show();
            }
        });
    }
}