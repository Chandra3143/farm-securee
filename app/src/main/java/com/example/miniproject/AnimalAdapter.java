package com.example.miniproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.ViewHolder> {

    private List<Animal> animalList;

    public AnimalAdapter(List<Animal> animalList) {
        this.animalList = animalList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_animal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Animal animal = animalList.get(position);
        holder.tvAnimalName.setText(animal.name);
        String details = "Count: " + animal.count;
        if (animal.maleCount > 0 || animal.femaleCount > 0) {
            details += " (" + animal.maleCount + "-M, " + animal.femaleCount + "-F)";
        }
        if (animal.purpose != null && !animal.purpose.isEmpty()) {
            details += ", Purpose: " + animal.purpose;
        }
        holder.tvAnimalDetails.setText(details);
    }

    @Override
    public int getItemCount() {
        return animalList.size();
    }

    public void updateData(List<Animal> newAnimalList) {
        this.animalList.clear();
        this.animalList.addAll(newAnimalList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView tvAnimalName;
        public TextView tvAnimalDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAnimalName = itemView.findViewById(R.id.tv_animal_name);
            tvAnimalDetails = itemView.findViewById(R.id.tv_animal_details);
        }
    }
}
