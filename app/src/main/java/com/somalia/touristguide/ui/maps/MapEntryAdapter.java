package com.somalia.touristguide.ui.maps;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.repositories.CategoryRepository;
import com.somalia.touristguide.databinding.ItemMapEntryBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.List;

public class MapEntryAdapter extends RecyclerView.Adapter<MapEntryAdapter.EntryViewHolder> {

    public interface Listener {
        void onEntryClick(@NonNull MapEntry entry);
    }

    private final List<MapEntry> entries = new ArrayList<>();
    private final Listener listener;

    public MapEntryAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<MapEntry> items) {
        entries.clear();
        if (items != null) entries.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new EntryViewHolder(ItemMapEntryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        holder.bind(entries.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {

        private final ItemMapEntryBinding binding;

        EntryViewHolder(@NonNull ItemMapEntryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull MapEntry entry, @NonNull Listener listener) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);

            if (entry.isHotel()) {
                bindHotel(context, entry.getHotel());
            } else {
                bindDestination(context, language, entry.getDestination());
            }

            binding.getRoot().setOnClickListener(v -> listener.onEntryClick(entry));
        }

        private void bindHotel(Context context, Hotel hotel) {
            binding.tvMapEntryType.setText(R.string.map_type_stay);
            binding.tvMapEntryTitle.setText(hotel.getNameForLanguage(
                    LocaleHelper.getLanguage(context)));
            binding.tvMapEntrySubtitle.setText(hotel.getLocationLine());
            binding.ivMapEntryIcon.setImageResource(R.drawable.ic_cat_hotel);
            binding.ivMapEntryIcon.setVisibility(View.VISIBLE);

            if (hotel.getPrimaryImageUrl() != null) {
                binding.ivMapEntryImage.setVisibility(View.VISIBLE);
                binding.ivMapEntryIcon.setVisibility(View.GONE);
                ImageUtils.loadEditorialImage(binding.ivMapEntryImage,
                        hotel.getPrimaryImageUrl());
            } else {
                ImageUtils.clear(binding.ivMapEntryImage);
                binding.ivMapEntryImage.setVisibility(View.GONE);
            }
        }

        private void bindDestination(Context context, String language,
                                     Destination destination) {
            binding.tvMapEntryType.setText(R.string.map_type_place);
            binding.tvMapEntryTitle.setText(destination.getNameForLanguage(language));

            String location = destination.getCity();
            if (!TextUtils.isEmpty(destination.getRegion())) {
                location = location + ", " + destination.getRegion();
            }
            binding.tvMapEntrySubtitle.setText(location);

            Category category = CategoryRepository.getInstance()
                    .findById(destination.getCategoryId());
            int iconRes = R.drawable.ic_location;
            if (category != null) {
                if ("beaches".equals(category.getId())) iconRes = R.drawable.ic_cat_beach;
                else if ("mountains".equals(category.getId())) iconRes = R.drawable.ic_cat_mountain;
                else if ("nature".equals(category.getId())) iconRes = R.drawable.ic_cat_nature;
                else if ("history".equals(category.getId())) iconRes = R.drawable.ic_cat_history;
                else if ("restaurants".equals(category.getId())) {
                    iconRes = R.drawable.ic_cat_restaurant;
                } else if ("activities".equals(category.getId())) {
                    iconRes = R.drawable.ic_cat_activity;
                }
            }
            binding.ivMapEntryIcon.setImageResource(iconRes);
            binding.ivMapEntryIcon.setVisibility(View.VISIBLE);

            if (destination.getPrimaryImageUrl() != null) {
                binding.ivMapEntryImage.setVisibility(View.VISIBLE);
                binding.ivMapEntryIcon.setVisibility(View.GONE);
                ImageUtils.loadEditorialImage(binding.ivMapEntryImage,
                        destination.getPrimaryImageUrl());
            } else {
                ImageUtils.clear(binding.ivMapEntryImage);
                binding.ivMapEntryImage.setVisibility(View.GONE);
                binding.ivMapEntryIcon.setVisibility(View.VISIBLE);
            }
        }
    }
}
