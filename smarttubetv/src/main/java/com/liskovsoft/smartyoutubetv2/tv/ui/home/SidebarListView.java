package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewParent;

import androidx.leanback.widget.VerticalGridView;

/**
 * FORK: list of sections. Items fade out near the edges, when there is something to scroll to.
 */
public class SidebarListView extends VerticalGridView {
    public SidebarListView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * The list thinks that it can be scrolled further because the settings item is hidden. See SidebarItemPresenter.
     */
    @Override
    public View focusSearch(View focused, int direction) {
        ViewParent parent = getParent();

        if (parent instanceof SidebarView && ((SidebarView) parent).isListEdge(direction)) {
            return parent.focusSearch(focused, direction);
        }

        return super.focusSearch(focused, direction);
    }

    @Override
    protected float getTopFadingEdgeStrength() {
        if (getChildCount() == 0) {
            return 0;
        }

        View first = getChildAt(0);

        return getChildAdapterPosition(first) > 0 ? 1 : toStrength(getPaddingTop() - first.getTop());
    }

    @Override
    protected float getBottomFadingEdgeStrength() {
        if (getChildCount() == 0 || !(getParent() instanceof SidebarView)) {
            return 0;
        }

        View last = getChildAt(getChildCount() - 1);
        boolean isLast = getChildAdapterPosition(last) >= ((SidebarView) getParent()).getLastListPosition();

        return isLast ? toStrength(last.getBottom() - (getHeight() - getPaddingBottom())) : 1;
    }

    private float toStrength(int hiddenPx) {
        return Math.max(0, Math.min(1, hiddenPx / (float) Math.max(1, getVerticalFadingEdgeLength())));
    }
}
