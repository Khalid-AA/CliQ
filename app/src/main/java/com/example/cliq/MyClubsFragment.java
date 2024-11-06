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

public class MyClubsFragment extends Fragment {

    private RecyclerView recycler;
    private ArrayList<Club> clubList;
    private ClubAdapter clubAdapter;

    ProgressBar progress_bar;
    LinearLayout linearLayout_myclubs;
    ConstraintLayout constraintLayout_myclubs;

    private FirebaseAuth mAuth;
    private static final String TAG = "MyClubsFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_my_clubs, container, false);

        recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(getActivity()));
        clubList = new ArrayList<>();
        clubAdapter = new ClubAdapter(getActivity(), clubList, false);
        recycler.setAdapter(clubAdapter);

        linearLayout_myclubs = view.findViewById(R.id.linearLayout_myclubs);
        constraintLayout_myclubs = view.findViewById(R.id.constraintLayout_myclubs);
        progress_bar = view.findViewById(R.id.progress_bar);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Fetch the data from Firebase
        fetchClubsFromFirebase();

        // Set club click listener for adapter
        clubAdapter.setOnItemClickListener(new ClubAdapter.OnItemClickListener() {
            @Override
            public void onClick(Club club) {
                App.club = club;
                startActivity(new Intent(getActivity(), LeaveClub.class));
            }
        });

        return view;
    }

    private void fetchClubsFromFirebase() {
        progress_bar.setVisibility(ProgressBar.VISIBLE);

        // Get the UID of the logged-in student
        String studentUID = mAuth.getCurrentUser().getUid();

        // Get reference to the Students node in Firebase
        DatabaseReference studentsRef = FirebaseDatabase.getInstance().getReference("Students");

        // Fetch the student's clubs list
        studentsRef.child(studentUID).child("clubs").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear the list to avoid duplicates when refreshing data
                clubList.clear();

                // Check if the student is in any clubs
                if (dataSnapshot.exists()) {
                    // Loop through each club the student is part of
                    for (DataSnapshot clubSnapshot : dataSnapshot.getChildren()) {
                        String clubName = clubSnapshot.getKey(); // Get the club name

                        // Now fetch the details for the club
                        fetchClubDetails(clubName);
                    }
                } else {
                    // If the student is not part of any clubs, display an empty state
                    linearLayout_myclubs.setVisibility(View.VISIBLE);
                    constraintLayout_myclubs.setVisibility(View.GONE);
                    progress_bar.setVisibility(ProgressBar.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progress_bar.setVisibility(ProgressBar.GONE);
                Toast.makeText(getActivity(), "Failed to load clubs", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchClubDetails(String clubName) {
        // Get reference to the Clubs node in Firebase
        DatabaseReference clubRef = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName);

        clubRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Get the Club object for each entry
                Club club = dataSnapshot.getValue(Club.class);

                // If the club exists, add it to the list
                if (club != null) {
                    clubList.add(club);
                }

                // Check if any clubs were fetched
                if (clubList.isEmpty()) {
                    // If no clubs found, show the empty state layout
                    linearLayout_myclubs.setVisibility(View.VISIBLE);
                    constraintLayout_myclubs.setVisibility(View.GONE);
                } else {
                    // If clubs are found, show the list and hide the empty state
                    linearLayout_myclubs.setVisibility(View.GONE);
                    constraintLayout_myclubs.setVisibility(View.VISIBLE);
                }

                // Notify the adapter that data has changed and hide the progress bar
                clubAdapter.notifyDataSetChanged();
                progress_bar.setVisibility(ProgressBar.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                progress_bar.setVisibility(ProgressBar.GONE);
                Toast.makeText(getActivity(), "Failed to load club details", Toast.LENGTH_SHORT).show();
            }
        });
    }

}