package com.example.flashcardck;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_USERS = "registered_users";
    private static final String KEY_NEXT_ID = "next_user_id";
    
    private static final Gson gson = new Gson();

    // Lưu tài khoản mới
    public static boolean registerUser(Context context, String email, String username, String password) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        
        // Lấy danh sách users hiện tại
        List<UserAccount> users = getUsers(context);
        
        // Kiểm tra email đã tồn tại chưa
        for (UserAccount user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return false; // Email đã tồn tại
            }
        }
        
        // Tạo user mới
        int nextId = prefs.getInt(KEY_NEXT_ID, 1);
        UserAccount newUser = new UserAccount(nextId, email, username, password);
        users.add(newUser);
        
        // Lưu lại
        String usersJson = gson.toJson(users);
        prefs.edit()
                .putString(KEY_USERS, usersJson)
                .putInt(KEY_NEXT_ID, nextId + 1)
                .apply();
        
        return true;
    }

    // Lấy danh sách users
    public static List<UserAccount> getUsers(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String usersJson = prefs.getString(KEY_USERS, "[]");
        
        try {
            Type listType = new TypeToken<ArrayList<UserAccount>>(){}.getType();
            return gson.fromJson(usersJson, listType);
        } catch (Exception e) {
            Log.e("UserManager", "Error parsing users", e);
            return new ArrayList<>();
        }
    }

    // Xác thực đăng nhập
    public static UserAccount validateLogin(Context context, String email, String password) {
        List<UserAccount> users = getUsers(context);
        
        for (UserAccount user : users) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPassword().equals(password)) {
                return user;
            }
        }
        
        return null;
    }

    // Chuyển UserAccount sang User object
    public static User convertToUser(UserAccount account) {
        User user = new User();
        user.setId(account.getId());
        user.setEmail(account.getEmail());
        user.setFullName(account.getUsername());
        user.setUsername(account.getUsername());
        return user;
    }

    // Class để lưu thông tin tài khoản (bao gồm password)
    public static class UserAccount {
        private int id;
        private String email;
        private String username;
        private String password;

        public UserAccount() {
        }

        public UserAccount(int id, String email, String username, String password) {
            this.id = id;
            this.email = email;
            this.username = username;
            this.password = password;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}


