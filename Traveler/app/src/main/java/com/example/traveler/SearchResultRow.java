package com.example.traveler;

/** One row of the search results: a section title or a result. */
public class SearchResultRow {

    public enum Type {HEADER, ATTRACTION, HOTEL, DESTINATION}

    public final Type type;
    public final String title;
    public final String subtitle;   // "" when there is none
    public final int itemId;         // attraction id or hotel id (not used for the others)
    public final String destinationName;   // English name, only for destinations

    private SearchResultRow(Type type, String title, String subtitle, int itemId, String destinationName) {
        this.type = type;
        this.title = title;
        this.subtitle = subtitle;
        this.itemId = itemId;
        this.destinationName = destinationName;
    }

    public static SearchResultRow header(String title) {
        return new SearchResultRow(Type.HEADER, title, "", -1, "");
    }

    public static SearchResultRow attraction(int id, String title, String subtitle) {
        return new SearchResultRow(Type.ATTRACTION, title, subtitle, id, "");
    }

    public static SearchResultRow hotel(int id, String title, String subtitle) {
        return new SearchResultRow(Type.HOTEL, title, subtitle, id, "");
    }

    public static SearchResultRow destination(String englishName, String title, String subtitle) {
        return new SearchResultRow(Type.DESTINATION, title, subtitle, -1, englishName);
    }
}