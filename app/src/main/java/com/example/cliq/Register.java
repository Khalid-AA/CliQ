package com.example.cliq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Register extends LandingScreen {
    Button btn_register_login,btn_register_register;
    EditText et_name, et_email_register, et_password,et_adminkey,et_confirm_password;
    RadioGroup rg_usertype;
    RadioButton rb_students, rb_admin;
    LinearLayout linear_admin;
    private FirebaseAuth auth;
    FirebaseUser user;
    FirebaseDatabase db = FirebaseDatabase.getInstance();
    DatabaseReference myRef = db.getReference().child("Users");

    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = auth.getCurrentUser();
        if(currentUser != null){
            Intent intent = new Intent(Register.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        btn_register_login = findViewById(R.id.btn_register_login);
        btn_register_register = findViewById(R.id.btn_register_register);

        et_name = findViewById(R.id.et_name);
        et_email_register = findViewById(R.id.et_email_register);
        et_password = findViewById(R.id.et_password_register);
        et_adminkey = findViewById(R.id.et_adminkey);
        et_confirm_password = findViewById(R.id.et_confirm_password);

        rg_usertype = findViewById(R.id.rg_user_type);
        rb_students = findViewById(R.id.rb_students);
        rb_admin = findViewById(R.id.rb_admin);

        linear_admin = findViewById(R.id.linear_register);
        rg_usertype.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb_admin) {
                    linear_admin.setVisibility(View.VISIBLE);
                }else{
                    linear_admin.setVisibility(View.GONE);
                }
            }
        });

        btn_register_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveActivity(Register.this, LogIn.class);
            }
        });

        btn_register_register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userEmail = et_email_register.getText().toString();
                String userPassword = et_password.getText().toString();
                String userName = et_name.getText().toString();
                String userConfirmPassword = et_confirm_password.getText().toString();
                String userType = "";
                System.out.println("Variables created");

                if (userEmail.isEmpty() || userPassword.isEmpty() || userName.isEmpty() || userConfirmPassword.isEmpty()) {
                    Toast.makeText(Register.this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
                    return;
                } else if (!userConfirmPassword.equals(userPassword)) {
                    Toast.makeText(Register.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    int selectID = rg_usertype.getCheckedRadioButtonId();
                    if (selectID != -1){
                        RadioButton selectedUserType = findViewById(selectID);
                        userType = selectedUserType.getText().toString();
                    }
                    if (userType.equals("Admin") && !et_adminkey.getText().toString().equals("fall2024")){
                        Toast.makeText(Register.this, "Incorrect admin key", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                String finalUserType = userType;
                auth.createUserWithEmailAndPassword(userEmail,userPassword).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()){
                            user = auth.getCurrentUser();
                            Users newUser = new Users(userName, finalUserType);
                            newUser.addnewuserData(Register.this);
                            adminOrCustomer(user.getUid(), Register.this);
                        }
                    }
                });
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            hideSystemNav();
            return insets;
        });
    }

}