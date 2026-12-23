package com.somalia.touristguide.data.repositories;

import com.somalia.touristguide.data.models.City;
import com.somalia.touristguide.data.models.Hotel;
import com.somalia.touristguide.data.models.VerificationStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HotelRepository {

    private static final long DIRECTORY_UPDATED = 1794614400000L;

    private static HotelRepository instance;
    private final List<Hotel> hotels = new ArrayList<>();

    private HotelRepository() {
        seed();
        assignGeography();
    }

    public static synchronized HotelRepository getInstance() {
        if (instance == null) {
            instance = new HotelRepository();
        }
        return instance;
    }

    public List<Hotel> getAll() {
        return new ArrayList<>(hotels);
    }

    public Hotel findById(String id) {
        if (id == null) return null;
        for (Hotel hotel : hotels) {
            if (id.equals(hotel.getId())) return hotel;
        }
        return null;
    }

    public List<Hotel> search(String query) {
        if (query == null || query.trim().isEmpty()) return getAll();
        String term = query.trim().toLowerCase(Locale.ROOT);
        List<Hotel> result = new ArrayList<>();
        for (Hotel hotel : hotels) {
            String haystack = (safe(hotel.getNameEn()) + " "
                    + safe(hotel.getNameSo()) + " "
                    + safe(hotel.getNameAr()) + " "
                    + safe(hotel.getCity()) + " "
                    + safe(hotel.getRegion()) + " "
                    + safe(hotel.getDistrict()) + " "
                    + safe(hotel.getAddress())).toLowerCase(Locale.ROOT);
            if (haystack.contains(term)) result.add(hotel);
        }
        return result;
    }

    public List<Hotel> filter(String region, String city, String district, String query) {
        List<Hotel> result = new ArrayList<>();
        for (Hotel hotel : search(query)) {
            if (notEmpty(region) && !region.equalsIgnoreCase(hotel.getRegion())) continue;
            if (notEmpty(city) && !city.equalsIgnoreCase(hotel.getCity())) continue;
            if (notEmpty(district) && !district.equalsIgnoreCase(hotel.getDistrict())) continue;
            result.add(hotel);
        }
        return result;
    }

    public List<Hotel> getMapHotels() {
        List<Hotel> result = new ArrayList<>();
        for (Hotel hotel : hotels) {
            if (hotel.hasCoordinates()) result.add(hotel);
        }
        return result;
    }

    public List<Hotel> getByCityId(String cityId) {
        List<Hotel> result = new ArrayList<>();
        if (cityId == null) return result;
        City city = GeographyRepository.getInstance().findCity(cityId);
        for (Hotel hotel : hotels) {
            if (cityId.equals(hotel.getCityId())) {
                result.add(hotel);
            } else if (hotel.getCityId() == null && city != null
                    && notEmpty(hotel.getCity())
                    && matches(hotel.getCity(), city.getNameEn(),
                    city.getNameSo(), city.getNameAr())) {
                result.add(hotel);
            }
        }
        return result;
    }

    public List<Hotel> getByRegionId(String regionId) {
        List<Hotel> result = new ArrayList<>();
        if (regionId == null) return result;
        for (Hotel hotel : hotels) {
            if (regionId.equals(hotel.getRegionId())) result.add(hotel);
        }
        return result;
    }

    public List<String> getRegions() {
        Set<String> values = new LinkedHashSet<>();
        for (Hotel hotel : hotels) {
            if (notEmpty(hotel.getRegion())) values.add(hotel.getRegion());
        }
        return new ArrayList<>(values);
    }

    public List<String> getCities(String region) {
        Set<String> values = new LinkedHashSet<>();
        for (Hotel hotel : hotels) {
            if (notEmpty(region) && !region.equalsIgnoreCase(hotel.getRegion())) continue;
            if (notEmpty(hotel.getCity())) values.add(hotel.getCity());
        }
        return new ArrayList<>(values);
    }

    public List<String> getDistricts(String region, String city) {
        Set<String> values = new LinkedHashSet<>();
        for (Hotel hotel : hotels) {
            if (notEmpty(region) && !region.equalsIgnoreCase(hotel.getRegion())) continue;
            if (notEmpty(city) && !city.equalsIgnoreCase(hotel.getCity())) continue;
            if (notEmpty(hotel.getDistrict())) values.add(hotel.getDistrict());
        }
        return new ArrayList<>(values);
    }

    public List<String> getAllCredits() {
        Set<String> credits = new LinkedHashSet<>();
        for (Hotel hotel : hotels) {
            credits.addAll(hotel.getImageCreditsOrEmpty());
        }
        return new ArrayList<>(credits);
    }

    private boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private void assignGeography() {
        GeographyRepository geography = GeographyRepository.getInstance();
        for (Hotel hotel : hotels) {
            City city = geography.findCityByName(hotel.getCity());
            if (city == null) continue;
            hotel.setCityId(city.getId());
            hotel.setRegionId(city.getRegionId());
            if (!notEmpty(hotel.getCategory())) hotel.setCategory("City hotel");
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

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private Hotel create(String id, String nameEn, String nameSo, String nameAr,
                         String descriptionEn, String descriptionSo, String descriptionAr,
                         String region, String city, String district, String address,
                         double latitude, double longitude,
                         String[] facilities, String phone, String phoneAlt,
                         String email, String website, String sourceUrl, String sourceLabel) {
        Hotel hotel = new Hotel();
        hotel.setId(id);
        hotel.setNameEn(nameEn);
        hotel.setNameSo(nameSo);
        hotel.setNameAr(nameAr);
        hotel.setDescriptionEn(descriptionEn);
        hotel.setDescriptionSo(descriptionSo);
        hotel.setDescriptionAr(descriptionAr);
        hotel.setRegion(region);
        hotel.setCity(city);
        hotel.setDistrict(district);
        hotel.setAddress(address);
        hotel.setLatitude(latitude);
        hotel.setLongitude(longitude);
        hotel.setFacilities(new ArrayList<>(Arrays.asList(facilities)));
        hotel.setPhone(phone);
        hotel.setPhoneAlt(phoneAlt);
        hotel.setEmail(email);
        hotel.setWebsite(website);
        hotel.setSourceUrl(sourceUrl);
        hotel.setSourceLabel(sourceLabel);
        hotel.setVerificationStatus(VerificationStatus.VERIFIED.name());
        hotel.setLastUpdated(DIRECTORY_UPDATED);
        return hotel;
    }

    private void seed() {
        hotels.add(create(
                "jazeera-palace-hotel",
                "Jazeera Palace Hotel",
                "Huteelka Jazeera Palace",
                "فندق قصر الجزيرة",
                "An established Mogadishu hotel on Airport Road, with Wi-Fi, two restaurants, "
                        + "a health club, conference rooms and airport check-in assistance. "
                        + "Confirm current services and rates directly with the hotel.",
                "Huteel caan ah oo Muqdisho ku yaal Wadada Gegada Diyaaradaha, leh Wi-Fi, "
                        + "laba makhaayad, qol jimicsi, qol shirar iyo caawinaad check-in. "
                        + "Xaqiiji adeegyada iyo qiimaha hadda si toos ah.",
                "فندق راسخ في مقديشو على طريق المطار، يوفر واي فاي ومطعمين ونادياً رياضياً "
                        + "وقاعات اجتماعات ومساعدة في تسجيل الوصول بالمطار. "
                        + "يرجى تأكيد الخدمات والأسعار الحالية مباشرة.",
                "Banaadir", "Mogadishu", "", "Airport Road, Mogadishu",
                2.022301, 45.304671,
                new String[]{"Wi-Fi", "Two restaurants", "Conference rooms", "Health club",
                        "Airport check-in assistance"},
                "+252 61 6460045", "", "gm@jazeerapalace.com", "https://jazeerapalace.com/",
                "https://jazeerapalace.com/contact-us/",
                "Jazeera Palace Hotel official website"));

        hotels.add(create(
                "elite-hotel",
                "Elite Hotel",
                "Huteelka Elite",
                "فندق إيليت",
                "A Liido Beach hotel with dining, events and reservation support. "
                        + "Contact the hotel directly to confirm rooms and current services.",
                "Huteel ku yaal Xeebta Liido, leh cunto, munaasabado iyo taageero boos-qabasho. "
                        + "La xiriir huteelka si aad u xaqiijiso qolalka iyo adeegyada.",
                "فندق على شاطئ ليدو يوفر المطاعم والفعاليات ودعم الحجوزات. "
                        + "تواصل مع الفندق مباشرة لتأكيد الغرف والخدمات الحالية.",
                "Banaadir", "Mogadishu", "Abdiaziz", "Liido Beach, Mogadishu",
                2.038059, 45.360752,
                new String[]{"Liido Beach location", "Restaurant", "Events", "Room reservations"},
                "+252 61 3633333", "", "info@elitehotel.so",
                "https://elitehotel.so/", "https://liido.so/business/elite-hotel",
                "LIIDO business directory and Elite Hotel official website"));

        hotels.add(create(
                "peace-hotel",
                "Peace Hotel",
                "Huteelka Peace",
                "فندق السلام",
                "A long-established Mogadishu hotel near the international airport, with en-suite "
                        + "rooms, Wi-Fi, satellite TV, restaurants, conference spaces, gardens "
                        + "and secure parking. Confirm current services directly.",
                "Huteel muddo dheer Muqdisho ku yaal oo u dhow gegada caalamiga ah, leh qolal "
                        + "musqulo leh, Wi-Fi, TV satellite, makhaayado, qol shirar, jardiino iyo "
                        + "meel baabuurta la dhigto oo ammaan ah. Xaqiiji adeegyada si toos ah.",
                "فندق عريق في مقديشو قرب المطار الدولي، يضم غرفاً بحمامات خاصة وواي فاي "
                        + "وتلفزيوناً فضائياً ومطاعم وقاعات مؤتمرات وحدائق ومواقف آمنة. "
                        + "يرجى تأكيد الخدمات الحالية مباشرة.",
                "Banaadir", "Mogadishu", "", "Outside Mogadishu International Airport",
                2.016930, 45.299360,
                new String[]{"Wi-Fi", "Air conditioning", "Satellite TV", "Restaurants",
                        "Conference facilities", "Gardens", "Parking", "Security"},
                "+252 619 494 973", "", "reservations@peacebusinessgroup.com",
                "https://www.peacehotelsom.com/", "https://www.peacehotelsom.com/contact-us",
                "Peace Business Group of Hotels official website"));

        hotels.add(create(
                "oriental-hotel-hargeisa",
                "Oriental Hotel Hargeisa",
                "Huteelka Oriental ee Hargeysa",
                "فندق أورينتال هرجيسا",
                "Oriental Hotel Hargeisa is listed in the Kulmie business directory. "
                        + "Confirm current rooms, services and rates directly with the hotel.",
                "Huteelka Oriental ee Hargeysa waxa uu ku qoran yahay diiwaanka Kulmie. "
                        + "Xaqiiji qolalka, adeegyada iyo qiimaha hadda si toos ah.",
                "فندق أورينتال هرجيسا مدرج في دليل كولمي. تأكد من الغرف والخدمات والأسعار الحالية مباشرة مع الفندق.",
                "Woqooyi Galbeed", "Hargeisa", "", "Downtown Independence Ave, Hargeisa",
                0, 0,
                new String[]{},
                "+252 2 514999", "", "info@orientalhotelhargeisa.com",
                "", "https://kulmie.com/listing/oriental-hotel.html",
                "Kulmie business directory listing"));

        hotels.add(create(
                "garowe-palace-hotel",
                "Garowe Grand Hotel",
                "Huteelka Grand ee Garowe",
                "فندق غاروي جراند",
                "Garowe Grand Hotel is listed in the WeSomalia Garowe city guide. "
                        + "Room types, facilities and contact details still need field verification.",
                "Huteelka Grand ee Garowe waxa uu ku qoran yahay hagaha magaalada WeSomalia. "
                        + "Noocyada qolalka, adeegyada iyo xiriirka ayaa wali u baahan xaqiijin.",
                "فندق غاروي غراند مدرج في دليل مدينة غاروي من WeSomalia. لا تزال أنواع الغرف والمرافق وبيانات الاتصال بحاجة إلى تحقق ميداني.",
                "Nugaal", "Garowe", "", "",
                0, 0,
                new String[]{},
                "", "", "", "",
                "https://wesomalia.net/garowe/",
                "WeSomalia city guide listing - contact details need field verification"));

        hotels.add(create(
                "international-village-hotel-bosaso",
                "International Village Hotel Bosaso",
                "Huteelka International Village ee Boosaaso",
                "فندق إنترناشيونال فيليج بوصاصو",
                "Quality accommodation in Bosaso port city featuring sea views, AC rooms, "
                        + "restaurant dining, and airport shuttle support.",
                "Huteel tayo leh oo ku yaal magaalada dekedda ah ee Boosaaso, leh eegmo badda, "
                        + "qolal qaboojiye leh, iyo makhaayad.",
                "إقامة عالية الجودة في مدينة بوصاصو الساحلية مع إطلالة على البحر وغرف مكيفة ومطعم.",
                "Bari", "Bosaso", "", "Village zone, Bosaso",
                11.269755, 49.176858,
                new String[]{"Sea View", "Air conditioning", "Wi-Fi", "Restaurant", "Airport Shuttle"},
                "+252 907 414 027", "", "Info@internationalvillagehotel.com",
                "https://internationalvillagehotel.com/",
                "https://internationalvillagehotel.com/",
                "International Village Hotel official website"));

        hotels.add(create(
                "bosaso-airport-hotel",
                "Bosaso Airport Hotel",
                "Huteelka Gegada Diyaaradaha Boosaaso",
                "فندق مطار بوصاصو",
                "A beachfront hotel minutes from Bosaso Airport with contemporary rooms, "
                        + "all-day dining, a coffee lounge, a gym, and meeting and event spaces. "
                        + "Confirm current services and rates directly with the hotel.",
                "Huteel xeeb ku yaal oo daqiiqado u jira Gegada Diyaaradaha Boosaaso, leh qolal "
                        + "casri ah, makhaayad, kafateeri, qol jimicsi iyo qolal shirar iyo "
                        + "munaasabado. Xaqiiji adeegyada iyo qiimaha si toos ah.",
                "فندق على الواجهة البحرية على بعد دقائق من مطار بوصاصو، يضم غرفاً عصرية ومطعماً "
                        + "وكافيتيريا ونادياً رياضياً وقاعات اجتماعات وفعاليات. "
                        + "يرجى تأكيد الخدمات والأسعار الحالية مباشرة.",
                "Bari", "Bosaso", "", "Near Bosaso Airport, Bosaso",
                0, 0,
                new String[]{"Beachfront", "Restaurant", "Coffee lounge", "Gym",
                        "Meeting rooms", "Event spaces", "Airport proximity"},
                "+252 907 013 000", "+252 905 355 554",
                "Info.bah@flamingohotelsgroup.com", "https://bosasoairporthotel.com/",
                "https://bosasoairporthotel.com/", "Bosaso Airport Hotel official website"));

        hotels.add(create(
                "jabir-plaza-hotel-bosaso",
                "Jabir Plaza Hotel",
                "Huteelka Jabir Plaza",
                "فندق جابر بلازا",
                "Jabir Plaza Hotel offers rooms, the JP Cafe and Restaurant, room service "
                        + "and event space on Airport Street in Bosaso. Confirm current rooms, "
                        + "services and rates directly with the hotel.",
                "Huteelka Jabir Plaza waxa uu leeyahay qolal, JP Cafe iyo Restaurant, adeeg "
                        + "qolka iyo goob munaasabado oo ku taal Airport Street, Boosaaso. "
                        + "Xaqiiji qolalka iyo adeegyada si toos ah.",
                "يوفر فندق جابر بلازا غرفاً ومطعم JP Cafe وخدمة الغرف وقاعة فعاليات في شارع "
                        + "المطار ببوصاصو. يرجى تأكيد الغرف والخدمات والأسعار الحالية مباشرة.",
                "Bari", "Bosaso", "", "Airport Street, Bosaso",
                0, 0,
                new String[]{"Rooms", "JP Cafe and Restaurant", "Room service",
                        "Event space", "24/7 reception"},
                "907955555", "821000", "Jabirplazahotel@gmail.com",
                "https://jabirplazahotel.com/", "https://jabirplazahotel.com/",
                "Jabir Plaza Hotel official website"));

        hotels.add(create(
                "villa-ayanle-hotel-bosaso",
                "Villa-Ayanle Hotel",
                "Huteelka Villa-Ayanle",
                "فندق فيلا أيانلي",
                "Villa-Ayanle Hotel in Bosaso offers executive, deluxe and standard rooms, "
                        + "a fitness centre, restaurant, cafe, meeting halls, a wedding hall and "
                        + "outdoor dining. Confirm current services and rates directly.",
                "Huteelka Villa-Ayanle ee Boosaaso waxa uu leeyahay qolal executive, deluxe iyo "
                        + "standard, qol jimicsi, makhaayad, kafateeri, qolal shirar, hall aroos "
                        + "iyo cunto bannaanka. Xaqiiji adeegyada iyo qiimaha si toos ah.",
                "يوفر فندق فيلا أيانلي في بوصاصو غرفاً تنفيذية وفاخرة وقياسية، ونادياً رياضياً، "
                        + "ومطعماً وكافيتيريا وقاعات اجتماعات وقاعة أفراح وتناول طعام في الهواء الطلق. "
                        + "يرجى تأكيد الخدمات والأسعار الحالية مباشرة.",
                "Bari", "Bosaso", "", "30th Street, Laantahawada, Bosaso",
                0, 0,
                new String[]{"Fitness centre", "Restaurant", "Cafe", "Meeting halls",
                        "Wedding hall", "Outdoor dining", "Prayer room"},
                "+252 90 4888882", "+252 66 4888886", "info@villaayanle.com",
                "https://www.villaayanle.com/", "https://www.villaayanle.com/",
                "Villa-Ayanle Hotel official website"));

        hotels.add(create(
                "nugal-hotel-garowe",
                "Nugal Hotel",
                "Huteelka Nugaal",
                "فندق نوغال",
                "Nugal Hotel is located on Islaan Mohamed Road in Garowe. "
                        + "Contact the hotel directly for current rooms, services and rates.",
                "Huteelka Nugaal waxa uu ku yaal Islaan Mohamed Road, Garowe. "
                        + "La xiriir huteelka si aad u xaqiijiso qolalka iyo adeegyada.",
                "يقع فندق نوغال على طريق إسلام محمد في غاروي. "
                        + "تواصل مع الفندق مباشرة لتأكيد الغرف والخدمات والأسعار الحالية.",
                "Nugaal", "Garowe", "", "Islaan Mohamed Road, Garowe",
                0, 0,
                new String[]{},
                "+252 905 777 722", "", "reception@nugaalhotelgarowe.com",
                "https://nugalhotel.com/", "https://nugalhotel.com/contactus",
                "Nugal Hotel official website"));

        hotels.add(create(
                "martisoor-hotel-garowe",
                "Martisoor Hotel",
                "Huteelka Martisoor",
                "فندق مارتيسور",
                "Martisoor Hotel is described by the property as a four-star hotel on State "
                        + "House Road in Garowe, with 75 rooms and suites, a restaurant, terrace "
                        + "cafeteria, gardens and lounge. Confirm current services directly.",
                "Huteelka Martisoor waxa uu isku tilmaamay huteel afarta xiddig leh oo ku yaal "
                        + "State House Road, Garowe, leh 75 qol iyo suite, makhaayad, kafateeri, "
                        + "jardiino iyo lounge. Xaqiiji adeegyada si toos ah.",
                "يصف الفندق نفسه بأنه فندق أربع نجوم على طريق بيت الدولة في غاروي، ويضم 75 غرفة "
                        + "وجناحاً ومطعماً وكافيتيريا وحدائق وصالة. يرجى تأكيد الخدمات الحالية مباشرة.",
                "Nugaal", "Garowe", "", "State House Road, Garowe",
                0, 0,
                new String[]{"Restaurant", "Terrace cafeteria", "Gardens", "Lounge",
                        "Wi-Fi", "En-suite rooms", "Private safe"},
                "+252 905 006 666", "", "admin@martisoorhotel.com",
                "https://martisoorhotel.com/", "https://martisoorhotel.com/",
                "Martisoor Hotel official website"));

        hotels.add(create(
                "cadduun-hotel-garowe",
                "Cadduun Hotel",
                "Huteelka Cadduun",
                "فندق عدون",
                "Cadduun Hotel Plaza is a contemporary hotel in Garowe with rooms, a lounge, "
                        + "a dining area and breakfast service. Confirm current rooms and rates "
                        + "directly with the hotel.",
                "Huteelka Cadduun Plaza waa huteel casri ah oo ku yaal Garowe, leh qolal, lounge, "
                        + "goob cunto iyo quraac. Xaqiiji qolalka iyo qiimaha si toos ah.",
                "فندق عدون بلازا فندق عصري في غاروي يضم غرفاً وصالة ومنطقة طعام وخدمة فطور. "
                        + "يرجى تأكيد الغرف والأسعار الحالية مباشرة.",
                "Nugaal", "Garowe", "", "Garowe, Puntland",
                0, 0,
                new String[]{"Lounge", "Dining area", "Breakfast"},
                "+252 905 111 666", "", "info@cadduunhotel.so",
                "https://cadduunhotel.so/", "https://cadduunhotel.so/",
                "Cadduun Hotel official website"));

        hotels.add(create(
                "degel-hotel-garowe",
                "Degel Hotel",
                "Huteelka Degel",
                "فندق ديغل",
                "Degel Hotel is a family-owned hotel in Garowe with a cafeteria serving meals, "
                        + "fruit and coffee. Contact the hotel directly for current rooms and rates.",
                "Huteelka Degel waa huteel qoys leh oo ku yaal Garowe, leh kafateeri bixiya cunto, "
                        + "miro iyo kafeega. La xiriir huteelka si aad u xaqiijiso qolalka.",
                "فندق ديغل فندق مملوك لعائلة في غاروي، ويضم كافيتيريا تقدم الوجبات والفواكه والقهوة. "
                        + "تواصل مع الفندق مباشرة لتأكيد الغرف والأسعار الحالية.",
                "Nugaal", "Garowe", "", "Garowe, Puntland",
                0, 0,
                new String[]{"Cafeteria", "Meals", "Coffee"},
                "+252 50 847 070", "", "info@degelhotel.com",
                "https://degelhotel.com/", "https://degelhotel.com/about-page/",
                "Degel Hotel official website"));

        hotels.add(create(
                "kismayo-business-center",
                "Kismayo Business Center",
                "Xarunta Ganacsiga Kismaayo",
                "مركز كيسمايو للأعمال",
                "Kismayo Business Center, also presented as New Kismayo Hotel, offers rooms "
                        + "with Indian Ocean views, an open-view cafeteria, gym, meeting lounge "
                        + "and swimming pool. Confirm current services and rates directly.",
                "Xarunta Ganacsiga Kismaayo, oo sidoo kale loo soo bandhigo New Kismayo Hotel, "
                        + "waxay leedahay qolal eegmo Badweynta Hindiya leh, kafateeri, qol jimicsi, "
                        + "qol shirar iyo barkada dabaasha. Xaqiiji adeegyada si toos ah.",
                "يقدم مركز كيسمايو للأعمال، المعروف أيضاً بفندق كيسمايو الجديد، غرفاً بإطلالة على "
                        + "المحيط الهندي وكافيتيريا ونادياً رياضياً وصالة اجتماعات ومسبحاً. "
                        + "يرجى تأكيد الخدمات والأسعار الحالية مباشرة.",
                "Lower Juba", "Kismayo", "", "Kismayo",
                0, 0,
                new String[]{"Indian Ocean views", "Open-view cafeteria", "Gym",
                        "Meeting lounge", "Swimming pool", "Wi-Fi", "Room service"},
                "+252 90 7121 418", "", "",
                "https://kbc.so/", "https://kbc.so/",
                "Kismayo Business Center official website"));

        hotels.add(create(
                "damal-hotel-hargeisa",
                "Damal Hotel",
                "Huteelka Damal",
                "فندق دمال",
                "Damal Hotel in Hargeisa offers air-conditioned rooms, high-speed Wi-Fi, "
                        + "on-premise dining, airport transfers and laundry services. "
                        + "Confirm current rooms, services and rates directly with the hotel.",
                "Huteelka Damal ee Hargeysa waxa uu leeyahay qolal qaboojiye leh, Wi-Fi degdeg ah, "
                        + "cunto gudaha, gaadiid gegada diyaaradaha iyo adeeg dhar-dhaqasho. "
                        + "Xaqiiji qolalka iyo adeegyada si toos ah.",
                "يوفر فندق دمال في هرجيسا غرفاً مكيفة وواي فاي عالي السرعة ومطعماً ونقلًا من "
                        + "المطار وخدمة غسيل. يرجى تأكيد الغرف والخدمات والأسعار الحالية مباشرة.",
                "Woqooyi Galbeed", "Hargeisa", "", "Hargeisa",
                0, 0,
                new String[]{"Air conditioning", "High-speed Wi-Fi", "On-premise dining",
                        "Airport transfers", "Laundry"},
                "+252 65 339 9000", "", "reservations@damalhotel.com",
                "https://damalhotel.com/", "https://damalhotel.com/",
                "Damal Hotel official website"));

        hotels.add(create(
                "ambassador-hotel-hargeisa",
                "Ambassador Hotel Hargeisa",
                "Huteelka Ambassador ee Hargeysa",
                "فندق السفير هرجيسا",
                "Ambassador Hotel Hargeisa is a business and diplomatic hotel on Airport Road, "
                        + "minutes from Hargeisa International Airport, with conference facilities "
                        + "and executive accommodation. Confirm current services directly.",
                "Huteelka Ambassador ee Hargeysa waa huteel ganacsi iyo dibloomaasi oo ku yaal "
                        + "Airport Road, daqiiqado u jira Gegada Caalamiga ah ee Hargeysa, leh "
                        + "qolal shirar iyo qolal executive. Xaqiiji adeegyada si toos ah.",
                "فندق السفير هرجيسا فندق للأعمال والدبلوماسية على طريق المطار، على بعد دقائق من "
                        + "مطار هرجيسا الدولي، ويضم قاعات مؤتمرات وإقامة تنفيذية. "
                        + "يرجى تأكيد الخدمات الحالية مباشرة.",
                "Woqooyi Galbeed", "Hargeisa", "", "Airport Road, Hargeisa",
                0, 0,
                new String[]{"Conference facilities", "Executive rooms", "VIP services",
                        "Airport proximity", "Secure environment"},
                "+252 2 566666", "", "info@ambassadorhotelhargeisa.com",
                "https://www.ambassadorhotelhargeisa.com/",
                "https://www.ambassadorhotelhargeisa.com/about-us/",
                "Ambassador Hotel Hargeisa official website"));

        hotels.add(create(
                "maan-soor-hotel-hargeisa",
                "Maan Soor Hotel",
                "Huteelka Maan Soor",
                "فندق مان سور",
                "Maan Soor Hotel is located on Jigjigayar Street in Hargeisa. "
                        + "Contact the hotel directly for current rooms, services and rates.",
                "Huteelka Maan Soor waxa uu ku yaal Jigjigayar Street, Hargeysa. "
                        + "La xiriir huteelka si aad u xaqiijiso qolalka iyo adeegyada.",
                "يقع فندق مان سور على شارع جغجغيار في هرجيسا. "
                        + "تواصل مع الفندق مباشرة لتأكيد الغرف والخدمات والأسعار الحالية.",
                "Woqooyi Galbeed", "Hargeisa", "", "Jigjigayar Street, Hargeisa",
                0, 0,
                new String[]{"Rooms and suites"},
                "+252 2 527002", "", "hargeisa@maansoor.com",
                "https://hargeisa.maan-soor.com/", "https://hargeisa.maan-soor.com/contact/",
                "Maan Soor Hotel official website"));

        hotels.add(create(
                "bandare-hotel-hargeisa",
                "Bandare Hotel",
                "Huteelka Bandare",
                "فندق بندري",
                "Bandare Hotel is located on New Hargeisa Road No. 1 in Hargeisa. "
                        + "Contact the hotel directly for current rooms, services and rates.",
                "Huteelka Bandare waxa uu ku yaal New Hargeisa Road No. 1, Hargeysa. "
                        + "La xiriir huteelka si aad u xaqiijiso qolalka iyo adeegyada.",
                "يقع فندق بندري على طريق هرجيسا الجديد رقم 1 في هرجيسا. "
                        + "تواصل مع الفندق مباشرة لتأكيد الغرف والخدمات والأسعار الحالية.",
                "Woqooyi Galbeed", "Hargeisa", "", "New Hargeisa Road No. 1, Hargeisa",
                0, 0,
                new String[]{},
                "+252 2 514444", "063 514444", "reservation@bandarehotel.com",
                "https://www.bandarehotel.com/", "https://www.bandarehotel.com/contact/",
                "Bandare Hotel official website"));

        hotels.add(create(
                "mirage-hotel-berbera",
                "Mirage Hotel Berbera",
                "Huteelka Mirage ee Berbera",
                "فندق ميراج بربرة",
                "Mirage Hospitality lists hotel locations in Berbera, Garowe and Mogadishu. "
                        + "Contact the group directly to confirm the current Berbera property, "
                        + "rooms and services.",
                "Mirage Hospitality waxa ay liis gashay hoteello ku yaal Berbera, Garowe iyo "
                        + "Muqdisho. La xiriir shirkadda si aad u xaqiijiso huteelka Berbera iyo "
                        + "adeegyada.",
                "تدرج ميراج للضيافة مواقع فندقية في بربرة وغاروي ومقديشو. "
                        + "تواصل مع المجموعة مباشرة لتأكيد فندق بربرة الحالي والغرف والخدمات.",
                "Woqooyi Galbeed", "Berbera", "", "Berbera",
                0, 0,
                new String[]{},
                "+252 771 676 214", "", "info@miragehospitality.com",
                "https://www.miragehospitality.com/", "https://www.miragehospitality.com/",
                "Mirage Hospitality official website"));
    }
}
