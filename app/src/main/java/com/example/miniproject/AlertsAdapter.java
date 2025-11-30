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

public class AlertsAdapter extends RecyclerView.Adapter<AlertsAdapter.AlertViewHolder> {

    private List<Alert> alertList;

    public AlertsAdapter(List<Alert> alertList) {
        this.alertList = alertList;
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        Alert alert = alertList.get(position);
        holder.tvAlertMessage.setText(alert.message);

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.tvAlertTimestamp.setText(sdf.format(alert.timestamp));
    }

    @Override
    public int getItemCount() {
        return alertList.size();
    }

    public void updateData(List<Alert> newAlertList) {
        this.alertList.clear();
        this.alertList.addAll(newAlertList);
        notifyDataSetChanged();
    }

    static class AlertViewHolder extends RecyclerView.ViewHolder {
        TextView tvAlertMessage;
        TextView tvAlertTimestamp;

        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAlertMessage = itemView.findViewById(R.id.tv_alert_message);
            tvAlertTimestamp = itemView.findViewById(R.id.tv_alert_timestamp);
        }
    }
}
