package com.somalia.touristguide.ui.guides;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.databinding.ItemGuideEntryBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GuideEntryAdapter extends RecyclerView.Adapter<GuideEntryAdapter.GuideViewHolder> {

    public interface Listener {
        void onGuideEntryClick(@NonNull GuideEntry entry);

        default void onFavoriteClick(@NonNull GuideEntry entry) {
        }
    }

    private final List<GuideEntry> items = new ArrayList<>();
    private final Set<String> favoriteKeys = new HashSet<>();
    private final Listener listener;

    public GuideEntryAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<GuideEntry> entries, Set<String> favorites) {
        items.clear();
        if (entries != null) items.addAll(entries);
        favoriteKeys.clear();
        if (favorites != null) favoriteKeys.addAll(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GuideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGuideEntryBinding binding = ItemGuideEntryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GuideViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GuideViewHolder holder, int position) {
        holder.bind(items.get(position), listener, favoriteKeys);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class GuideViewHolder extends RecyclerView.ViewHolder {

        private final ItemGuideEntryBinding binding;

        GuideViewHolder(@NonNull ItemGuideEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull GuideEntry entry, @NonNull Listener listener,
                  Set<String> favorites) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);

            binding.tvGuideName.setText(entry.getNameForLanguage(language));
            binding.tvGuideCategory.setText(GuideUiUtils.categoryLabelRes(
                    entry.getCategory()));
            binding.tvGuideSummary.setText(entry.getSummaryForLanguage(language));

            String location = entry.getLocationLine(language);
            binding.rowGuideLocation.setVisibility(
                    TextUtils.isEmpty(location) ? View.GONE : View.VISIBLE);
            binding.tvGuideLocation.setText(location);

            if (TextUtils.isEmpty(entry.getPhone())) {
                binding.rowGuidePhone.setVisibility(View.GONE);
            } else {
                binding.rowGuidePhone.setVisibility(View.VISIBLE);
                binding.tvGuidePhone.setText(context.getString(
                        R.string.guide_call_number, entry.getPhone()));
            }

            if (TextUtils.isEmpty(entry.getImageUrl())) {
                ImageUtils.clear(binding.ivGuideImage);
                binding.ivGuideImage.setImageDrawable(null);
                binding.ivGuideIcon.setVisibility(View.VISIBLE);
                binding.ivGuideIcon.setImageResource(
                        GuideUiUtils.categoryIconRes(entry.getCategory()));
            } else {
                binding.ivGuideIcon.setVisibility(View.GONE);
                ImageUtils.loadDestinationImage(binding.ivGuideImage, entry.getImageUrl());
            }

            boolean favorite = favorites.contains(
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_GUIDE,
                            entry.getId()));
            binding.btnGuideFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnGuideFavorite.setColorFilter(ContextCompat.getColor(context,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnGuideFavorite.setContentDescription(context.getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnGuideFavorite.setOnClickListener(
                    v -> listener.onFavoriteClick(entry));

            binding.getRoot().setOnClickListener(
                    v -> listener.onGuideEntryClick(entry));
        }
    }
}
