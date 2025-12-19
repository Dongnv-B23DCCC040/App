package com.example.flashcardck;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    // Khai báo View
    private EditText editTextEmail, editTextPassword;
    private ImageView imageViewPasswordToggle;
    private TextView textViewSignUp;
    private MaterialButton buttonGoogle, buttonLogin;

    // Biến logic
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // --- 1. ÁNH XẠ VIEW ---
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        imageViewPasswordToggle = findViewById(R.id.imageViewPasswordToggle);
        textViewSignUp = findViewById(R.id.textViewSignUp);
        buttonGoogle = findViewById(R.id.buttonGoogle);
        buttonLogin = findViewById(R.id.buttonLogin);

        // Nếu có email từ RegisterActivity, tự động điền vào
        String registeredEmail = getIntent().getStringExtra("registered_email");
        if (registeredEmail != null && !registeredEmail.isEmpty()) {
            editTextEmail.setText(registeredEmail);
        }

        // --- 3. XỬ LÝ SỰ KIỆN ---
        // Bật/Tắt xem mật khẩu
        imageViewPasswordToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPasswordVisible) {
                    editTextPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    imageViewPasswordToggle.setImageResource(R.drawable.ic_eye_off);
                    isPasswordVisible = false;
                } else {
                    editTextPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    imageViewPasswordToggle.setImageResource(R.drawable.ic_eye);
                    isPasswordVisible = true;
                }
                editTextPassword.setSelection(editTextPassword.getText().length());
            }
        });

        // Chuyển sang màn hình Đăng ký
        textViewSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        // Bấm nút Đăng nhập thường
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        // Bấm nút Google (local mock)
        buttonGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Đăng nhập Google local (không cần Google Sign-In thật)
                User user = new User();
                user.setId(3);
                user.setEmail("google.user@gmail.com");
                user.setFullName("Google User");
                user.setUsername("googleuser");
                
                Toast.makeText(LoginActivity.this, "Xin chào " + user.getFullName(), Toast.LENGTH_SHORT).show();
                
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("user_info", user);
                startActivity(intent);
                finish();
            }
        });

        // Quên mật khẩu
        findViewById(R.id.textViewForgotPassword).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
            }
        });
    }


    // --- 6. XỬ LÝ ĐĂNG NHẬP THƯỜNG (LOCAL - KHÔNG CẦN BACKEND) ---
    private void performLogin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty()) {
            editTextEmail.setError("Nhập email");
            editTextEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editTextPassword.setError("Nhập mật khẩu");
            editTextPassword.requestFocus();
            return;
        }

        // Đăng nhập local không cần backend
        User user = validateLocalLogin(email, password);
        
        if (user != null) {
            Toast.makeText(LoginActivity.this, "Xin chào " + user.getFullName(), Toast.LENGTH_SHORT).show();
            
            // Lưu thông tin user vào SharedPreferences hoặc Intent
            Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
            intent.putExtra("user_info", user);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(LoginActivity.this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
        }
    }

    // Xác thực đăng nhập local (từ tài khoản đã đăng ký)
    private User validateLocalLogin(String email, String password) {
        // Kiểm tra từ tài khoản đã đăng ký
        UserManager.UserAccount account = UserManager.validateLogin(this, email, password);
        if (account != null) {
            return UserManager.convertToUser(account);
        }
        
        // Fallback: Tài khoản test mặc định (nếu cần)
        if (email.equalsIgnoreCase("test@example.com") && password.equals("123456")) {
            User user = new User();
            user.setId(1);
            user.setEmail("test@example.com");
            user.setFullName("Người dùng Test");
            user.setUsername("testuser");
            return user;
        }
        
        if (email.equalsIgnoreCase("admin@example.com") && password.equals("admin123")) {
            User user = new User();
            user.setId(2);
            user.setEmail("admin@example.com");
            user.setFullName("Admin User");
            user.setUsername("admin");
            return user;
        }
        
        return null;
    }
}
