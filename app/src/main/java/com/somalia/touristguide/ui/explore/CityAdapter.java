package com.somalia.touristguide.ui.explore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.databinding.ItemCityCardBinding;
import com.somalia.touristguide.utils.ImageUtils;
import com.somalia.touristguide.utils.LocaleHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.CityViewHolder> {

    public interface Listener {
        void onCityClick(@NonNull City city);
    }

    private final List<City> items = new ArrayList<>();
    private final Listener listener;

    public CityAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<City> cities) {
        items.clear();
        if (cities != null) items.addAll(cities);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new CityViewHolder(ItemCityCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull CityViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CityViewHolder extends RecyclerView.ViewHolder {

        private final ItemCityCardBinding binding;

        CityViewHolder(@NonNull ItemCityCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull City city, @NonNull Listener listener) {
            Context context = binding.getRoot().getContext();
            String language = LocaleHelper.getLanguage(context);
            String name = city.getNameForLanguage(language);

            bindThumbnail(city);

            binding.tvCityInitial.setText(name == null || name.isEmpty()
                    ? "?" : name.substring(0, 1).toUpperCase(Locale.getDefault()));
            binding.tvCityCardName.setText(name);
            binding.tvCityCardRegion.setText(
                    city.getRegionForLanguage(language).toUpperCase(Locale.getDefault()));

            String type = typeLabel(context, city.getType());
            String districts = context.getString(R.string.city_district_short,
                    city.getDistricts().size());
            binding.tvCityCardMeta.setText(
                    context.getString(R.string.city_card_meta, type, districts));

            binding.getRoot().setOnClickListener(v -> listener.onCityClick(city));
        }

        private void bindThumbnail(@NonNull City city) {
            String imageUrl = null;
            for (Destination destination : DestinationRepository.getInstance()
                    .getByCityId(city.getId())) {
                if (destination.getPrimaryImageUrl() != null) {
                    imageUrl = destination.getPrimaryImageUrl();
                    break;
                }
            }
            if (imageUrl == null) {
                ImageUtils.clear(binding.ivCityThumb);
                binding.ivCityThumb.setVisibility(View.GONE);
                binding.tvCityInitial.setVisibility(View.VISIBLE);
                return;
            }
            binding.ivCityThumb.setVisibility(View.VISIBLE);
            binding.tvCityInitial.setVisibility(View.GONE);
            ImageUtils.loadEditorialImage(binding.ivCityThumb, imageUrl);
        }

        private String typeLabel(Context context, String type) {
            if (City.TYPE_CAPITAL.equals(type)) {
                return context.getString(R.string.city_type_capital);
            }
            if (City.TYPE_COASTAL.equals(type)) {
                return context.getString(R.string.city_type_coastal);
            }
            if (City.TYPE_TOWN.equals(type)) {
                return context.getString(R.string.city_type_town);
            }
            return context.getString(R.string.city_type_city);
        }
    }
}
