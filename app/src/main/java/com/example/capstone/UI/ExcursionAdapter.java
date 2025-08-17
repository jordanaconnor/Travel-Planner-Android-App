package com.example.capstone.UI;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.capstone.R;
import com.example.capstone.entities.excursions;

import java.util.ArrayList;
import java.util.List;

public class ExcursionAdapter extends RecyclerView.Adapter<ExcursionAdapter.ViewHolder> {

    private final LayoutInflater inflater;
    private final List<excursions> data = new ArrayList<>();
    private OnItemClickListener clickListener;

    public ExcursionAdapter(Context ctx) {
        inflater = LayoutInflater.from(ctx);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = inflater.inflate(R.layout.list_item_excursion, parent, false);
        return new ViewHolder(item);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        clickListener = listener;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        excursions exc = data.get(pos);
        h.tvName.setText(exc.getExcursionTitle());
        h.tvDate.setText(exc.getExcursionDate());

        h.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onItemClick(exc);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    public void setExcursions(List<excursions> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    public interface OnItemClickListener {
        void onItemClick(excursions item);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvDate;

        ViewHolder(View view) {
            super(view);
            tvName = view.findViewById(R.id.tvExcursionName);
            tvDate = view.findViewById(R.id.tvExcursionCost);
        }
    }
}


