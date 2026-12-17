package com.example.assignment4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText sectionInput;
    private Button saveButton;
    private TextView nextIdText;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private DocumentReference counterRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        nameInput = findViewById(R.id.nameInput);
        sectionInput = findViewById(R.id.sectionInput);
        saveButton = findViewById(R.id.saveButton);
        nextIdText = findViewById(R.id.nextIdText);
        progressBar = findViewById(R.id.progressBar);
        Button viewButton = findViewById(R.id.viewButton);

        db = FirebaseFirestore.getInstance();
        counterRef = db.collection("counters").document("students");

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveStudent();
            }
        });

        viewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, StudentListActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        showNextId();
    }

    private String makeId(long number) {
        return String.format(Locale.US, "Student-%02d", number);
    }

    private void showNextId() {
        counterRef.get().addOnSuccessListener(snapshot -> {
            long count = getCount(snapshot);
            nextIdText.setText("Next ID: " + makeId(count + 1));
        }).addOnFailureListener(e -> nextIdText.setText("Could not load the counter"));
    }

    private long getCount(DocumentSnapshot snapshot) {
        Long count = snapshot.getLong("count");
        if (count == null) {
            return 0;
        }
        return count;
    }

    private void saveStudent() {
        String name = nameInput.getText().toString().trim();
        String section = sectionInput.getText().toString().trim();

        if (name.isEmpty() && section.isEmpty()) {
            nameInput.setError(getString(R.string.msg_name_empty));
            sectionInput.setError(getString(R.string.msg_section_empty));
            nameInput.requestFocus();
            Toast.makeText(this, R.string.msg_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.msg_name_empty));
            nameInput.requestFocus();
            Toast.makeText(this, R.string.msg_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        if (section.isEmpty()) {
            sectionInput.setError(getString(R.string.msg_section_empty));
            sectionInput.requestFocus();
            Toast.makeText(this, R.string.msg_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        setSaving(true);

        counterRef.get().addOnSuccessListener(snapshot -> {
            long newCount = getCount(snapshot) + 1;
            String docId = makeId(newCount);

            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);

            db.collection("students").document(docId).set(student)
                    .addOnSuccessListener(unused -> updateCounter(newCount, docId))
                    .addOnFailureListener(e -> {
                        setSaving(false);
                        Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }).addOnFailureListener(e -> {
            setSaving(false);
            Toast.makeText(this, "Could not read the counter: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void updateCounter(long newCount, String docId) {
        Map<String, Object> counter = new HashMap<>();
        counter.put("count", newCount);

        counterRef.set(counter).addOnSuccessListener(unused -> {
            setSaving(false);
            Toast.makeText(this, "Saved as " + docId, Toast.LENGTH_SHORT).show();
            nameInput.setText("");
            sectionInput.setText("");
            nameInput.requestFocus();
            nextIdText.setText("Next ID: " + makeId(newCount + 1));
        }).addOnFailureListener(e -> {
            setSaving(false);
            Toast.makeText(this, "Saved but counter not updated: " + e.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void setSaving(boolean saving) {
        saveButton.setEnabled(!saving);
        progressBar.setVisibility(saving ? View.VISIBLE : View.GONE);
    }
}
