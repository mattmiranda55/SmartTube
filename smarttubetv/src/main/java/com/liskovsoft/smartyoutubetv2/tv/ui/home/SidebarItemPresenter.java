package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.content.Context;
import android.view.ViewGroup;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowHeaderPresenter;

import com.bumptech.glide.Glide;
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

/**
 * FORK: replaces IconHeaderItemPresenter
 */
public class SidebarItemPresenter extends RowHeaderPresenter {
    private final int mResId;
    private final String mIconUrl;

    public SidebarItemPresenter(int resId, String iconUrl) {
        mResId = resId;
        mIconUrl = iconUrl;
    }

    @Override
    public Presenter.ViewHolder onCreateViewHolder(ViewGroup parent) {
        SidebarItemView view = new SidebarItemView(parent.getContext());
        view.setLayoutParams(new ViewGroup.LayoutParams(
                parent.getResources().getDimensionPixelSize(R.dimen.home_sidebar_width),
                parent.getResources().getDimensionPixelSize(R.dimen.home_sidebar_item_height)));

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        SidebarItemView view = (SidebarItemView) viewHolder.view;
        Context context = view.getContext();
        HeaderItem header = ((Row) item).getHeaderItem();

        // Settings are pinned to the bottom. See SidebarView.
        boolean isPinned = header.getId() == MediaGroup.TYPE_SETTINGS;
        ViewGroup.LayoutParams params = view.getLayoutParams();
        params.height = isPinned ? 0 : context.getResources().getDimensionPixelSize(R.dimen.home_sidebar_item_height);
        view.setLayoutParams(params);
        view.setFocusable(!isPinned);

        view.setLabel(header.getName());

        if (mIconUrl != null) {
            view.setTinted(false);
            Glide.with(context)
                    .load(mIconUrl)
                    .apply(ViewUtil.glideOptions().error(R.drawable.home_ic_account))
                    .circleCrop()
                    .into(view.getIconView());
        } else {
            int resId = SidebarIcons.get(header.getId(), mResId);
            view.setTinted(true);
            view.setIcon(ContextCompat.getDrawable(context, resId > 0 ? resId : R.drawable.home_ic_playlists));
        }
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        // NOP. The base class expects its own layout.
    }

    @Override
    protected void onSelectLevelChanged(ViewHolder holder) {
        // NOP. The view changes its colors by itself.
    }
}
