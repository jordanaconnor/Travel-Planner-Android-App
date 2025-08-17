package com.example.capstone.UI;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.entities.vacations;

import java.util.ArrayList;
import java.util.List;

public class VacationAdapter extends RecyclerView.Adapter<VacationAdapter.VacationViewHolder> {

    private final LayoutInflater mInflater;
    private final Context mContext;
    private List<vacations> mVacations = new ArrayList<>();

    public VacationAdapter(Context context) {
        mContext = context;
        mInflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public VacationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = mInflater.inflate(R.layout.list_item_vacation, parent, false);
        return new VacationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull VacationViewHolder holder, int position) {
        vacations current = mVacations.get(position);
        holder.tvTitle.setText(current.title + " — " + current.lodging);
        String start = current.startDate;
        String end = current.endDate;

        if (start == null || start.isEmpty() || end == null || end.isEmpty()) {
            holder.tvDateRange.setVisibility(View.GONE);
        } else {
            holder.tvDateRange.setVisibility(View.VISIBLE);
            holder.tvDateRange.setText(start + " – " + end);
        }

    }

    @Override
    public int getItemCount() {
        if (mVacations == null) {
            return 0;
        } else {
            return mVacations.size();
        }
    }

    public void setVacations(List<vacations> allVacations) {
        if (allVacations == null) {
            mVacations = new ArrayList<>();
        } else {
            mVacations = allVacations;
        }
        notifyDataSetChanged();
    }

    private abstract static class DebouncedOnClickListener implements View.OnClickListener {
        private final long intervalMs;
        private long lastClickTime = 0L;

        DebouncedOnClickListener(long intervalMs) {
            this.intervalMs = intervalMs;
        }

        @Override
        public final void onClick(View v) {
            long now = System.currentTimeMillis();
            if (now - lastClickTime < intervalMs) return;
            lastClickTime = now;
            onDebouncedClick(v);
        }

        public abstract void onDebouncedClick(View v);
    }

    class VacationViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDateRange;

        VacationViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDateRange = itemView.findViewById(R.id.tvDateRange);
            itemView.setOnClickListener(new DebouncedOnClickListener(400) {
                @Override
                public void onDebouncedClick(View v) {
                    int pos = getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    vacations current = mVacations.get(pos);

                    Intent intent = new Intent(v.getContext(), com.example.capstone.UI.VacationDetails.class);
                    intent.putExtra("vacationId", current.vacationsID);
                    v.getContext().startActivity(intent);
                }
            });
        }
    }
}
