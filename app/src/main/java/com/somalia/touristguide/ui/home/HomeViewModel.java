package com.somalia.touristguide.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.somalia.touristguide.data.Resource;
import com.somalia.touristguide.data.models.Category;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.repositories.CategoryRepository;
import com.somalia.touristguide.data.repositories.DestinationRepository;
import com.somalia.touristguide.data.repositories.FavoritesRepository;

import java.util.List;
import java.util.Set;

public class HomeViewModel extends AndroidViewModel {

    private final DestinationRepository destinationRepository;
    private final CategoryRepository categoryRepository;
    private final FavoritesRepository favoritesRepository;

    private final MutableLiveData<Resource<List<Destination>>> featured = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Destination>>> popular = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Destination>>> nearby = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<Boolean> advisoryVisible = new MutableLiveData<>(true);

    public HomeViewModel(@NonNull Application application) {
        super(application);
        destinationRepository = DestinationRepository.getInstance();
        categoryRepository = CategoryRepository.getInstance();
        favoritesRepository = FavoritesRepository.getInstance(application);
        loadHome();
    }

    public void loadHome() {
        featured.setValue(Resource.success(destinationRepository.getFeatured()));
        popular.setValue(Resource.success(destinationRepository.getPopular()));
        nearby.setValue(Resource.success(destinationRepository.getNearby()));
        categories.setValue(categoryRepository.getDisplayCategories());
    }

    public LiveData<Resource<List<Destination>>> getFeatured() {
        return featured;
    }

    public LiveData<Resource<List<Destination>>> getPopular() {
        return popular;
    }

    public LiveData<Resource<List<Destination>>> getNearby() {
        return nearby;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<Set<String>> getFavoriteIds() {
        return favoritesRepository.getFavorites();
    }

    public LiveData<Boolean> getAdvisoryVisible() {
        return advisoryVisible;
    }

    public void dismissAdvisory() {
        advisoryVisible.setValue(false);
    }

    public void toggleFavorite(String destinationId) {
        favoritesRepository.toggle(destinationId);
    }

    public Destination findDestination(String id) {
        return destinationRepository.findById(id);
    }

    public List<Destination> getAllDestinations() {
        return destinationRepository.getAll();
    }

    public List<String> getPhotoCredits() {
        return destinationRepository.getAllCredits();
    }
}
