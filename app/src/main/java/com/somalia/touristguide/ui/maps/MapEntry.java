package com.somalia.touristguide.ui.maps;

import androidx.annotation.NonNull;

import com.somalia.touristguide.data.models.Destination;
import com.somalia.touristguide.data.models.Hotel;

public class MapEntry {

    private final Destination destination;
    private final Hotel hotel;

    private MapEntry(Destination destination, Hotel hotel) {
        this.destination = destination;
        this.hotel = hotel;
    }

    public static MapEntry of(@NonNull Destination destination) {
        return new MapEntry(destination, null);
    }

    public static MapEntry of(@NonNull Hotel hotel) {
        return new MapEntry(null, hotel);
    }

    public Destination getDestination() {
        return destination;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public boolean isHotel() {
        return hotel != null;
    }

    public boolean hasCoordinates() {
        if (hotel != null) return hotel.hasCoordinates();
        return destination != null && destination.getLatitude() != 0
                && destination.getLongitude() != 0;
    }

    public double getLatitude() {
        return hotel != null ? hotel.getLatitude() : destination.getLatitude();
    }

    public double getLongitude() {
        return hotel != null ? hotel.getLongitude() : destination.getLongitude();
    }
}
