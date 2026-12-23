package com.somalia.touristguide.ui.guides;

import com.somalia.touristguide.R;
import com.somalia.touristguide.data.models.GuideEntry;

public final class GuideUiUtils {

    private GuideUiUtils() {
    }

    public static int sectionTitleRes(String section) {
        if (GuideEntry.SECTION_SHOPPING.equals(section)) return R.string.guide_shopping_title;
        if (GuideEntry.SECTION_TRAVEL.equals(section)) return R.string.guide_travel_title;
        if (GuideEntry.SECTION_EMERGENCY.equals(section)) return R.string.guide_emergency_title;
        return R.string.guide_culture_title;
    }

    public static int sectionSubtitleRes(String section) {
        if (GuideEntry.SECTION_SHOPPING.equals(section)) return R.string.guide_shopping_subtitle;
        if (GuideEntry.SECTION_TRAVEL.equals(section)) return R.string.guide_travel_subtitle;
        if (GuideEntry.SECTION_EMERGENCY.equals(section)) return R.string.guide_emergency_subtitle;
        return R.string.guide_culture_subtitle;
    }

    public static int sectionIconRes(String section) {
        if (GuideEntry.SECTION_SHOPPING.equals(section)) return R.drawable.ic_cat_shopping;
        if (GuideEntry.SECTION_TRAVEL.equals(section)) return R.drawable.ic_cat_transport;
        if (GuideEntry.SECTION_EMERGENCY.equals(section)) return R.drawable.ic_cat_emergency;
        return R.drawable.ic_cat_culture;
    }

    public static int categoryLabelRes(String category) {
        if (GuideEntry.CATEGORY_MUSEUM.equals(category)) return R.string.guide_category_museum;
        if (GuideEntry.CATEGORY_TRADITION.equals(category)) return R.string.guide_category_tradition;
        if (GuideEntry.CATEGORY_FOOD_CULTURE.equals(category)) {
            return R.string.guide_category_food_culture;
        }
        if (GuideEntry.CATEGORY_MUSIC.equals(category)) return R.string.guide_category_music;
        if (GuideEntry.CATEGORY_CRAFT.equals(category)) return R.string.guide_category_craft;
        if (GuideEntry.CATEGORY_FESTIVAL.equals(category)) return R.string.guide_category_festival;
        if (GuideEntry.CATEGORY_MARKET.equals(category)) return R.string.guide_category_market;
        if (GuideEntry.CATEGORY_MALL.equals(category)) return R.string.guide_category_mall;
        if (GuideEntry.CATEGORY_SUPERMARKET.equals(category)) {
            return R.string.guide_category_supermarket;
        }
        if (GuideEntry.CATEGORY_AGENCY.equals(category)) return R.string.guide_category_agency;
        if (GuideEntry.CATEGORY_TOUR_OPERATOR.equals(category)) {
            return R.string.guide_category_tour_operator;
        }
        if (GuideEntry.CATEGORY_ADVISORY.equals(category)) return R.string.guide_category_advisory;
        if (GuideEntry.CATEGORY_POLICE.equals(category)) return R.string.guide_category_police;
        if (GuideEntry.CATEGORY_AMBULANCE.equals(category)) return R.string.guide_category_ambulance;
        if (GuideEntry.CATEGORY_FIRE.equals(category)) return R.string.guide_category_fire;
        if (GuideEntry.CATEGORY_RELIEF.equals(category)) return R.string.guide_category_relief;
        if (GuideEntry.CATEGORY_OFFICE.equals(category)) return R.string.guide_category_office;
        if (GuideEntry.CATEGORY_EMBASSY.equals(category)) return R.string.guide_category_embassy;
        return R.string.guide_category_heritage;
    }

    public static int categoryIconRes(String category) {
        if (GuideEntry.CATEGORY_MARKET.equals(category)
                || GuideEntry.CATEGORY_MALL.equals(category)
                || GuideEntry.CATEGORY_SUPERMARKET.equals(category)) {
            return R.drawable.ic_cat_shopping;
        }
        if (GuideEntry.CATEGORY_AGENCY.equals(category)
                || GuideEntry.CATEGORY_TOUR_OPERATOR.equals(category)) {
            return R.drawable.ic_cat_transport;
        }
        if (GuideEntry.CATEGORY_POLICE.equals(category)
                || GuideEntry.CATEGORY_AMBULANCE.equals(category)
                || GuideEntry.CATEGORY_FIRE.equals(category)
                || GuideEntry.CATEGORY_RELIEF.equals(category)
                || GuideEntry.CATEGORY_OFFICE.equals(category)
                || GuideEntry.CATEGORY_EMBASSY.equals(category)) {
            return R.drawable.ic_cat_emergency;
        }
        if (GuideEntry.CATEGORY_FOOD_CULTURE.equals(category)) {
            return R.drawable.ic_cat_restaurant;
        }
        if (GuideEntry.CATEGORY_HERITAGE.equals(category)) {
            return R.drawable.ic_cat_history;
        }
        return R.drawable.ic_cat_culture;
    }
}
