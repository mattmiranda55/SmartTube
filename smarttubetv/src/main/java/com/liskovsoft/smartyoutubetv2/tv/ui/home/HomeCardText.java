package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.tv.R;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * FORK: splits "4K • Channel • 1K views • 1 day ago" into the channel line and the details line
 */
public final class HomeCardText {
    // YouTube sends either "Channel • 1K views • 1 day ago" or "Channel  \\u00A0  1K  \\u00A0  1d ago"
    private static final Pattern DELIM = Pattern.compile("\\s*(?:" + Video.TERTIARY_TEXT_DELIM + "|\\s{2}\\xA0\\s{2})\\s*");
    private static final Pattern QUALITY = Pattern.compile("[458]K|HDR|HD", Pattern.CASE_INSENSITIVE);
    private static final String JOIN = " " + Video.TERTIARY_TEXT_DELIM + " ";

    private HomeCardText() {
    }

    public static CharSequence format(Context context, Video video) {
        CharSequence source = video.getSecondTitle();

        if (TextUtils.isEmpty(source)) {
            return source;
        }

        String quality = null;
        List<String> parts = new ArrayList<>();

        for (String part : DELIM.split(source)) {
            String text = part.trim();
            if (text.isEmpty()) {
                continue;
            }
            if (quality == null && parts.isEmpty() && QUALITY.matcher(text).matches()) {
                quality = text;
            } else {
                parts.add(text);
            }
        }

        if (parts.isEmpty()) {
            return source;
        }

        SpannableStringBuilder result = new SpannableStringBuilder();

        if (parts.size() > 1 && isChannel(video, parts.get(0))) {
            result.append(parts.remove(0)).append('\n');
        }

        if (quality != null) {
            int start = result.length();
            result.append(quality);
            result.setSpan(new TagSpan(context), start, result.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            result.append(' ');
        }

        result.append(TextUtils.join(JOIN, parts));

        return result;
    }

    /**
     * There is no channel name on the channel's own page. The text starts from the views count there.
     */
    private static boolean isChannel(Video video, String text) {
        return text.equals(video.author) || !Character.isDigit(text.charAt(0));
    }

    private static class TagSpan extends ReplacementSpan {
        private final int mBackground;
        private final float mDensity;
        private final RectF mRect = new RectF();

        TagSpan(Context context) {
            Resources res = context.getResources();
            mBackground = ContextCompat.getColor(context, R.color.home_tag);
            mDensity = res.getDisplayMetrics().density;
        }

        @Override
        public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt fm) {
            if (fm != null) {
                paint.getFontMetricsInt(fm);
            }
            return Math.round(paint.measureText(text, start, end) + 8 * mDensity);
        }

        @Override
        public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, @NonNull Paint paint) {
            Paint.FontMetrics metrics = paint.getFontMetrics();
            int textColor = paint.getColor();

            mRect.set(x, y + metrics.ascent, x + paint.measureText(text, start, end) + 8 * mDensity, y + metrics.descent);
            paint.setColor(mBackground);
            canvas.drawRoundRect(mRect, 3 * mDensity, 3 * mDensity, paint);

            paint.setColor(textColor);
            canvas.drawText(text, start, end, x + 4 * mDensity, y, paint);
        }
    }
}
