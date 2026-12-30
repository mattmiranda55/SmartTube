package com.liskovsoft.smartyoutubetv2.tv.ui.home;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * FORK: outline icons of the sidebar
 */
final class SidebarIcons {
    private SidebarIcons() {
    }

    /**
     * @return the original icon if there is no outline one, e.g. when a new section has been added
     */
    static int get(long sectionId, int originalResId) {
        switch ((int) sectionId) {
            case MediaGroup.TYPE_HOME:
                return R.drawable.home_ic_home;
            case MediaGroup.TYPE_SHORTS:
                return R.drawable.home_ic_shorts;
            case MediaGroup.TYPE_TRENDING:
                return R.drawable.home_ic_trending;
            case MediaGroup.TYPE_KIDS_HOME:
                return R.drawable.home_ic_kids;
            case MediaGroup.TYPE_SPORTS:
                return R.drawable.home_ic_sports;
            case MediaGroup.TYPE_LIVE:
                return R.drawable.home_ic_live;
            case MediaGroup.TYPE_MY_VIDEOS:
                return R.drawable.home_ic_my_videos;
            case MediaGroup.TYPE_GAMING:
                return R.drawable.home_ic_gaming;
            case MediaGroup.TYPE_NEWS:
                return R.drawable.home_ic_news;
            case MediaGroup.TYPE_MUSIC:
                return R.drawable.home_ic_music;
            case MediaGroup.TYPE_CHANNEL_UPLOADS:
                return R.drawable.home_ic_channels;
            case MediaGroup.TYPE_SUBSCRIPTIONS:
                return R.drawable.home_ic_subscriptions;
            case MediaGroup.TYPE_HISTORY:
                return R.drawable.home_ic_history;
            case MediaGroup.TYPE_BLOCKED_CHANNELS:
                return R.drawable.home_ic_blocked;
            case MediaGroup.TYPE_USER_PLAYLISTS:
                return R.drawable.home_ic_playlists;
            case MediaGroup.TYPE_NOTIFICATIONS:
                return R.drawable.home_ic_notifications;
            case MediaGroup.TYPE_PLAYBACK_QUEUE:
                return R.drawable.home_ic_queue;
            case MediaGroup.TYPE_SETTINGS:
                return R.drawable.home_ic_settings;
            default:
                return originalResId;
        }
    }
}
