package com.example.cliq;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class JoinClub extends AppCompatActivity {

    TextView tv_club_objective, tv_club_email, tv_meeting_days, tv_meeting_from, tv_meeting_to, tv_meeting_venue;
    Toolbar toolbar_join_club;
    Button btn_join_club;
    ProgressBar progressBar;

    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_join_club);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tv_club_objective = findViewById(R.id.tv_club_objective);
        tv_club_email = findViewById(R.id.tv_club_email);
        tv_meeting_days = findViewById(R.id.tv_meeting_days);
        tv_meeting_from = findViewById(R.id.tv_meeting_from);
        tv_meeting_to = findViewById(R.id.tv_meeting_to);
        tv_meeting_venue = findViewById(R.id.tv_meeting_venue);
        btn_join_club = findViewById(R.id.btn_join_club);

        toolbar_join_club = findViewById(R.id.toolbar_join_club);
        progressBar = findViewById(R.id.progressBar);

        String clubName = App.club.getClub_name();
        toolbar_join_club.setTitle(clubName);
        setSupportActionBar(toolbar_join_club);

        tv_club_email.setText(App.club.getClub_email());
        tv_club_objective.setText(App.club.getObjective());
        tv_meeting_venue.setText(App.club.getVenue());
        tv_meeting_from.setText(App.club.getTime_from());
        tv_meeting_to.setText(App.club.getTime_to());
        tv_meeting_days.setText(App.club.getDays());

        // Initialize Firebase Authentication and Database reference
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Students");

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar_join_club.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        tv_club_email.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = tv_club_email.getText().toString();
                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
                startActivity(Intent.createChooser(intent, "Send Email"));
            }
        });

        // Check if the student is already in the club before showing the button
        String studentUID = mAuth.getCurrentUser().getUid();
        checkIfStudentIsInClub(clubName, studentUID);

        btn_join_club.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String club_name = App.club.getClub_name();

                progressBar.setVisibility(View.VISIBLE);

                // Get the current logged-in user's UID
                String studentUID = mAuth.getCurrentUser().getUid();

                // Add the student to the club's list of members
                addStudentToClub(club_name, studentUID);

                // Add the club to the student's list of clubs
                addClubToStudent(studentUID, club_name);

                progressBar.setVisibility(View.GONE);
                Toast.makeText(JoinClub.this, "Club joined successfully", Toast.LENGTH_SHORT).show();
                finish();
            }

        });
    }

    // Method to check if the student is already in the club
    private void checkIfStudentIsInClub(String clubName, String studentUID) {
        DatabaseReference clubRef = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName).child("members");

        // Check if the student is already a member
        clubRef.child(studentUID).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Student is already a member, hide the join button
                    btn_join_club.setVisibility(View.GONE);
                } else {
                    // Student is not a member, show the join button
                    btn_join_club.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(JoinClub.this, "Failed to check membership", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to add the club to the student's list of clubs
    private void addClubToStudent(String studentUID, String clubName) {
        databaseReference.child(studentUID).child("clubs").child(clubName).setValue(true)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(JoinClub.this, "Student club membership updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(JoinClub.this, "Failed to update student club membership", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Method to add the student to the club's list of members
    private void addStudentToClub(String clubName, String studentUID) {
        DatabaseReference clubRef = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName);
        clubRef.child("members").child(studentUID).setValue(true)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(JoinClub.this, "Student added to club's member list", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(JoinClub.this, "Failed to add student to club", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}