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
import com.somalia.touristguide.databinding.ItemCompactDestinationBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class CompactDestinationAdapter
        extends RecyclerView.Adapter<CompactDestinationAdapter.CompactViewHolder> {

    public interface Listener {
        void onDestinationClick(@NonNull Destination destination);
        void onFavoriteClick(@NonNull Destination destination);
    }

    private final List<Destination> items = new ArrayList<>();
    private final Listener listener;
    private Set<String> favoriteIds = new HashSet<>();

    public CompactDestinationAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Destination> destinations, Set<String> favorites) {
        items.clear();
        if (destinations != null) items.addAll(destinations);
        favoriteIds = favorites == null ? new HashSet<>() : new HashSet<>(favorites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CompactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCompactDestinationBinding binding = ItemCompactDestinationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CompactViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CompactViewHolder holder, int position) {
        Destination destination = items.get(position);
        holder.bind(destination, favoriteIds.contains(destination.getId()), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CompactViewHolder extends RecyclerView.ViewHolder {

        private final ItemCompactDestinationBinding binding;

        CompactViewHolder(@NonNull ItemCompactDestinationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Destination destination, boolean favorite, @NonNull Listener listener) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);

            ImageUtils.loadDestinationImageNoCrossfade(
                    binding.ivCompactImage, destination.getPrimaryImageUrl());

            binding.tvCompactName.setText(destination.getNameForLanguage(language));
            binding.tvCompactLocation.setText(destination.getCity());

            Category category = CategoryRepository.getInstance()
                    .findById(destination.getCategoryId());
            binding.tvCompactCategory.setText(category != null
                    ? category.getDisplayName(context)
                    : destination.getType());

            binding.getRoot().setOnClickListener(v -> listener.onDestinationClick(destination));
            binding.getRoot().setOnLongClickListener(v -> {
                listener.onFavoriteClick(destination);
                return true;
            });
        }
    }
}
