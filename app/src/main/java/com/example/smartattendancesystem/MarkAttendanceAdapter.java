package com.example.smartattendancesystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MarkAttendanceAdapter extends RecyclerView.Adapter<MarkAttendanceAdapter.MarkViewHolder> implements Filterable {

    private Context context;
    private List<StudentModel> studentList;
    private List<StudentModel> studentListFull;

    public MarkAttendanceAdapter(Context context, List<StudentModel> studentList) {
        this.context = context;
        this.studentList = studentList;
        this.studentListFull = new ArrayList<>(studentList);
    }

    @NonNull
    @Override
    public MarkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mark_attendance, parent, false);
        return new MarkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MarkViewHolder holder, int position) {
        StudentModel student = studentList.get(position);
        holder.tvStudentName.setText(student.getStudentName());
        holder.tvRollNo.setText("Roll: " + student.getRollNo());

        holder.rgStatus.setOnCheckedChangeListener(null);
        
        holder.rbPresent.setEnabled(true);
        holder.rbAbsent.setEnabled(true);
        holder.rbLeave.setEnabled(true);

        if (student.isAlreadyMarked()) {
            if ("Present".equals(student.getStatus())) {
                holder.rbPresent.setEnabled(false);
                holder.rbAbsent.setEnabled(false);
                holder.rbLeave.setEnabled(false);
            } else {
                holder.rbPresent.setEnabled(false);
            }
        }

        switch (student.getStatus()) {
            case "Present": holder.rgStatus.check(R.id.rbPresent); break;
            case "Leave": holder.rgStatus.check(R.id.rbLeave); break;
            default: holder.rgStatus.check(R.id.rbAbsent); break;
        }

        holder.rgStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbPresent) student.setStatus("Present");
            else if (checkedId == R.id.rbAbsent) student.setStatus("Absent");
            else if (checkedId == R.id.rbLeave) student.setStatus("Leave");
        });
    }

    @Override
    public int getItemCount() { return studentList.size(); }

    @Override
    public Filter getFilter() {
        return studentFilter;
    }

    private Filter studentFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<StudentModel> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(studentListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (StudentModel item : studentListFull) {
                    if (item.getStudentName().toLowerCase().contains(filterPattern) || 
                        item.getRollNo().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            studentList.clear();
            studentList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    public static class MarkViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvRollNo;
        RadioGroup rgStatus;
        RadioButton rbPresent, rbAbsent, rbLeave;

        public MarkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentNameMark);
            tvRollNo = itemView.findViewById(R.id.tvRollNoMark);
            rgStatus = itemView.findViewById(R.id.rgStatusMark);
            rbPresent = itemView.findViewById(R.id.rbPresent);
            rbAbsent = itemView.findViewById(R.id.rbAbsent);
            rbLeave = itemView.findViewById(R.id.rbLeave);
        }
    }
}
