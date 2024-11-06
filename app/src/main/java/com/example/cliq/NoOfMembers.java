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

public class NoOfMembers extends AppCompatActivity {

    private RecyclerView recycler;
    private ProgressBar progressBar;
    private ClubAdapter clubAdapter;
    private ArrayList<Club> clubList;
    Toolbar toolbar;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_no_of_members);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recycler = findViewById(R.id.number_of_members_recycler);
        progressBar = findViewById(R.id.progressBar);
        toolbar = findViewById(R.id.toolbar_number_of_members);

        toolbar.setTitle("Active Club Members");
        setSupportActionBar(toolbar);

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Initialize the club list and adapter
        clubList = new ArrayList<>();
        clubAdapter = new ClubAdapter(this, clubList, true);

        // Set up RecyclerView with LinearLayoutManager
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(clubAdapter);

        // Fetch the data from Firebase
        fetchClubsData();

        // Set item click listener for adapter
        clubAdapter.setOnItemClickListener(new ClubAdapter.OnItemClickListener() {
            @Override
            public void onClick(Club club) {
                App.club = club;
                startActivity(new Intent(NoOfMembers.this, Members.class));
            }
        });
    }

    // Fetch club data from Firebase and update the RecyclerView
    private void fetchClubsData() {
        DatabaseReference clubsRef = FirebaseDatabase.getInstance().getReference("Clubs");

        // Use ValueEventListener to get the list of clubs
        clubsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                clubList.clear(); // Clear existing list before adding new clubs

                for (DataSnapshot clubSnapshot : dataSnapshot.getChildren()) {
                    Club club = clubSnapshot.getValue(Club.class);  // Get club data
                    if (club != null) {
                        clubList.add(club);  // Add club to the list
                    }
                }

                // Notify adapter about data change
                clubAdapter.notifyDataSetChanged();

                // Hide progress bar when data is loaded
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(NoOfMembers.this, "Failed to fetch clubs data.", Toast.LENGTH_SHORT).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

}
