package com.somalia.touristguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;

import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Region;
import com.somalia.touristguide.data.repositories.GeographyRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class GeographyRepositoryTest {

    private static final String SAMPLE_GEOGRAPHY_JSON = "{\n" +
            "  \"version\": \"2026-11-14\",\n" +
            "  \"source\": \"Test Dataset\",\n" +
            "  \"regions\": [\n" +
            "    {\n" +
            "      \"id\": \"banaadir\",\n" +
            "      \"nameEn\": \"Banaadir\",\n" +
            "      \"nameSo\": \"Banaadir\",\n" +
            "      \"nameAr\": \"بنادر\",\n" +
            "      \"capitalId\": \"mogadishu\",\n" +
            "      \"cities\": [\n" +
            "        {\n" +
            "          \"id\": \"mogadishu\",\n" +
            "          \"nameEn\": \"Mogadishu\",\n" +
            "          \"nameSo\": \"Muqdisho\",\n" +
            "          \"nameAr\": \"مقديشو\",\n" +
            "          \"type\": \"CAPITAL\",\n" +
            "          \"latitude\": 2.047,\n" +
            "          \"longitude\": 45.318,\n" +
            "          \"districts\": [\n" +
            "            {\n" +
            "              \"id\": \"mogadishu-hodan\",\n" +
            "              \"nameEn\": \"Hodan\",\n" +
            "              \"nameSo\": \"Hodan\",\n" +
            "              \"nameAr\": \"حودان\",\n" +
            "              \"latitude\": 2.045,\n" +
            "              \"longitude\": 45.320\n" +
            "            }\n" +
            "          ]\n" +
            "        }\n" +
            "      ]\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    private GeographyRepository repository;

    @Before
    public void setUp() {
        repository = GeographyRepository.getInstance();
        repository.loadFromJson(SAMPLE_GEOGRAPHY_JSON);
    }

    @Test
    public void testRegionsLoaded() {
        List<Region> regions = repository.getRegions();
        assertNotNull(regions);
        assertFalse("Regions should not be empty", regions.isEmpty());

        Region banaadir = repository.findRegion("banaadir");
        assertNotNull(banaadir);
        assertEquals("Banaadir", banaadir.getNameEn());
    }

    @Test
    public void testCityLookup() {
        City mogadishu = repository.findCity("mogadishu");
        assertNotNull(mogadishu);
        assertEquals("Mogadishu", mogadishu.getNameEn());
        assertEquals("banaadir", mogadishu.getRegionId());
        assertEquals(1, mogadishu.getDistricts().size());
    }

    @Test
    public void testSearchCities() {
        List<City> results = repository.searchCities("Mogadishu");
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("mogadishu", results.get(0).getId());
    }
}
