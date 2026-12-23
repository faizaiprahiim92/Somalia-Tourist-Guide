package com.somalia.touristguide.ui.home;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.repositories.CategoryRepository;
import com.somalia.touristguide.databinding.ItemDestinationCardBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DestinationCardAdapter
        extends RecyclerView.Adapter<DestinationCardAdapter.DestinationViewHolder> {

    public interface Listener {
        void onDestinationClick(@NonNull Destination destination);
        void onFavoriteClick(@NonNull Destination destination);
    }

    private final List<Destination> items = new ArrayList<>();
    private final Listener listener;
    private Set<String> favoriteIds = new HashSet<>();
    private boolean fillWidth;

    public DestinationCardAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void setFillWidth(boolean fillWidth) {
        this.fillWidth = fillWidth;
    }

    public void submitList(List<Destination> destinations, Set<String> favorites) {
        items.clear();
        if (destinations != null) items.addAll(destinations);
        favoriteIds = favorites == null ? new HashSet<>() : new HashSet<>(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DestinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDestinationCardBinding binding = ItemDestinationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        if (fillWidth) {
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            binding.getRoot().setLayoutParams(params);
        }
        return new DestinationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DestinationViewHolder holder, int position) {
        Destination destination = items.get(position);
        holder.bind(destination, favoriteIds.contains(destination.getId()), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DestinationViewHolder extends RecyclerView.ViewHolder {

        private final ItemDestinationCardBinding binding;

        DestinationViewHolder(@NonNull ItemDestinationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Destination destination, boolean favorite, @NonNull Listener listener) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);

            ImageUtils.loadDestinationImageNoCrossfade(
                    binding.ivDestinationImage, destination.getPrimaryImageUrl());

            binding.tvDestinationName.setText(destination.getNameForLanguage(language));
            binding.tvDestinationLocation.setText(destination.getCity());

            Category category = CategoryRepository.getInstance()
                    .findById(destination.getCategoryId());
            binding.tvDestinationCategory.setText(category != null
                    ? category.getDisplayName(context)
                    : destination.getType());

            applyFavoriteState(context, favorite);
            binding.btnFavorite.setOnClickListener(v -> listener.onFavoriteClick(destination));
            binding.getRoot().setOnClickListener(v -> listener.onDestinationClick(destination));
        }

        private void applyFavoriteState(Context context, boolean favorite) {
            binding.btnFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled
                    : R.drawable.ic_favorite);
            binding.btnFavorite.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, favorite
                            ? R.color.accent_gold
                            : R.color.white)));
            binding.btnFavorite.setContentDescription(context.getString(
                    favorite ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
        }
    }
}
