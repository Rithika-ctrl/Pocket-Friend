package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class Registration extends AppCompatActivity {

    private EditText mEmail, mPass;
    private Button btnRegister;
    private TextView mSignIn;
    private ProgressDialog mDialog;

    private FirebaseAuth mAuth;
    private DatabaseReference mUserDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        mAuth = FirebaseAuth.getInstance();
        mDialog = new ProgressDialog(this);

        registrationDetails();
    }

    private void registrationDetails() {
        mEmail = findViewById(R.id.email_reg);
        mPass = findViewById(R.id.password_reg);
        btnRegister = findViewById(R.id.btn_reg);
        mSignIn = findViewById(R.id.signin_here);

        mSignIn.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), home_screen.class));
            finish();
        });

        btnRegister.setOnClickListener(v -> {
            String email = mEmail.getText().toString().trim();
            String pass = mPass.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                mEmail.setError("Email Required..");
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                mPass.setError("Password Required..");
                return;
            }

            mDialog.setMessage("Registering User..");
            mDialog.show();

            mAuth.createUserWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        mDialog.dismiss();
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();
                            mUserDatabase = FirebaseDatabase.getInstance().getReference()
                                    .child("UserInfo").child(userId);

                            HashMap<String, Object> userInfo = new HashMap<>();
                            userInfo.put("Email", email);

                            mUserDatabase.setValue(userInfo);

                            Toast.makeText(Registration.this, "Registration Successful!", Toast.LENGTH_SHORT).show();

                            // Go directly to home page (No verification)
                            startActivity(new Intent(getApplicationContext(), first_home_page.class));
                            finish();
                        } else {
                            Toast.makeText(Registration.this, "Registration Failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
