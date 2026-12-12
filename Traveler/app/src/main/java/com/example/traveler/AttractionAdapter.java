package com.example.traveler;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

/** Connects the list of attractions to the cards shown on screen. */
public class AttractionAdapter extends ArrayAdapter<Attraction> {

    public AttractionAdapter(Context context, List<Attraction> attractions) {
        super(context, 0, attractions);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View rowView = convertView;
        if (rowView == null) {
            rowView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_attraction, parent, false);
        }

        Attraction attraction = getItem(position);
        boolean bangla = LanguageManager.isBangla(getContext());
        int categoryColor = attraction.getCategoryColor(getContext());

        View accentStrip = rowView.findViewById(R.id.viewAccent);
        TextView nameText = rowView.findViewById(R.id.textName);
        TextView secondNameText = rowView.findViewById(R.id.textSecondName);
        TextView categoryText = rowView.findViewById(R.id.textCategory);
        TextView areaText = rowView.findViewById(R.id.textArea);

        accentStrip.setBackgroundColor(categoryColor);

        nameText.setText(attraction.getName(bangla));

        String secondName = attraction.getSecondName(bangla);
        secondNameText.setText(secondName);
        secondNameText.setVisibility(secondName.isEmpty() ? View.GONE : View.VISIBLE);

        categoryText.setText(attraction.getCategoryLabel(getContext()));
        UiHelper.styleCategoryChip(categoryText, categoryColor);

        areaText.setText(attraction.getAreaText(bangla));

        return rowView;
    }
}