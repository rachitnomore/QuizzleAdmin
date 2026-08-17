package com.example.quizzleadmin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserActivityActivity extends AppCompatActivity {

    private static final String TAG = "UserActivity";
    private RecyclerView rvUserActivity;
    private UserActivityAdapter adapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tvEmpty;
    private EditText etSearch;
    private RadioGroup rgFilter;

    private FirebaseFirestore db;
    private List<UserActivityModel> allData = new ArrayList<>();
    private List<UserActivityModel> filteredData = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_activity);

        db = FirebaseFirestore.getInstance();

        initViews();
        setupListeners();
        fetchData();
    }

    private void initViews() {
        rvUserActivity = findViewById(R.id.rvUserActivity);
        progressBar = findViewById(R.id.progressBar);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearch = findViewById(R.id.etSearch);
        rgFilter = findViewById(R.id.rgFilter);

        rvUserActivity.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserActivityAdapter(filteredData);
        rvUserActivity.setAdapter(adapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::fetchData);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        rgFilter.setOnCheckedChangeListener((group, checkedId) -> filter());
    }

    private void fetchData() {
        if (!swipeRefresh.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        tvEmpty.setVisibility(View.GONE);

        db.collection("Users").get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<User> users = new ArrayList<>();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                User user = doc.toObject(User.class);
                if (user != null) {
                    user.setUid(doc.getId());
                    users.add(user);
                }
            }

            if (users.isEmpty()) {
                onDataLoaded(new ArrayList<>());
                return;
            }

            List<Task<QuerySnapshot>> tasks = new ArrayList<>();
            for (User user : users) {
                tasks.add(db.collection("Users").document(user.getUid())
                        .collection("QuizResults")
                        .orderBy("completedAt", Query.Direction.DESCENDING)
                        .get());
            }

            Tasks.whenAllComplete(tasks).addOnCompleteListener(allTasks -> {
                List<UserActivityModel> models = new ArrayList<>();
                for (int i = 0; i < users.size(); i++) {
                    User user = users.get(i);
                    UserActivityModel model = new UserActivityModel(user);
                    
                    Task<QuerySnapshot> task = tasks.get(i);
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        model.setAttempted(true);
                        List<QuizResult> results = task.getResult().toObjects(QuizResult.class);
                        model.setTotalAttempts(results.size());
                        
                        // Latest is the first one because of orderBy DESC
                        model.setLatestScore(results.get(0).getScore());
                        
                        int best = 0;
                        for (QuizResult r : results) {
                            if (r.getScore() > best) best = r.getScore();
                        }
                        model.setBestScore(best);
                    }
                    models.add(model);
                }
                onDataLoaded(models);
            });

        }).addOnFailureListener(e -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            Log.e(TAG, "Error fetching users", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void onDataLoaded(List<UserActivityModel> models) {
        progressBar.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
        
        allData.clear();
        allData.addAll(models);
        
        // Sort: Attempted first
        allData.sort((o1, o2) -> Boolean.compare(o2.isAttempted(), o1.isAttempted()));
        
        filter();
    }

    private void filter() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        int filterId = rgFilter.getCheckedRadioButtonId();

        filteredData.clear();
        for (UserActivityModel model : allData) {
            boolean matchesSearch = model.getUser().getUsername().toLowerCase().contains(query) ||
                    model.getUser().getEmail().toLowerCase().contains(query);
            
            boolean matchesFilter = true;
            if (filterId == R.id.rbAttempted) matchesFilter = model.isAttempted();
            else if (filterId == R.id.rbNotAttempted) matchesFilter = !model.isAttempted();

            if (matchesSearch && matchesFilter) {
                filteredData.add(model);
            }
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredData.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
