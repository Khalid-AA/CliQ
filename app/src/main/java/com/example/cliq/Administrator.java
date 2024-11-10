package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Administrator extends AppCompatActivity {

    private static final String TAG = "Administrator";

    TextView tv_add_club, tv_remove_club, tv_club_members, tv_add_event, tv_remove_event, tv_logout;
    ImageView btn_logout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_administrator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Initializing
        tv_add_club = findViewById(R.id.tv_addClub);
        tv_remove_club = findViewById(R.id.tv_editClub);
        tv_club_members = findViewById(R.id.tv_editMember);
        tv_add_event = findViewById(R.id.tv_addEvent);
        tv_remove_event = findViewById(R.id.tv_editEvent);
        btn_logout = findViewById(R.id.btn_logout);


        tv_add_club.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Administrator.this, AddClub.class));
            }
        });

        tv_remove_club.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Administrator.this, RemovableClubs.class));
            }
        });

        tv_club_members.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Administrator.this, NoOfMembers.class));
            }
        });

        tv_add_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Administrator.this, AddEvent.class));
            }
        });

        tv_remove_event.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Administrator.this, RemovableEvents.class));
            }
        });

        btn_logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(Administrator.this, "Logged Out", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Administrator.this, LogIn.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

    }

    @Override
    public void onBackPressed() {
        finishAffinity(); // Handle back press from Administrator: Exit the app
    }
}