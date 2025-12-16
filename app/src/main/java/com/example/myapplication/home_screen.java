package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class home_screen extends AppCompatActivity {

    private EditText mEmail, mPass;
    private CheckBox remember;
    private ProgressDialog mDialog;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_screen);

        mAuth = FirebaseAuth.getInstance();
        mDialog = new ProgressDialog(this);

        loginDetails();
    }

    private void loginDetails() {
        mEmail = findViewById(R.id.email_login);
        mPass = findViewById(R.id.password_login);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView mforget_password = findViewById(R.id.forgot_password);
        TextView mSignUpHere = findViewById(R.id.signup_reg);
        remember = findViewById(R.id.checkBox2);

        // Remember Me feature
        SharedPreferences preferences = getSharedPreferences("checkbox", MODE_PRIVATE);
        String checkbox = preferences.getString("remember", "");
        if (checkbox.equals("true")) {
            startActivity(new Intent(home_screen.this, first_home_page.class));
            finish();
        }

        remember.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = preferences.edit();
            if (isChecked) {
                editor.putString("remember", "true");
                Toast.makeText(this, "Remember me Checked..", Toast.LENGTH_SHORT).show();
            } else {
                editor.putString("remember", "false");
                Toast.makeText(this, "Remember me Unchecked..", Toast.LENGTH_SHORT).show();
            }
            editor.apply();
        });

        mSignUpHere.setOnClickListener(v -> startActivity(new Intent(home_screen.this, Registration.class)));
        mforget_password.setOnClickListener(v -> startActivity(new Intent(home_screen.this, resetpassword.class)));

        btnLogin.setOnClickListener(v -> {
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

            mDialog.setMessage("Logging in..");
            mDialog.show();

            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        mDialog.dismiss();
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Login Successful..", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(home_screen.this, first_home_page.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Login Failed! " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
