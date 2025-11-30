package com.example.miniproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MeatAnimalAdapter extends RecyclerView.Adapter<MeatAnimalAdapter.MeatAnimalViewHolder> {

    private List<MeatAnimal> meatAnimalList;

    public MeatAnimalAdapter(List<MeatAnimal> meatAnimalList) {
        this.meatAnimalList = meatAnimalList;
    }

    @NonNull
    @Override
    public MeatAnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_meat_animal, parent, false);
        return new MeatAnimalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MeatAnimalViewHolder holder, int position) {
        MeatAnimal animal = meatAnimalList.get(position);
        holder.tvMeatAnimalName.setText(animal.name);

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(animal.type);
        details.append("\nBorn: ").append(sdf.format(animal.birthDate));
        details.append("\nReady By: ").append(sdf.format(animal.expectedReadyDate));
        holder.tvMeatAnimalDetails.setText(details.toString());

        if (animal.isReady) {
            holder.tvMeatAnimalStatus.setText("Status: Ready for Meat");
            // You might want to change the background color of the pill here
        } else {
            holder.tvMeatAnimalStatus.setText("Status: Not Yet Ready");
            // You might want to change the background color of the pill here
        }
    }

    @Override
    public int getItemCount() {
        return meatAnimalList.size();
    }

    public void updateData(List<MeatAnimal> newMeatAnimalList) {
        this.meatAnimalList.clear();
        this.meatAnimalList.addAll(newMeatAnimalList);
        notifyDataSetChanged();
    }

    static class MeatAnimalViewHolder extends RecyclerView.ViewHolder {
        TextView tvMeatAnimalName;
        TextView tvMeatAnimalDetails;
        TextView tvMeatAnimalStatus;

        public MeatAnimalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMeatAnimalName = itemView.findViewById(R.id.tv_meat_animal_name);
            tvMeatAnimalDetails = itemView.findViewById(R.id.tv_meat_animal_details);
            tvMeatAnimalStatus = itemView.findViewById(R.id.tv_meat_animal_status);
        }
    }
}
