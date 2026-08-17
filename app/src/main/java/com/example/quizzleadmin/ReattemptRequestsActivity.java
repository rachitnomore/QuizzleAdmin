package com.example.quizzleadmin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ReattemptRequestsActivity extends AppCompatActivity implements ReattemptRequestAdapter.OnRequestListener {

    private static final String TAG = "ReattemptRequests";
    private RecyclerView rvRequests;
    private ReattemptRequestAdapter adapter;
    private List<ReattemptRequest> requestList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reattempt_requests);

        db = FirebaseFirestore.getInstance();
        requestList = new ArrayList<>();

        rvRequests = findViewById(R.id.rvRequests);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReattemptRequestAdapter(requestList, this);
        rvRequests.setAdapter(adapter);

        fetchRequests();
    }

    private void fetchRequests() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        String adminUid = FirebaseAuth.getInstance().getUid();
        Log.d(TAG, "DEBUG: Admin Auth UID: " + adminUid);
        Log.d(TAG, "DEBUG: Query Collection: ReattemptRequests");
        
        db.collection("ReattemptRequests")
                .whereEqualTo("status", "pending")
                .orderBy("requestedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    requestList.clear();
                    Log.d(TAG, "DEBUG: Query Success. Documents returned: " + queryDocumentSnapshots.size());
                    
                    if (queryDocumentSnapshots.isEmpty()) {
                        progressBar.setVisibility(View.GONE);
                        tvEmpty.setVisibility(View.VISIBLE);
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ReattemptRequest request = doc.toObject(ReattemptRequest.class);
                        request.setId(doc.getId());
                        requestList.add(request);
                    }
                    
                    // Fetch scores for each request
                    fetchScoresAndFinish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Log.e(TAG, "DEBUG: Query Failed for Collection: ReattemptRequests");
                    Log.e(TAG, "DEBUG: Error: " + e.getMessage(), e);
                    
                    String baseMessage = "Error fetching requests: " + e.getMessage();
                    String displayMessage = (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) 
                            ? "Firestore index required. Please check Logcat for the link to create it." 
                            : baseMessage;
                    Toast.makeText(this, displayMessage, Toast.LENGTH_LONG).show();
                });
    }

    private void fetchScoresAndFinish() {
        if (requestList.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            adapter.notifyDataSetChanged();
            return;
        }

        final int[] fetchedCount = {0};
        for (ReattemptRequest request : requestList) {
            Log.d(TAG, "DEBUG: Fetching score for user: " + request.getUserId() + ", quiz: " + request.getQuizId());
            db.collection("Users").document(request.getUserId())
                    .collection("QuizAttempts").document(request.getQuizId())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            Long score = doc.getLong("lastScore");
                            if (score != null) {
                                request.setLastScore(score);
                            }
                        }
                        fetchedCount[0]++;
                        if (fetchedCount[0] == requestList.size()) {
                            Log.d(TAG, "DEBUG: Finished fetching all scores.");
                            progressBar.setVisibility(View.GONE);
                            adapter.notifyDataSetChanged();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "DEBUG: Failed fetching score for user: " + request.getUserId(), e);
                        fetchedCount[0]++;
                        if (fetchedCount[0] == requestList.size()) {
                            progressBar.setVisibility(View.GONE);
                            adapter.notifyDataSetChanged();
                        }
                    });
        }
    }

    @Override
    public void onApprove(ReattemptRequest request) {
        db.collection("ReattemptRequests").document(request.getId())
                .update("status", "approved", "processedAt", FieldValue.serverTimestamp())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Re-attempt approved successfully.", Toast.LENGTH_SHORT).show();
                    fetchRequests();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onReject(ReattemptRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Reject Re-Attempt Request?")
                .setMessage("Are you sure you want to reject this request?")
                .setPositiveButton("Reject", (dialog, which) -> {
                    db.collection("ReattemptRequests").document(request.getId())
                            .update("status", "rejected", "processedAt", FieldValue.serverTimestamp())
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Re-attempt request rejected.", Toast.LENGTH_SHORT).show();
                                fetchRequests();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
