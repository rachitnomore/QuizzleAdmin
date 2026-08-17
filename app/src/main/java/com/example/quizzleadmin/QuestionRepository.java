package com.example.quizzleadmin;

import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class QuestionRepository {
    private static final String TAG = "FirestoreRepo";
    private static QuestionRepository instance;
    private final CollectionReference questionsRef;

    private QuestionRepository() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        questionsRef = db.collection("Questions");
    }

    public static synchronized QuestionRepository getInstance() {
        if (instance == null) {
            instance = new QuestionRepository();
        }
        return instance;
    }

    public void getQuestions(OnSuccessListener<List<Question>> listener) {
        Log.d(TAG, "Firestore Operation: Read started");
        questionsRef.get().addOnSuccessListener(queryDocumentSnapshots -> {
            List<Question> list = new ArrayList<>();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Question q = doc.toObject(Question.class);
                q.setId(doc.getId());
                list.add(q);
            }
            Log.d(TAG, "Firestore Operation: Read success, count: " + list.size());
            listener.onSuccess(list);
        }).addOnFailureListener(e -> Log.e(TAG, "Firestore Operation: Read error", e));
    }

    public void addQuestion(Question question, OnCompleteListener<com.google.firebase.firestore.DocumentReference> listener) {
        Log.d(TAG, "Firestore Operation: Add started");
        questionsRef.add(question).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d(TAG, "Firestore Operation: Add success");
            } else {
                Log.e(TAG, "Firestore Operation: Add error", task.getException());
            }
            listener.onComplete(task);
        });
    }

    public void updateQuestion(Question question, OnCompleteListener<Void> listener) {
        Log.d(TAG, "Firestore Operation: Update started");
        questionsRef.document(question.getId()).set(question).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d(TAG, "Firestore Operation: Update success");
            } else {
                Log.e(TAG, "Firestore Operation: Update error", task.getException());
            }
            listener.onComplete(task);
        });
    }

    public void deleteQuestion(String id, OnCompleteListener<Void> listener) {
        Log.d(TAG, "Firestore Operation: Delete started");
        questionsRef.document(id).delete().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d(TAG, "Firestore Operation: Delete success");
            } else {
                Log.e(TAG, "Firestore Operation: Delete error", task.getException());
            }
            listener.onComplete(task);
        });
    }
}
