package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.VerticalGridPresenter;

import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

/**
 * FORK: cards draw the corners and the focus by themselves. No need for the shadow and the zoom.
 */
public class HomeGridPresenter extends VerticalGridPresenter {
    public HomeGridPresenter() {
        super(FocusHighlight.ZOOM_FACTOR_NONE, ViewUtil.FOCUS_DIMMER_ENABLED);
        setShadowEnabled(false);
        enableChildRoundedCorners(false);
    }
}
