package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import android.app.Activity;
import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.ObjectAdapter;
import androidx.leanback.widget.OnChildViewHolderSelectedListener;
import androidx.leanback.widget.VerticalGridView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.liskovsoft.mediaserviceinterfaces.oauth.Account;
import com.liskovsoft.sharedutils.helpers.Helpers;
import com.liskovsoft.sharedutils.helpers.KeyHelpers;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs.AccountSelectionPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.settings.AccountSettingsPresenter;
import com.liskovsoft.smartyoutubetv2.common.misc.MediaServiceManager;
import com.liskovsoft.smartyoutubetv2.common.misc.MediaServiceManager.AccountChangeListener;
import com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.common.prefs.common.DataChangeBase.OnDataChange;
import com.liskovsoft.smartyoutubetv2.common.utils.Utils;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.util.ViewUtil;

/**
 * FORK: root view of the headers fragment.<br/>
 * Closed: narrow strip of icons. Open: covers the content.<br/>
 * Account and search are above the list of sections, settings are below it.
 */
public class SidebarView extends LinearLayout implements AccountChangeListener, OnDataChange {
    public interface Host {
        ObjectAdapter getSections();

        /** @return -1 if the settings section is disabled */
        int getSettingsPosition();

        void selectSection(int position);

        void openSection(int position);

        void showSectionMenu(int position);
    }

    private final Runnable mRefresh = this::refresh;
    private final Runnable mUpdateAccount = this::updateAccount;
    private SidebarItemView mAccount;
    private SidebarItemView mSearch;
    private SidebarItemView mSettings;
    private VerticalGridView mList;
    private Host mHost;
    private boolean mIsOpen;

    public SidebarView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mAccount = findViewById(R.id.home_sidebar_account);
        mSearch = findViewById(R.id.home_sidebar_search);
        mSettings = findViewById(R.id.home_sidebar_settings);
        mList = findViewById(R.id.browse_headers);

