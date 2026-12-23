package com.somalia.touristguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.repositories.DestinationRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class DestinationRepositoryTest {

    private DestinationRepository repository;

    @Before
    public void setUp() {
        repository = DestinationRepository.getInstance();
    }

    @Test
    public void testGetAllDestinations() {
        List<Destination> destinations = repository.getAll();
        assertNotNull(destinations);
        assertFalse("Destinations list should not be empty", destinations.isEmpty());
    }

    @Test
    public void testFindById() {
        Destination liido = repository.findById("liido-beach");
        assertNotNull("Liido Beach destination should exist", liido);
        assertEquals("Liido Beach", liido.getNameEn());
        assertEquals("Mogadishu", liido.getCity());
    }

    @Test
    public void testSearchDestinations() {
        List<Destination> results = repository.search("Laas Geel");
        assertNotNull(results);
        assertFalse("Search for Laas Geel should return results", results.isEmpty());
        assertEquals("laas-geel", results.get(0).getId());
    }

    @Test
    public void testGetFeaturedDestinations() {
        List<Destination> featured = repository.getFeatured();
        assertNotNull(featured);
        assertFalse("Featured destinations should not be empty", featured.isEmpty());
    }

    @Test
    public void testUnverifiedDestinationsHaveNoFakeRatings() {
        for (Destination destination : repository.getAll()) {
            assertEquals("Rating must stay unset for unverified content", 0.0,
                    destination.getRating(), 0.0);
            assertEquals("Review count must stay unset", 0, destination.getReviewCount());
            assertEquals("Price level must stay unset", 0, destination.getPriceLevel());
        }
    }

    @Test
    public void testEveryImageHasMatchingCredit() {
        for (Destination destination : repository.getAll()) {
            int images = destination.getImagesOrEmpty().size();
            int credits = destination.getImageCredits() == null
                    ? 0 : destination.getImageCredits().size();
            assertEquals("Images and credits must match for " + destination.getId(),
                    images, credits);
        }
    }

    @Test
    public void testCoordinatesAreCompleteOrUnset() {
        for (Destination destination : repository.getAll()) {
            double lat = destination.getLatitude();
            double lon = destination.getLongitude();
            if (lat == 0 || lon == 0) {
                assertTrue("Coordinates must be either fully set or both unset for "
                                + destination.getId(),
                        lat == 0 && lon == 0);
            } else {
                assertTrue("Latitude out of range for " + destination.getId(),
                        lat >= -90 && lat <= 90);
                assertTrue("Longitude out of range for " + destination.getId(),
                        lon >= -180 && lon <= 180);
            }
        }
    }
}
