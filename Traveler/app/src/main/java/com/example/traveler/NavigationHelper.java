package com.example.traveler;

import android.app.Activity;
import android.content.Intent;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

/** Ensures the floating bottom navigation bar appears on any page. */
public class NavigationHelper {

    public static void setup(Activity activity) {
        ViewGroup rootView = activity.findViewById(android.R.id.content);
        if (rootView == null) return;

        View child = rootView.getChildAt(0);
        if (child instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) child;
            if (parent.findViewById(R.id.navContainer) != null) return;

            FrameLayout navContainer = new FrameLayout(activity);
            navContainer.setId(R.id.navContainer);

            FrameLayout.LayoutParams navParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            navParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            navParams.bottomMargin = AdminUi.dp(activity, 18);
            navContainer.setLayoutParams(navParams);

            LinearLayout pill = new LinearLayout(activity);
            pill.setBackgroundResource(R.drawable.bg_nav_pill);
            pill.setElevation(AdminUi.dp(activity, 8));
            pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setOrientation(LinearLayout.HORIZONTAL);
            int pad = AdminUi.dp(activity, 8);
            pill.setPadding(pad, pad, pad, pad);

            boolean isHome = activity instanceof MainActivity;
            boolean isExplore = activity instanceof AttractionListActivity || activity instanceof GlobalSearchActivity;
            boolean isTravel = activity instanceof MyTravelActivity || activity instanceof TravelActivity;

            ImageButton btnHome = createNavButton(activity, R.drawable.ic_home, R.string.nav_home, isHome);
            ImageButton btnExplore = createNavButton(activity, R.drawable.ic_explore, R.string.nav_explore, isExplore);
            ImageButton btnTravel = createNavButton(activity, R.drawable.ic_history, R.string.nav_my_travel, isTravel);
            ImageButton btnProfile = createNavButton(activity, R.drawable.ic_person, R.string.nav_profile, false);

            btnHome.setOnClickListener(v -> {
                if (!isHome) {
                    Intent intent = new Intent(activity, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    activity.startActivity(intent);
                }
            });

            btnExplore.setOnClickListener(v -> {
                if (!isExplore) {
                    activity.startActivity(new Intent(activity, AttractionListActivity.class));
                }
            });

            btnTravel.setOnClickListener(v -> {
                if (!isTravel) {
                    activity.startActivity(new Intent(activity, MyTravelActivity.class));
                }
            });

            btnProfile.setOnClickListener(v -> ProfileSheet.show(activity, () -> {}));

            pill.addView(btnHome);
            pill.addView(btnExplore);
            pill.addView(btnTravel);
            pill.addView(btnProfile);

            navContainer.addView(pill);
            parent.addView(navContainer);
        }
    }

    private static ImageButton createNavButton(Activity activity, int iconRes, int descRes, boolean active) {
        ImageButton btn = new ImageButton(activity);
        int size = AdminUi.dp(activity, 52);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        btn.setLayoutParams(params);
        btn.setContentDescription(activity.getString(descRes));
        btn.setImageResource(iconRes);
        btn.setPadding(AdminUi.dp(activity, 14), AdminUi.dp(activity, 14), AdminUi.dp(activity, 14), AdminUi.dp(activity, 14));
        btn.setColorFilter(ContextCompat.getColor(activity, R.color.white));
        if (active) {
            btn.setBackgroundResource(R.drawable.bg_nav_active);
        } else {
            TypedValue outValue = new TypedValue();
            activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, outValue, true);
            btn.setBackgroundResource(outValue.resourceId);
        }
        return btn;
    }
}
