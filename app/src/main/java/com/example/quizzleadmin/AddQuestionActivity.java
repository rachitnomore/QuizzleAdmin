package com.example.quizzleadmin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddQuestionActivity extends AppCompatActivity {

    private EditText etQuestion, etOptionA, etOptionB, etOptionC, etOptionD;
    private RadioGroup rgCorrectAnswer;
    private Button btnSave;
    private ProgressBar progressBar;
    private Question editingQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        etQuestion = findViewById(R.id.etQuestion);
        etOptionA = findViewById(R.id.etOptionA);
        etOptionB = findViewById(R.id.etOptionB);
        etOptionC = findViewById(R.id.etOptionC);
        etOptionD = findViewById(R.id.etOptionD);
        rgCorrectAnswer = findViewById(R.id.rgCorrectAnswer);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        editingQuestion = (Question) getIntent().getSerializableExtra("QUESTION");
        if (editingQuestion != null) {
            populateFields(editingQuestion);
            btnSave.setText("Update Question");
        }

        btnSave.setOnClickListener(v -> saveQuestion());
    }

    private void populateFields(Question q) {
        etQuestion.setText(q.getQuestion());
        etOptionA.setText(q.getQuestionA());
        etOptionB.setText(q.getQuestionB());
        etOptionC.setText(q.getQuestionC());
        etOptionD.setText(q.getQuestionD());

        String correct = q.getCorrectAnswer();
        if (correct == null) return;
        
        // Handle both letter format (A, B, C, D) and full text format
        if (correct.equalsIgnoreCase("A") || correct.equals(q.getQuestionA())) rgCorrectAnswer.check(R.id.rbA);
        else if (correct.equalsIgnoreCase("B") || correct.equals(q.getQuestionB())) rgCorrectAnswer.check(R.id.rbB);
        else if (correct.equalsIgnoreCase("C") || correct.equals(q.getQuestionC())) rgCorrectAnswer.check(R.id.rbC);
        else if (correct.equalsIgnoreCase("D") || correct.equals(q.getQuestionD())) rgCorrectAnswer.check(R.id.rbD);
    }

    private void saveQuestion() {
        String questionText = etQuestion.getText().toString().trim();
        String optionA = etOptionA.getText().toString().trim();
        String optionB = etOptionB.getText().toString().trim();
        String optionC = etOptionC.getText().toString().trim();
        String optionD = etOptionD.getText().toString().trim();

        int selectedId = rgCorrectAnswer.getCheckedRadioButtonId();

        if (questionText.isEmpty() || optionA.isEmpty() || optionB.isEmpty() ||
            optionC.isEmpty() || optionD.isEmpty() || selectedId == -1) {
            Toast.makeText(this, "Please fill all fields and select correct answer", Toast.LENGTH_SHORT).show();
            return;
        }

        String correctAnswer = "";
        if (selectedId == R.id.rbA) correctAnswer = "A";
        else if (selectedId == R.id.rbB) correctAnswer = "B";
        else if (selectedId == R.id.rbC) correctAnswer = "C";
        else if (selectedId == R.id.rbD) correctAnswer = "D";

        android.util.Log.d("FirestoreRepo", "Saving Question. Correct Answer Letter: " + correctAnswer);

        setLoading(true);

        Question question = (editingQuestion != null) ? editingQuestion : new Question();
        question.setQuestion(questionText);
        question.setQuestionA(optionA);
        question.setQuestionB(optionB);
        question.setQuestionC(optionC);
        question.setQuestionD(optionD);
        question.setCorrectAnswer(correctAnswer);

        if (editingQuestion == null) {
            QuestionRepository.getInstance().addQuestion(question, task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Question added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add question", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            QuestionRepository.getInstance().updateQuestion(question, task -> {
                setLoading(false);
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Question updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update question", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        etQuestion.setEnabled(!loading);
        etOptionA.setEnabled(!loading);
        etOptionB.setEnabled(!loading);
        etOptionC.setEnabled(!loading);
        etOptionD.setEnabled(!loading);
        rgCorrectAnswer.setEnabled(!loading);
    }
}
