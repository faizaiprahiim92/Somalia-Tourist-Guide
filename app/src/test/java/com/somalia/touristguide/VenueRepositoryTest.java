package com.somalia.touristguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import com.somalia.touristguide.data.models.Venue;
import com.somalia.touristguide.data.repositories.VenueRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class VenueRepositoryTest {

    private static final String SAMPLE_VENUES_JSON = "{\n" +
            "  \"version\": \"2026-11-14\",\n" +
            "  \"source\": \"Test Directory\",\n" +
            "  \"venues\": [\n" +
            "    {\n" +
            "      \"id\": \"venue_test_restaurant\",\n" +
            "      \"nameEn\": \"Test Restaurant\",\n" +
            "      \"nameSo\": \"Maqaayadda Tijaabada\",\n" +
            "      \"nameAr\": \"مطعم تجريبي\",\n" +
            "      \"category\": \"restaurant\",\n" +
            "      \"cuisine\": \"Somali\",\n" +
            "      \"cityId\": \"mogadishu\",\n" +
            "      \"regionId\": \"banaadir\",\n" +
            "      \"city\": \"Mogadishu\",\n" +
            "      \"region\": \"Banaadir\",\n" +
            "      \"latitude\": 2.0450,\n" +
            "      \"longitude\": 45.3200\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"venue_test_cafe\",\n" +
            "      \"nameEn\": \"Test Cafe\",\n" +
            "      \"nameSo\": \"Kafateeriyada Tijaabada\",\n" +
            "      \"nameAr\": \"مقهى تجريبي\",\n" +
            "      \"category\": \"cafe\",\n" +
            "      \"cuisine\": \"Coffee & Tea\",\n" +
            "      \"cityId\": \"mogadishu\",\n" +
            "      \"regionId\": \"banaadir\",\n" +
            "      \"city\": \"Mogadishu\",\n" +
            "      \"region\": \"Banaadir\",\n" +
            "      \"latitude\": 2.0340,\n" +
            "      \"longitude\": 45.3400\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    private VenueRepository repository;

    @Before
    public void setUp() {
        repository = VenueRepository.getInstance();
        repository.loadFromJson(SAMPLE_VENUES_JSON);
    }

    @Test
    public void testVenuesLoaded() {
        List<Venue> venues = repository.getAll();
        assertNotNull(venues);
        assertEquals(2, venues.size());
    }

    @Test
    public void testRestaurantsAndCafesFilter() {
        List<Venue> restaurants = repository.getRestaurants();
        assertEquals(1, restaurants.size());
        assertEquals("venue_test_restaurant", restaurants.get(0).getId());

        List<Venue> cafes = repository.getCafes();
        assertEquals(1, cafes.size());
        assertEquals("venue_test_cafe", cafes.get(0).getId());
    }
}
