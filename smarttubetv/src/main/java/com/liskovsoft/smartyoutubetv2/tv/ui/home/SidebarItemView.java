package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils.TruncateAt;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.marqueetextviewcompat.HeaderMarqueeTextViewCompat;

/**
 * FORK: icon with a label. The label is outside of the visible area while the sidebar is closed.
 */
public class SidebarItemView extends FrameLayout {
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mPill = new RectF();
    private ImageView mIcon;
    private HeaderMarqueeTextViewCompat mLabel;
    private boolean mIsTinted = true;
    private boolean mIsOpen;
    private boolean mIsCurrent;
    private int mPillMargin;
    private int mStripWidth;

    public SidebarItemView(Context context) {
        super(context);
        init();
    }

    public SidebarItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        Resources res = getResources();
        mPillMargin = res.getDimensionPixelSize(R.dimen.home_sidebar_item_margin);
        mStripWidth = res.getDimensionPixelSize(R.dimen.home_strip_width);

        setWillNotDraw(false);
        setFocusable(true);

        mIcon = new ImageView(getContext());
        mIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        addView(mIcon);
        setIconSize(R.dimen.home_sidebar_icon_size);

        mLabel = new HeaderMarqueeTextViewCompat(getContext());
        mLabel.setTextSize(TypedValue.COMPLEX_UNIT_PX, res.getDimension(R.dimen.home_sidebar_label_size));
        mLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        mLabel.setSingleLine(true);
        mLabel.setEllipsize(TruncateAt.MARQUEE);
        mLabel.setMarqueeRepeatLimit(-1);
        LayoutParams params = new LayoutParams(res.getDimensionPixelSize(R.dimen.home_sidebar_label_width),
                LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL | Gravity.START);
        params.setMarginStart(res.getDimensionPixelSize(R.dimen.home_sidebar_label_start));
        addView(mLabel, params);

        updateLabel();
        updateColors();
    }

    /**
     * The strip is a bit wider than the icon. Don't show the first letter there.
     */
    private void updateLabel() {
        mLabel.setAlpha(mIsOpen ? 1 : 0);
    }

    /**
     * The icon is always in the center of the strip
     */
    public final void setIconSize(int dimenResId) {
        int size = getResources().getDimensionPixelSize(dimenResId);
        LayoutParams params = new LayoutParams(size, size, Gravity.CENTER_VERTICAL | Gravity.START);
        params.setMarginStart((mStripWidth - size) / 2);
        mIcon.setLayoutParams(params);
    }

    public ImageView getIconView() {
        return mIcon;
    }

    public void setIcon(Drawable icon) {
        mIcon.setImageDrawable(icon);
    }

    /**
     * Pictures (e.g. avatars) should keep their own colors
     */
    public void setTinted(boolean tinted) {
        mIsTinted = tinted;
        updateColors();
    }

    public void setLabel(CharSequence label) {
        mLabel.setText(label);
        setContentDescription(label);
    }

    public void setState(boolean isOpen, boolean isCurrent) {
        if (mIsOpen == isOpen && mIsCurrent == isCurrent) {
            return;
        }

        mIsOpen = isOpen;
        mIsCurrent = isCurrent;
        updateLabel();
        updateColors();
    }

    @Override
    protected void onFocusChanged(boolean gainFocus, int direction, Rect previouslyFocusedRect) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);

        mLabel.setSelected(gainFocus); // start or stop scrolling of the long label
        updateColors();
    }

    private void updateColors() {
        int text;
        int pill;

        if (isFocused()) {
            text = color(R.color.home_text_dark);
            pill = color(R.color.home_pill_focused);
        } else if (mIsCurrent) {
            text = Color.WHITE;
            pill = color(R.color.home_pill);
        } else {
            text = color(R.color.home_icon);
            pill = Color.TRANSPARENT;
        }

        mPaint.setColor(pill);
        mLabel.setTextColor(text);

        if (mIsTinted) {
            mIcon.setColorFilter(text);
        } else {
            mIcon.clearColorFilter();
        }

        invalidate();
    }

    private int color(int resId) {
        return ContextCompat.getColor(getContext(), resId);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (mPaint.getColor() == Color.TRANSPARENT) {
            return;
        }

        int width = mIsOpen ? getWidth() : mStripWidth;
        boolean isRtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int start = isRtl ? getWidth() - width : 0;

        mPill.set(start + mPillMargin, 0, start + width - mPillMargin, getHeight());
        canvas.drawRoundRect(mPill, getHeight() / 2f, getHeight() / 2f, mPaint);
    }
}
