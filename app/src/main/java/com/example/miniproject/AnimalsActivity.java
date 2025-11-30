package com.example.miniproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AnimalsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private AnimalAdapter adapter;
    private ArrayList<Animal> animalList = new ArrayList<>();
    private RecyclerView rvAnimals;
    private TextView tvEmptyAnimals;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        setContentView(R.layout.activity_animals);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvAnimals = findViewById(R.id.rv_animals);
        tvEmptyAnimals = findViewById(R.id.tv_empty_animals);
        rvAnimals.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnimalAdapter(animalList);
        rvAnimals.setAdapter(adapter);

        FloatingActionButton fabAddAnimal = findViewById(R.id.fab_add_animal);
        fabAddAnimal.setOnClickListener(v -> {
            showAddAnimalDialog();
        });

        fetchAnimals();
    }

    private void showAddAnimalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_animal, null);
        builder.setView(dialogView);

        final EditText etAnimalName = dialogView.findViewById(R.id.et_animal_name);
        final AutoCompleteTextView actAnimalType = dialogView.findViewById(R.id.act_animal_type);
        final EditText etDateOfBirth = dialogView.findViewById(R.id.et_date_of_birth);
        final RadioGroup rgGender = dialogView.findViewById(R.id.rg_gender);
        final EditText etAnimalPurpose = dialogView.findViewById(R.id.et_animal_purpose);

        String[] animalTypes = getResources().getStringArray(R.array.animal_types);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, animalTypes);
        actAnimalType.setAdapter(adapter);

        builder.setTitle("Add Animal");
        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etAnimalName.getText().toString().trim();
            String type = actAnimalType.getText().toString().trim();
            String dobStr = etDateOfBirth.getText().toString().trim();
            String purpose = etAnimalPurpose.getText().toString().trim();

            int selectedGenderId = rgGender.getCheckedRadioButtonId();
            String gender = "";
            if (selectedGenderId == R.id.rb_male) {
                gender = "Male";
            } else if (selectedGenderId == R.id.rb_female) {
                gender = "Female";
            }

            if (name.isEmpty() || type.isEmpty() || dobStr.isEmpty() || gender.isEmpty()) {
                Toast.makeText(AnimalsActivity.this, "Please enter all details.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Keep Animal object for the generic list
            Animal animal = new Animal(name, 1, type, (gender.equals("Male") ? 1:0), (gender.equals("Female") ? 1:0), purpose, dobStr, gender);
            saveAnimalToFirestore(animal);
        });
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void saveAnimalToFirestore(Animal animal) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        db.collection("Users").document(currentUser.getUid()).collection("Animals").add(animal)
            .addOnSuccessListener(documentReference -> {
                Toast.makeText(AnimalsActivity.this, "Animal added successfully!", Toast.LENGTH_SHORT).show();
                // Now check if it's a cow and should be added to the specialized collection
                checkAndAddCowToCowsCollection(animal);
                fetchAnimals();
            })
            .addOnFailureListener(e -> Toast.makeText(AnimalsActivity.this, "Error adding animal: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void checkAndAddCowToCowsCollection(Animal animal) {
        if (animal.getType().equalsIgnoreCase("Cow")) {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser == null) {
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            try {
                Date birthDate = sdf.parse(animal.getDateOfBirth());
                Cow cow = new Cow(animal.getName(), animal.getGender(), birthDate);
                
                db.collection("Users").document(currentUser.getUid()).collection("Cows").add(cow)
                    .addOnSuccessListener(documentReference -> Toast.makeText(AnimalsActivity.this, animal.getName() + " added to Cows collection.", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(AnimalsActivity.this, "Error adding cow to Cows collection.", Toast.LENGTH_SHORT).show());

            } catch (ParseException e) {
                e.printStackTrace();
                Toast.makeText(this, "Invalid date format. Please use YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void fetchAnimals() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        db.collection("Users").document(currentUser.getUid()).collection("Animals")
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    animalList.clear();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        Animal animal = document.toObject(Animal.class);
                        animal.documentId = document.getId();
                        animalList.add(animal);
                    }
                    adapter.notifyDataSetChanged();
                    if (animalList.isEmpty()) {
                        rvAnimals.setVisibility(View.GONE);
                        tvEmptyAnimals.setVisibility(View.VISIBLE);
                    } else {
                        rvAnimals.setVisibility(View.VISIBLE);
                        tvEmptyAnimals.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(AnimalsActivity.this, "Error loading animals: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
}