        setupAccount();
        setupSearch();
        setupSettings();
    }

    private void setupAccount() {
        mAccount.setIconSize(R.dimen.home_sidebar_avatar_size);
        mAccount.setIcon(ContextCompat.getDrawable(getContext(), R.drawable.home_ic_account));
        mAccount.setLabel(getContext().getString(R.string.settings_accounts));
        mAccount.setOnClickListener(v -> {
            if (GeneralData.instance(getContext()).isOkButtonLongPressDisabled()) {
                AccountSettingsPresenter.instance(getContext()).show();
            } else {
                AccountSelectionPresenter.instance(getContext()).nextAccountOrDialog();
            }
        });
        mAccount.setOnLongClickListener(v -> {
            AccountSettingsPresenter.instance(getContext()).show();
            return true;
        });
    }

    private void setupSearch() {
        mSearch.setIcon(ContextCompat.getDrawable(getContext(), R.drawable.home_ic_search));
        mSearch.setLabel(getContext().getString(R.string.action_search));
        mSearch.setOnClickListener(v -> SearchPresenter.instance(getContext()).startSearch(null));
    }

    private void setupSettings() {
        mSettings.setIcon(ContextCompat.getDrawable(getContext(), R.drawable.home_ic_settings));
        mSettings.setLabel(getContext().getString(R.string.header_settings));
        // Behaves the same way as other sections do
        mSettings.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && !isSettingsSelected()) {
                mHost.selectSection(mHost.getSettingsPosition());
            }
        });
        mSettings.setOnClickListener(v -> mHost.openSection(mHost.getSettingsPosition()));
        mSettings.setOnLongClickListener(v -> {
            mHost.showSectionMenu(mHost.getSettingsPosition());
            return true;
        });
        mSettings.setOnKeyListener((v, keyCode, event) -> {
            if (KeyHelpers.isMenuKey(keyCode) && event.getAction() == KeyEvent.ACTION_DOWN) {
                mHost.showSectionMenu(mHost.getSettingsPosition());
            }
            return false;
        });
    }

    /**
     * Should be called after the fragment has finished the setup of the list
     */
    public void attach(Host host) {
        if (mHost != null) {
            return;
        }

        mHost = host;

        mList.addOnChildViewHolderSelectedListener(new OnChildViewHolderSelectedListener() {
            @Override
            public void onChildViewHolderSelected(RecyclerView parent, RecyclerView.ViewHolder child, int position, int subposition) {
                postRefresh();
            }
        });
        mList.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View view) {
                refreshItem(view);
            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View view) {
                // NOP
            }
        });
        host.getSections().registerObserver(new ObjectAdapter.DataObserver() {
            @Override
            public void onChanged() {
                postRefresh();
            }
        });

        refresh();
    }

    public void setOpen(boolean open) {
        mIsOpen = open;

        ViewGroup.LayoutParams params = getLayoutParams();
        params.width = getResources().getDimensionPixelSize(open ? R.dimen.home_sidebar_width : R.dimen.home_strip_width);
        setLayoutParams(params);

        // The strip looks like a part of the content
        int colorAttr = open ? R.attr.brandColor : R.attr.shelfBackground;
        setBackgroundColor(ContextCompat.getColor(getContext(), Helpers.getThemeAttr(getContext(), colorAttr)));

        refresh();
    }

    /**
     * @return the view that represents the current section
     */
    public View getFocusView() {
        return isSettingsSelected() && mSettings.getVisibility() == VISIBLE ? mSettings : mList;
    }

    /**
     * Called when the list can't handle the direction by itself
     * @return null if the focus should be moved out of the sidebar
     */
    public View moveFocus(View focused, int direction) {
        if (!hasFocus() || (direction != FOCUS_UP && direction != FOCUS_DOWN)) {
            return null;
        }

        boolean isUp = direction == FOCUS_UP;
        View next = null;

        if (mList.hasFocus()) {
            next = isUp ? firstVisible(mSearch, mAccount) : firstVisible(mSettings);
        } else if (focused == mAccount) {
            next = isUp ? null : mSearch.getVisibility() == VISIBLE ? mSearch : focusList(true);
        } else if (focused == mSearch) {
            next = isUp ? firstVisible(mAccount) : focusList(true);
        } else if (focused == mSettings) {
            next = isUp ? focusList(false) : null;
        }

        return next != null ? next : focused;
    }

    /**
     * @return true if there is nothing to focus further in the list
     */
    boolean isListEdge(int direction) {
        if (mHost == null) {
            return false;
        }

        int position = mList.getSelectedPosition();

        return (direction == FOCUS_UP && position <= getFirstListPosition())
                || (direction == FOCUS_DOWN && position >= getLastListPosition());
    }

    private int getFirstListPosition() {
        // Settings aren't focusable inside the list
        return mHost.getSettingsPosition() == 0 ? 1 : 0;
    }

    int getLastListPosition() {
        if (mHost == null) {
            return -1;
        }

        int last = mHost.getSections().size() - 1;

        return mHost.getSettingsPosition() == last ? last - 1 : last;
    }

    private View focusList(boolean isFirst) {
        int position = isFirst ? getFirstListPosition() : getLastListPosition();

        if (position < 0 || position >= mHost.getSections().size()) {
            return null;
        }

        mList.setSelectedPosition(position);

        return mList;
    }

    private static View firstVisible(View... views) {
        for (View view : views) {
            if (view.getVisibility() == VISIBLE) {
                return view;
            }
        }

        return null;
    }

    private boolean isSettingsSelected() {
        return mHost != null && mHost.getSettingsPosition() != -1 && mList.getSelectedPosition() == mHost.getSettingsPosition();
    }

    /**
     * It's not allowed to change views while the list is computing its layout
     */
    private void postRefresh() {
        removeCallbacks(mRefresh);
        post(mRefresh);
    }

    private void refresh() {
        if (mHost == null) {
            return;
        }

        MainUIData data = MainUIData.instance(getContext());

        ViewUtil.enableView(mAccount, data.isTopButtonEnabled(MainUIData.TOP_BUTTON_BROWSE_ACCOUNTS));
        ViewUtil.enableView(mSearch, data.isTopButtonEnabled(MainUIData.TOP_BUTTON_SEARCH));
        ViewUtil.enableView(mSettings, mHost.getSettingsPosition() != -1);

        mAccount.setState(mIsOpen, false);
        mSearch.setState(mIsOpen, false);
        mSettings.setState(mIsOpen, isSettingsSelected());

        for (int i = 0; i < mList.getChildCount(); i++) {
            refreshItem(mList.getChildAt(i));
        }
    }

    private void refreshItem(View wrapper) {
        View item = wrapper instanceof ViewGroup ? ((ViewGroup) wrapper).getChildAt(0) : null;

        if (item instanceof SidebarItemView) {
            ((SidebarItemView) item).setState(mIsOpen, mList.getChildAdapterPosition(wrapper) == mList.getSelectedPosition());
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();

        MediaServiceManager.instance().addAccountListener(this);
        MainUIData.instance(getContext()).setOnChange(this);
        postDelayed(mUpdateAccount, 1_000); // the avatar url isn't available right after the start
    }

    @Override
    protected void onDetachedFromWindow() {
        MediaServiceManager.instance().removeAccountListener(this);
        MainUIData.instance(getContext()).removeOnChange(this);
        removeCallbacks(mUpdateAccount);
        removeCallbacks(mRefresh);

        super.onDetachedFromWindow();
    }

    @Override
    public void onAccountChanged(Account account) {
        post(mUpdateAccount);
    }

    @Override
    public void onDataChange() {
        postRefresh();
    }

    private void updateAccount() {
        Context context = getContext();

        if (context instanceof Activity && !Utils.checkActivity((Activity) context)) {
            return;
        }

        Account account = MediaServiceManager.instance().getSelectedAccount();
        String name = account == null ? null : account.getName() != null ? account.getName() : account.getEmail();

        mAccount.setLabel(name != null ? name : context.getString(R.string.settings_accounts));

        if (account != null && account.getAvatarImageUrl() != null) {
            mAccount.setTinted(false);
            Glide.with(context)
                    .load(account.getAvatarImageUrl())
                    .apply(ViewUtil.glideOptions().error(R.drawable.home_ic_account))
                    .circleCrop()
                    .into(mAccount.getIconView());
        } else {
            Glide.with(context).clear(mAccount.getIconView());
            mAccount.setTinted(true);
            mAccount.setIcon(ContextCompat.getDrawable(context, R.drawable.home_ic_account));
        }
    }
}
