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

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ClubsFragment extends Fragment {


    private RecyclerView recycler;
    private ArrayList<Club> clubList;
    private ClubAdapter clubAdapter;

    ProgressBar progress_bar;
    LinearLayout linearLayout_clubs;
    ConstraintLayout constraintLayout_clubs;

    private static final String TAG = "ClubsFragment";


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_clubs, container, false);

        recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(getActivity()));
        clubList = new ArrayList<>();
        clubAdapter = new ClubAdapter(getActivity(), clubList, false);
        recycler.setAdapter(clubAdapter);

        linearLayout_clubs = view.findViewById(R.id.linearLayout_clubs);
        constraintLayout_clubs = view.findViewById(R.id.constraintLayout_clubs);
        progress_bar = view.findViewById(R.id.progress_bar);

        // Fetch the data from Firebase
        fetchClubsFromFirebase();

        // Set club click listener for adapter
        clubAdapter.setOnItemClickListener(new ClubAdapter.OnItemClickListener() {
            @Override
            public void onClick(Club club) {
                App.club = club;
                startActivity(new Intent(getActivity(), JoinClub.class));
            }
        });

        return view;
    }

    private void fetchClubsFromFirebase() {
        progress_bar.setVisibility(ProgressBar.VISIBLE);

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

                // Check if any clubs were fetched
                if (clubList.isEmpty()) {
                    linearLayout_clubs.setVisibility(View.VISIBLE);
                    constraintLayout_clubs.setVisibility(View.GONE);
                } else {
                    linearLayout_clubs.setVisibility(View.GONE);
                    constraintLayout_clubs.setVisibility(View.VISIBLE);
                }

                // Notify the adapter that data has changed and hide the progress bar
                clubAdapter.notifyDataSetChanged();
                progress_bar.setVisibility(ProgressBar.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors (e.g., failed to fetch data)
                progress_bar.setVisibility(ProgressBar.GONE);
                Toast.makeText(getActivity(), "Failed to load clubs", Toast.LENGTH_SHORT).show();
            }
        });
    }

}