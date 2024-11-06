package com.example.cliq;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LandingScreen extends AppCompatActivity {
    Button btn_login, btn_register;
    ProgressBar progressBar2;
    private FirebaseAuth auth;
    //Hides the bottom nav
    public void hideSystemNav(){
        View mDecorview = getWindow().getDecorView();
        mDecorview.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );
    }

    //Move from one activity to another
    public void moveActivity(Activity previous, Class<? extends Activity>  next){
        Intent intent = new Intent(previous, next);
        startActivity(intent);
    }

    //Moving to appropriate activity
    public void adminOrCustomer(String uid, Activity activity){
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        DatabaseReference ref = db.getReference().child("Users").child(uid);
        FirebaseAuth auth;
        ref.child("UserType").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String userType = snapshot.getValue(String.class);
                Intent intent;
                if (userType.equals("Students")){
                    intent = new Intent(activity, MainActivity.class);
                }else {
                    intent = new Intent(activity, Administrator.class);
                }
                startActivity(intent);
                progressBar2.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    public void onStart() {
        super.onStart();
        progressBar2.setVisibility(View.VISIBLE);
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = auth.getCurrentUser();
        if(currentUser != null){
            adminOrCustomer(currentUser.getUid(), LandingScreen.this);
        }

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_landing_screen);

        progressBar2 = findViewById(R.id.progressBar2);
        auth = FirebaseAuth.getInstance();
        btn_login = findViewById(R.id.home_login);
        btn_register = findViewById(R.id.home_register);
        hideSystemNav();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveActivity(LandingScreen.this, LogIn.class);
            }
        });

        btn_register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveActivity(LandingScreen.this, Register.class);
            }
        });

    }
}