package com.example.cliq;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class Members extends AppCompatActivity {

    TextView tv_members;
    Toolbar toolbar_members;

    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_members);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar_members = findViewById(R.id.toolbar_members);
        tv_members = findViewById(R.id.tv_members);

        String clubName = App.club.getClub_name();
        toolbar_members.setTitle(clubName+" Members");
        setSupportActionBar(toolbar_members);

        // Initialize Firebase Database reference
        databaseReference = FirebaseDatabase.getInstance().getReference("Clubs").child(clubName).child("members");

        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar_members.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Fetch the members of the selected club
        fetchMembers(clubName);

    }

    // Method to fetch members of the selected club
    private void fetchMembers(String clubName) {
        // Reference to the "members" node of the selected club
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                StringBuilder membersNames = new StringBuilder();

                // Iterate through each member UID in the "members" node
                for (DataSnapshot memberSnapshot : dataSnapshot.getChildren()) {
                    String memberUID = memberSnapshot.getKey(); // Get member UID
                    fetchMemberName(memberUID, membersNames);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Members.this, "Failed to retrieve members.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Fetch the name of each member from the "users" node
    private void fetchMemberName(String memberUID, StringBuilder membersNames) {
        // Reference to the "users" node where user data is stored
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(memberUID);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Assuming the "users" node has a "name" field for each user
                String memberName = dataSnapshot.child("Name").getValue(String.class);

                // Append the member's name to the StringBuilder with a new line
                if (memberName != null) {
                    membersNames.append(memberName).append("\n");
                }

                // After fetching all members, update the TextView with the member names
                tv_members.setText(membersNames.toString());
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Members.this, "Failed to fetch member name.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}