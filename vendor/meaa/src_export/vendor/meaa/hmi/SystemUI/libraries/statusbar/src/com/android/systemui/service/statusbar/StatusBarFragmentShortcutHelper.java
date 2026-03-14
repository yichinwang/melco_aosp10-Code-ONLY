/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar;

import static com.android.systemui.service.statusbar.meaastatusbarservice.StatusBarShortcutsController.FAVORITE_SHORTCUTS_MAX;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.RemoteException;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.model.EmptyStatusBarShortcut;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.notification.NotificationsStateIconController;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.ShortcutAppearanceBinder;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.view.StatusBarItemDragShadow;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by sergii.muzychuk@globallogic.com on 25.05.21.
 */
public class StatusBarFragmentShortcutHelper {

    private static final String TAG = StatusBarFragmentShortcutHelper.class.getSimpleName();
    public static final int UNDEFINED = -1;
    private static final int CLICK_DELAY = 800;

    private final List<ImageView> mShortcutImageViewList = new ArrayList<>();
    private final List<ImageView> mShortcutBackgroundImageViewList = new ArrayList<>();
    private final List<FrameLayout> mShortcutViewList = new ArrayList<>();
    protected final List<StatusBarShortcut> mStatusBarShortcuts = new ArrayList<>();
    private Context mContext;
    private LinearLayout mShortcutsArea;
    private String[] mFavoriteShortcutIds;
    private OnShortcutClickListener mOnShortcutClickListener;
    private OnShortcutLongClickListener mOnShortcutLongClickListener;
    private ShortcutAppearanceBinder mShortcutBinder;
    private boolean mInEditMode;
    private boolean mIsCarInMotion;
    private String mTopPackage = "";
    private String mTopActivity = "";
    private IMeaaStatusBarService mIMeaaStatusBarService;
    private View.OnDragListener mOnDragListener;
    private String mCompassUniqueId;
    private long mClickMemory = 0;
    private int mClickId = -1;

    public void init(@NonNull Context context) {
        GLog.d(TAG, "init" + context);
        if (context.equals(mContext)) {
            updateViewsResources();
            return;
        }
        mContext = context;
        mCompassUniqueId = mContext.getResources().getString(R.string.meaa_statusbar_shortcut_compass);
        createNewShortcutViews(FAVORITE_SHORTCUTS_MAX);
        mShortcutBinder = new ShortcutAppearanceBinder();
    }

