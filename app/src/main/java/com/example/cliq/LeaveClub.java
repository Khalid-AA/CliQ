package com.example.cliq;

import android.content.Intent;
import android.net.Uri;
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
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class LeaveClub extends AppCompatActivity {

    TextView tv_club_objective, tv_club_email, tv_meeting_days, tv_meeting_from, tv_meeting_to, tv_meeting_venue;
    Toolbar toolbar_leave_club;
    Button btn_leave_club;
    ProgressBar progressBar;

    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leave_club);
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
        btn_leave_club = findViewById(R.id.btn_leave_club);

        toolbar_leave_club = findViewById(R.id.toolbar_leave_club);
        progressBar = findViewById(R.id.progressBar);

        String clubName = App.club.getClub_name();
        toolbar_leave_club.setTitle(clubName);
        setSupportActionBar(toolbar_leave_club);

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
        toolbar_leave_club.setNavigationOnClickListener(new View.OnClickListener() {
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



        btn_leave_club.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String club_name = App.club.getClub_name();

                progressBar.setVisibility(View.VISIBLE);

                // Get the current logged-in user's UID
                String studentUID = mAuth.getCurrentUser().getUid();

                // Remove the student from the club's list of members
                removeStudentFromClub(club_name, studentUID);

                // Remove the club from the student's list of clubs
                removeClubFromStudent(studentUID, club_name);

                progressBar.setVisibility(View.GONE);
                Toast.makeText(LeaveClub.this, "Left the club successfully", Toast.LENGTH_SHORT).show();
                finish();
            }

        });

    }

    // Method to remove the club from the student's list of clubs
    private void removeClubFromStudent(String studentUID, String clubName) {
        databaseReference.child(studentUID).child("clubs").child(clubName).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LeaveClub.this, "Student club membership removed", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LeaveClub.this, "Failed to remove student from club", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Method to remove the student from the club's list of members
    private void removeStudentFromClub(String clubName, String studentUID) {
        DatabaseReference clubRef = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName);
        clubRef.child("members").child(studentUID).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LeaveClub.this, "Student removed from club's member list", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LeaveClub.this, "Failed to remove student from club", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}