package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Objects;

public class RemovableClubs extends AppCompatActivity {

    private RecyclerView recycler;
    private ProgressBar progressBar;
    private ClubAdapter clubAdapter;
    private ArrayList<Club> clubList;
    Toolbar toolbar_removable_clubs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_removable_clubs);

        recycler = findViewById(R.id.removable_clubs_recycler);
        progressBar = findViewById(R.id.progressBar);
        toolbar_removable_clubs = findViewById(R.id.toolbar_removable_clubs);

        toolbar_removable_clubs.setTitle("Removable Clubs");
        setSupportActionBar(toolbar_removable_clubs);

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar_removable_clubs.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Initialize the club list and adapter
        clubList = new ArrayList<>();
        clubAdapter = new ClubAdapter(this, clubList, false);

        // Set up RecyclerView with LinearLayoutManager
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(clubAdapter);


        // Fetch the data from Firebase
        fetchClubsFromFirebase();

        // Set item click listener for adapter
        clubAdapter.setOnItemClickListener(new ClubAdapter.OnItemClickListener() {
            @Override
            public void onClick(Club club) {
                App.club = club;
                startActivity(new Intent(RemovableClubs.this, RemoveClub.class));
            }
        });



    }

    private void fetchClubsFromFirebase() {
        progressBar.setVisibility(ProgressBar.VISIBLE);

        // Get reference to the Clubs node in Firebase Realtime Database
        DatabaseReference clubsRef = FirebaseDatabase.getInstance().getReference("Clubs");

        // Attach a listener to read the clubs data
        clubsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear the list to avoid duplicates when refreshing data
                clubList.clear();

                // Loop through all the clubs in the database
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    // Get the Club object for each entry
                    Club club = snapshot.getValue(Club.class);

                    // If the club is not null, add it to the list
                    if (club != null) {
                        clubList.add(club);
                    }
                }

                // Notify the adapter that data has changed and hide the progress bar
                clubAdapter.notifyDataSetChanged();
                progressBar.setVisibility(ProgressBar.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(RemovableClubs.this, "Failed to load clubs", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