    private void updateViewsResources() {
        GLog.d(TAG, "updateViewsResources()");
        mShortcutViewList.forEach(shortcut -> shortcut.setBackground(
                mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.status_bar_bt_bg, mContext.getTheme())));
    }

    public void setShortcutsArea(LinearLayout shortcutsArea) {
        GLog.d(TAG, "setShortcutsArea: ");
        mShortcutsArea = shortcutsArea;
        if (mShortcutsArea != null) {
            for (FrameLayout shortcutView : mShortcutViewList) {
                mShortcutsArea.addView(shortcutView);
            }
        }
    }

    private void createNewShortcutViews(int viewsCount) {
        GLog.w(TAG, "createNewShortcutViews: viewsCount" + viewsCount);
        if (mShortcutsArea == null) {
            GLog.w(TAG, "mShortcutsArea == null");
            return;
        }
        mShortcutImageViewList.clear();
        mShortcutBackgroundImageViewList.clear();
        mShortcutViewList.clear();
        mShortcutsArea.removeAllViews();
        final Context context = mContext;
        final int itemWidth =
                context.getResources().getDimensionPixelSize(R.dimen.status_bar_shortcut_width);
        final int itemHeight =
                context.getResources().getDimensionPixelSize(R.dimen.status_bar_shortcut_height);
        final int itemMarginStart =
                context.getResources().getDimensionPixelSize(R.dimen.status_bar_shortcut_margin_horizontal);
        final int itemMarginEnd =
                context.getResources().getDimensionPixelSize(R.dimen.status_bar_shortcut_margin_horizontal);
        final int shortcutImageSize = context.getResources()
                .getDimensionPixelSize(R.dimen.favorite_item_image_size);
        for (int i = 0; i < viewsCount; i++) {
            final FrameLayout shortcutView = new FrameLayout(context);
            final FrameLayout.LayoutParams shortcutViewLp =
                    new FrameLayout.LayoutParams(itemWidth, itemHeight);
            shortcutViewLp.gravity = Gravity.CENTER_VERTICAL;
            if (i == 0) {
                shortcutViewLp.setMargins(0, 0, itemMarginEnd, 0);
            } else if (i == viewsCount - 1) {
                shortcutViewLp.setMargins(itemMarginStart, 0, 0, 0);
            } else {
                shortcutViewLp.setMargins(itemMarginStart, 0, itemMarginEnd, 0);
            }
            shortcutView.setLayoutParams(shortcutViewLp);
            shortcutView.setBackgroundResource(hmi.common.resources.R.drawable.status_bar_bt_bg);
            shortcutView.setTag(i);
            shortcutView.setOnLongClickListener(view -> {
                if (mInEditMode && !mIsCarInMotion && mFavoriteShortcutIds != null) {
                    String shortcutId = mFavoriteShortcutIds[(int) view.getTag()];
                    final StatusBarShortcut shortcut = findItemById(shortcutId);
                    if (shortcut != null &&
                            !(shortcut instanceof EmptyStatusBarShortcut)) {
                        ImageView shortcutIcon = new ImageView(mContext);
                        GLog.d(TAG, "createNewShortcutViews(): " + shortcut);
                        mShortcutBinder.setFavoriteShortcutIcon(mContext, shortcutIcon, shortcut);
                        final StatusBarItemDragShadow shadow = new StatusBarItemDragShadow(
                                view, shortcutIcon.getDrawable());
                        if (mOnShortcutLongClickListener != null) {
                            mOnShortcutLongClickListener.onLongClick(view, shortcut, shadow);
                        }
                    }
                }
                return true;
            });
            shortcutView.setOnClickListener(v -> {
                if (mFavoriteShortcutIds == null || mOnShortcutClickListener == null) {
                    GLog.d(TAG, "Shortcut click rejected, mShortcutsArea == null");
                    return;
                }
                if ((SystemClock.elapsedRealtime() - mClickMemory) < CLICK_DELAY
                        && (int) v.getTag() == mClickId) {
                    GLog.d(TAG, "Shortcut click was skipped to prevent double click");
                    return;
                }
                mClickMemory = SystemClock.elapsedRealtime();
                mClickId = (int) v.getTag();
                String shortcutId = mFavoriteShortcutIds[(int) v.getTag()];
                final StatusBarShortcut shortcut = findItemById(shortcutId);
                if (shortcut != null && shortcut.isClickable()) {
                    IMeaaStatusBarService meaaStatusBarService = getMeaaStatusBarService();
                    if (meaaStatusBarService != null) {
                        try {
                            meaaStatusBarService.onShortcutClicked(shortcut);
                        } catch (RemoteException e) {
                            GLog.w(TAG, "onShortcutClicked() failed");
                        }
                    }
                }
                if (mOnShortcutClickListener != null) {
                    mOnShortcutClickListener.onClick(shortcut);
                }
            });
            shortcutView.setOnDragListener((v, event) -> {
                if (mOnDragListener != null) {
                    return mOnDragListener.onDrag(v, event);
                } else {
                    return false;
                }
            });

            ImageView shortcutBackgroundImageView = new ImageView(mContext);
            final FrameLayout.LayoutParams shortcutBackgroundImageViewLp =
                    new FrameLayout.LayoutParams(itemWidth, itemHeight);
            shortcutBackgroundImageViewLp.gravity = Gravity.CENTER;
            shortcutBackgroundImageView.setLayoutParams(shortcutBackgroundImageViewLp);
            shortcutBackgroundImageView.setBackground(null);
            shortcutBackgroundImageView.setOnTouchListener((v, event) -> shortcutView.onTouchEvent(event));
            shortcutView.addView(shortcutBackgroundImageView);

            ImageView shortcutImageView = new ImageView(mContext);
            final FrameLayout.LayoutParams shortcutImageViewLp =
                    new FrameLayout.LayoutParams(shortcutImageSize, shortcutImageSize);
            shortcutImageViewLp.gravity = Gravity.CENTER;
            shortcutImageView.setLayoutParams(shortcutImageViewLp);
            shortcutImageView.setBackground(null);
            shortcutImageView.setOnTouchListener((v, event) -> shortcutView.onTouchEvent(event));
            shortcutView.addView(shortcutImageView);

            mShortcutImageViewList.add(shortcutImageView);
            mShortcutBackgroundImageViewList.add(shortcutBackgroundImageView);
            mShortcutViewList.add(shortcutView);
            mShortcutsArea.addView(shortcutView);
        }
    }

    private IMeaaStatusBarService getMeaaStatusBarService() {
        return mIMeaaStatusBarService;
    }

    public void setIMeaaStatusBarService(IMeaaStatusBarService IMeaaStatusBarService) {
        mIMeaaStatusBarService = IMeaaStatusBarService;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void updateFavoriteShortcutsViews() {
        if (mFavoriteShortcutIds == null) {
            GLog.w(TAG, "mFavoriteShortcutIds == null");
            return;
        }
        for (int i = 0; i < mFavoriteShortcutIds.length; i++) {
            final ImageView shortcutView = mShortcutImageViewList.get(i);
            View itemContainer = mShortcutViewList.get(i);
            StatusBarShortcut shortcut;
            if (mFavoriteShortcutIds[i] == null) {
                shortcut = new EmptyStatusBarShortcut();
                GLog.d(TAG, "updateFavoriteShortcutsViews(): new EmptyStatusBarShortcut(): " + shortcut);
                itemContainer.setSoundEffectsEnabled(false);
            } else {
                shortcut = findItemById(mFavoriteShortcutIds[i]);
                GLog.d(TAG, "updateFavoriteShortcutsViews(): findItemById()" + shortcut);
                if (shortcut != null) {
                    itemContainer.setSoundEffectsEnabled(shortcut.isEnabled() && !shortcut.isDisabledByAppManager());
                }
            }
            if (shortcut == null) {
                GLog.w(TAG, "shortcut == null");
                return;
            }
            if (!Utils.isShortcutIconSupportRoundTransformation(shortcut.getUniqueId())) {
                GLog.d(TAG, "disable circular transformation for shortcut icon uniqueId = " + shortcut.getUniqueId());
            }
            itemContainer.setSelected(isShortcutSelected(shortcut));
            if (shortcut.getFavoriteIcon() != null) {
                ImageView shortcutIcon = new ImageView(mContext);
                GLog.d(TAG, "updateFavoriteShortcutsViews(): " + shortcut);
                mShortcutBinder.setFavoriteShortcutIcon(mContext, shortcutIcon, shortcut);
                /* force getting drawable with needed state, due to CircleImageView doesn't handle
                states of drawable correctly*/
                Drawable drawable = shortcut.isEnabled() ?
                        Utils.getEnabledDrawable(shortcutIcon.getDrawable()) :
                        Utils.getDisabledDrawable(shortcutIcon.getDrawable());
                shortcutView.setImageDrawable(drawable);
            } else {
                shortcutView.setImageDrawable(null);
            }
            shortcutView.setClickable(shortcut.isClickable());
            GLog.d(TAG, "end, updateFavoriteShortcutsViews(): " + shortcut);
        }
    }

    private boolean isShortcutSelected(StatusBarShortcut shortcut) {
        GLog.d(TAG, "isShortcutSelected(): " + shortcut.getUniqueId()
                + " Current package" + mTopPackage);
        final String notificationTargetShortcutId = mContext.getResources()
                .getString(R.string.meaa_statusbar_shortcut_notification);
        if (notificationTargetShortcutId.equals(shortcut.getUniqueId())) {
            String notificationActivityName = mContext
                    .getString(R.string.notification_hmi_activity_name);
            return mTopActivity.equals(notificationActivityName);
        }
        return false;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    void setFavorites(String[] newArray) {
        GLog.w(TAG, "setFavorites: old " + Arrays.toString(mFavoriteShortcutIds) + " new "
                + Arrays.toString(newArray));
        if (!Arrays.equals(mFavoriteShortcutIds, newArray)) {
            mFavoriteShortcutIds = newArray;
            if (newArray != null && newArray.length != mShortcutImageViewList.size()) {
                createNewShortcutViews(newArray.length);
            }
        }
        updateNotificationIcon(false);
        updateFavoriteShortcutsViews();
    }

    public void updateNotificationIcon(boolean updateView) {
        GLog.d(TAG, "updateNotificationShortcutIcon(): updateView = " + updateView);
        Drawable notificationIconDrawable = NotificationsStateIconController
                .getInstance().getCurrentDrawable();
        updateNotificationIcon(notificationIconDrawable, updateView);
    }

    public void updateNotificationIcon(Drawable drawable) {
        updateNotificationIcon(drawable, true);
    }

    private void updateNotificationIcon(Drawable drawable, boolean updateView) {
        if (mFavoriteShortcutIds == null) {
            return;
        }
        final String targetShortcutId = mContext.getResources()
                .getString(R.string.meaa_statusbar_shortcut_notification);
        final int shortcutImageSize = mContext.getResources()
                .getDimensionPixelSize(R.dimen.expanded_item_image_size);
        for (String favoriteShortcutId : mFavoriteShortcutIds) {
            final StatusBarShortcut shortcut = findItemById(favoriteShortcutId);
            if (shortcut != null && targetShortcutId.equals(shortcut.getUniqueId())) {
                Bitmap notificationShortcutBitmap = GraphicUtils.createBitmapFromDrawable(
                        drawable, shortcutImageSize, shortcutImageSize);
                shortcut.setFavoriteIcon(Icon.createWithBitmap(notificationShortcutBitmap));
                if (updateView) {
                    updateFavoriteShortcutsViews();
                }
                return;
            }
        }
    }

    public void updateIconSelectedState(String packageName, String activityName) {
        if (mTopPackage.equals(packageName) && mTopActivity.equals(activityName)) {
            return;
        }
        mTopPackage = packageName;
        mTopActivity = activityName;
        if (mFavoriteShortcutIds == null || mContext == null) {
            return;
        }

        for (int i = 0; i < mFavoriteShortcutIds.length; i++) {
            final StatusBarShortcut shortcut = findItemById(mFavoriteShortcutIds[i]);
            if (shortcut != null) {
                mShortcutsArea.findViewWithTag(i).setSelected(isShortcutSelected(shortcut));
            }
        }
    }

    public void setBackground(Drawable drawable) {
        for (ImageView shortcutView : mShortcutBackgroundImageViewList) {
            shortcutView.setBackground(drawable);
        }
    }

    void setShortcutViewSize(int width, int height) {
        mShortcutViewList.forEach(v -> {
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) v.getLayoutParams();
            layoutParams.width = width;
            layoutParams.height = height;
            v.setPadding(0, 0, 0, 0);
            v.setLayoutParams(layoutParams);
        });
        mShortcutBackgroundImageViewList.forEach(v -> {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) v.getLayoutParams();
            layoutParams.width = width;
            layoutParams.height = height;
            v.setLayoutParams(layoutParams);
        });
    }

    public int getFavoriteIndex(String uniqueId) {
        int result = UNDEFINED;
        if (mFavoriteShortcutIds != null) {
            for (int i = 0; i < mFavoriteShortcutIds.length; i++) {
                if (mFavoriteShortcutIds[i] != null && mFavoriteShortcutIds[i].equals(uniqueId)) {
                    result = i;
                    break;
                }
            }
        }
        return result;
    }

    public void setOnShortcutClickListener(OnShortcutClickListener onShortcutClickListener) {
        mOnShortcutClickListener = onShortcutClickListener;
    }

    StatusBarShortcut findItemById(String id) {
        if (id == null) {
            return null;
        }
        for (StatusBarShortcut statusBarShortcut : mStatusBarShortcuts) {
            if (id.equals(statusBarShortcut.getUniqueId())) {
                return statusBarShortcut;
            }
        }
        return null;
    }

    public void tearDown() {
        mOnShortcutClickListener = null;
        mOnShortcutLongClickListener = null;
        mOnDragListener = null;
        if (mShortcutsArea != null) {
            mShortcutsArea.removeAllViews();
            mShortcutsArea = null;
        }
        mIMeaaStatusBarService = null;
        setBackground(null);
    }

    public void setInEditMode(boolean inEditMode) {
        mInEditMode = inEditMode;
    }

    public void setCarInMotion(boolean carInMotion) {
        mIsCarInMotion = carInMotion;
    }

    void onUpdateFavorite(int pos, String id) {
        GLog.d(TAG, "pos: " + pos + " id " + id);
        IMeaaStatusBarService meaaStatusBarService = getMeaaStatusBarService();
        if (meaaStatusBarService != null) {
            try {
                meaaStatusBarService.onShortcutFavorited(pos, findItemById(id));
            } catch (RemoteException e) {
                GLog.w(TAG, "onShortcutFavorited() failed");
            }
        } else {
            GLog.w(TAG, "meaaStatusBarService == null");
        }
    }

    void onShortcutUnFavorited(StatusBarShortcut s) {
        IMeaaStatusBarService meaaStatusBarService = getMeaaStatusBarService();
        if (meaaStatusBarService != null) {
            try {
                meaaStatusBarService.onShortcutUnFavorited(s);
            } catch (RemoteException e) {
                GLog.w(TAG, "onShortcutUnFavorited() failed");
            }
        } else {
            GLog.w(TAG, "mMeaaStatusBarService == null");
        }
    }

    public void setOnShortcutLongClickListener(OnShortcutLongClickListener onShortcutLongClickListener) {
        mOnShortcutLongClickListener = onShortcutLongClickListener;
    }

    public void setDragListener(View.OnDragListener onDragListener) {
        mOnDragListener = onDragListener;
    }

    public boolean hideIconOf(View shortcutView) {
        if (shortcutView != null && shortcutView.getTag() != null) {
            ImageView shortcutIcon = mShortcutImageViewList.get((int) shortcutView.getTag());
            if (shortcutIcon != null) {
                shortcutIcon.setAlpha(0.0f);
                return true;
            }
        }
        return false;
    }

    public boolean showIconOf(View shortcutView) {
        if (shortcutView != null && shortcutView.getTag() != null) {
            ImageView shortcutIcon = mShortcutImageViewList.get((int) shortcutView.getTag());
            if (shortcutIcon != null) {
                shortcutIcon.setAlpha(1.0f);
                return true;
            }
        }
        return false;
    }

    final void changeCompassVisibility(boolean compassVisibility) {
        GLog.d(TAG, "changeCompassVisibility, value=" + compassVisibility
                + ", array=" + mFavoriteShortcutIds);
        final int size = mFavoriteShortcutIds != null ? mFavoriteShortcutIds.length : 0;
        if (size > 0) {
            for (int i = 0; i < mFavoriteShortcutIds.length; i++) {
                StatusBarShortcut statusBarShortcut = findItemById(mFavoriteShortcutIds[i]);
                if (statusBarShortcut != null &&
                        mCompassUniqueId.equals(statusBarShortcut.getUniqueId())) {
                    View itemContainer = mShortcutViewList.get(i);
                    itemContainer.setVisibility(compassVisibility ? View.VISIBLE : View.INVISIBLE);
                    break;
                }
            }
        }
    }

    interface OnShortcutClickListener {
        void onClick(StatusBarShortcut shortcut);
    }

    interface OnShortcutLongClickListener {
        void onLongClick(View view, StatusBarShortcut shortcut, StatusBarItemDragShadow shadow);
    }

}
