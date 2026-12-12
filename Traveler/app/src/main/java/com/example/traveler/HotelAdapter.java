package com.example.traveler;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

/** Shows each hotel of the list as a card. Missing values are hidden, never invented. */
public class HotelAdapter extends ArrayAdapter<HotelListItem> {

    public HotelAdapter(Context context, List<HotelListItem> items) {
        super(context, 0, items);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View rowView = convertView;
        if (rowView == null) {
            rowView = LayoutInflater.from(getContext()).inflate(R.layout.item_hotel, parent, false);
        }

        HotelListItem item = getItem(position);
        Hotel hotel = item.hotel;
        HotelRoom room = item.getRoom();

        TextView nameText = rowView.findViewById(R.id.textHotelName);
        View locationRow = rowView.findViewById(R.id.rowLocation);
        TextView locationText = rowView.findViewById(R.id.textLocation);
        TextView ratingPill = rowView.findViewById(R.id.textRatingPill);
        TextView ratingInfo = rowView.findViewById(R.id.textRatingInfo);
        TextView roomInfo = rowView.findViewById(R.id.textRoomInfo);
        TextView priceText = rowView.findViewById(R.id.textPrice);
        TextView priceCaption = rowView.findViewById(R.id.textPriceCaption);

        nameText.setText(hotel.name);

        // Location
        locationRow.setVisibility(hotel.location.isEmpty() ? View.GONE : View.VISIBLE);
        locationText.setText(hotel.location);

        // Rating, label and number of reviews
        StringBuilder info = new StringBuilder();
        if (!hotel.ratingLabel.isEmpty()) {
            info.append(hotel.ratingLabel);
        }
        if (hotel.reviewCount != null) {
            if (info.length() > 0) info.append("  •  ");
            info.append(HotelFormatter.formatReviews(getContext(), hotel.reviewCount));
        }

        if (hotel.rating != null) {
            ratingPill.setVisibility(View.VISIBLE);
            ratingPill.setText(HotelFormatter.formatRating(hotel.rating));
            ratingInfo.setVisibility(info.length() > 0 ? View.VISIBLE : View.GONE);
            ratingInfo.setText(info);
        } else {
            ratingPill.setVisibility(View.GONE);
            ratingInfo.setVisibility(View.VISIBLE);
            ratingInfo.setText(info.length() > 0 ? info : getContext().getString(R.string.hotel_not_rated));
        }

        // Room type and bed type
        StringBuilder roomText = new StringBuilder(room.roomType);
        if (!room.bedType.isEmpty()) {
            if (roomText.length() > 0) roomText.append("  •  ");
            roomText.append(room.bedType);
        }
        roomInfo.setVisibility(roomText.length() > 0 ? View.VISIBLE : View.GONE);
        roomInfo.setText(roomText);

        // Price
        if (room.price != null) {
            priceText.setText(HotelFormatter.formatPrice(room.price));
            priceCaption.setVisibility(View.VISIBLE);
            priceCaption.setText(HotelFormatter.getPriceCaption(getContext()));
        } else {
            priceText.setText(R.string.hotel_price_missing);
            priceCaption.setVisibility(View.GONE);
        }

        return rowView;
    }
}