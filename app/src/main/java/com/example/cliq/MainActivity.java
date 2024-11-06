package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    Toolbar toolbar;
    private Fragment currentFragment;
    ImageView btn_logout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initMainActivity();

    }

    private void initMainActivity(){
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        btn_logout = findViewById(R.id.btn_logout);
        toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Clubs");
        setSupportActionBar(toolbar);


        btn_logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(MainActivity.this, "Logged Out", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LogIn.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        replaceFragment(new ClubsFragment());
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.clubs) {
                toolbar.setTitle("Clubs");
                replaceFragment(new ClubsFragment());
                return true;
            }
            else if (itemId == R.id.my_clubs) {
                toolbar.setTitle("My Clubs");
                replaceFragment(new MyClubsFragment());
                return true;
            }
            else if (itemId == R.id.events) {
                toolbar.setTitle("Events");
                replaceFragment(new EventsFragment());
                return true;
            }
            return super.onOptionsItemSelected(item);

        });


    }
    private void replaceFragment(Fragment fragment){
        currentFragment = fragment;
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }

    @Override
    public void onBackPressed() {
        if (currentFragment instanceof ClubsFragment) {
            finishAffinity(); // Handle back press from ClubsFragment: Exit the app
        }
        else {
            replaceFragment(new ClubsFragment()); // Navigate to ClubsFragment
            bottomNavigationView.setSelectedItemId(R.id.clubs); // Highlight the Home item in the BottomNavigationView
        }
    }
}