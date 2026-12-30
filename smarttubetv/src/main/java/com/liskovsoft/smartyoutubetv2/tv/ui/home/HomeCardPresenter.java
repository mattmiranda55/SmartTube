package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build.VERSION;
import android.util.Pair;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import android.view.ViewOutlineProvider;
import android.widget.TextView;

import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.BaseCardView;
import androidx.leanback.widget.Presenter;

import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.presenter.VideoCardPresenter;
import com.liskovsoft.smartyoutubetv2.tv.ui.widgets.complexcardview.ComplexImageCardView;

/**
 * FORK: a video card without the background. The focused one gets a white outline.<br/>
 * Only the look differs. Everything else comes from {@link VideoCardPresenter}.
 */
public class HomeCardPresenter extends VideoCardPresenter {
    /** Large cards of the first row */
    public static final int HERO = 0;
    public static final int ROW = 1;
    public static final int ROW_SHORTS = 2;
    public static final int GRID = 3;
    public static final int GRID_SHORTS = 4;
    /** Same size as in the original app */
    public static final int ORIGINAL = 5;

    private final int mType;

    public HomeCardPresenter(int type) {
        mType = type;
    }

    public static int getGridColumns(Context context, boolean isShorts) {
        return HomeCardSize.getGridColumns(context, isShorts ? R.dimen.shorts_card_width : R.dimen.home_card_width);
    }

    @Override
    protected Pair<Integer, Integer> getCardDimensPx(Context context) {
        switch (mType) {
            case HERO:
                return HomeCardSize.getRowCard(context, R.dimen.home_hero_card_width, R.dimen.home_hero_card_height);
            case ROW:
                return HomeCardSize.getRowCard(context, R.dimen.home_card_width, R.dimen.home_card_height);
            case ROW_SHORTS:
                return HomeCardSize.getRowCard(context, R.dimen.shorts_card_width, R.dimen.shorts_card_height);
            case GRID:
                return HomeCardSize.getGridCard(context, R.dimen.home_card_width, R.dimen.home_card_height);
            case GRID_SHORTS:
                return HomeCardSize.getGridCard(context, R.dimen.shorts_card_width, R.dimen.shorts_card_height);
            default:
                return super.getCardDimensPx(context);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        ViewHolder viewHolder = super.onCreateViewHolder(parent);
        ComplexImageCardView card = (ComplexImageCardView) viewHolder.view;

        // Titles should stay visible all the time
        card.setInfoVisibility(BaseCardView.CARD_REGION_VISIBLE_ALWAYS);
        card.setBackgroundColor(Color.TRANSPARENT);

        setupImage(card);
        setupBadge(card);
        setupText(card);

        return viewHolder;
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        super.onBindViewHolder(viewHolder, item);

        Video video = (Video) item;
        ComplexImageCardView card = (ComplexImageCardView) viewHolder.view;
        Context context = card.getContext();

        if (isCardMultilineSubtitleEnabled(context)) {
            card.setContentText(HomeCardText.format(context, video));
        }

        boolean isAccent = video.hasNewContent || video.isLive || video.isUpcoming;
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(context, 4));
        background.setColor(ContextCompat.getColor(context, isAccent ? R.color.home_accent : R.color.home_badge));
        card.findViewById(R.id.extra_text_badge).setBackground(background);
    }

    /**
     * Called every time the focus changes
     */
    @Override
    protected void updateCardBackgroundColor(ComplexImageCardView view, boolean selected) {
        View outline = view.findViewById(R.id.home_card_outline);
        if (outline != null) {
            outline.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }

        // A long title turns into a single scrolling line. Don't let the text below jump up.
        TextView title = view.findViewById(R.id.title_text);
        if (title != null) {
            title.setMinLines(selected ? Math.max(1, title.getLineCount()) : 1);
        }
    }

