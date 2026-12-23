package com.somalia.touristguide.ui.gallery;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.databinding.ItemGalleryImageBinding;
import com.somalia.touristguide.utils.ImageUtils;

import java.util.ArrayList;
import java.util.List;

public class ImageGalleryAdapter extends RecyclerView.Adapter<ImageGalleryAdapter.ViewHolder> {

    private final List<String> imageUrls = new ArrayList<>();
    private final List<String> imageCredits = new ArrayList<>();
    private final OnImageClickListener onImageClickListener;

    public interface OnImageClickListener {
        void onClick(int position);
    }

    public ImageGalleryAdapter(OnImageClickListener listener) {
        this.onImageClickListener = listener;
    }

    public void submit(List<String> urls, List<String> credits) {
        imageUrls.clear();
        imageCredits.clear();
        if (urls != null) imageUrls.addAll(urls);
        if (credits != null) imageCredits.addAll(credits);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGalleryImageBinding binding = ItemGalleryImageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String url = imageUrls.get(position);
        holder.binding.ivGalleryImage.resetZoom();
        ImageUtils.loadDestinationImageNoCrossfade(holder.binding.ivGalleryImage, url);
        holder.binding.getRoot().setOnClickListener(v -> {
            if (onImageClickListener != null) onImageClickListener.onClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemGalleryImageBinding binding;
        ViewHolder(@NonNull ItemGalleryImageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
