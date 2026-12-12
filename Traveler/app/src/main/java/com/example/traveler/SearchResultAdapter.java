package com.example.traveler;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

/** Shows the search results: section titles and result cards. */
public class SearchResultAdapter extends ArrayAdapter<SearchResultRow> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_RESULT = 1;

    public SearchResultAdapter(Context context, List<SearchResultRow> rows) {
        super(context, 0, rows);
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).type == SearchResultRow.Type.HEADER ? TYPE_HEADER : TYPE_RESULT;
    }

    @Override
    public boolean isEnabled(int position) {
        return getItem(position).type != SearchResultRow.Type.HEADER;   // titles cannot be tapped
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        SearchResultRow row = getItem(position);
        LayoutInflater inflater = LayoutInflater.from(getContext());

        if (row.type == SearchResultRow.Type.HEADER) {
            TextView header = (TextView) (convertView != null
                    ? convertView : inflater.inflate(R.layout.item_search_header, parent, false));
            header.setText(row.title);
            return header;
        }

        View view = convertView != null
                ? convertView : inflater.inflate(R.layout.item_search_result, parent, false);

        ImageView icon = view.findViewById(R.id.imageSearchIcon);
        TextView title = view.findViewById(R.id.textSearchTitle);
        TextView subtitle = view.findViewById(R.id.textSearchSubtitle);

        switch (row.type) {
            case HOTEL:
                icon.setImageResource(R.drawable.ic_hotel);
                break;
            case DESTINATION:
                icon.setImageResource(R.drawable.ic_plane);
                break;
            default:
                icon.setImageResource(R.drawable.ic_explore);
                break;
        }

        title.setText(row.title);
        subtitle.setText(row.subtitle);
        subtitle.setVisibility(row.subtitle.isEmpty() ? View.GONE : View.VISIBLE);
        return view;
    }
}