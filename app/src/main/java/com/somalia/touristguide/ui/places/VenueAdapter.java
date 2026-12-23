package com.somalia.touristguide.ui.places;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.databinding.ItemVenueCardBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VenueAdapter extends RecyclerView.Adapter<VenueAdapter.VenueViewHolder> {

    public interface Listener {
        void onVenueClick(@NonNull Venue venue);

        default void onFavoriteClick(@NonNull Venue venue) {
        }
    }

    private final List<Venue> items = new ArrayList<>();
    private final Set<String> favoriteKeys = new HashSet<>();
    private final Listener listener;
    private boolean fillWidth;

    public VenueAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void setFillWidth(boolean fillWidth) {
        this.fillWidth = fillWidth;
    }

    public void submitList(List<Venue> venues) {
        submitList(venues, null);
    }

    public void submitList(List<Venue> venues, Set<String> favorites) {
        items.clear();
        if (venues != null) items.addAll(venues);
        favoriteKeys.clear();
        if (favorites != null) favoriteKeys.addAll(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VenueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVenueCardBinding binding = ItemVenueCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        if (fillWidth) {
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = Math.round(14 * parent.getResources()
                    .getDisplayMetrics().density);
            binding.getRoot().setLayoutParams(params);
        }
        return new VenueViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VenueViewHolder holder, int position) {
        holder.bind(items.get(position), listener, favoriteKeys);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VenueViewHolder extends RecyclerView.ViewHolder {

        private final ItemVenueCardBinding binding;

        VenueViewHolder(@NonNull ItemVenueCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Venue venue, @NonNull Listener listener, Set<String> favorites) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);
            boolean favorite = favorites.contains(
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_VENUE,
                            venue.getId()));

            binding.tvVenueName.setText(venue.getNameForLanguage(language));
            binding.tvVenueCategory.setText(categoryLabel(context, venue.getCategory()));
            binding.tvVenueLocation.setText(venue.getLocationLine());

            if (venue.getPrimaryImageUrl() != null) {
                ImageUtils.loadDestinationImage(binding.ivVenueImage,
                        venue.getPrimaryImageUrl());
            } else {
                ImageUtils.clear(binding.ivVenueImage);
                binding.ivVenueImage.setImageResource(R.drawable.bg_photo_placeholder);
            }

            binding.btnVenueFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnVenueFavorite.setColorFilter(ContextCompat.getColor(context,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnVenueFavorite.setContentDescription(context.getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnVenueFavorite.setOnClickListener(v -> listener.onFavoriteClick(venue));

            binding.getRoot().setOnClickListener(v -> listener.onVenueClick(venue));
        }

        private String categoryLabel(Context context, String category) {
            if (Venue.CATEGORY_CAFE.equals(category)) {
                return context.getString(R.string.venue_category_cafe);
            }
            if (Venue.CATEGORY_BAKERY.equals(category)) {
                return context.getString(R.string.venue_category_bakery);
            }
            if (Venue.CATEGORY_DESSERT.equals(category) || Venue.CATEGORY_SWEETS.equals(category)) {
                return context.getString(R.string.venue_category_dessert);
            }
            if (Venue.CATEGORY_ICE_CREAM.equals(category)) {
                return context.getString(R.string.venue_category_ice_cream);
            }
            if (Venue.CATEGORY_TRADITIONAL.equals(category)) {
                return context.getString(R.string.venue_category_traditional);
            }
            if (Venue.CATEGORY_FINE_DINING.equals(category)) {
                return context.getString(R.string.venue_category_fine_dining);
            }
            return context.getString(R.string.venue_category_restaurant);
        }
    }
}