    private void setupImage(ComplexImageCardView card) {
        Context context = card.getContext();
        ViewGroup image = card.findViewById(R.id.main_image_wrapper);
        boolean isRounded = VERSION.SDK_INT >= 21 && MainUIData.instance(context).isUiTweakEnabled(MainUIData.UI_TWEAK_ROUNDED_CORNERS);
        int radius = isRounded ? context.getResources().getDimensionPixelSize(R.dimen.home_card_radius) : 0;

        // Visible while the thumbnail is loading
        image.setBackgroundColor(ContextCompat.getColor(context, Helpers.getThemeAttr(context, R.attr.cardDefaultBackground)));

        if (isRounded) {
            Rounded.apply(image, radius);
        }

        GradientDrawable stroke = new GradientDrawable();
        stroke.setColor(Color.TRANSPARENT);
        stroke.setCornerRadius(radius);
        stroke.setStroke(context.getResources().getDimensionPixelSize(R.dimen.home_card_outline), Color.WHITE);

        View outline = new View(context);
        outline.setId(R.id.home_card_outline);
        outline.setBackground(stroke);
        outline.setVisibility(View.INVISIBLE);

        Pair<Integer, Integer> size = getCardDimensPx(context);
        image.addView(outline, new ViewGroup.LayoutParams(size.first, size.second));
    }

    private void setupBadge(ComplexImageCardView card) {
        Context context = card.getContext();
        TextView badge = card.findViewById(R.id.extra_text_badge);

        badge.setTextSize(TypedValue.COMPLEX_UNIT_PX, context.getResources().getDimension(R.dimen.home_card_badge_size));
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setPadding(dp(context, 5), dp(context, 2), dp(context, 5), dp(context, 2));

        MarginLayoutParams params = (MarginLayoutParams) badge.getLayoutParams();
        params.rightMargin = dp(context, 7);
        params.setMarginEnd(params.rightMargin);
        params.bottomMargin = dp(context, 4);
        badge.setLayoutParams(params);
    }

    private void setupText(ComplexImageCardView card) {
        Context context = card.getContext();
        TextView title = card.findViewById(R.id.title_text);
        TextView content = card.findViewById(R.id.content_text);
        View info = card.findViewById(R.id.info_field);

        if (title == null || content == null || info == null) {
            return;
        }

        boolean isHero = mType == HERO;

        title.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                context.getResources().getDimension(isHero ? R.dimen.home_hero_title_size : R.dimen.home_card_title_size));
        title.setTypeface(isHero ? Typeface.DEFAULT_BOLD : Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setTextColor(ContextCompat.getColor(context, R.color.home_text));

        content.setTextSize(TypedValue.COMPLEX_UNIT_PX, context.getResources().getDimension(R.dimen.home_card_content_size));
        content.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL)); // condensed by default
        content.setTextColor(ContextCompat.getColor(context, R.color.home_text_secondary));

        int titleLines = isCardMultilineTitleEnabled(context) ? 2 : 1;
        int contentLines = isCardMultilineSubtitleEnabled(context) ? 2 : 1;

        // The channel name goes right below the title, no matter how long the title is
        title.setMinLines(1);
        content.setMinLines(1);

        int top = context.getResources().getDimensionPixelSize(R.dimen.home_card_info_top);
        int bottom = context.getResources().getDimensionPixelSize(R.dimen.home_card_info_bottom);

        info.setBackgroundColor(Color.TRANSPARENT);
        info.setPadding(0, top, 0, bottom);

        title.setIncludeFontPadding(false);
        title.setPadding(0, 0, 0, 0);
        content.setIncludeFontPadding(false);
        content.setPadding(0, dp(context, 4), 0, 0);

        // All cards of the row should have the same height
        ViewGroup.LayoutParams params = info.getLayoutParams();
        params.height = top + bottom + dp(context, 2)
                + measureHeight(title, titleLines)
                + measureHeight(content, contentLines);
        info.setLayoutParams(params);
    }

    /**
     * Real height of the view, including margins and paddings, when all lines are used
     */
    private static int measureHeight(TextView view, int lines) {
        int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);

        view.setText(lines > 1 ? "A\nA" : "A");
        view.measure(unspecified, unspecified);
        int height = view.getMeasuredHeight();
        view.setText(null);

        MarginLayoutParams params = (MarginLayoutParams) view.getLayoutParams();

        return height + params.topMargin + params.bottomMargin;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /**
     * Separate class. Prevents NoClassDefFoundError on the old Android versions.
     */
    @RequiresApi(21)
    private static class Rounded {
        static void apply(View view, int radius) {
            view.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            view.setClipToOutline(true);
        }
    }
}
