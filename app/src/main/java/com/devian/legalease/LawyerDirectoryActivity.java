package com.devian.legalease;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class LawyerDirectoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewLawyers;
    private EditText editTextSearch;

    private LawyerAdapter lawyerAdapter;
    private List<Lawyer> lawyerList;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lawyer_directory);

        db = FirebaseFirestore.getInstance();

        recyclerViewLawyers = findViewById(R.id.recyclerViewLawyers);
        editTextSearch = findViewById(R.id.editTextSearch);

        lawyerList = new ArrayList<>();
        lawyerAdapter = new LawyerAdapter(lawyerList);

        recyclerViewLawyers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewLawyers.setAdapter(lawyerAdapter);

        loadLawyers();

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    

    private void loadLawyers() {
        db.collection("lawyers")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            lawyerList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Lawyer lawyer = document.toObject(Lawyer.class);
                                lawyerList.add(lawyer);
                            }
                            lawyerAdapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    private void filter(String text) {
        List<Lawyer> filteredList = new ArrayList<>();
        for (Lawyer lawyer : lawyerList) {
            if (lawyer.getSpecialization().toLowerCase().contains(text.toLowerCase()) || lawyer.getLocation().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(lawyer);
            }
        }
        lawyerAdapter = new LawyerAdapter(filteredList);
        recyclerViewLawyers.setAdapter(lawyerAdapter);
    }
}