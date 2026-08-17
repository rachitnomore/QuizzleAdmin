package com.example.quizzleadmin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private Button btnAddQuestion, btnManageQuestions, btnUsers, btnReattemptRequests, btnUserActivity;
    private MaterialCardView cardUsers, cardQuestions, cardAttempts, cardRequests;
    private TextView tvUserCount, tvQuestionCount, tvAttemptCount, tvRequestCount;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        
        if (mAuth.getCurrentUser() == null) {
            // Safety check: redirect to login if session is lost
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tvUserCount = findViewById(R.id.tvUserCount);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        tvAttemptCount = findViewById(R.id.tvAttemptCount);
        tvRequestCount = findViewById(R.id.tvRequestCount);

        cardUsers = findViewById(R.id.cardUsers);
        cardQuestions = findViewById(R.id.cardQuestions);
        cardAttempts = findViewById(R.id.cardAttempts);
        cardRequests = findViewById(R.id.cardRequests);

        btnAddQuestion = findViewById(R.id.btnAddQuestion);
        btnManageQuestions = findViewById(R.id.btnManageQuestions);
        btnUsers = findViewById(R.id.btnUsers);
        btnReattemptRequests = findViewById(R.id.btnReattemptRequests);
        btnUserActivity = findViewById(R.id.btnUserActivity);
    }

    private void setupClickListeners() {
        btnAddQuestion.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, AddQuestionActivity.class));
        });

        View.OnClickListener manageQuestionsListener = v -> {
            startActivity(new Intent(DashboardActivity.this, ManageQuestionsActivity.class));
        };
        btnManageQuestions.setOnClickListener(manageQuestionsListener);
        cardQuestions.setOnClickListener(manageQuestionsListener);

        View.OnClickListener usersListener = v -> {
            startActivity(new Intent(DashboardActivity.this, UsersActivity.class));
        };
        btnUsers.setOnClickListener(usersListener);
        cardUsers.setOnClickListener(usersListener);

        View.OnClickListener reattemptListener = v -> {
            startActivity(new Intent(DashboardActivity.this, ReattemptRequestsActivity.class));
        };
        btnReattemptRequests.setOnClickListener(reattemptListener);
        cardRequests.setOnClickListener(reattemptListener);

        View.OnClickListener userActivityListener = v -> {
            startActivity(new Intent(DashboardActivity.this, UserActivityActivity.class));
        };
        btnUserActivity.setOnClickListener(userActivityListener);
        cardAttempts.setOnClickListener(userActivityListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchStatistics();
    }

    private void fetchStatistics() {
        // Reset to loading state
        tvUserCount.setText("...");
        tvQuestionCount.setText("...");
        tvAttemptCount.setText("...");
        tvRequestCount.setText("...");

        // 1. Users Count
        db.collection("Users").count().get(AggregateSource.SERVER).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                tvUserCount.setText(String.valueOf(task.getResult().getCount()));
            } else {
                Log.e(TAG, "Error fetching user count", task.getException());
                tvUserCount.setText("--");
            }
        });

        // 2. Questions Count
        db.collection("Questions").count().get(AggregateSource.SERVER).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                tvQuestionCount.setText(String.valueOf(task.getResult().getCount()));
            } else {
                Log.e(TAG, "Error fetching question count", task.getException());
                tvQuestionCount.setText("--");
            }
        });

        // 3. Total Attempts Count (Collection Group query)
        db.collectionGroup("QuizResults").count().get(AggregateSource.SERVER).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                tvAttemptCount.setText(String.valueOf(task.getResult().getCount()));
            } else {
                Log.e(TAG, "Error fetching attempts count", task.getException());
                tvAttemptCount.setText("--");
            }
        });

        // 4. Pending Requests Count
        db.collection("ReattemptRequests")
                .whereEqualTo("status", "pending")
                .count().get(AggregateSource.SERVER).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                tvRequestCount.setText(String.valueOf(task.getResult().getCount()));
            } else {
                Log.e(TAG, "Error fetching requests count", task.getException());
                tvRequestCount.setText("--");
            }
        });
    }
}
