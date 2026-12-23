package com.somalia.touristguide.data.repositories;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    private static CategoryRepository instance;
    private final List<Category> categories = new ArrayList<>();

    private CategoryRepository() {
        seed();
    }

    public static synchronized CategoryRepository getInstance() {
        if (instance == null) {
            instance = new CategoryRepository();
        }
        return instance;
    }

    public List<Category> getCategories() {
        return new ArrayList<>(categories);
    }

    public List<Category> getDisplayCategories() {
        List<Category> display = new ArrayList<>();
        for (Category category : categories) {
            if (!"all".equals(category.getId())) {
                display.add(category);
            }
        }
        return display;
    }

    public Category findById(String id) {
        if (id == null) return null;
        for (Category category : categories) {
            if (id.equals(category.getId())) return category;
        }
        return null;
    }

    private void seed() {
        categories.add(new Category("all", R.string.category_all, R.drawable.ic_cat_all));
        categories.add(new Category("beaches", R.string.category_beaches, R.drawable.ic_cat_beach));
        categories.add(new Category("history", R.string.category_history, R.drawable.ic_cat_history));
        categories.add(new Category("mountains", R.string.category_mountains, R.drawable.ic_cat_mountain));
        categories.add(new Category("nature", R.string.category_nature, R.drawable.ic_cat_nature));
    }
}
