package com.example.traveler;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

/** Small helpers that build the plain admin screens in code, so they need no XML files. */
public class AdminUi {

    public interface OnText {
        void onText(String text);
    }

    /** A list screen: "top" holds buttons and the search box, "list" fills the rest. */
    public static class ListScreen {
        public final LinearLayout top;
        public final ListView list;

        ListScreen(LinearLayout top, ListView list) {
            this.top = top;
            this.list = list;
        }
    }

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // A green title bar. Returns the vertical layout that fills the screen.
    private static LinearLayout root(Activity activity, int titleRes) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ContextCompat.getColor(activity, R.color.background));

        TextView header = new TextView(activity);
        header.setText(titleRes);
        header.setTextColor(Color.WHITE);
        header.setTextSize(20);
        header.setTypeface(null, Typeface.BOLD);
        header.setBackgroundColor(ContextCompat.getColor(activity, R.color.green_dark));
        int padding = dp(activity, 16);
        header.setPadding(padding, padding, padding, padding);
        root.addView(header, new LinearLayout.LayoutParams(MATCH, WRAP));
        UiHelper.applyInsets(header, true, false);

        activity.setContentView(root);
        return root;
    }

    /** A scrolling form. Returns the layout to add fields to. */
    public static LinearLayout formScreen(Activity activity, int titleRes) {
        LinearLayout root = root(activity, titleRes);
        ScrollView scroll = new ScrollView(activity);
        root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 16);
        form.setPadding(padding, padding, padding, padding);
        scroll.addView(form, new ViewGroup.LayoutParams(MATCH, WRAP));

        UiHelper.applyInsets(scroll, false, true, true);   // true = stay above the keyboard
        return form;
    }

    public static ListScreen listScreen(Activity activity, int titleRes) {
        LinearLayout root = root(activity, titleRes);

        LinearLayout top = new LinearLayout(activity);
        top.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 16);
        top.setPadding(padding, padding, padding, dp(activity, 8));
        root.addView(top, new LinearLayout.LayoutParams(MATCH, WRAP));

        ListView list = new ListView(activity);
        int listPadding = dp(activity, 8);
        list.setPadding(listPadding, 0, listPadding, 0);
        list.setClipToPadding(false);
        root.addView(list, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        UiHelper.applyInsets(list, false, true);
        return new ListScreen(top, list);
    }

    public static EditText field(Activity activity, LinearLayout parent, int hintRes, int inputType) {
        EditText edit = new EditText(activity);
        edit.setHint(hintRes);
        edit.setInputType(inputType);
        if ((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0) edit.setMinLines(3);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.setMargins(0, dp(activity, 8), 0, dp(activity, 12));
        edit.setLayoutParams(params);
        parent.addView(edit);
        return edit;
    }

    public static Button button(Activity activity, LinearLayout parent, int textRes,
                                View.OnClickListener listener) {
        Button button = new Button(activity);
        button.setText(textRes);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.setMargins(0, dp(activity, 8), 0, dp(activity, 8));
        button.setLayoutParams(params);
        parent.addView(button);
        return button;
    }

    public static Spinner spinner(Activity activity, LinearLayout parent, String[] items) {
        Spinner spinner = new Spinner(activity);
        spinner.setAdapter(new ArrayAdapter<>(activity,
                android.R.layout.simple_spinner_dropdown_item, items));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, dp(activity, 48));
        params.setMargins(0, dp(activity, 8), 0, dp(activity, 12));
        spinner.setLayoutParams(params);
        parent.addView(spinner);
        return spinner;
    }

    public static TextView note(Activity activity, LinearLayout parent, int textRes) {
        TextView text = new TextView(activity);
        text.setText(textRes);
        text.setTextColor(ContextCompat.getColor(activity, R.color.text_secondary));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(MATCH, WRAP);
        params.setMargins(0, dp(activity, 4), 0, dp(activity, 8));
        text.setLayoutParams(params);
        parent.addView(text);
        return text;
    }

    public static String text(EditText edit) {
        return edit.getText().toString().trim();
    }

    /** A small dialog with one text box. The text is NOT trimmed (passwords). */
    public static void prompt(Activity activity, int titleRes, String initial, int inputType,
                              OnText callback) {
        EditText input = new EditText(activity);
        input.setInputType(inputType);
        input.setText(initial);

        FrameLayout box = new FrameLayout(activity);
        int padding = dp(activity, 20);
        box.setPadding(padding, padding / 2, padding, 0);
        box.addView(input, new FrameLayout.LayoutParams(MATCH, WRAP));

        new AlertDialog.Builder(activity)
                .setTitle(titleRes)
                .setView(box)
                .setPositiveButton(R.string.panel_save,
                        (dialog, which) -> callback.onText(input.getText().toString()))
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }
}
