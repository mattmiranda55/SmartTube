package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.Pair;

import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * FORK: card sizes of the redesigned home screen. Honors the user's grid scale setting.
 */
public final class HomeCardSize {
    private HomeCardSize() {
    }

    public static Pair<Integer, Integer> getRowCard(Context context, int widthResId, int heightResId) {
        float scale = MainUIData.instance(context).getVideoGridScale();
        Resources res = context.getResources();

        return new Pair<>(
                (int) (res.getDimensionPixelSize(widthResId) * scale),
                (int) (res.getDimensionPixelSize(heightResId) * scale)
        );
    }

    public static int getGridColumns(Context context, int widthResId) {
        float cardWidth = context.getResources().getDimensionPixelSize(widthResId) * MainUIData.instance(context).getVideoGridScale();
        float spacing = getSpacing(context);

        return Math.max(1, (int) ((getGridWidth(context) + spacing) / (cardWidth + spacing)));
    }

    /**
     * Stretches the cards, so they take the whole width of the grid
     */
    public static Pair<Integer, Integer> getGridCard(Context context, int widthResId, int heightResId) {
        Resources res = context.getResources();
        int columns = getGridColumns(context, widthResId);
        float width = (getGridWidth(context) - getSpacing(context) * (columns - 1)) / columns;
        float ratio = (float) res.getDimensionPixelSize(heightResId) / res.getDimensionPixelSize(widthResId);

        return new Pair<>((int) width, (int) (width * ratio));
    }

    private static float getGridWidth(Context context) {
        Resources res = context.getResources();
        DisplayMetrics metrics = res.getDisplayMetrics();
        // The app is always in landscape. Even when running on a phone.
        int screenWidth = Math.max(metrics.widthPixels, metrics.heightPixels);

        return screenWidth - 2 * res.getDimensionPixelSize(R.dimen.home_content_padding);
    }

    private static float getSpacing(Context context) {
        return context.getResources().getDimensionPixelSize(R.dimen.grid_item_horizontal_spacing);
    }
}
