package com.somalia.touristguide.utils;

import android.content.Context;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.somalia.touristguide.R;

public final class ImageUtils {

    private static final RequestOptions DESTINATION_OPTIONS = new RequestOptions()
            .centerCrop()
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .placeholder(R.drawable.bg_photo_placeholder)
            .error(R.drawable.bg_photo_error);

    private ImageUtils() {
    }

    public static void loadDestinationImage(@NonNull ImageView imageView, @Nullable String url) {
        Glide.with(imageView.getContext())
                .load(url)
                .apply(DESTINATION_OPTIONS)
                .transition(DrawableTransitionOptions.withCrossFade(180))
                .into(imageView);
    }

    public static void loadDestinationImageNoCrossfade(@NonNull ImageView imageView, @Nullable String url) {
        Glide.with(imageView.getContext())
                .load(url)
                .apply(DESTINATION_OPTIONS)
                .into(imageView);
    }

    public static void loadEditorialImage(@NonNull ImageView imageView, @Nullable String url) {
        Glide.with(imageView.getContext())
                .load(url)
                .apply(DESTINATION_OPTIONS)
                .transition(DrawableTransitionOptions.withCrossFade(150))
                .into(imageView);
    }

    public static void clear(@NonNull ImageView imageView) {
        Glide.with(imageView.getContext()).clear(imageView);
    }

    public static void clearMemoryCache(@NonNull Context context) {
        Glide.get(context).clearMemory();
    }

    public static void clearDiskCacheAsync(@NonNull Context context) {
        final Context appContext = context.getApplicationContext();
        new Thread(() -> Glide.get(appContext).clearDiskCache()).start();
    }
}
