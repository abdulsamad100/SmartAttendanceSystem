package com.example.smartattendancesystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private Context context;
    private List<Attendance> attendanceList;
    private OnAttendanceActionListener listener;

    public interface OnAttendanceActionListener {
        void onEdit(Attendance attendance);
        void onDelete(Attendance attendance);
    }

    public AttendanceAdapter(Context context, List<Attendance> attendanceList, OnAttendanceActionListener listener) {
        this.context = context;
        this.attendanceList = attendanceList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);
        holder.tvStudentName.setText(attendance.getStudentName());
        holder.tvRollNo.setText("Roll No: " + attendance.getRollNo());
        holder.tvStatus.setText("Status: " + attendance.getStatus());
        holder.tvDate.setText("Date: " + attendance.getDate());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(attendance));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(attendance));
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvRollNo, tvStatus, tvDate;
        Button btnEdit, btnDelete;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvRollNo = itemView.findViewById(R.id.tvRollNo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
