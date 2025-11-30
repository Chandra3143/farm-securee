package com.example.miniproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HenAdapter extends RecyclerView.Adapter<HenAdapter.HenViewHolder> {

    private List<Hen> henList;

    public HenAdapter(List<Hen> henList) {
        this.henList = henList;
    }

    @NonNull
    @Override
    public HenViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hen, parent, false);
        return new HenViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HenViewHolder holder, int position) {
        Hen hen = henList.get(position);
        holder.tvHenName.setText(hen.name);

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        StringBuilder details = new StringBuilder();
        details.append("Born: ").append(sdf.format(hen.birthDate));

        if (hen.isMature) {
            details.append("\nMature (Laying Since: ").append(sdf.format(hen.startOfLayingDate)).append(")");
        } else {
            details.append("\nNot Mature Yet");
        }

        if (hen.isHatching) {
            details.append("\nHatching (Expected: ").append(sdf.format(hen.expectedHatchDate)).append(")");
        }
        holder.tvHenDetails.setText(details.toString());

        // TODO: Add click listeners for buttons
    }

    @Override
    public int getItemCount() {
        return henList.size();
    }

    public void updateData(List<Hen> newHenList) {
        this.henList.clear();
        this.henList.addAll(newHenList);
        notifyDataSetChanged();
    }

    static class HenViewHolder extends RecyclerView.ViewHolder {
        TextView tvHenName;
        TextView tvHenDetails;
        Button btnLayEggs;
        Button btnHatchEggs;

        public HenViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHenName = itemView.findViewById(R.id.tv_hen_name);
            tvHenDetails = itemView.findViewById(R.id.tv_hen_details);
            btnLayEggs = itemView.findViewById(R.id.btn_lay_eggs);
            btnHatchEggs = itemView.findViewById(R.id.btn_hatch_eggs);
        }
    }
}
