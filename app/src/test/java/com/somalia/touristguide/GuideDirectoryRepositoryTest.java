package com.somalia.touristguide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.somalia.touristguide.data.models.GuideEntry;
import com.somalia.touristguide.data.repositories.GuideDirectoryRepository;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class GuideDirectoryRepositoryTest {

    private static final String SAMPLE_GUIDE_JSON = "{\n" +
            "  \"version\": \"2026-11-15\",\n" +
            "  \"source\": \"Test Guide Directory\",\n" +
            "  \"entries\": [\n" +
            "    {\n" +
            "      \"id\": \"culture_test_heritage\",\n" +
            "      \"section\": \"culture\",\n" +
            "      \"category\": \"heritage\",\n" +
            "      \"nameEn\": \"Test Heritage Site\",\n" +
            "      \"nameSo\": \"Goob Dhaxal Tijaabo\",\n" +
            "      \"nameAr\": \"موقع تراث تجريبي\",\n" +
            "      \"summaryEn\": \"A heritage site near Hargeisa.\",\n" +
            "      \"cityEn\": \"Hargeisa\",\n" +
            "      \"region\": \"Woqooyi Galbeed\",\n" +
            "      \"website\": \"https://example.com/heritage\",\n" +
            "      \"verificationStatus\": \"NEEDS_REVIEW\",\n" +
            "      \"tags\": [\"rock art\", \"guided visit\"]\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"shopping_test_market\",\n" +
            "      \"section\": \"shopping\",\n" +
            "      \"category\": \"market\",\n" +
            "      \"nameEn\": \"Test Market\",\n" +
            "      \"summaryEn\": \"A busy market in Mogadishu.\",\n" +
            "      \"cityEn\": \"Mogadishu\",\n" +
            "      \"region\": \"Banaadir\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": \"emergency_test_police\",\n" +
            "      \"section\": \"emergency\",\n" +
            "      \"category\": \"police\",\n" +
            "      \"nameEn\": \"Test Police Line\",\n" +
            "      \"summaryEn\": \"Published emergency number.\",\n" +
            "      \"phone\": \"888\"\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    private GuideDirectoryRepository repository;

    @Before
    public void setUp() {
        repository = GuideDirectoryRepository.getInstance();
        repository.loadFromJson(SAMPLE_GUIDE_JSON);
    }

    @Test
    public void testGuideEntriesLoaded() {
        List<GuideEntry> entries = repository.getAll();
        assertNotNull(entries);
        assertEquals(3, entries.size());
    }

    @Test
    public void testSectionGrouping() {
        assertEquals(1, repository.getBySection(GuideEntry.SECTION_CULTURE).size());
        assertEquals(1, repository.getBySection(GuideEntry.SECTION_SHOPPING).size());
        assertEquals(1, repository.getBySection(GuideEntry.SECTION_EMERGENCY).size());
        assertEquals(0, repository.getBySection(GuideEntry.SECTION_TRAVEL).size());
    }

    @Test
    public void testCategoriesAreSectionSpecific() {
        List<String> cultureCategories = repository.getCategories(
                GuideEntry.SECTION_CULTURE);
        assertEquals(1, cultureCategories.size());
        assertEquals(GuideEntry.CATEGORY_HERITAGE, cultureCategories.get(0));
    }

    @Test
    public void testFilterByQueryAndTag() {
        assertEquals(1, repository.filter(null, null, "rock art").size());
        assertEquals(1, repository.filter(null, null, "mogadishu").size());
        assertEquals(3, repository.filter(null, null, "").size());
        assertEquals(0, repository.filter(null, null, "no match").size());
    }

    @Test
    public void testFilterByCategoryWithinSection() {
        assertEquals(1, repository.filter(GuideEntry.SECTION_SHOPPING,
                GuideEntry.CATEGORY_MARKET, null).size());
        assertEquals(0, repository.filter(GuideEntry.SECTION_CULTURE,
                GuideEntry.CATEGORY_MARKET, null).size());
    }

    @Test
    public void testFindByIdAndFallbacks() {
        GuideEntry entry = repository.findById("culture_test_heritage");
        assertNotNull(entry);
        assertEquals("Test Heritage Site", entry.getNameForLanguage("en"));
        assertEquals("Goob Dhaxal Tijaabo", entry.getNameForLanguage("so"));
        assertEquals("موقع تراث تجريبي", entry.getNameForLanguage("ar"));

        GuideEntry market = repository.findById("shopping_test_market");
        assertNotNull(market);
        assertEquals("Test Market", market.getNameForLanguage("so"));

        GuideEntry police = repository.findById("emergency_test_police");
        assertNotNull(police);
        assertTrue(police.isEmergency());
        assertEquals("NEEDS_REVIEW", police.getVerificationStatus());
        assertNull(repository.findById("missing"));
    }

    @Test
    public void testLocationLine() {
        GuideEntry entry = repository.findById("culture_test_heritage");
        assertNotNull(entry);
        assertEquals("Hargeisa, Woqooyi Galbeed", entry.getLocationLine("en"));
        assertEquals("Mogadishu, Banaadir",
                repository.findById("shopping_test_market").getLocationLine("en"));
    }
}
