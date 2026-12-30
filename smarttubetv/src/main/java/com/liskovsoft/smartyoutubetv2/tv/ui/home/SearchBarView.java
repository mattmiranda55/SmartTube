package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.SearchOrbView;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * FORK: wide search field instead of the round button. It's a button too. Opens the search screen.
 */
public class SearchBarView extends SearchOrbView {
    private TextView mText;
    private GradientDrawable mBackground;

    public SearchBarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        findViewById(R.id.search_orb).setVisibility(View.GONE);
        findViewById(R.id.icon).setVisibility(View.GONE);

        int height = getResources().getDimensionPixelSize(R.dimen.home_search_height);

        mBackground = new GradientDrawable();
        mBackground.setCornerRadius(height / 2f);

        mText = new TextView(getContext());
        mText.setText(R.string.action_search);
        mText.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.home_search_text_size));
        mText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mText.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        mText.setPadding(height / 2, 0, height / 2, 0);
        mText.setBackground(mBackground);

        addView(mText, new LayoutParams(getResources().getDimensionPixelSize(R.dimen.home_search_width), height));
        setContentDescription(mText.getText());

        updateColors(false);
    }

    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);

        // The round button grows. The field is too wide for that.
        animate().cancel();
        setScaleX(1);
        setScaleY(1);

        updateColors(gainFocus);
    }

    private void updateColors(boolean focused) {
        mBackground.setColor(ContextCompat.getColor(getContext(), focused ? R.color.home_pill_focused : R.color.home_search));
        mText.setTextColor(ContextCompat.getColor(getContext(), focused ? R.color.home_text_dark : R.color.home_text));
    }
}
