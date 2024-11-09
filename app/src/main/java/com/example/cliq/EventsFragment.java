package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class EventsFragment extends Fragment {

    private RecyclerView recycler;
    private ArrayList<Event> eventList;
    private EventAdapter eventAdapter;

    ProgressBar progress_bar;
    LinearLayout linearLayout_events;
    ConstraintLayout constraintLayout_events;

    private static final String TAG = "EventsFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_events, container, false);

        recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(getActivity()));
        eventList = new ArrayList<>();
        eventAdapter = new EventAdapter(getActivity(), eventList);
        recycler.setAdapter(eventAdapter);

        linearLayout_events = view.findViewById(R.id.linearLayout_events);
        constraintLayout_events = view.findViewById(R.id.constraintLayout_events);
        progress_bar = view.findViewById(R.id.progress_bar);


        // Fetch the data from Firebase
        fetchEventsFromFirebase();

        // Set club click listener for adapter
        eventAdapter.setOnItemClickListener(new EventAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Event event) {
                App.event = event;
                startActivity(new Intent(getActivity(), EnrollEvent.class));
            }
        });

        return view;
    }


    private void fetchEventsFromFirebase() {
        progress_bar.setVisibility(ProgressBar.VISIBLE);

        DatabaseReference eventsRef = FirebaseDatabase.getInstance().getReference("Events");

        // Attach a listener to read the events data
        eventsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear the list to avoid duplicates when refreshing data
                eventList.clear();

                // Loop through all the clubs in the database
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    // Get the Event object for each entry
                    Event event = snapshot.getValue(Event.class);

                    // If the event is not null, add it to the list
                    if (event != null) {
                        eventList.add(event);
                    }
                }

                // Check if any clubs were fetched
                if (eventList.isEmpty()) {
                    linearLayout_events.setVisibility(View.VISIBLE);
                    constraintLayout_events.setVisibility(View.GONE);
                } else {
                    linearLayout_events.setVisibility(View.GONE);
                    constraintLayout_events.setVisibility(View.VISIBLE);
                }

                // Notify the adapter that data has changed and hide the progress bar
                eventAdapter.notifyDataSetChanged();
                progress_bar.setVisibility(ProgressBar.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors (e.g., failed to fetch data)
                progress_bar.setVisibility(ProgressBar.GONE);
                Toast.makeText(getActivity(), "Failed to load events", Toast.LENGTH_SHORT).show();
            }
        });
    }
}