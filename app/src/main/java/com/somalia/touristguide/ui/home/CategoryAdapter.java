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
import com.somalia.touristguide.databinding.ItemCategoryTileBinding;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface Listener {
        void onCategoryClick(@NonNull Category category);
    }

    private final List<Category> items = new ArrayList<>();
    private final Listener listener;
    private String selectedId;

    public CategoryAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<Category> categories, String selectedId) {
        items.clear();
        if (categories != null) items.addAll(categories);
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryTileBinding binding = ItemCategoryTileBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = items.get(position);
        holder.bind(category, category.getId().equals(selectedId), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryTileBinding binding;

        CategoryViewHolder(@NonNull ItemCategoryTileBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull Category category, boolean selected, @NonNull Listener listener) {
            Context context = binding.getRoot().getContext();
            binding.tvCategoryName.setText(category.getDisplayName(context));
            if (category.getIconResId() != 0) {
                binding.ivCategoryIcon.setImageResource(category.getIconResId());
            }
            binding.categoryRoot.setBackgroundResource(selected
                    ? R.drawable.bg_category_tile_selected
                    : R.drawable.bg_category_tile);
            binding.tvCategoryName.setTextColor(ContextCompat.getColor(context,
                    selected ? R.color.white : R.color.text_primary_light));
            binding.ivCategoryIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context,
                            selected ? R.color.accent_gold : R.color.accent_emerald)));
            binding.categoryRoot.setOnClickListener(v -> listener.onCategoryClick(category));
        }
    }
}
