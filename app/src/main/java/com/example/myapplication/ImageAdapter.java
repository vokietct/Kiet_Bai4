package com.example.myapplication;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.VH> {
    public interface OnItemClick {
        void onClick(int position);
    }

    private final Context context;
    private final List<Uri> items = new ArrayList<>();
    private OnItemClick listener;

    public ImageAdapter(Context ctx) {
        this.context = ctx;
    }

    public void setData(List<Uri> uris) {
        items.clear();
        if (uris != null) items.addAll(uris);
        notifyDataSetChanged();
    }

    public void setOnItemClick(OnItemClick l) { this.listener = l; }

    public List<Uri> getItems() { return items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Uri uri = items.get(position);
        Glide.with(context)
                .load(uri)
                .centerCrop()
                .into(holder.img);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(holder.getBindingAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgThumb);
        }
    }
}

