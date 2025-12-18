package com.example.flashcardck;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView imageViewMenu;
    private View itemQuizHighlighted;

    private LinearLayout layoutRecentContainer;
    private View itemQuiz1, itemQuiz2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize views
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        imageViewMenu = findViewById(R.id.imageViewMenu);
        layoutRecentContainer = findViewById(R.id.layoutRecentContainer);
        itemQuiz1 = findViewById(R.id.itemQuiz1);
        itemQuiz2 = findViewById(R.id.itemQuiz2);
        itemQuizHighlighted = findViewById(R.id.itemQuizHighlighted);
        itemQuizHighlighted.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, TopicsActivity.class);
                intent.putExtra("test_title", "Bài kiểm theo chủ đề ");
                startActivity(intent);
            }
        });



        // Setup navigation drawer
        navigationView.setNavigationItemSelectedListener(this);
        
        // Highlight home item by default
        MenuItem homeItem = navigationView.getMenu().findItem(R.id.nav_home);
        if (homeItem != null) {
            homeItem.setChecked(true);
        }

        // Setup menu button
        imageViewMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        // Setup other buttons
        findViewById(R.id.imageViewAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, CreateSetActivity.class);
                startActivity(intent);
            }
        });

        findViewById(R.id.buttonUpgrade).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this, "Nâng cấp", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.imageViewProfile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

        // Sample quizzes
        setupSampleQuizzes();

        // Load recent sets với 3 chủ đề cố định
        loadRecentSets();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentSets();
    }

    private void loadRecentSets() {
        // Hiển thị 3 chủ đề cố định với dữ liệu local
        displayFixedTopics();
    }

    private void displayFixedTopics() {
        if (layoutRecentContainer == null) return;
        layoutRecentContainer.removeAllViews();

        // 3 chủ đề cố định với số lượng từ vựng
        String[][] fixedTopics = {
            {"Gia đình", "5"},
            {"Từ vựng tiếng Anh cơ bản", "7"},
            {"Thể thao", "6"}
        };

        LayoutInflater inflater = LayoutInflater.from(this);

        for (String[] topic : fixedTopics) {
            String title = topic[0];
            int termCount = Integer.parseInt(topic[1]);

            View itemView = inflater.inflate(R.layout.item_recent_study, layoutRecentContainer, false);
            TextView textTitle = itemView.findViewById(R.id.textViewSetTitle);
            TextView textInfo = itemView.findViewById(R.id.textViewSetInfo);

            textTitle.setText(title);
            textInfo.setText(termCount + " thuật ngữ · Tác giả");

            final String finalTitle = title;
            
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Mở StudyActivity với set_title để load đúng từ vựng theo chủ đề
                    Intent intent = new Intent(HomeActivity.this, StudyActivity.class);
                    intent.putExtra("set_title", finalTitle);
                    startActivity(intent);
                }
            });

            layoutRecentContainer.addView(itemView);
        }
    }


    private void setupSampleQuizzes() {
        if (itemQuiz1 != null) {
            TextView title = itemQuiz1.findViewById(R.id.textViewQuizTitle);
            TextView number = itemQuiz1.findViewById(R.id.textViewQuizNumber);
            title.setText("Bài kiểm tra 1");
            number.setText("1");
            itemQuiz1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, TestActivity.class);
                    intent.putExtra("test_title", "Bài kiểm tra 1");
                    startActivity(intent);
                }
            });
        }

        if (itemQuiz2 != null) {
            TextView title = itemQuiz2.findViewById(R.id.textViewQuizTitle);
            TextView number = itemQuiz2.findViewById(R.id.textViewQuizNumber);
            title.setText("Bài kiểm tra 2");
            number.setText("2");
            itemQuiz2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, TestActivity.class);
                    intent.putExtra("test_title", "Bài kiểm tra 2");
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.nav_home) {
            // Already on home
            Toast.makeText(this, "Trang chủ", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_library) {
            startActivity(new Intent(this, LibraryActivity.class));
        } else if (id == R.id.nav_notifications) {
            startActivity(new Intent(this, NotificationsActivity.class));
        } else if (id == R.id.nav_folders) {
            startActivity(new Intent(this, FoldersActivity.class));
        } else if (id == R.id.nav_new_folder) {
            startActivity(new Intent(this, NewFolderActivity.class));
        } else if (id == R.id.nav_flashcards) {
            startActivity(new Intent(this, FlashcardsLibraryActivity.class));
        } else if (id == R.id.nav_solutions) {
            startActivity(new Intent(this, SolutionsActivity.class));
        } else if (id == R.id.nav_grammar) {
            Intent intent = new Intent(HomeActivity.this, GrammarActivity.class);
            startActivity(intent);
        }
        
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}

