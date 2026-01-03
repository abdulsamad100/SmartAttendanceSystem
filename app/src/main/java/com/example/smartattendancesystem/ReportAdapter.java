package com.example.smartattendancesystem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private Context context;
    private List<ReportModel> reportList;

    public ReportAdapter(Context context, List<ReportModel> reportList) {
        this.context = context;
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        ReportModel report = reportList.get(position);
        holder.tvName.setText(report.getStudentName());
        holder.tvRoll.setText("Roll: " + report.getRollNo());
        holder.tvPresent.setText("Present: " + report.getPresentCount());
        holder.tvLeave.setText("Leave: " + report.getLeaveCount());
        holder.tvPercentage.setText(String.format("%.1f%%", report.getPercentage()));
        holder.progressBar.setProgress((int) report.getPercentage());
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoll, tvPresent, tvLeave, tvPercentage;
        ProgressBar progressBar;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvReportStudentName);
            tvRoll = itemView.findViewById(R.id.tvReportRollNo);
            tvPresent = itemView.findViewById(R.id.tvReportPresent);
            tvLeave = itemView.findViewById(R.id.tvReportLeave);
            tvPercentage = itemView.findViewById(R.id.tvReportPercentage);
            progressBar = itemView.findViewById(R.id.pbAttendance);
        }
    }
}
