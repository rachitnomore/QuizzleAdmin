package com.example.quizzleadmin;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class UserDetailsActivity extends AppCompatActivity {

    private TextView tvUsername, tvEmail, tvCreated, tvLastLogin;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_details);

        tvUsername = findViewById(R.id.tvDetailUsername);
        tvEmail = findViewById(R.id.tvDetailEmail);
        tvCreated = findViewById(R.id.tvDetailCreated);
        tvLastLogin = findViewById(R.id.tvDetailLastLogin);

        User user = (User) getIntent().getSerializableExtra("USER");
        if (user != null) {
            displayUserDetails(user);
        }
    }

    private void displayUserDetails(User user) {
        tvUsername.setText(user.getUsername());
        tvEmail.setText(user.getEmail());

        Timestamp createdAt = user.getCreatedAt();
        if (createdAt != null) {
            tvCreated.setText("Created Date: " + sdf.format(createdAt.toDate()));
        } else {
            tvCreated.setText("Created Date: Not available");
        }

        Timestamp lastLogin = user.getLastLogin();
        if (lastLogin != null) {
            tvLastLogin.setText("Last Login: " + sdf.format(lastLogin.toDate()));
        } else {
            tvLastLogin.setText("Last Login: Not available");
        }
    }
}
