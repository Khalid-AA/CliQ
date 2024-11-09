package com.example.cliq;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Objects;

public class AddClub extends AppCompatActivity {

    TextInputEditText et_club_name, et_club_email, et_objective, et_meeting_venue;
    TextView tv_selected_time_from, tv_selected_time_to;
    Toolbar toolbar;
    Button btn_add_club, btn_pick_time_from, btn_pick_time_to;
    ProgressBar progressBar;
    CheckBox cb_mon, cb_tue, cb_wed, cb_thur, cb_fri, cb_sat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_club);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        et_club_name = findViewById(R.id.et_club_name);
        et_club_email = findViewById(R.id.et_club_email);
        et_objective = findViewById(R.id.et_objective);
        et_meeting_venue = findViewById(R.id.et_meeting_venue);
        tv_selected_time_from = findViewById(R.id.tv_selected_time_from);
        tv_selected_time_to = findViewById(R.id.tv_selected_time_to);
        toolbar = findViewById(R.id.toolbar_add_club);
        btn_add_club = findViewById(R.id.btn_add_club);
        btn_pick_time_from = findViewById(R.id.btn_pick_time_from);
        btn_pick_time_to = findViewById(R.id.btn_pick_time_to);
        progressBar = findViewById(R.id.progressBar);

        cb_mon = findViewById(R.id.cb_mon);
        cb_tue = findViewById(R.id.cb_tue);
        cb_wed = findViewById(R.id.cb_wed);
        cb_thur = findViewById(R.id.cb_thur);
        cb_fri = findViewById(R.id.cb_fri);
        cb_sat = findViewById(R.id.cb_sat);

        setSupportActionBar(toolbar);


        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });


        btn_add_club.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Check if at least one day is selected
                if (!cb_mon.isChecked() && !cb_tue.isChecked() && !cb_wed.isChecked() && !cb_thur.isChecked() &&
                        !cb_fri.isChecked() && !cb_sat.isChecked()) {
                    Toast.makeText(AddClub.this, "Please select at least one day", Toast.LENGTH_SHORT).show();
                    return;
                }


                String club_name, club_email, objective, venue, time_from, time_to;
                club_name = et_club_name.getText().toString();
                club_email = et_club_email.getText().toString();
                objective = et_objective.getText().toString();
                venue = et_meeting_venue.getText().toString();
                time_from = tv_selected_time_from.getText().toString();
                time_to = tv_selected_time_to.getText().toString();

                // Regular expression to match special characters (e.g. !, ?, ., etc.)
                String specialCharactersRegex = ".*[!@#$%^&*(),.?\":{}|<>].*";

                if (club_name.isEmpty()) {
                    et_club_name.setError("Club Name is Required");
                    et_club_name.requestFocus();
                }else if (club_name.matches(specialCharactersRegex)) {
                    et_club_name.setError("Club Name should not contain special characters like !, ?, ., etc.");
                    et_club_name.requestFocus();
                }  else if (club_email.isEmpty()) {
                    et_club_email.setError("Club Email is Required");
                    et_club_email.requestFocus();
                } else if (objective.isEmpty()) {
                    et_objective.setError("Objective is Required");
                    et_objective.requestFocus();
                } else if (venue.isEmpty()) {
                    et_meeting_venue.setError("Meeting Venue is Required");
                    et_meeting_venue.requestFocus();
                } else if (time_from.equals("Time")) {
                    tv_selected_time_from.setError("Starting Time is Required");
                    tv_selected_time_from.requestFocus();
                } else if (time_to.equals("Time")) {
                    tv_selected_time_to.setError("Ending Time is Required");
                    tv_selected_time_to.requestFocus();
                }
                else {
                    progressBar.setVisibility(View.VISIBLE);
                    FirebaseDatabase db = FirebaseDatabase.getInstance();
                    DatabaseReference ref = db.getReference("Clubs");

                    // Collect the selected days
                    StringBuilder days = new StringBuilder();
                    if (cb_mon.isChecked()) days.append("Monday, ");
                    if (cb_tue.isChecked()) days.append("Tuesday, ");
                    if (cb_wed.isChecked()) days.append("Wednesday, ");
                    if (cb_thur.isChecked()) days.append("Thursday, ");
                    if (cb_fri.isChecked()) days.append("Friday, ");
                    if (cb_sat.isChecked()) days.append("Saturday, ");

                    if (days.length() > 0) {
                        days.setLength(days.length() - 2); // Remove the last comma and space
                    }

                    // Create a new Club object
                    Club newClub = new Club(club_name, club_email, objective, venue, time_from, time_to, days.toString());

                    // Add the club to the database
                    ref.child(club_name).setValue(newClub).addOnCompleteListener(task -> {
                        progressBar.setVisibility(View.GONE);
                        if (task.isSuccessful()) {
                            Toast.makeText(AddClub.this, "Club added successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AddClub.this, "Failed to add club", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }

        });


        btn_pick_time_from.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Getting the current time (hour and minute)
                final Calendar c = Calendar.getInstance();
                int hour = c.get(Calendar.HOUR_OF_DAY);
                int minute = c.get(Calendar.MINUTE);

                // Initializing the TimePickerDialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(AddClub.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                                // Format the selected time in 12-hour format with AM/PM
                                Calendar selectedTime = Calendar.getInstance();
                                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                selectedTime.set(Calendar.MINUTE, minute);

                                // Use SimpleDateFormat to format time to 12-hour format
                                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                                String formattedTime = sdf.format(selectedTime.getTime());

                                // Set the formatted time to the TextView
                                tv_selected_time_from.setText(formattedTime);
                            }
                        }, hour, minute, false); // false for 12-hour format
                // Show the time picker dialog
                timePickerDialog.show();
            }
        });


        btn_pick_time_to.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Getting the current time (hour and minute)
                final Calendar c = Calendar.getInstance();
                int hour = c.get(Calendar.HOUR_OF_DAY);
                int minute = c.get(Calendar.MINUTE);

                // Initializing the TimePickerDialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(AddClub.this,
                        new TimePickerDialog.OnTimeSetListener() {
                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                                // Format the selected time in 12-hour format with AM/PM
                                Calendar selectedTime = Calendar.getInstance();
                                selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                selectedTime.set(Calendar.MINUTE, minute);

                                // Use SimpleDateFormat to format time to 12-hour format
                                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                                String formattedTime = sdf.format(selectedTime.getTime());

                                // Set the formatted time to the TextView
                                tv_selected_time_to.setText(formattedTime);
                            }
                        }, hour, minute, false); // false for 12-hour format
                // Show the time picker dialog
                timePickerDialog.show();
            }
        });

    }
}