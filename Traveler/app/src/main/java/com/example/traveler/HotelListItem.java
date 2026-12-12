package com.example.traveler;

/** One entry of the hotel list: a hotel and the room that is shown on its card. */
public class HotelListItem {

    public final Hotel hotel;
    public final int roomIndex;   // position of the shown room in hotel.rooms

    public HotelListItem(Hotel hotel, int roomIndex) {
        this.hotel = hotel;
        this.roomIndex = roomIndex;
    }

    public HotelRoom getRoom() {
        return hotel.rooms.get(roomIndex);
    }
}