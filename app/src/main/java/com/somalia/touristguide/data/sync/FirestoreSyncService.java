package com.somalia.touristguide.data.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.somalia.touristguide.data.models.SafetyAlert;
import com.somalia.touristguide.data.repositories.SafetyAlertRepository;
import com.somalia.touristguide.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class FirestoreSyncService {

    private static final String TAG = "FirestoreSyncService";
    private static Context appContext;
    private static Boolean configured;

    private FirestoreSyncService() {
    }

    public static void initialize(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
            configured = null;
        }
    }

    public static boolean isConfigured() {
        if (configured == null) {
            Context context = appContext;
            configured = context != null && !FirebaseApp.getApps(context).isEmpty();
        }
        return configured;
    }

    public static String statusMessage() {
        return isConfigured()
                ? "Firestore configured. Remote catalogue sync is available."
                : "Firestore is not configured. Bundled sourced data is used; add google-services.json to enable sync.";
    }

    public interface PageCallback<T> {
        void onSuccess(@NonNull List<T> items, @Nullable DocumentSnapshot cursor);

        void onError(@NonNull Exception exception);
    }

    public static <T> void loadPage(@NonNull String collection, int limit,
                                    @Nullable DocumentSnapshot cursor,
                                    @NonNull Class<T> modelClass,
                                    @NonNull PageCallback<T> callback) {
        if (!isConfigured()) {
            callback.onError(new IllegalStateException(statusMessage()));
            return;
        }
        int pageSize = Math.max(1, Math.min(limit, 50));
        Query query = FirebaseFirestore.getInstance().collection(collection)
                .orderBy("nameEn")
                .limit(pageSize);
        if (cursor != null) query = query.startAfter(cursor);

        query.get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(
                        convert(snapshot, modelClass), lastDocument(snapshot)))
                .addOnFailureListener(callback::onError);
    }

    public static void refreshSafetyAlerts() {
        if (!isConfigured()) return;
        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_SAFETY_ALERTS)
                .whereEqualTo("active", true)
                .limit(25)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<SafetyAlert> alerts = convert(snapshot, SafetyAlert.class);
                    SafetyAlertRepository.getInstance().replaceAll(alerts);
                })
                .addOnFailureListener(exception ->
                        Log.e(TAG, "Unable to refresh safety alerts", exception));
    }

    private static <T> List<T> convert(QuerySnapshot snapshot, Class<T> modelClass) {
        List<T> items = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            T item = document.toObject(modelClass);
            if (item != null) items.add(item);
        }
        return items;
    }

    @Nullable
    private static DocumentSnapshot lastDocument(QuerySnapshot snapshot) {
        return snapshot.isEmpty() ? null
                : snapshot.getDocuments().get(snapshot.size() - 1);
    }
}
