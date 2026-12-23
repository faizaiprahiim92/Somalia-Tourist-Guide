package com.somalia.touristguide.data.repositories;

import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.VerificationStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DestinationRepository {

    private static DestinationRepository instance;
    private final List<Destination> destinations = new ArrayList<>();

    private DestinationRepository() {
        seed();
    }

    public static synchronized DestinationRepository getInstance() {
        if (instance == null) {
            instance = new DestinationRepository();
        }
        return instance;
    }

    public List<Destination> getAll() {
        return new ArrayList<>(destinations);
    }

    public List<Destination> getFeatured() {
        List<Destination> result = new ArrayList<>();
        for (Destination destination : destinations) {
            if (destination.isFeatured()) result.add(destination);
        }
        return result;
    }

    public List<Destination> getPopular() {
        List<Destination> result = new ArrayList<>();
        for (Destination destination : destinations) {
            if (destination.isPopular()) result.add(destination);
        }
        return result;
    }

    public List<Destination> getNearby() {
        return getByCityId("mogadishu");
    }

    public List<Destination> getByCityId(String cityId) {
        List<Destination> result = new ArrayList<>();
        if (cityId == null) return result;
        GeographyRepository geography = GeographyRepository.getInstance();
        City city = geography.findCity(cityId);
        for (Destination destination : destinations) {
            if (cityId.equals(destination.getCityId())) {
                result.add(destination);
            } else if (destination.getCityId() == null && city != null
                    && matches(destination.getCity(), city.getNameEn(),
                    city.getNameSo(), city.getNameAr())) {
                result.add(destination);
            }
        }
        return result;
    }

    public List<Destination> getByRegionId(String regionId) {
        List<Destination> result = new ArrayList<>();
        if (regionId == null) return result;
        for (Destination destination : destinations) {
            if (regionId.equals(destination.getRegionId())) result.add(destination);
        }
        return result;
    }

    public List<Destination> getByCity(String cityName) {
        List<Destination> result = new ArrayList<>();
        if (cityName == null) return result;
        for (Destination destination : destinations) {
            if (matches(cityName, destination.getCity())) result.add(destination);
        }
        return result;
    }

    public List<Destination> getByCategory(String categoryId) {
        if (categoryId == null || categoryId.isEmpty() || "all".equals(categoryId)) {
            return getAll();
        }
        List<Destination> result = new ArrayList<>();
        for (Destination destination : destinations) {
            if (categoryId.equals(destination.getCategoryId())) result.add(destination);
        }
        return result;
    }

    public Destination findById(String id) {
        if (id == null) return null;
        for (Destination destination : destinations) {
            if (id.equals(destination.getId())) return destination;
        }
        return null;
    }

    public List<Destination> search(String query) {
        if (query == null) return getAll();
        String term = query.trim().toLowerCase(Locale.ROOT);
        if (term.isEmpty()) return getAll();
        List<Destination> result = new ArrayList<>();
        for (Destination destination : destinations) {
            String haystack = (safe(destination.getNameEn()) + " "
                    + safe(destination.getNameSo()) + " "
                    + safe(destination.getNameAr()) + " "
                    + safe(destination.getCity()) + " "
                    + safe(destination.getRegion()) + " "
                    + safe(destination.getDistrict()) + " "
                    + safe(destination.getType()) + " "
                    + safe(destination.getCategoryId())).toLowerCase(Locale.ROOT);
            if (haystack.contains(term)) result.add(destination);
        }
        return result;
    }

    public List<Destination> getRelated(Destination destination, int limit) {
        List<Destination> result = new ArrayList<>();
        if (destination == null) return result;
        for (Destination candidate : destinations) {
            if (candidate.getId().equals(destination.getId())) continue;
            if (candidate.getCategoryId().equals(destination.getCategoryId())
                    || candidate.getRegion().equals(destination.getRegion())) {
                result.add(candidate);
            }
            if (result.size() >= limit) break;
        }
        return result;
    }

    public List<String> getAllCredits() {
        Set<String> credits = new LinkedHashSet<>();
        for (Destination destination : destinations) {
            if (destination.getImageCredits() != null) {
                credits.addAll(destination.getImageCredits());
            }
        }
        return new ArrayList<>(credits);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private Destination create(
            String id,
            String nameEn, String nameSo, String nameAr,
            String shortEn, String shortSo, String shortAr,
            String descEn, String descSo, String descAr,
            String[] images, String[] credits,
            String[] activities, String[] tips,
            String city, String region, String categoryId, String type,
            double latitude, double longitude, double distanceKm,
            double rating, int reviewCount, int priceLevel,
            boolean featured, boolean popular,
            String safetyNotes, String source) {

        Destination destination = new Destination();
        destination.setId(id);
        destination.setNameEn(nameEn);
        destination.setNameSo(nameSo);
        destination.setNameAr(nameAr);
        destination.setShortDescriptionEn(shortEn);
        destination.setShortDescriptionSo(shortSo);
        destination.setShortDescriptionAr(shortAr);
        destination.setDescriptionEn(descEn);
        destination.setDescriptionSo(descSo);
        destination.setDescriptionAr(descAr);
        destination.setImageUrls(new ArrayList<>(Arrays.asList(images)));
        destination.setImageCredits(new ArrayList<>(Arrays.asList(credits)));
        destination.setActivities(new ArrayList<>(Arrays.asList(activities)));
        destination.setTips(new ArrayList<>(Arrays.asList(tips)));
        destination.setCity(city);
        destination.setRegion(region);
        destination.setCategoryId(categoryId);
        destination.setType(type);
        destination.setLatitude(latitude);
        destination.setLongitude(longitude);
        destination.setDistanceKm(0);
        destination.setRating(0);
        destination.setReviewCount(0);
        destination.setPriceLevel(0);
        destination.setFeatured(featured);
        destination.setPopular(popular);
        destination.setSafetyNotes(safetyNotes);
        destination.setSource(source);
        destination.setVerificationStatus(VerificationStatus.VERIFIED.name());
        destination.setLastUpdated(System.currentTimeMillis());
        return destination;
    }

    private void addSourced(
            String id,
            String nameEn, String nameSo, String nameAr,
            String shortEn, String shortSo, String shortAr,
            String descEn, String descSo, String descAr,
            String[] images, String[] credits,
            String[] activities, String[] tips,
            String city, String region, String categoryId, String type,
            double latitude, double longitude,
            boolean featured, boolean popular,
            String safetyNotes, String source) {

        destinations.add(create(
                id, nameEn, nameSo, nameAr,
                shortEn, shortSo, shortAr,
                descEn, descSo, descAr,
                images, credits, activities, tips,
                city, region, categoryId, type,
                latitude, longitude, 0, 0, 0, 0,
                featured, popular, safetyNotes, source));
    }

    private void seed() {
        Destination liido = create(
                "liido-beach",
                "Liido Beach", "Xeebta Liido", "شاطئ ليدو",
                "Mogadishu's iconic white-sand beach and sunset promenade.",
                "Xeebta ciidda cad ee Muqdisho iyo socodka qorrax-dhaca.",
                "شاطئ مقديشو الأبيض الشهير ونزهة الغروب.",
                "Liido Beach is Mogadishu's beloved stretch of white sand, where the Indian Ocean meets a lively promenade of cafes, seafood grills and sunset walks. Families gather here on Fridays, and the water is calmest in the early morning.",
                "Xeebta Liido waa xeebta ugu caansan Muqdisho, halkaas oo Badweynta Hindiya ay kula kulanto kafateeriyo, cunto badeed iyo socod qorrax-dhac. Qoysasku waxay halkan yimaadaan Jimcaha.",
                "شاطئ ليدو هو الشاطئ الأشهر في مقديشو، حيث يلتقي المحيط الهندي بمقاهي المأكولات البحرية ونزهات الغروب.",
                new String[]{
                        "https://upload.wikimedia.org/wikipedia/commons/e/e0/Liido_beach_Mogadishu_Somalia.jpg",
                        "https://upload.wikimedia.org/wikipedia/commons/a/af/Mogadishu_Liido_beach.JPG",
                        "https://upload.wikimedia.org/wikipedia/commons/d/d4/Liido_Beach_Muqdisho_2020A.jpg"
                },
                new String[]{
                        "Axmadyare · CC BY-SA 4.0",
                        "Khadija Isse · CC BY-SA 4.0",
                        "Visit Mogadishu · CC BY 3.0"
                },
                new String[]{"Sunset walk", "Swimming", "Seafood dinner", "Photography"},
                new String[]{"Visit early morning or late afternoon", "Swim with a local guide", "Respect local dress codes"},
                "Mogadishu", "Banaadir", "beaches", "BEACH",
                2.0333, 45.3333, 12.0, 4.8, 1284, 2, true, true,
                "Travel with a local guide and check current advisories for Mogadishu before visiting.",
                "https://commons.wikimedia.org/wiki/File:Liido_beach_Mogadishu_Somalia.jpg");

        Destination laasGeel = create(
                "laas-geel",
                "Laas Geel", "Laas Geel", "لاس غيل",
                "Ancient painted caves near Hargeisa.",
                "Godad qadiim ah oo sawir leh oo u dhow Hargeysa.",
                "كهوف أثرية مرسومة قرب هرجيسا.",
                "Laas Geel shelters some of the Horn of Africa's oldest rock paintings: vivid cattle and human figures thought to be 5,000 to 11,000 years old. The painted caves sit in a dramatic desert landscape outside Hargeisa, and visits are arranged with local guides.",
                "Laas Geel waxay hoy u tahay farshaxanka dhagaxa ee ugu qadiimsan Geeska Afrika, oo lagu qiyaaso 5,000 ilaa 11,000 sano. Booqashooyinka waxaa lagu qabtaa hage maxalli ah.",
                "يضم لاس غيل من أقدم الرسوم الصخرية في القرن الأفريقي، وتُقدّر أعمارها بين 5,000 و11,000 سنة، وتُنظّم الزيارات مع مرشدين محليين.",
                new String[]{
                        "https://upload.wikimedia.org/wikipedia/commons/f/f1/Laas_Geel.jpg",
                        "https://upload.wikimedia.org/wikipedia/commons/c/c6/Laas_Geel%2C_2024.jpg"
                },
                new String[]{
                        "Abdullah Geelah · CC BY-SA 3.0",
                        "Mheidegger · CC BY 4.0"
                },
                new String[]{"Guided cave tour", "Rock-art photography", "Desert drive"},
                new String[]{"Book a licensed guide in Hargeisa", "Wear sturdy shoes", "Do not touch the paintings"},
                "Hargeisa", "Woqooyi Galbeed", "history", "HERITAGE",
                9.7833, 44.4667, 1015.0, 4.9, 876, 2, true, true,
                "Access is arranged with local guides and the final road is rough.",
                "https://commons.wikimedia.org/wiki/File:Laas_Geel.jpg");

        Destination calMadow = create(
                "cal-madow",
                "Cal Madow Mountains", "Buuraha Cal Madow", "جبال علمدو",
                "Cloud forests and escarpments in Sanaag.",
                "Kaymo daruuro iyo jarar dhaadheer oo Sanaag ah.",
                "غابات ضبابية ومنحدرات في سناج.",
                "The Cal Madow range rises sharply from the Sanaag plateau into cloud forests, juniper groves and sheer escarpments. It is one of Somalia's most dramatic landscapes, best explored with a 4x4 and a local guide.",
                "Buuraha Cal Madow waxay ka soo baxaan dhulka Sanaag oo leh kaymo daruuro, geedo yicib ah iyo jarar dhaadheer. Waa mid ka mid ah muuqaallada ugu cajiibka badan Soomaaliya.",
                "تمتد سلسلة جبال علمدو من هضبة سناج إلى غابات ضبابية وبساتين عرعر ومنحدرات شاهقة، وهي من أكثر المناظر إثارة في الصومال.",
                new String[]{
                        "https://upload.wikimedia.org/wikipedia/commons/f/f6/Cal_Madow_forest.JPG",
                        "https://upload.wikimedia.org/wikipedia/commons/3/3b/Almadow_Overview.JPG"
                },
                new String[]{
                        "Abdirisak · Public domain",
                        "Abdirisak · Public domain"
                },
                new String[]{"4x4 mountain drive", "Guided hike", "Birdwatching"},
                new String[]{"Hire a 4x4 and local guide", "Carry warm layers", "Check road conditions"},
                "Erigavo", "Sanaag", "mountains", "MOUNTAIN",
                10.7333, 47.4667, 1390.0, 4.7, 431, 3, true, true,
                "Use a 4x4 with a local guide; weather and roads can change quickly.",
                "https://commons.wikimedia.org/wiki/File:Cal_Madow_forest.JPG");

        Destination daallo = create(
                "daallo-mountain",
                "Daallo Escarpment", "Jararka Daallo", "منحدرات دالو",
                "A cool escarpment above the Gulf of Aden.",
                "Jarar qabow oo ka sarreeya Gacanka Cadmeed.",
                "منحدر بارد يطل على خليج عدن.",
                "Daallo Mountain's green escarpment overlooks the Gulf of Aden and the road winding down to Erigavo. Cool air, juniper forest and panoramic viewpoints make it a memorable day trip.",
                "Jararka Daallo wuxuu ka sarreeyaa Gacanka Cadmeed, oo leh hawo qabow, kayn yicib ah iyo muuqaallo ballaadhan.",
                "تطل منحدرات جبل دالو على خليج عدن، بهواء بارد وغابات عرعر وإطلالات بانورامية.",
                new String[]{
                        "https://upload.wikimedia.org/wikipedia/commons/6/6b/Daallo_Mountain_-_Erigavo%2C_Sanaag_Region%2C_Somaliland_08.jpg"
                },
                new String[]{"Abukar Musa · CC BY-SA 4.0"},
                new String[]{"Scenic drive", "Viewpoint photography", "Picnic"},
                new String[]{"Start early from Erigavo", "Bring a jacket", "Travel with a local driver"},
                "Erigavo", "Sanaag", "mountains", "MOUNTAIN",
                10.7167, 47.3333, 1360.0, 4.6, 287, 2, false, true,
                "Drive with a local guide and check the weather before setting out.",
                "https://commons.wikimedia.org/wiki/File:Daallo_Mountain_-_Erigavo,_Sanaag_Region,_Somaliland_08.jpg");

        Destination almadow = create(
                "almadow-forest",
                "Almadow Forest", "Kaynta Almadow", "غابة علمدو",
                "Highland forest and frankincense groves.",
                "Kayn buuraley iyo geedo beeyo.",
                "غابة جبلية وبساتين لبان.",
                "Almadow is a highland forest of frankincense trees, juniper and seasonal streams. It rewards slow travel: birdsong, cool shade and wide views across Sanaag.",
                "Almadow waa kayn buuraley ah oo leh geedo beeyo, yicib iyo durdurro xilliyeed. Waa meel ku habboon safar deggan.",
                "علمدو غابة جبلية من أشجار اللبان والعرعر والجداول الموسمية، وتكافئ السفر الهادئ.",
                new String[]{
                        "https://upload.wikimedia.org/wikipedia/commons/3/3b/Almadow_Overview.JPG"
                },
                new String[]{"Abdirisak · Public domain"},
                new String[]{"Forest walk", "Birdwatching", "Frankincense talk"},
                new String[]{"Walk with a local guide", "Do not remove plants", "Pack out what you bring"},
                "Erigavo", "Sanaag", "nature", "NATURE",
                10.8000, 47.5000, 1410.0, 4.5, 164, 1, false, true,
                "Trails are unmarked; go with a local guide.",
                "https://commons.wikimedia.org/wiki/File:Almadow_Overview.JPG");

        Destination taleh = create(
                "taleh-fortress",
                "Taleh Fortress (Taleex)", "Qalaad ee Taleex", "قلعة طالح",
                "Historic Dervish stone fortress in Sool.",
                "Qalcadda taariikhiga ah ee Taleex ee Sool.",
                "قلعة الدراويش التاريخية في سول.",
                "Taleh Fortress is a massive historic stone fortification complex built by the Dervish Movement under Sayid Mohamed Abdullah Hassan in the early 20th century. It stands as a symbol of Somali heritage and resistance.",
                "Qalaad ee Taleex waa meel taariikhi ah oo lagu dhisay dhagax oo ay dhistay Dhaqdhaqaaqa Daraawiishta. Waa calaamad muhiim ah oo dhaqanka Soomaaliyeed ah.",
                "قلعة طالح هي مجمع حصون تاريخي ضخم تم بناؤه بواسطة حركة الدراويش في أوائل القرن العشرين، وتعد رمزًا للتراث الصومالي.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/2/2e/Taleh_Castle.jpg"},
                new String[]{"Scoobycentric \u00b7 CC BY-SA 3.0"},
                new String[]{"Historical tour", "Architecture photography", "Heritage walk"},
                new String[]{"Travel with local guides in Taleh", "Carry drinking water", "Respect historical monuments"},
                "Taleh", "Sool", "history", "HERITAGE",
                9.1500, 47.9833, 850.0, 4.8, 192, 1, true, true,
                "Explore with local experts; check regional road conditions before travel.",
                "https://en.wikipedia.org/wiki/Taleh_Fortress");

        Destination eylCoast = create(
                "eyl-coastal-fort",
                "Eyl Castle & Coast", "Qalaadda iyo Xeebta Eyl", "قلعة وساحل أيل",
                "Historic coastal fort overlooking the Indian Ocean in Nugaal.",
                "Qalcad taariikhi ah iyo xeeb ku taal Nugaal.",
                "قلعة تاريخية وساحل يطل على المحيط الهندي في نوغال.",
                "Eyl is an ancient coastal town in Nugaal region featuring a historical stone fort, dramatic ocean cliffs, and pristine beaches where the Nugaal valley meets the Indian Ocean.",
                "Eyl waa magaalo xeeb ah oo taariikhi ah oo ku taal gobolka Nugaal, oo leh qalcad dhagax ah iyo xeebaha quruxda badan.",
                "أيل هي مدينة ساحلية تاريخية في منطقة نوغال تتميز بقلعة حجرية تاريخية ومنحدرات بحرية وشواطئ بكر.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/a/a7/Aerial_view_of_Eyl_town.jpg"},
                new String[]{"FaarisAdam \u00b7 CC BY-SA 4.0"},
                new String[]{"Fortress tour", "Coastal photography", "Fishing"},
                new String[]{"Start early from Garowe", "Carry supplies", "Engage local guides"},
                "Eyl", "Nugaal", "history", "HERITAGE",
                7.9833, 49.8167, 720.0, 4.7, 154, 2, true, true,
                "Guided visits recommended; coastal road scenic drive.",
                "https://en.wikipedia.org/wiki/Eyl");

        Destination berberaPort = create(
                "berbera-historic-port",
                "Berbera Historic Coast & Reefs", "Xeebta Taariikhiga ah ee Berbera", "ساحل وشعاب بربرة التاريخية",
                "Ancient Gulf of Aden port town with coral reefs.",
                "Magaalo xeeb ah oo taariikhi ah oo ku taal Gacanka Cadmeed.",
                "مدينة ميناء تاريخية قديمة على خليج عدن مع شعب مرجانية.",
                "Berbera boasts centuries of maritime trade history, Ottoman-era architecture, crystal-clear coastal waters, and rich marine coral reefs along the Gulf of Aden.",
                "Berbera waxay leedahay taariikh dheer oo ganacsi badeed, dhismayaal taariikhi ah, iyo biyo cad oo xeebta Gacanka Cadmeed ah.",
                "تتميز بربرة بتاريخ عريق في التجارة البحرية، وعمارة عثمانية تاريخية، ومياه ساحلية صافية وشعاب مرجانية غنية.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/0/04/Berbera_6666.png"},
                new String[]{"Seepsimon \u00b7 CC BY-SA 4.0"},
                new String[]{"Snorkeling", "Historic port walk", "Seafood tasting"},
                new String[]{"Sun protection recommended", "Try local ocean fish", "Guide recommended for port heritage walk"},
                "Berbera", "Woqooyi Galbeed", "beaches", "BEACH",
                10.4400, 45.0140, 980.0, 4.8, 512, 2, true, true,
                "Warm coastal climate; best visited during cooler morning or late afternoon hours.",
                "https://en.wikipedia.org/wiki/Berbera");

        addSourced(
                "zeila-historic-port",
                "Zeila Old Port", "Dekedda Qadiimiga Saylac", "ميناء زيلع القديم",
                "Historic port town and medieval trading centre in Awdal.",
                "Magaalo deked taariikhi ah iyo xarun ganacsi oo ku taal Awdal.",
                "مدينة ميناء تاريخية ومركز تجاري في أودال.",
                "Zeila is a historic port town on the Gulf of Aden in the Awdal region. By the 9th century it was the capital of the early Adal Kingdom, and in the 13th century it was an important centre of the Ifat Sultanate. The town later came under Ottoman protection and then British control.",
                "Saylac waa magaalo deked taariikhi ah oo ku taal Gacanka Cadmeed ee gobolka Awdal. Qarnigii 9aad waxay ahayd caasimadda Boqortooyada Adal, qarnigii 13aadna xarun muhiim ah oo Sultanate Ifat. Kadib waxay gashay hoos imaanshaha Cusmaaniyiinta, ugu dambayntiina Ingiriiska.",
                "زيلع مدينة ميناء تاريخية على خليج عدن في منطقة أودال. كانت عاصمة مملكة عَدَل المبكرة، ثم مركزًا مهمًا لسلطنة إفات في القرن الثالث عشر، وخضعت لاحقًا للحماية العثمانية ثم للحكم البريطاني.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/3/38/Zeila%2C_Somaliland.jpg"},
                new String[]{"Unknown author · Public domain"},
                new String[]{"Historic town walk", "Gulf of Aden views", "Photography"},
                new String[]{"Travel with a local guide", "Check current advisories", "Respect local customs"},
                "Zeila", "Awdal", "history", "HERITAGE",
                11.3539, 43.4731, true, false,
                "Historic coastal town; travel with a local guide and check current advisories.",
                "https://en.wikipedia.org/wiki/Zeila");

        addSourced(
                "baraawe-historic-port",
                "Baraawe Old Port", "Dekedda Taariikhiga Baraawe", "ميناء براوة التاريخي",
                "Historic Swahili port town on the Indian Ocean.",
                "Magaalo deked Soomaali ah oo taariikh dheer leh oo ku taal Badweynta Hindiya.",
                "مدينة ميناء تاريخية على المحيط الهندي.",
                "Baraawe is a port town in the Lower Shabelle region facing the Indian Ocean. It is the capital of the South West State of Somalia and serves as the state's main port, with a long coastal heritage shaped by Somali and Swahili trade.",
                "Baraawe waa magaalo deked oo ku taal gobolka Shabeellaha Hoose, oo u jeedda Badweynta Hindiya. Waa caasimadda Dowlad-goboleedka Koonfur-Galbeed iyo dekedda ugu weyn gobolka, oo leh hidde Soomaali iyo Swahili oo qani ah.",
                "براوة مدينة ميناء على المحيط الهندي في منطقة شبيلي السفلى، وهي عاصمة ولاية جنوب غرب الصومال وميناؤها الرئيسي، ولها إرث ساحلي طويل.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/8/88/Chilaani_Lighthouse_in_Baraawe.jpg"},
                new String[]{"FaarisAdam · CC BY-SA 4.0"},
                new String[]{"Coastal walk", "Lighthouse photography", "Local seafood"},
                new String[]{"Ask before photographing people", "Travel with a local guide", "Check current advisories"},
                "Barawa", "Lower Shabelle", "history", "HERITAGE",
                1.1133, 44.0303, true, false,
                "Historic port town; check current advisories and travel with a local guide.",
                "https://en.wikipedia.org/wiki/Barawa");

        addSourced(
                "marka-historic-port",
                "Marka Old Port", "Dekedda Taariikhiga Marka", "ميناء مركة التاريخي",
                "Historic port city and former Bimal heartland.",
                "Magaalo deked taariikhi ah iyo xarunta dhaqanka Bimal.",
                "مدينة ميناء تاريخية ومعقل بيمال.",
                "Marka is the capital of the Lower Shabelle region and a historic port city about 109 km southwest of Mogadishu. It is the traditional home territory of the Bimal clan and was the centre of the Bimal revolt.",
                "Marka waa caasimadda gobolka Shabeellaha Hoose iyo magaalo deked taariikhi ah oo qiyaastii 109 km koonfur-galbeed ka xigta Muqdisho. Waa dhulka hooyo ee qabiilka Bimal iyo xarunta kacdoonkii Bimal.",
                "مركة عاصمة منطقة شبيلي السفلى ومدينة ميناء تاريخية تبعد نحو 109 كم جنوب غرب مقديشو، وهي الموطن التقليدي لبني بيمال ومركز ثورتهم.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/c/ca/Marka%2CSomalia.jpg"},
                new String[]{"Scoobycentric · CC BY-SA 3.0"},
                new String[]{"Historic walk", "Coastal views", "Photography"},
                new String[]{"Local guide recommended", "Respect local customs", "Check current advisories"},
                "Marka", "Lower Shabelle", "history", "HERITAGE",
                1.7133, 44.7656, false, false,
                "Historic port city; travel with a local guide and check current advisories.",
                "https://en.wikipedia.org/wiki/Merca");

        addSourced(
                "kismayo-port-city",
                "Kismayo Coast", "Xeebta Kismaayo", "ساحل كيسمايو",
                "Southern port city at the mouth of the Jubba River.",
                "Magaalo deked koonfureed oo ku taal afka Webiga Jubba.",
                "مدينة ميناء جنوبية عند مصب نهر جوبا.",
                "Kismayo is a port city in the Lower Juba region, situated near the mouth of the Jubba River where it empties into the Indian Ocean. Its history includes the Ajuran Empire, the Geledi Sultanate and the Boqow dynasty before incorporation into Italian Somaliland.",
                "Kismaayo waa magaalo deked oo ku taal Jubbada Hoose, oo ku taal afka Webiga Jubba halka uu ku biirayo Badweynta Hindiya. Taariikhdeeda waxaa ka mid ah Ajuran, Geledi iyo Boqow, kadibna waxay ku biirtay Talyaaniga Soomaaliya.",
                "كيسمايو مدينة ميناء في منطقة جوبا السفلى عند مصب نهر جوبا في المحيط الهندي، وتعاقبت عليها دول أجران وجيلدي وبوقو قبل ضمها إلى الصومال الإيطالي.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/d/d4/Kismayo.jpg"},
                new String[]{"Abdirisak · Public domain"},
                new String[]{"Coastal photography", "Historic walk", "Local markets"},
                new String[]{"Travel with a local guide", "Check current advisories", "Avoid photographing sensitive sites"},
                "Kismayo", "Lower Juba", "history", "HERITAGE",
                -0.3581, 42.5453, true, false,
                "Check current advisories and move with a local guide.",
                "https://en.wikipedia.org/wiki/Kismayo");

        addSourced(
                "hobyo-ancient-port",
                "Hobyo Ancient Port", "Dekedda Qadiimiga Hobyo", "ميناء هوبيو القديم",
                "Ancient coastal outpost founded in the 13th century.",
                "Deel qadiim ah oo la aasaasay qarnigii 13aad.",
                "ميناء قديم أُسس في القرن الثالث عشر.",
                "Hobyo is an ancient port city in the Mudug region of Galmudug. It was founded as a coastal outpost by the Ajuran Empire in the 13th century, and later came under the Hiraab Imamate.",
                "Hobyo waa magaalo deked qadiim ah oo ku taal Mudug. Waxaa la aasaasay qarnigii 13aad iyada oo saldhig xeebeed u ah Boqortooyada Ajuran, kadibna waxaa xukuntay Hiraab.",
                "هوبيو ميناء قديم في منطقة مدغ، أسسته إمبراطورية أجران في القرن الثالث عشر كموقع ساحلي، ثم حكمتها إمامة الهيراب.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/3/3f/Hobyo_Sultanate_Cavalry_And_Fort.jpg"},
                new String[]{"Cesare Maria De Vecchi \u00b7 Public domain"},
                new String[]{"Historic town walk", "Coastal views", "Photography"},
                new String[]{"Travel with a local guide", "Carry supplies", "Check current advisories"},
                "Hobyo", "Mudug", "history", "HERITAGE",
                5.3514, 48.5256, false, false,
                "Remote coastal town; go with a local guide and check current advisories.",
                "https://en.wikipedia.org/wiki/Hobyo");

        addSourced(
                "ras-hafun",
                "Ras Hafun", "Ras Xaafuun", "رأس حافون",
                "Africa's easternmost point on the Bari coast.",
                "Barta ugu bari ee Afrika, oo ku taal xeebta Bari.",
                "أقصى نقطة شرقية في أفريقيا على ساحل باري.",
                "Ras Hafun, also known as Cape Hafun, is a promontory in the northeastern Bari region of Puntland. It is the easternmost point of mainland Africa, overlooking the Indian Ocean.",
                "Ras Xaafuun waa gees ka soo baxa waqooyi-bari ee gobolka Bari, Puntland. Waa barta ugu bari ee Afrika oo u jeedda Badweynta Hindiya.",
                "رأس حافون رأس في شمال شرق منطقة باري بولاية بونتلاند، ويعد أقصى نقطة شرقية في البر الأفريقي المطلة على المحيط الهندي.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/3/35/Hafun_from_space.jpg"},
                new String[]{"NASA · Public domain"},
                new String[]{"Coastal views", "Landscape photography", "Geography landmark"},
                new String[]{"Remote area; arrange transport and a local guide", "Carry water and supplies", "Check current advisories"},
                "Hafun", "Bari", "nature", "NATURE",
                10.4167, 51.2667, false, false,
                "Remote coastal promontory; arrange transport and a local guide in advance.",
                "https://en.wikipedia.org/wiki/Ras_Hafun");

        addSourced(
                "mount-shimbiris",
                "Mount Shimbiris", "Buurta Shimbiris", "جبل شمبيريس",
                "Highest peak in Somalia at 2,460 m.",
                "Buunta ugu sarreysa Soomaaliya, 2,460 m.",
                "أعلى قمة في الصومال بارتفاع 2,460 مترًا.",
                "Mount Shimbiris is the highest peak in Somalia at 2,460 metres. It lies in the Ogo Mountains, part of the Cal Madow system in the Sanaag region, and rises above escarpments overlooking the Gulf of Aden.",
                "Buurta Shimbiris waa buurta ugu sarreysa Soomaaliya, oo gaaraysa 2,460 mitir. Waxay ku taal Buuraha Ogo ee qaybta Cal Madow, Sanaag, waxayna ka sarraysaa jararada Gacanka Cadmeed.",
                "جبل شمبيريس أعلى قمة في الصومال بارتفاع 2,460 مترًا، ويقع في جبال أوغو ضمن سلسلة علمدو في سناج ويطل على خليج عدن.",
                new String[]{},
                new String[]{},
                new String[]{"Mountain views", "Photography", "Guided trek"},
                new String[]{"Hire a local guide", "Carry warm layers and water", "Weather can change quickly"},
                "Erigavo", "Sanaag", "mountains", "MOUNTAIN",
                10.7347, 47.2461, true, false,
                "Mountain terrain; hike with a local guide and check the weather.",
                "https://en.wikipedia.org/wiki/Mount_Shimbiris");

        addSourced(
                "lag-badana-national-park",
                "Lag Badana National Park", "Beerta Qaranka Lag Badana", "حديقة لاغ بادانا الوطنية",
                "Southern coastal national park near the Kenyan border.",
                "Beer qaran oo ku taal xeebta koonfureed ee Soomaaliya.",
                "حديقة وطنية ساحلية قرب الحدود الكينية.",
                "Lag Badana National Park, also known as Bushbush National Park, is a national park on Somalia's far southern coast next to the border with Kenya.",
                "Lag Badana, oo sidoo kale loo yaqaan Beerta Qaranka Bushbush, waa beer qaran oo ku taal xeebta ugu koonfureed ee Soomaaliya, oo xigta xadka Kenya.",
                "لاغ بادانا، المعروفة أيضًا بحديقة بوشبوش الوطنية، حديقة وطنية على أقصى الساحل الجنوبي للصومال قرب الحدود الكينية.",
                new String[]{},
                new String[]{},
                new String[]{"Nature viewing", "Photography", "Coastal landscape"},
                new String[]{"Remote area; arrange a local guide", "Carry supplies", "Check current advisories"},
                "Badhaadhe", "Lower Juba", "nature", "NATURE",
                -1.39, 41.59, false, false,
                "Remote park near the border; arrange guides, transport and permits locally.",
                "https://en.wikipedia.org/wiki/Lag_Badana_National_Park");

        addSourced(
                "maydh-ancient-port",
                "Maydh Ancient Port", "Dekedda Qadiimiga Maydh", "ميناء ميد القديم",
                "Ancient port town on the Sanaag coast.",
                "Magaalo deked qadiim ah oo ku taal xeebta Sanaag.",
                "مدينة ميناء قديمة على ساحل سناج.",
                "Maydh is an ancient port town on the coast of the eastern Sanaag region.",
                "Maydh waa magaalo deked qadiim ah oo ku taal bariga gobolka Sanaag.",
                "ميد مدينة ميناء قديمة على ساحل منطقة سناج.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/9/96/Sheekh_Isaaq.jpg"},
                new String[]{"Abdul Warfa \u00b7 Public domain"},
                new String[]{"Historic walk", "Coastal views", "Photography"},
                new String[]{"Travel with a local guide", "Respect local customs", "Check current advisories"},
                "Maydh", "Sanaag", "history", "HERITAGE",
                11.005, 47.11, false, false,
                "Ancient coastal town; travel with a local guide and check current advisories.",
                "https://en.wikipedia.org/wiki/Maydh");

        addSourced(
                "jazeera-beach",
                "Jazeera Beach", "Xeebta Jasiira", "شاطئ الجزيرة",
                "Beach and leisure spot on Mogadishu's coast.",
                "Xeeb madadaalo oo ku taal xeebta Muqdisho.",
                "شاطئ ونقطة ترفيه على ساحل مقديشو.",
                "Jazeera Beach, also known as Gezira Beach, overlooks the Somali Sea near Mogadishu. It is a weekend leisure destination with hotels, restaurants and leisure boats, and a small island that visitors can reach by renting a boat.",
                "Xeebta Jasiira waa xeeb u jeedda Badweynta Soomaaliya oo u dhow Muqdisho. Waa meel madadaalo oo usbuuca, oo leh hoteello, makhaayado iyo doomo, iyo jasiirad yar oo doon la kireysto lagu gaaro.",
                "شاطئ الجزيرة يطل على البحر الصومالي قرب مقديشو، وهو وجهة ترفيه لنهاية الأسبوع تضم فنادق ومطاعم وقوارب، وجزيرة صغيرة يمكن الوصول إليها بقارب مستأجر.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/7/7f/Jazeera_beach_view.jpg"},
                new String[]{"FaarisAdam · CC BY-SA 4.0"},
                new String[]{"Beach walk", "Boat trip", "Seafood", "Photography"},
                new String[]{"Swim with a local guide", "Respect local dress codes", "Check current advisories"},
                "Mogadishu", "Banaadir", "beaches", "BEACH",
                1.94396, 45.16684, true, false,
                "Check current advisories and swim only with a local guide.",
                "https://en.wikipedia.org/wiki/Jazeera_Beach");

        addSourced(
                "batalaale-beach",
                "Batalaale Beach", "Xeebta Batalaale", "شاطئ بتالالي",
                "Popular sandy beach and coastal resort shoreline in Berbera.",
                "Xeeb ciid leh oo caan ah oo ku taal Berbera.",
                "شاطئ رملي شهير ومنطقة منتجعات ساحلية في بربرة.",
                "Batalaale Beach is Berbera's main public beach and coastal recreation stretch along the Gulf of Aden. Visitors come for swimming, coastal walks, seafood dining, and warm sea breezes.",
                "Xeebta Batalaale waa xeebta dadweynaha ee ugu weyn Berbera ee Gacanka Cadmeed. Booqdayaashu waxay u yimaadaan dabaal, socod xeebta, cunto badeed iyo hawo qabow.",
                "شاطئ بتالالي هو الشاطئ العام الرئيسي في بربرة على خليج عدن. يقصده الزوار للسباحة والنزهات الساحلية وتناول المأكولات البحرية.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/2/2a/Berbera_Beach.JPG"},
                new String[]{"Wikimedia Commons · CC BY-SA 4.0"},
                new String[]{"Swimming", "Coastal walks", "Seafood dining"},
                new String[]{"Visit early morning or late afternoon to avoid heat", "Carry water and sun protection"},
                "Berbera", "Woqooyi Galbeed", "beaches", "BEACH",
                10.4520, 45.0280, true, false,
                "Popular beach area; check local tides and swim safely.",
                "https://en.wikipedia.org/wiki/Berbera");

        addSourced(
                "warsheikh-coast",
                "Warsheikh Coast & Reefs", "Xeebta Warsheekh", "ساحل وشعاب ورشيق",
                "Historic coastal town and white-sand beaches north of Mogadishu.",
                "Magaalo xeeb taariikhi ah oo leh xeebaha ciidda cad.",
                "مدينة ساحلية تاريخية وشواطئ ذات رمال بيضاء شمال مقديشو.",
                "Warsheikh is an ancient coastal town in Middle Shabelle just north of Banaadir region. Known for its historical Islamic scholarship, pristine white sand beaches, and coral reef waters.",
                "Warsheekh waa magaalo xeeb qadiim ah oo ku taal Shabeellaha Dhexe oo amran oo u dhow Banaadir. Waxay caan ku tahay taariikhdeeda, xeebaha ciidda cad iyo biyaha shacaabka leh.",
                "ورشيق مدينة ساحلية قديمة في شبيلي الوسطى شمال بنادر. تشتهر بتاريخها ومساجدها وشواطئها ذات الرمال البيضاء ومياهها المرجانية.",
                new String[]{},
                new String[]{},
                new String[]{"Beach walking", "Historic town visit", "Coastal photography"},
                new String[]{"Travel with a local guide from Mogadishu", "Respect local customs"},
                "Warsheikh", "Middle Shabelle", "beaches", "BEACH",
                2.3020, 45.7830, true, false,
                "Coastal town; travel with a local guide.",
                "https://en.wikipedia.org/wiki/Warsheikh");

        addSourced(
                "bajuni-islands",
                "Bajuni Archipelago", "Jasiiradaha Bajuni", "أرخبيل باجوني",
                "Tropical coral islands off the southern coast of Kismayo.",
                "Jasiirado shacaab ah oo ku yaal xeebta koonfureed ee Kismaayo.",
                "جزر مرجانية استوائية قبالة الساحل الجنوبي لكيسمايو.",
                "The Bajuni Islands are a chain of tropical coral islands lying off the southern coast of Somalia in Lower Juba region, stretch from Kismayo southwards toward Kenya. Famous for marine biodiversity, Swahili/Bajuni maritime heritage, and historic stone ruins.",
                "Jasiiradaha Bajuni waa taxane jasiirado shacaab ah oo ku yaal xeebta koonfureed ee Soomaaliya ee gobolka Jubbada Hoose, oo ka bilaabma Kismaayo ilaa xadka Kenya. Waxay caan ku yihiin taariikhda badeedka iyo shacaabka.",
                "جزر باجوني هي سلسلة من الجزر المرجانية الاستوائية قبالة الساحل الجنوبي للصومال في منطقة جوبا السفلى تمتد من كيسمايو جنوباً. تشتهر بالتنوع البحري والتراث السواحلي والآثار الحجرية.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/0/07/Bajuni_Islands_map.png"},
                new String[]{"Public domain · Wikimedia Commons"},
                new String[]{"Island exploration", "Snorkeling", "Heritage tour"},
                new String[]{"Access by boat from Kismayo with local guides", "Check sea conditions before travel"},
                "Kismayo", "Lower Juba", "beaches", "BEACH",
                -0.9830, 42.3170, true, false,
                "Remote island chain; arrange local boat transport and guide from Kismayo.",
                "https://en.wikipedia.org/wiki/Bajuni_Islands");

        addSourced(
                "bakaara-market",
                "Bakaara Market", "Suuqa Bakaaraha", "سوق بكارة",
                "One of Somalia's largest open markets, founded in 1972.",
                "Mid ka mid ah suuqyada ugu waaweyn Soomaaliya, la aasaasay 1972.",
                "أحد أكبر الأسواق المفتوحة في الصومال، تأسس عام 1972.",
                "Bakaara Market is an open market in Mogadishu and the largest in Somalia. Its name comes from the Somali word baqaar, meaning grain silo or storage, and it was created in late 1972. Traders sell daily essentials including grains, beans, sesame, rice, petrol and medicine.",
                "Suuqa Bakaaraha waa suuq furan oo ku yaal Muqdisho, waana kan ugu weyn Soomaaliya. Magaca waxaa laga soo qaatay erayga Soomaaliga ee baqaar, waxaana la aasaasay dabayaaqadii 1972. Waxaa lagu iibiyaa cunto, hadhuudh, digir, sisin, qamadi, bariis, batrool iyo dawooyin.",
                "سوق بكارة سوق مفتوح في مقديشو وأكبر سوق في الصومال، اشتُق اسمه من كلمة «بقار» الصومالية، وأُنشئ في أواخر 1972، ويبيع الحبوب والبقول والسمسم والأرز والوقود والأدوية.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/d/dd/Bakaara_Market.jpg"},
                new String[]{"Ijo · CC BY-SA 1.0"},
                new String[]{"Market walk", "Local shopping", "Photography with permission"},
                new String[]{"Busy area; keep valuables secure", "Ask before photographing people", "Move with a local guide"},
                "Mogadishu", "Banaadir", "history", "HERITAGE",
                0, 0, false, false,
                "Crowded market; keep valuables secure and move with a local guide. Exact coordinates are not verified.",
                "https://en.wikipedia.org/wiki/Bakaara_Market");

        addSourced(
                "mogadishu-cathedral",
                "Mogadishu Cathedral", "Kaniisadda Muqdisho", "كاتدرائية مقديشو",
                "Ruined 1928 cathedral in central Mogadishu.",
                "Kaniisad qadiim ah oo burbursan oo ku taal bartamaha Muqdisho.",
                "كاتدرائية مهدمة بُنيت عام 1928 في وسط مقديشو.",
                "Mogadishu Cathedral is a ruined Catholic cathedral in Mogadishu. Built in 1928 by Italian colonial authorities, it served as the seat of the Roman Catholic Diocese of Mogadishu until 1991, and much of the building was destroyed in 2008.",
                "Kaniisadda Muqdisho waa kaniisad Katoolik oo burbursan oo ku taal Muqdisho. Waxaa la dhisay 1928, waxayna xarun u ahayd Diocese-ka Muqdisho ilaa 1991, qayb weynna waa la burburiyay 2008.",
                "كاتدرائية مقديشو كاتدرائية كاثوليكية مهدمة في مقديشو، بُنيت عام 1928 وكانت مقر أبرشية مقديشو حتى 1991، ودُمّر جزء كبير منها عام 2008.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/a/ae/Cattedrale_di_Mogadiscio.jpg"},
                new String[]{"Mar Sharb · CC BY 2.0"},
                new String[]{"Architecture photography", "History walk"},
                new String[]{"View from outside only", "Do not enter unsafe ruins", "Ask before photographing"},
                "Mogadishu", "Banaadir", "history", "HERITAGE",
                2.035736, 45.341614, false, false,
                "Ruined structure; view from outside with a local guide and do not enter.",
                "https://en.wikipedia.org/wiki/Mogadishu_Cathedral");

        addSourced(
                "arbaa-rukun-mosque",
                "Arba'a Rukun Mosque", "Masjidka Arba'a Rukun", "مسجد الأربعة أركان",
                "Medieval mosque in Mogadishu's Shangani district.",
                "Masjid qarniyo dhexe ah oo ku yaal degmada Shangani.",
                "مسجد من العصور الوسطى في حي شنجاني.",
                "Arba'a Rukun Mosque, also known as Arba Rucun, is a mosque in the Shangani medieval district of Mogadishu, Banaadir.",
                "Masjidka Arba'a Rukun, oo sidoo kale loo yaqaan Arba Rucun, waa masjid ku yaal degmada taariikhiga ah ee Shangani ee Muqdisho.",
                "مسجد الأربعة أركان، المعروف أيضًا بأربع ركون، مسجد يقع في حي شنجاني التاريخي في مقديشو.",
                new String[]{"https://upload.wikimedia.org/wikipedia/commons/d/d7/Mogadishu1936.jpg"},
                new String[]{"Unknown author \u00b7 Public domain"},
                new String[]{"Heritage walk", "Architecture photography"},
                new String[]{"Dress modestly", "Ask before entering", "Respect prayer times"},
                "Mogadishu", "Banaadir", "history", "HERITAGE",
                2.035, 45.3425, false, false,
                "Active place of worship; dress modestly and respect prayer times.",
                "https://en.wikipedia.org/wiki/Arba%27a_Rukun_Mosque");

        almadow.setVerificationStatus(VerificationStatus.NEEDS_REVIEW.name());

        destinations.add(liido);
        destinations.add(laasGeel);
        destinations.add(calMadow);
        destinations.add(daallo);
        destinations.add(almadow);
        destinations.add(taleh);
        destinations.add(eylCoast);
        destinations.add(berberaPort);
        assignGeography();
    }

    private void assignGeography() {
        GeographyRepository geography = GeographyRepository.getInstance();
        for (Destination destination : destinations) {
            City city = geography.findCityByName(destination.getCity());
            if (city == null) continue;
            destination.setCityId(city.getId());
            destination.setRegionId(city.getRegionId());
        }
    }

    private boolean matches(String value, String... candidates) {
        if (value == null) return false;
        for (String candidate : candidates) {
            if (candidate != null && value.trim().equalsIgnoreCase(candidate.trim())) {
                return true;
            }
        }
        return false;
    }
}
