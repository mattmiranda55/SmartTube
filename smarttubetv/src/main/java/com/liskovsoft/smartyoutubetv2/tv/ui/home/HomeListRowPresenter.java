package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import androidx.leanback.widget.FocusHighlight;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.RowHeaderPresenter;

import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

/**
 * FORK: cards draw the corners and the focus by themselves. No need for the shadow and the zoom.
 */
public class HomeListRowPresenter extends ListRowPresenter {
    public HomeListRowPresenter() {
        super(FocusHighlight.ZOOM_FACTOR_NONE, ViewUtil.FOCUS_DIMMER_ENABLED);
        setSelectEffectEnabled(ViewUtil.ROW_SELECT_EFFECT_ENABLED);
        setShadowEnabled(false);
        enableChildRoundedCorners(false);
        setHeaderPresenter(new RowHeaderPresenter() {
            @Override
            protected void onSelectLevelChanged(ViewHolder holder) {
                // NOP. Don't dim titles of the rows.
            }
        });
    }
}
