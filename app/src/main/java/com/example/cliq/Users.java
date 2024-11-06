package com.example.cliq;

import android.app.Activity;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class Users {
    private String name;
    private String userType;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
;

    public Users(String name, String userType) {
        this.name = name;
        this.userType = userType;
    }

    public void addnewuserData(Activity activity){
        try {
            String currentUserId = auth.getCurrentUser().getUid();
            FirebaseDatabase db = FirebaseDatabase.getInstance();
            DatabaseReference myRef = db.getReference().child("Users").child(currentUserId);
            HashMap<String,Object> userData = new HashMap<>();
            userData.put("Name", name);
            userData.put("UserType", userType);
            myRef.setValue(userData);
            Toast.makeText(activity, "Registration successful", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getName() {
        return name;
    }

    public String getUserType() {
        return userType;
    }
}
