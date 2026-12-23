package com.somalia.touristguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.repositories.HotelRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class HotelRepositoryTest {

    private HotelRepository repository;

    @Before
    public void setUp() {
        repository = HotelRepository.getInstance();
    }

    @Test
    public void testGetAllHotels() {
        List<Hotel> hotels = repository.getAll();
        assertNotNull(hotels);
        assertFalse("Hotels list should not be empty", hotels.isEmpty());
    }

    @Test
    public void testFindById() {
        Hotel hotel = repository.findById("jazeera-palace-hotel");
        assertNotNull("Jazeera Palace Hotel should exist", hotel);
        assertEquals("Jazeera Palace Hotel", hotel.getNameEn());
        assertEquals("Mogadishu", hotel.getCity());
    }

    @Test
    public void testFilterHotels() {
        List<Hotel> mogadishuHotels = repository.filter("Banaadir", "Mogadishu", null, null);
        assertNotNull(mogadishuHotels);
        assertFalse("Mogadishu hotels list should not be empty", mogadishuHotels.isEmpty());
    }

    @Test
    public void testEveryHotelHasSourceAndStatus() {
        for (Hotel hotel : repository.getAll()) {
            assertFalse("Missing source for " + hotel.getId(),
                    hotel.getSourceUrl() == null || hotel.getSourceUrl().trim().isEmpty());
            assertNotNull("Missing source label for " + hotel.getId(), hotel.getSourceLabel());
            assertNotNull("Missing status for " + hotel.getId(), hotel.getVerificationStatus());
        }
    }

    @Test
    public void testHotelCoordinatesAreCompleteOrUnset() {
        for (Hotel hotel : repository.getAll()) {
            double lat = hotel.getLatitude();
            double lon = hotel.getLongitude();
            if (lat == 0 || lon == 0) {
                assertFalse("Hotel coordinates must be both set or both unset: "
                        + hotel.getId(), hotel.hasCoordinates());
            } else {
                assertTrue("Latitude out of range for " + hotel.getId(),
                        lat >= -90 && lat <= 90);
                assertTrue("Longitude out of range for " + hotel.getId(),
                        lon >= -180 && lon <= 180);
            }
        }
    }
}
