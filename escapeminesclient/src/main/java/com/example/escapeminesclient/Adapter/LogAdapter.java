package com.example.escapeminesclient.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.escapeminesclient.dataClass.LogEntry;
import com.example.escapeminesclient.R;

import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {

    private final List<LogEntry> logList;


    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView logDateTime;
        public TextView logDuration;

        public ViewHolder(View view) {
            super(view);
            logDateTime = view.findViewById(R.id.log_date);  // updated ID
            logDuration = view.findViewById(R.id.log_duration);
        }
    }

    public LogAdapter(List<LogEntry> logList) {
        this.logList = logList;
    }

    @Override
    public LogAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        LogEntry log = logList.get(position);

        // Combine date and startTime for display
        String dateTimeDisplay = log.getDate() + " " + log.getStartTime();
        holder.logDateTime.setText(dateTimeDisplay);
        holder.logDuration.setText(log.getDuration());
    }



    @Override
    public int getItemCount() {
        return logList.size();
    }
}
