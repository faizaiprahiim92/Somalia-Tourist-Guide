package com.somalia.touristguide.ui.places;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.VerificationStatus;
import com.somalia.touristguide.data.repositories.FavoritesRepository;
import com.somalia.touristguide.databinding.ItemHotelCardBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    public interface Listener {
        void onHotelClick(@NonNull Hotel hotel);

        default void onFavoriteClick(@NonNull Hotel hotel) {
        }
    }

    private final List<Hotel> items = new ArrayList<>();
    private final Set<String> favoriteKeys = new HashSet<>();
    private final Listener listener;
    private boolean fillWidth;

    public HotelAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void setFillWidth(boolean fillWidth) {
        this.fillWidth = fillWidth;
    }

    public void submitList(List<Hotel> hotels) {
        submitList(hotels, null);
    }

    public void submitList(List<Hotel> hotels, Set<String> favorites) {
        items.clear();
        if (hotels != null) items.addAll(hotels);
        favoriteKeys.clear();
        if (favorites != null) favoriteKeys.addAll(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHotelCardBinding binding = ItemHotelCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        if (fillWidth) {
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = Math.round(14 * parent.getResources()
                    .getDisplayMetrics().density);
            binding.getRoot().setLayoutParams(params);
        }
        return new HotelViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        holder.bind(items.get(position), listener, favoriteKeys);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HotelViewHolder extends RecyclerView.ViewHolder {

        private final ItemHotelCardBinding binding;

        HotelViewHolder(@NonNull ItemHotelCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Hotel hotel, @NonNull Listener listener, Set<String> favorites) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);
            boolean favorite = favorites.contains(
                    FavoritesRepository.favoriteKey(FavoritesRepository.TYPE_HOTEL,
                            hotel.getId()));

            binding.tvHotelName.setText(hotel.getNameForLanguage(language));
            binding.tvHotelLocation.setText(hotel.getLocationLine());

            String facilities = TextUtils.join(" · ", hotel.getFacilitiesOrEmpty());
            binding.tvHotelFacilities.setText(facilities);
            binding.tvHotelFacilities.setVisibility(
                    TextUtils.isEmpty(facilities) ? View.GONE : View.VISIBLE);

            if (hotel.getPrimaryImageUrl() != null) {
                binding.photoPending.setVisibility(View.GONE);
                ImageUtils.loadDestinationImage(binding.ivHotelImage,
                        hotel.getPrimaryImageUrl());
            } else {
                binding.photoPending.setVisibility(View.VISIBLE);
                ImageUtils.clear(binding.ivHotelImage);
                binding.ivHotelImage.setImageResource(R.drawable.bg_photo_placeholder);
            }

            if (VerificationStatus.VERIFIED.name().equals(hotel.getVerificationStatus())) {
                binding.tvHotelStatus.setText(R.string.status_verified);
            } else if (VerificationStatus.TEMPORARILY_UNAVAILABLE.name()
                    .equals(hotel.getVerificationStatus())) {
                binding.tvHotelStatus.setText(R.string.status_unavailable);
            } else {
                binding.tvHotelStatus.setText(R.string.status_needs_review);
            }

            binding.btnHotelFavorite.setImageResource(favorite
                    ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite);
            binding.btnHotelFavorite.setColorFilter(ContextCompat.getColor(context,
                    favorite ? R.color.accent_gold_dark : R.color.primary_emerald_dark));
            binding.btnHotelFavorite.setContentDescription(context.getString(favorite
                    ? R.string.cd_favorite_remove : R.string.cd_favorite_save));
            binding.btnHotelFavorite.setOnClickListener(v -> listener.onFavoriteClick(hotel));

            binding.getRoot().setOnClickListener(v -> listener.onHotelClick(hotel));
        }
    }
}
