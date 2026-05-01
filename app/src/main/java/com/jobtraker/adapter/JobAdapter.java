package com.jobtraker.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.jobtraker.R;
import com.jobtraker.model.JobApplication;
import com.jobtraker.util.StatusUtils;

import java.util.ArrayList;
import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {
    public interface JobActionListener {
        void onEdit(JobApplication jobApplication);
        void onDelete(JobApplication jobApplication);
    }

    private final JobActionListener listener;
    private List<JobApplication> jobs = new ArrayList<>();

    public JobAdapter(JobActionListener listener) {
        this.listener = listener;
    }

    public void setJobs(List<JobApplication> jobs) {
        if (jobs == null) {
            this.jobs = new ArrayList<>();
        } else {
            this.jobs = jobs;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_job, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobApplication job = jobs.get(position);
        holder.jobTitleText.setText(job.getJobTitle());
        holder.companyNameText.setText(job.getCompanyName());
        holder.dateAppliedText.setText(job.getDateApplied());
        holder.statusLabel.setText(job.getStatus());

        int color = ContextCompat.getColor(holder.itemView.getContext(),
                StatusUtils.getStatusColorRes(job.getStatus()));
        holder.statusLabel.setBackgroundTintList(ColorStateList.valueOf(color));

        holder.itemView.setOnClickListener(v -> listener.onEdit(job));
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(job));
    }

    @Override
    public int getItemCount() {
        return jobs.size();
    }

    public JobApplication getJobAt(int position) {
        if (position < 0 || position >= jobs.size()) return null;
        return jobs.get(position);
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        final TextView jobTitleText;
        final TextView companyNameText;
        final TextView dateAppliedText;
        final TextView statusLabel;
        final ImageButton deleteButton;

        JobViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitleText = itemView.findViewById(R.id.jobTitleText);
            companyNameText = itemView.findViewById(R.id.companyNameText);
            dateAppliedText = itemView.findViewById(R.id.dateAppliedText);
            statusLabel = itemView.findViewById(R.id.statusLabel);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
