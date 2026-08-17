package com.example.quizzleadmin;

import android.util.Log;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private static final String TAG = "UserRepo";
    private static UserRepository instance;
    private final CollectionReference usersRef;

    private UserRepository() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        usersRef = db.collection("Users");
    }

    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    public void getUsers(OnSuccessListener<List<User>> successListener, OnFailureListener failureListener) {
        String adminUid = FirebaseAuth.getInstance().getUid();
        Log.d(TAG, "DEBUG: Admin Auth UID: " + adminUid);
        Log.d(TAG, "DEBUG: Query Collection: Users");
        
        usersRef.get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<User> list = new ArrayList<>();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                User u = doc.toObject(User.class);
                u.setUid(doc.getId());
                list.add(u);
            }
            Log.d(TAG, "DEBUG: Query Success. Documents returned: " + list.size());
            successListener.onSuccess(list);
        }).addOnFailureListener(e -> {
            Log.e(TAG, "DEBUG: Query Failed for Collection: Users");
            Log.e(TAG, "DEBUG: Error: " + e.getMessage(), e);
            failureListener.onFailure(e);
        });
    }
}
