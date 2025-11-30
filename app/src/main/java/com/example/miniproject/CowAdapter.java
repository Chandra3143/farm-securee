package com.example.miniproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class CowAdapter extends RecyclerView.Adapter<CowAdapter.CowViewHolder> {

    private List<Cow> cowList;
    private OnCowActionListener listener;

    public interface OnCowActionListener {
        void onRecordBirth(Cow cow);
    }

    public CowAdapter(List<Cow> cowList, OnCowActionListener listener) {
        this.cowList = cowList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CowViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cow, parent, false);
        return new CowViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CowViewHolder holder, int position) {
        Cow cow = cowList.get(position);
        holder.tvCowName.setText(cow.name);

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        StringBuilder details = new StringBuilder();
        details.append("Born: ").append(sdf.format(cow.birthDate));

        if (cow.isPregnant) {
            holder.tvBreedingCountdown.setVisibility(View.GONE);
            details.append("\nPregnant (Due: ").append(sdf.format(cow.expectedDueDate)).append(")");
            if (cow.expectedDueDate.before(new java.util.Date())) {
                holder.btnRecordBirth.setVisibility(View.VISIBLE);
                holder.btnRecordBirth.setOnClickListener(v -> listener.onRecordBirth(cow));
            } else {
                holder.btnRecordBirth.setVisibility(View.GONE);
            }
        } else {
            holder.btnRecordBirth.setVisibility(View.GONE);
            if (cow.lastCalvingDate != null) {
                details.append("\nLast Calved: ").append(sdf.format(cow.lastCalvingDate));
            }

            if (cow.isReadyForBreeding()) {
                holder.tvBreedingCountdown.setVisibility(View.VISIBLE);
                if (cow.lastBredDate != null) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(cow.lastBredDate);
                    cal.add(Calendar.DAY_OF_YEAR, 21);
                    Date nextHeatDate = cal.getTime();
                    long diff = nextHeatDate.getTime() - new Date().getTime();
                    long days = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                    if (days >= 0) {
                        holder.tvBreedingCountdown.setText("Next Heat: " + days + " days");
                    } else {
                        holder.tvBreedingCountdown.setText("Ready to Breed");
                    }
                } else {
                    holder.tvBreedingCountdown.setText("Ready to Breed");
                }
            } else {
                holder.tvBreedingCountdown.setVisibility(View.GONE);
            }
        }

        if (cow.expectedEndOfLactationDate != null) {
            details.append("\nLactation Ends: ").append(sdf.format(cow.expectedEndOfLactationDate));
        }
        holder.tvCowDetails.setText(details.toString());
    }

    @Override
    public int getItemCount() {
        return cowList.size();
    }

    public void updateData(List<Cow> newCowList) {
        this.cowList.clear();
        this.cowList.addAll(newCowList);
        notifyDataSetChanged();
    }

    static class CowViewHolder extends RecyclerView.ViewHolder {
        TextView tvCowName;
        TextView tvCowDetails;
        TextView tvBreedingCountdown;
        Button btnBreedCow;
        Button btnMilkCow;
        Button btnRecordBirth;

        public CowViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCowName = itemView.findViewById(R.id.tv_cow_name);
            tvCowDetails = itemView.findViewById(R.id.tv_cow_details);
            tvBreedingCountdown = itemView.findViewById(R.id.tv_breeding_countdown);
            btnBreedCow = itemView.findViewById(R.id.btn_breed_cow);
            btnMilkCow = itemView.findViewById(R.id.btn_milk_cow);
            btnRecordBirth = itemView.findViewById(R.id.btn_record_birth);
        }
    }
}
