package com.example.traveler;

public enum TravelMode {
    BUS(R.string.travel_bus), TRAIN(R.string.travel_train), AIR(R.string.travel_air);

    public final int labelResId;

    TravelMode(int labelResId) {
        this.labelResId = labelResId;
    }
}