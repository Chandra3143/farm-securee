package com.example.miniproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private List<Employee> employeeList;
    private OnAttendanceButtonClickListener attendanceListener;
    private OnTrackLocationButtonClickListener trackLocationListener;

    public interface OnAttendanceButtonClickListener {
        void onAttendanceButtonClick(Employee employee);
    }

    public interface OnTrackLocationButtonClickListener {
        void onTrackLocationButtonClick(Employee employee);
    }

    public EmployeeAdapter(List<Employee> employeeList, OnAttendanceButtonClickListener attendanceListener, OnTrackLocationButtonClickListener trackLocationListener) {
        this.employeeList = employeeList;
        this.attendanceListener = attendanceListener;
        this.trackLocationListener = trackLocationListener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee employee = employeeList.get(position);
        holder.tvEmployeeName.setText(employee.name);
        holder.tvEmployeeId.setText("ID: " + employee.employeeId);
        holder.tvEmployeePhno.setText("Phone: " + employee.phno);
        holder.tvEmployeeAge.setText("Age: " + employee.age);
        if (employee.workStatus == null) {
            holder.tvWorkStatus.setText("Status: Not available");
        } else {
            holder.tvWorkStatus.setText("Status: " + employee.workStatus);
        }
        holder.btnViewAttendance.setOnClickListener(v -> attendanceListener.onAttendanceButtonClick(employee));
        holder.btnTrackLocation.setOnClickListener(v -> trackLocationListener.onTrackLocationButtonClick(employee));
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    public void updateData(List<Employee> newEmployeeList) {
        this.employeeList.clear();
        this.employeeList.addAll(newEmployeeList);
        notifyDataSetChanged();
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmployeeName;
        TextView tvEmployeeId;
        TextView tvEmployeePhno;
        TextView tvEmployeeAge;
        TextView tvWorkStatus;
        Button btnViewAttendance;
        Button btnTrackLocation;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmployeeName = itemView.findViewById(R.id.tv_employee_name);
            tvEmployeeId = itemView.findViewById(R.id.tv_employee_id);
            tvEmployeePhno = itemView.findViewById(R.id.tv_employee_phno);
            tvEmployeeAge = itemView.findViewById(R.id.tv_employee_age);
            tvWorkStatus = itemView.findViewById(R.id.tv_work_status);
            btnViewAttendance = itemView.findViewById(R.id.btn_view_attendance);
            btnTrackLocation = itemView.findViewById(R.id.btn_track_location);
        }
    }
}
