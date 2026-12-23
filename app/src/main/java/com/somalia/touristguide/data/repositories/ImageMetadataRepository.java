package com.somalia.touristguide.data.repositories;

import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.ImageMetadata;
import com.somalia.touristguide.data.models.Venue;

import java.util.ArrayList;
import java.util.List;

public class ImageMetadataRepository {

    private static ImageMetadataRepository instance;

    private ImageMetadataRepository() {
    }

    public static synchronized ImageMetadataRepository getInstance() {
        if (instance == null) {
            instance = new ImageMetadataRepository();
        }
        return instance;
    }

    public List<ImageMetadata> getAll() {
        List<ImageMetadata> result = new ArrayList<>();

        for (Destination destination : DestinationRepository.getInstance().getAll()) {
            List<String> urls = destination.getImagesOrEmpty();
            for (int i = 0; i < urls.size(); i++) {
                result.add(create("destination:" + destination.getId() + ":" + i,
                        destination.getId(), "destination", urls.get(i),
                        destination.getSource(), destination.getImageCreditAt(i),
                        destination.getLastUpdated()));
            }
        }

        for (Hotel hotel : HotelRepository.getInstance().getAll()) {
            List<String> urls = hotel.getImageUrls() == null
                    ? new ArrayList<>() : hotel.getImageUrls();
            for (int i = 0; i < urls.size(); i++) {
                String credit = hotel.getImageCreditsOrEmpty().size() > i
                        ? hotel.getImageCreditsOrEmpty().get(i) : "";
                result.add(create("hotel:" + hotel.getId() + ":" + i,
                        hotel.getId(), "hotel", urls.get(i),
                        hotel.getSourceUrl(), credit, hotel.getLastUpdated()));
            }
        }

        for (Venue venue : VenueRepository.getInstance().getAll()) {
            List<String> urls = venue.getImageUrls() == null
                    ? new ArrayList<>() : venue.getImageUrls();
            for (int i = 0; i < urls.size(); i++) {
                String credit = venue.getImageCreditsOrEmpty().size() > i
                        ? venue.getImageCreditsOrEmpty().get(i) : "";
                result.add(create("venue:" + venue.getId() + ":" + i,
                        venue.getId(), "venue", urls.get(i),
                        venue.getSourceUrl(), credit, venue.getLastUpdated()));
            }
        }
        return result;
    }

    public int getUsableCount() {
        int count = 0;
        for (ImageMetadata metadata : getAll()) {
            if (metadata.isUsable()) count++;
        }
        return count;
    }

    private ImageMetadata create(String id, String placeId, String placeType,
                                 String imageUrl, String sourceUrl, String credit,
                                 long lastVerified) {
        ImageMetadata metadata = new ImageMetadata();
        metadata.setId(id);
        metadata.setPlaceId(placeId);
        metadata.setPlaceType(placeType);
        metadata.setImageUrl(imageUrl);
        metadata.setSourceUrl(sourceUrl);
        metadata.setAttribution(credit);
        metadata.setLastVerified(lastVerified);

        if (credit != null && !credit.trim().isEmpty()) {
            int separator = credit.lastIndexOf('·');
            if (separator > 0) {
                metadata.setPhotographer(credit.substring(0, separator).trim());
                metadata.setLicense(credit.substring(separator + 1).trim());
            } else {
                metadata.setPhotographer(credit.trim());
            }
        }
        return metadata;
    }
}
