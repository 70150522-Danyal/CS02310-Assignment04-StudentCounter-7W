package com.example.assignment4;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class StudentListActivity extends AppCompatActivity {

    private TextView statusText;
    private ArrayList<String> students = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_student_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        statusText = findViewById(R.id.statusText);
        ListView studentList = findViewById(R.id.studentList);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, students);
        studentList.setAdapter(adapter);

        loadStudents();
    }

    private void loadStudents() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("students").orderBy(FieldPath.documentId()).get()
                .addOnSuccessListener(result -> {
                    students.clear();
                    for (QueryDocumentSnapshot doc : result) {
                        String name = doc.getString("name");
                        String section = doc.getString("section");
                        students.add(doc.getId() + "\nName: " + name + "\nSection: " + section);
                    }
                    adapter.notifyDataSetChanged();

                    if (students.isEmpty()) {
                        statusText.setText(R.string.no_students);
                    } else {
                        statusText.setText("Total students: " + students.size());
                    }
                })
                .addOnFailureListener(e ->
                        statusText.setText("Could not load students. Check your internet and try again.\n" + e.getMessage()));
    }
}
