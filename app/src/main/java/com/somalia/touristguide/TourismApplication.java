package com.somalia.touristguide;

import android.app.Application;

import com.somalia.touristguide.data.repositories.GeographyRepository;
import com.somalia.touristguide.data.repositories.GuideDirectoryRepository;
import com.somalia.touristguide.data.repositories.VenueRepository;
import com.somalia.touristguide.data.sync.FirestoreSyncService;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;

import java.io.File;

public class TourismApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        IConfigurationProvider osm = Configuration.getInstance();
        osm.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE));
        osm.setUserAgentValue(getPackageName());
        File osmCache = new File(getCacheDir(), "osmdroid");
        osm.setOsmdroidBasePath(osmCache);
        osm.setOsmdroidTileCache(new File(osmCache, "tiles"));

        GeographyRepository.getInstance().initialize(this);
        VenueRepository.getInstance().initialize(this);
        GuideDirectoryRepository.getInstance().initialize(this);
        FirestoreSyncService.initialize(this);
        FirestoreSyncService.refreshSafetyAlerts();
    }
}
