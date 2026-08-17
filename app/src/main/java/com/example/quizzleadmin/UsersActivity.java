package com.example.quizzleadmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import java.util.List;

public class UsersActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvNoUsers;
    private List<User> userList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        rvUsers = findViewById(R.id.rvUsers);
        progressBar = findViewById(R.id.progressBar);
        tvNoUsers = findViewById(R.id.tvNoUsers);

        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(userList, user -> {
            Intent intent = new Intent(UsersActivity.this, UserDetailsActivity.class);
            intent.putExtra("USER", user);
            startActivity(intent);
        });
        rvUsers.setAdapter(adapter);

        loadUsers();
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);
        UserRepository.getInstance().getUsers(users -> {
            progressBar.setVisibility(View.GONE);
            userList.clear();
            userList.addAll(users);
            adapter.notifyDataSetChanged();
            
            if (userList.isEmpty()) {
                tvNoUsers.setVisibility(View.VISIBLE);
            } else {
                tvNoUsers.setVisibility(View.GONE);
            }
        }, e -> {
            progressBar.setVisibility(View.GONE);
            String errorMsg = "Firestore Error: " + e.getMessage();
            Snackbar.make(findViewById(R.id.rootLayout), errorMsg, Snackbar.LENGTH_LONG).show();
        });
    }
}
