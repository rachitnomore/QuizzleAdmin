package com.example.quizzleadmin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ManageQuestionsActivity extends AppCompatActivity {

    private RecyclerView rvQuestions;
    private QuestionAdapter adapter;
    private ProgressBar progressBar;
    private List<Question> questionList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_questions);

        rvQuestions = findViewById(R.id.rvQuestions);
        progressBar = findViewById(R.id.progressBar);
        
        rvQuestions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new QuestionAdapter(questionList, new QuestionAdapter.OnQuestionClickListener() {
            @Override
            public void onEdit(Question question) {
                Intent intent = new Intent(ManageQuestionsActivity.this, AddQuestionActivity.class);
                intent.putExtra("QUESTION", question);
                startActivity(intent);
            }

            @Override
            public void onDelete(Question question) {
                deleteQuestion(question);
            }
        });
        rvQuestions.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQuestions();
    }

    private void loadQuestions() {
        setLoading(true);
        QuestionRepository.getInstance().getQuestions(questions -> {
            setLoading(false);
            questionList.clear();
            questionList.addAll(questions);
            adapter.notifyDataSetChanged();
            if (questions.isEmpty()) {
                Toast.makeText(this, "No questions found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteQuestion(Question question) {
        setLoading(true);
        QuestionRepository.getInstance().deleteQuestion(question.getId(), task -> {
            setLoading(false);
            if (task.isSuccessful()) {
                Toast.makeText(this, "Question deleted", Toast.LENGTH_SHORT).show();
                loadQuestions();
            } else {
                Toast.makeText(this, "Failed to delete question", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
