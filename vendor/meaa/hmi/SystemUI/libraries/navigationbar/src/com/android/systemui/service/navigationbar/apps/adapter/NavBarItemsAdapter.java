/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.adapter;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.ServiceConnection;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.os.UserHandle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RemoteViews;
import android.widget.TextView;

import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.apps.listener.AppClickListener;
import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.android.systemui.service.navigationbar.utils.LockOtaApplications;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.navigationbar.view.animation.IconTitleAnimation;
import com.android.systemui.service.navigationbar.view.animation.NavBarItemTitleAnimation;
import com.android.systemui.service.statusbar.Starter;
import com.android.systemui.service.statusbar.hvac.HvacDialogHelper;
import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.IShortcutsCallbacks;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.util.leak.LeakDetector;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.model.DisabledAppModel;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

import static com.android.systemui.service.navigationbar.apps.model.NavBarItem.UNDEFINED_COLOR;
import static com.android.systemui.service.statusbar.StatusBar.Constants;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_CLASS_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_MODE_CALLED_KEY;
import static com.android.systemui.service.statusbar.StatusBar.Constants.ANTI_THEFT_PACKAGE_NAME;
import static com.android.systemui.service.statusbar.StatusBar.Constants.PACKAGE_PROJECTION;
import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.PACKAGE_APP_DRAWER;
import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.PACKAGE_ASSIST;
import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.PACKAGE_SOS;
import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.SECOND_PARTY_APPS;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_APPS;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_COMFORT;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_HOME;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_MEDIA;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_PHONE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.ITEM_VEHICLE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.TOP_TASK_CHANGED_ACTION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.MENU_BAR_APPLICATION_CHANGED_BY_USER_ACTION;
import static com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport.EXTRA_ACTIVE_MENU_BAR_APPLICATION_PACKAGE;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_EXPANDED_BAR_ACTION;

/**
 * Created by Artur Menchenko (amenchenko@globallogic.com) on 05.06.18.
 */
public class NavBarItemsAdapter extends RecyclerView.Adapter<NavBarItemsAdapter.ViewHolder>
        implements OnItemViewClickListener {
    private static final String LOG_TAG = NavBarItemsAdapter.class.getSimpleName();
    private static final String SELECTION_CHANGED_MARKER = "SelectionChanged";
    private static final String SHOW_TITLE_CHANGED_MARKER = "ShowTitleChanged";
    private static final String SHOW_ON_DRAG_FINISHED = "showOnDragFinish";
    private static final String SHOW_ON_DRAG_STARTED = "showOnDragStart";
    private static final String ARABIC_LANGUAGE_CODE = "ar";

    public static final String HU_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.HU_FOTA_DISABLED_ITEM_CLICK";
    public static final String ROV_FOTA_ACTION
            = "com.mitsubishielectric.ahu.app.systemui.ROV_FOTA_DISABLED_ITEM_CLICK";
    public static final String EMERGENCY_APP_PACKAGE = "com.fca.uconnect.sos";

    private static final int UNDEFINED = -1;
    private static final int SWAPPED = 0;

    private static final float NEW_POSITION_ALPHA = 0.5f;
    private static final float DEFAULT_ALPHA = 1.0f;

    public static final List<String> NOT_ANTI_THIEF_LIST = Arrays.asList(ITEM_APPS, ITEM_COMFORT,
            ITEM_VEHICLE);
    private final Context mContext;
    private final List<NavBarItem> mApps = new ArrayList<>();
    private final List<NavBarItem> mAppsCopyOriginalOrder = new ArrayList<>();
    private final boolean mIsHorizontalNavigationBar;
    private AppClickListener mAppClickListener;

    private String mCurrentSelectedId = null;

    private boolean mShowAllTitles;

    private String mTopPackageName = "";

    private int mStartDragPosition = UNDEFINED;
    private int mNewPosition = UNDEFINED;

    private IMeaaStatusBarService mMeaaStatusBarService;
    private ServiceConnection mStatusBarServiceConnection;
    private final SubscribeAppManagerHelper mSubscribeAppManagerHelper =
            SubscribeAppManagerHelper.getInstance();
    private SubscribeAppManagerHelper.DisabledByAppManagerListener mDisabledByAppManagerListener;
    private final Set<String> mAppsAvailableByAppManager = Collections.synchronizedSet(new HashSet<>());

    private Handler mUiHandler = new Handler();

    // if true - then stop monitoring the current application
    private boolean mStopHighlightActiveApps = false;
    private int mItemsOrder = UNDEFINED;
    private int mItemWidth;
    private int mItemHeight;
    private final HvacDialogHelper mHvacDialogHelper;
    private BroadcastReceiver mPackageReceiver;
    private LockOtaApplications mLockOtaApps;
    private boolean mIsAntiTheftOn;

    // WA used to temporarily keep forcefully set highlighted app.
    // mIsApplicationActive == false means force app highlight method was called but
    // highlight was not yet set
    private String mTempSelectedId = null;
    private boolean mIsApplicationActive = true;

    public NavBarItemsAdapter(Context context, boolean isHorizontalNavigationBar) {
        mContext = context;
        mIsHorizontalNavigationBar = isHorizontalNavigationBar;
        mShowAllTitles = false;

        mHvacDialogHelper = SysUiServiceProvider.getComponent(mContext, HvacDialogHelper.class);
        mLockOtaApps = new LockOtaApplications(mContext, this);
        subscribeTopPackageChanged();
        subscribeMeaaStatusBarService();
        mDisabledByAppManagerListener = new SubscribeAppManagerHelper.DisabledByAppManagerListener() {
            @Override
            public void onSecondPartyAppStatusChanged(DisabledAppModel disabledAppModel,
                                                      boolean shouldChangeAvailability) {
                updateAppAvailability(disabledAppModel.getPackageName(),
                        disabledAppModel.isAvailable());
            }

            @Override
            public void onAvailableAppsChanged(Set<String> appsAvailableByAppManager) {
                synchronized (mAppsAvailableByAppManager) {
                    mAppsAvailableByAppManager.clear();
                    mAppsAvailableByAppManager.addAll(appsAvailableByAppManager);
                }
            }
        };
        SubscribeAppManagerHelper.getInstance()
                .subscribeOnDisabledByAppManagerListener(mDisabledByAppManagerListener);
        String logString = String.format(Locale.US, "NavBarItemsAdapter(%s, %b); " +
                        "mHvacDialogHelper = %s; this = %s",
                context, isHorizontalNavigationBar, mHvacDialogHelper, this);
        GLog.d(LOG_TAG, logString);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "onCreateViewHolder(%s, %d); this = %s",
                    parent, viewType, this);
            GLog.d(LOG_TAG, logString);
        }

        final View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.nav_bar_item, parent, false);

        int divider = mApps.size() == 0 ? 1 : mApps.size();
        RecyclerView.LayoutParams layoutParameter;
        if (mIsHorizontalNavigationBar) {
            mItemWidth = parent.getMeasuredWidth() / divider;
            mItemHeight = parent.getMeasuredHeight();
        } else {
            mItemWidth = parent.getMeasuredWidth();
            mItemHeight = parent.getMeasuredHeight() / divider;
        }
        layoutParameter = new RecyclerView.LayoutParams(mItemWidth, mItemHeight);
        itemView.setLayoutParams(layoutParameter);

        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "onBindViewHolder(%s, %d); " +
                            "mStartDragPosition = %d, mNewPosition = %d; this = %s",
                    holder, position, mStartDragPosition, mNewPosition, this);
            GLog.d(LOG_TAG, logString);
        }
        final NavBarItem navbarItem = mApps.get(position);
        boolean isSelected = isSelected(position);
        holder.setIsRecyclable(false);
        applyCaret(navbarItem, holder, position);
        applyTitle(navbarItem, holder, position, isSelected);
        applyIcon(navbarItem, holder, position, isSelected);
        applyNavItem(navbarItem, holder, position, isSelected);
        if (ITEM_COMFORT.equals(navbarItem.getId())) {
            mHvacDialogHelper.updateDialogPosition(position, mItemWidth, mItemHeight);
        }
        holder.onItemViewClickListener = this;
        holder.isBinded = true;
    }

    private void applyCaret(NavBarItem navbarItem, ViewHolder holder, int position) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "applyCaret(%s, %s, %d); this = %s",
                    navbarItem, holder, position, this);
            GLog.d(LOG_TAG, logString);
        }

        int caretState = navbarItem.getCaretState();
        switch (caretState) {
            case MenuBarSupport.CARET_NONE:
                holder.appCaretImageView.setVisibility(View.GONE);
                break;
            case MenuBarSupport.CARET_UP:
                holder.appCaretImageView.setImageResource(hmi.common.resources.R.drawable.ic_arrow_up_caret);
                holder.appCaretImageView.setVisibility(View.VISIBLE);
                break;
            case MenuBarSupport.CARET_DOWN:
                holder.appCaretImageView.setImageResource(hmi.common.resources.R.drawable.ic_arrow_down_caret);
                holder.appCaretImageView.setVisibility(View.VISIBLE);
                break;
        }
        holder.appCaretImageView.setEnabled(isEnabled(navbarItem));
    }

    private boolean bindItemWithRemoteView(ViewHolder holder, int position) {
        boolean result;
        final NavBarItem navbarItem = mApps.get(position);
        final RemoteViews dynamicView = navbarItem.getDynamicRemoteView();

        if (dynamicView != null) {
            View localDynamicView =
                    holder.appImageContainer.findViewWithTag(NavBarItem.DYNAMIC_VIEW_TAG);
            if (localDynamicView != null) {
                holder.appImageContainer.removeView(localDynamicView);
            }
            View view = dynamicView.apply(mContext, holder.appImageContainer);
            view.setTag(NavBarItem.DYNAMIC_VIEW_TAG);
            view.setDuplicateParentStateEnabled(true);
            holder.appImageView.setVisibility(View.INVISIBLE);
            holder.appImageContainer.addView(view, 1);
            result = true;
        } else {
            holder.appImageView.setVisibility(View.VISIBLE);
            View localDynamicView =
                    holder.appImageContainer.findViewWithTag(NavBarItem.DYNAMIC_VIEW_TAG);
            if (localDynamicView != null) {
                holder.appImageContainer.removeView(localDynamicView);
            }
            result = false;
        }

        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "bindItemWithRemoteView(%s, %d) => %b; this = %s",
                    holder, position, result, this);
            GLog.d(LOG_TAG, logString);
        }
        return result;
    }

    private void applySelection(ViewHolder holder, int position, boolean isSelected) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "applySelection(%s, %d); isSelected = %b this = %s",
                    holder, position, isSelected, this);
            GLog.d(LOG_TAG, logString);
        }
        holder.itemView.setSelected(isSelected);
        applySelectedAnimation(holder, position, isSelected);
    }

    private void applySelectedAnimation(ViewHolder holder, int position, boolean isSelected) {
        holder.animationNavBarItem.setTitleAnimationEnable(!isDragStarted() && holder.isBinded);
        holder.titleShowingAnimation(isShowTitle(position, isSelected));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "onBindViewHolder(%s, %d, %s); this = %s",
                    holder, position, payloads, this);
            GLog.d(LOG_TAG, logString);
        }

        if (payloads.isEmpty()) {
            GLog.d(LOG_TAG, "isEmpty");
            super.onBindViewHolder(holder, position, payloads);
        } else {
            boolean isSelected = isSelected(position);
            for (Object payload : payloads) {
                if (payload.equals(SELECTION_CHANGED_MARKER)) {
                    GLog.d(LOG_TAG, "SELECTION_CHANGED_MARKER");
                    applySelection(holder, position, isSelected);
                } else if (payload.equals(SHOW_TITLE_CHANGED_MARKER)) {
                    GLog.d(LOG_TAG, "SHOW_TITLE_CHANGED_MARKER");
                    applySelectedAnimation(holder, position, isSelected);
                } else if (payload.equals(SHOW_ON_DRAG_FINISHED)) {
                    GLog.d(LOG_TAG, "SHOW_ON_DRAG_FINISHED");
                    mNewPosition = UNDEFINED;
                    mStartDragPosition = UNDEFINED;
                    mItemsOrder = UNDEFINED;
                    mAppsCopyOriginalOrder.clear();
                    NavBarItem item = mApps.get(position);
                    applyNavItem(item, holder, position, isSelected);
                    applyIcon(item, holder, position, isSelected);
                } else if (payload.equals(SHOW_ON_DRAG_STARTED)) {
                    GLog.d(LOG_TAG, "SHOW_ON_DRAG_STARTED");
                    NavBarItem item = mApps.get(position);
                    applyNavItem(item, holder, position, isSelected);
                }
            }
        }
        holder.isBinded = true;
    }

    private void applyNavItem(NavBarItem navbarItem, ViewHolder holder, int position, boolean isSelected) {
        boolean debug = Utils.isDebug(LOG_TAG);
        if (debug) {
            String logString = String.format(Locale.US, "applyNavItem(%s, %s, %d); this = %s",
                    navbarItem, holder, position, this);
            GLog.d(LOG_TAG, logString);
        }
        applySelection(holder, position, isSelected);

        View content = holder.content;
        if (position == mStartDragPosition && position == mNewPosition) {
            if (debug) {
                GLog.d(LOG_TAG, "applyNavItem: INVISIBLE");
            }
            content.setVisibility(View.GONE);
            content.setAlpha(DEFAULT_ALPHA);
        } else if (position == mNewPosition) {
            if (debug) {
                GLog.d(LOG_TAG, "applyNavItem: VISIBLE + NEW_POSITION_ALPHA");
            }
            content.setVisibility(View.VISIBLE);
            content.setAlpha(NEW_POSITION_ALPHA);
        } else {
            if (debug) {
                GLog.d(LOG_TAG, "applyNavItem: VISIBLE + DEFAULT_ALPHA");
            }
            content.setVisibility(View.VISIBLE);
            content.setAlpha(DEFAULT_ALPHA);
        }

    }

    private boolean isShowTitle(int position, boolean isSelected) {
        return (isSelected || (mShowAllTitles && isEnabled(mApps.get(position))));
    }

    private void applyIcon(NavBarItem navbarItem, ViewHolder holder, int position, boolean isSelected) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "applyIcon(%s, %s, %d); this = %s",
                    navbarItem, holder, position, this);
            GLog.d(LOG_TAG, logString);
        }
        final String dynamicIconResName = navbarItem.getDynamicIconResName();
        final Icon dynamicIcon = navbarItem.getDynamicIcon();
        final ImageView appImageView = holder.appImageView;
        boolean isRemoteViewApplied = bindItemWithRemoteView(holder, position);

        if (!isRemoteViewApplied && (dynamicIcon == null && Utils.isEmptyString(dynamicIconResName))) {
            appImageView.setImageResource(navbarItem.getImageResId());
        } else {
            final int dynamicIconResId = Utils.getDrawableResId(mContext, dynamicIconResName);
            if (dynamicIconResId != View.NO_ID) {
                appImageView.setImageResource(dynamicIconResId);
            } else if (dynamicIcon != null) {
                appImageView.setImageIcon(dynamicIcon);
            } else {
                GLog.d(LOG_TAG, "applyIcon no dynamic data");
            }
        }

        appImageView.setSelected(isSelected);
        appImageView.setEnabled(isEnabled(navbarItem));
    }

    private void applyTitle(NavBarItem navbarItem, ViewHolder holder, int position, boolean isSelected) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "applyTitle(%s, %s, %d); this = %s",
                    navbarItem, holder, position, this);
            GLog.d(LOG_TAG, logString);
        }

        final TextView appTitle = holder.appTitle;
        final String dynamicLabel = navbarItem.getDynamicLabel();
        final String label = navbarItem.hasDynamicLabel() ? dynamicLabel :
                mContext.getResources().getString(navbarItem.getAppNameId());
        appTitle.setText(label);
        if (navbarItem.getDynamicLabelColor() == UNDEFINED_COLOR) {
            appTitle.setTextColor(mContext.getColorStateList(
                    hmi.common.resources.R.color.color_menu_bar_bt_fg_text_color_1));
        } else {
            appTitle.setTextColor(navbarItem.getDynamicLabelColor());
        }
        appTitle.setEnabled(isEnabled(navbarItem));
        appTitle.setSelected(isSelected);
    }

    private boolean isEnabled(NavBarItem navbarItem) {
        return navbarItem.isActive() && !navbarItem.isDisabledByOta() && navbarItem.isApplicationAvailable();
    }

    private boolean isSelected(int position) {
        NavBarItem navbarItem = mApps.get(position);
        GLog.d(LOG_TAG, "position" + position + " navbarItem.getId()" + navbarItem.getId() + " mCurrentSelectedId" + mCurrentSelectedId);
        boolean result = isEnabled(navbarItem)
                && Objects.equals(navbarItem.getId(), mCurrentSelectedId);
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "isSelected(%d) => %b; this = %s",
                    position, result, this);
            GLog.d(LOG_TAG, logString);
        }
        return result;
    }

    @Override
    public int getItemCount() {
        return mApps.size();
    }

    @Override
    public long getItemId(int position) {
        long result = super.getItemId(position);
        if (isIndexAcceptable(position)) {
            result = Long.parseLong(mApps.get(position).getId());
        }

        String logString = String.format(Locale.US, "getItemId(%d) => %d; this = %s",
                position, result, this);
        GLog.d(LOG_TAG, logString);

        return result;
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        holder.isBinded = false;
    }

    public final int getItemPosition(String itemId) {
        int positionResult = 0;
        for (int i = 0; i < mApps.size(); i++) {
            NavBarItem item = mApps.get(i);
            if (item.getId().equals(itemId)) {
                positionResult = i;
                break;
            }
        }

        Locale mCurrentLocale = mContext.getResources().getConfiguration().getLocales().get(0);

        if (mCurrentLocale.getLanguage().equals(ARABIC_LANGUAGE_CODE)) {
            positionResult = mApps.size() - positionResult - 1;
        }

        String logString = String.format(Locale.US, "getItemPosition(%s) => %d; this = %s",
                itemId, positionResult, this);
        GLog.d(LOG_TAG, logString);

        return positionResult;
    }


    public List<NavBarItem> getData() {
        List<NavBarItem> result = new ArrayList<>(mApps);

        String logString = String.format(Locale.US, "getData() => %s",
                result);
        GLog.d(LOG_TAG, logString);
        return result;
    }

    public void setData(List<NavBarItem> newItems, boolean isAntiTheftOn) {
        String logString = String.format(Locale.US, "setData(%s, %b); newItems.size() = %d; this " +
                        "= %s",
                newItems, isAntiTheftOn, newItems.size(), this);
        GLog.d(LOG_TAG, logString);

        mIsAntiTheftOn = isAntiTheftOn;
        updateAppsAvailability(newItems);
        synchronized (mApps) {
            mApps.clear();
            mApps.addAll(newItems);
        }
        mLockOtaApps.setData(mApps);
        enableItems();
        if (isAntiTheftOn) {
            disableItems();
        }
        populateTopActivity();
    }

    public void setData(List<NavBarItem> newItems) {
        GLog.d(LOG_TAG, "setData(): newItems: " + newItems);

        updateAppsAvailability(newItems);
        synchronized (mApps) {
            mApps.clear();
            mApps.addAll(newItems);
        }
        populateTopActivity();
    }

    private void updateAppsAvailability(List<NavBarItem> newItems) {
        for (NavBarItem item : newItems) {
            // If app isn't handled by AppManager it is available
            if (!item.hasDynamicPackage() ||
                    !SECOND_PARTY_APPS.contains(item.getPriorityPackageName())) {
                item.setApplicationAvailable(true);
            } else if (mAppsAvailableByAppManager.contains(item.getPriorityPackageName())) {
                DisabledAppModel appData = mSubscribeAppManagerHelper
                        .getActualAppsStatusByPackageName(item.getPriorityPackageName());
                if (appData != null) {
                    item.setApplicationAvailable(appData.isAvailable());
                }
            }
        }

    }

    private void updateAppAvailability(String packageName, boolean isAvailable) {
        GLog.d(LOG_TAG, "updateAppAvailability(): packageName: " + packageName + "; isAvailable: "
                + isAvailable);
        synchronized (mApps) {
            for (int i = 0; i < mApps.size(); i++) {
                NavBarItem navBarItem = mApps.get(i);
                if (navBarItem.getPriorityPackageName().equals(packageName) &&
                        navBarItem.isApplicationAvailable() != isAvailable) {
                    navBarItem.setApplicationAvailable(isAvailable);
                    notifyItemChanged(i);
                }
            }
        }
    }

    public void populateTopActivityIfNeeded() {
        GLog.d(LOG_TAG, "populateTopActivityIfNeeded() mStopHighlightActiveApps: "
                + mStopHighlightActiveApps);
        if (!mStopHighlightActiveApps) {
            populateTopActivity();
        }
    }

    private void populateTopActivity() {
        final TaskNotificationProvider taskNotificationProvider =
                SysUiServiceProvider.getComponent(mContext, TaskNotificationProvider.class);
        if (taskNotificationProvider == null) {
            return;
        }
        taskNotificationProvider.getTopPackageName((packageName, activityName)  -> {
            GLog.d(LOG_TAG, "populateTopActivity: " + packageName);
            onTopPackageNameChange(packageName, activityName);
        });
    }

    public void setAppClickListener(AppClickListener listener) {
        String logString = String.format(Locale.US, "setAppClickListener(%s); this = %s",
                listener, this);
        GLog.d(LOG_TAG, logString);

        mAppClickListener = listener;
    }

    private void setApplicationActive(int newSelectedIndex) {
        final NavBarItem item = findItemBy(newSelectedIndex);

        final String newSelectedItemId;

        if (item == null) {
            newSelectedItemId = null;
        } else {
            newSelectedItemId = item.getId();
        }

        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "setApplicationActive(%d); mCurrentSelectedId = %s, newSelectedId = %s; this = %s",
                    newSelectedIndex, mCurrentSelectedId, newSelectedItemId, this);
            GLog.d(LOG_TAG, logString);
        }

        if (newSelectedIndex == UNDEFINED) {
            if (newSelectedItemId != null) {
                final int[] res = {UNDEFINED};
                mApps.stream()
                        .filter(navBarItem -> newSelectedItemId.equals(navBarItem.getId()))
                        .findFirst()
                        .ifPresent(navBarItem -> res[0] = navBarItem.getAppNameId());
                if (res[0] != UNDEFINED) {
                    newSelectedIndex = res[0];
                }
            }
        }

        if (Objects.equals(newSelectedItemId, mCurrentSelectedId)) {
            return;
        }

        int oldSelectedIndex = getIndexById(mCurrentSelectedId);
        mCurrentSelectedId = newSelectedItemId;

        if (oldSelectedIndex != UNDEFINED) {
            notifyItemChanged(oldSelectedIndex, SELECTION_CHANGED_MARKER);
        }

        if (newSelectedIndex != UNDEFINED) {
            notifyItemChanged(newSelectedIndex, SELECTION_CHANGED_MARKER);
        }
    }

    private void notifyApplicationChangedByUser(String packageName) {
        Intent i = new Intent(MENU_BAR_APPLICATION_CHANGED_BY_USER_ACTION);
        i.putExtra(EXTRA_ACTIVE_MENU_BAR_APPLICATION_PACKAGE, packageName);
        Starter.getInstance().sendBroadCast(mContext, i);
    }

    private int getIndexById(String id) {
        int result = UNDEFINED;
        if (id != null) {
            result = IntStream
                    .range(0, mApps.size())
                    .filter(value -> Objects.equals(mApps.get(value).getId(), id))
                    .findFirst()
                    .orElse(UNDEFINED);
        }

        if (result == UNDEFINED) {
            String logString = String.format(Locale.US, "getIndexById(%s) => %d; this = %s",
                    id, result, this);
            GLog.d(LOG_TAG, logString);
        }

        return result;
    }

    public void updateItemIcon(@NonNull String itemId, Icon icon, String label,
                               String packageToLaunch, int color, String iconResName) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %d, %s); this = %s",
                    itemId, icon, label, packageToLaunch, color, iconResName, this);
            GLog.d(LOG_TAG, logString);
        }

        if (TextUtils.isEmpty(itemId)) {
            GLog.w(LOG_TAG, "updateItemIcon: item is missed");
            return;
        }
        for (int i = 0; i < mApps.size(); i++) {
            final NavBarItem item = mApps.get(i);
            if (item != null && itemId.equals(item.getId())) {
                updateItemView(item, icon, label, color, iconResName, null);
                updateDynamicPackageName(item, packageToLaunch);
                if (mIsAntiTheftOn) {
                    item.setActive(checkNotAntiThiefListApp(item));
                }
                notifyItemChanged(i);
                if (!mStopHighlightActiveApps) {
                    setApplicationActive(indexOf(mTopPackageName));
                }
                return;
            }
        }
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %d) - FAIL; this = %s",
                itemId, icon, label, packageToLaunch, color, this);
        GLog.d(LOG_TAG, logString);
    }

    private void updateDynamicPackageName(NavBarItem item, String dynamicPackageName) {
        boolean dynamicPkgNameInvalid = false;
        String dynamicPkgNameToBeSet = dynamicPackageName;
        //dynamicPkg is empty
        if (TextUtils.isEmpty(dynamicPkgNameToBeSet)) {
            dynamicPkgNameInvalid = true;
            GLog.d(LOG_TAG, "update, no dynamicPkg");
        }
        //dynamicPkg equals to defaultPkg
        if (!dynamicPkgNameInvalid && item.getDefaultPackageName().equals(dynamicPkgNameToBeSet)) {
            dynamicPkgNameInvalid = true;
            GLog.d(LOG_TAG, "update, dynamicPkg equals defaultPkg,=" + item.getDefaultPackageName());
        }
        //app is available due to dynamicPkg is invalid
        if (dynamicPkgNameInvalid) {
            item.setApplicationAvailable(true);
            dynamicPkgNameToBeSet = null;
            GLog.d(LOG_TAG, "update, dynamicPkg is invalid, value=" + dynamicPackageName);
        }
        //dynamicPkg is valid, check whether 2nd party app is available
        if (!dynamicPkgNameInvalid && SECOND_PARTY_APPS.contains(dynamicPkgNameToBeSet)) {
            DisabledAppModel disabledAppModel = mSubscribeAppManagerHelper
                    .getActualAppsStatusByPackageName(dynamicPkgNameToBeSet);
            item.setApplicationAvailable(disabledAppModel != null && disabledAppModel.isAvailable());
            GLog.d(LOG_TAG, "update, dynamicPkg 2nd party, available=" + item.isApplicationAvailable());
        }
        item.setDynamicPackageName(dynamicPkgNameToBeSet);
    }


    public void updateItemView(@NonNull String itemId, RemoteViews remoteViews) {
        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "updateItemView(%s, %s); this = %s",
                    itemId, remoteViews, this);
            GLog.d(LOG_TAG, logString);
        }

        if (TextUtils.isEmpty(itemId)) {
            GLog.w(LOG_TAG, "updateItemView: item is missed");
            return;
        }
        for (int i = 0; i < mApps.size(); i++) {
            final NavBarItem item = mApps.get(i);
            if (item != null && itemId.equals(item.getId())) {
                updateItemView(item, null, null, UNDEFINED_COLOR, null, remoteViews);
                notifyItemChanged(i);
                return;
            }
        }
        String logString = String.format(Locale.US, "updateItemView(%s, %s); - FAIL; this = %s",
                itemId, remoteViews, this);
        GLog.d(LOG_TAG, logString);
    }

    private void updateItemView(NavBarItem item, Icon icon, String label, int color, String resName,
                                RemoteViews remoteViews) {
        item.setDynamicIcon(icon);
        item.setDynamicLabel(label);
        item.setDynamicLabelColor(color);
        item.setDynamicIconResName(resName);
        item.setDynamicRemoteView(remoteViews);
    }

    public void setCaretState(String itemId, int state) {
        String logString = String.format(Locale.US, "setCaretState(%s, %d); this = %s",
                itemId, state, this);
        GLog.d(LOG_TAG, logString);

        for (int i = 0; i < mApps.size(); i++) {
            final NavBarItem item = mApps.get(i);
            if (item != null && itemId.equals(item.getId())) {
                item.setCaretState(state);
                notifyItemChanged(i);
                break;
            }
        }
    }

    public final void disableItems() {
        GLog.d(LOG_TAG, "disableItems()");

        for (NavBarItem item : mApps) {
            if (!checkNotAntiThiefListApp(item)) {
                item.setActive(false);
            }
        }
        notifyDataSetChanged();
    }

    public boolean checkNotAntiThiefListApp(NavBarItem item) {
        boolean result = NOT_ANTI_THIEF_LIST.contains(item.getId()) ||
                EMERGENCY_APP_PACKAGE.equals(item.getDynamicPackageName());

        String logString = String.format(Locale.US, "checkNotAntiThiefListApp" +
                        "(%s, dyn. pack: %s) => %b; this = %s",
                item.getId(), item.getDynamicPackageName(), result, this);
        GLog.d(LOG_TAG, logString);

        return result;
    }

    public void enableItems() {
        GLog.d(LOG_TAG, "enableItems()");

        for (NavBarItem item : mApps) {
            if (item != null) {
                item.setActive(true);
            }
        }
        notifyDataSetChanged();
    }

    public void setAntiTheftMode(boolean isAntiTheftOn) {
        mIsAntiTheftOn = isAntiTheftOn;
        if (isAntiTheftOn) {
            disableItems();
        } else {
            enableItems();
        }
    }

    public final void startDragItem(int position) {
        String logString = String.format(Locale.US, "startDragItem(%d); this = %s",
                position, this);
        GLog.d(LOG_TAG, logString);

        if (isDragStarted()) {
            return;
        }

        mStartDragPosition = position;
        mNewPosition = position;

        mAppsCopyOriginalOrder.clear();
        mAppsCopyOriginalOrder.addAll(mApps);

        notifyItemChanged(position, SHOW_ON_DRAG_STARTED);
    }

    private boolean isDragStarted() {
        return mStartDragPosition != UNDEFINED;
    }

    public final void resetDragOrder() {
        GLog.d(LOG_TAG, "resetDragOrder() where mStartDragPosition = mNewPosition");
        mNewPosition = mStartDragPosition;
        GLog.d(LOG_TAG, "mStartDragPosition = " + mStartDragPosition);
        GLog.d(LOG_TAG, "mNewPosition = " + mNewPosition);

        mApps.clear();
        mApps.addAll(mAppsCopyOriginalOrder);

        GLog.d(LOG_TAG, "mApps restored original order");
        mItemsOrder = UNDEFINED;

        notifyItemChanged(mStartDragPosition);
        notifyItemRangeChanged(0, mApps.size());
    }

    public final void onItemSwap(int oldPosition, int newPosition) {
        GLog.d(LOG_TAG, "onItemSwap() called with: oldPosition = [" + oldPosition +
                "], newPosition = [" + newPosition + "]");

        if (oldPosition == newPosition && newPosition == mNewPosition) {
            GLog.d(LOG_TAG, "onItemSwap() : position the same -> return");
            return;
        }
        if (mStartDragPosition == oldPosition && mNewPosition == newPosition) {
            GLog.d(LOG_TAG, "onItemSwap() : already swapped -> return");
            return;
        }

        mNewPosition = newPosition;
        GLog.i(LOG_TAG, "onItemSwap() : mStartDragPosition = " + mStartDragPosition);
        GLog.i(LOG_TAG, "onItemSwap() : mNewPosition = " + mNewPosition);

        if (mItemsOrder != UNDEFINED) {
            GLog.i(LOG_TAG, "onItemSwap() : update mApps order");
            mApps.clear();
            mApps.addAll(mAppsCopyOriginalOrder);
            notifyItemRangeChanged(0, mApps.size());
        }

        GLog.d(LOG_TAG, "items to swap : oldPos = " + mApps.get(oldPosition).getId() +
                ", newPos = " + mApps.get(newPosition).getId());

        mApps.add(newPosition, mApps.remove(oldPosition));
        notifyItemRangeChanged(0, mApps.size());
        mItemsOrder = SWAPPED;
    }

    public final void finishDragItem() {
        String logString = String.format(Locale.US, "finishDragItem(); mNewPosition = %d; this = " +
                        "%s",
                mNewPosition, this);
        GLog.d(LOG_TAG, logString);
        notifyItemChanged(mNewPosition, SHOW_ON_DRAG_FINISHED);
    }

    @Override
    public void onLongClick(RecyclerView.ViewHolder holder, View view) {
        int adapterPosition = holder.getAdapterPosition();

        String logString = String.format(Locale.US, "onLongClick(%s, %s); position = %s this = %s",
                holder, view, adapterPosition, this);
        GLog.d(LOG_TAG, logString);

        if (mAppClickListener != null) {
            final NavBarItem navBarItem = findItemBy(adapterPosition);
            if (navBarItem != null) {
                mAppClickListener.onLongClickByApp(view, adapterPosition);
            }
        }
    }

    private void callAntiTheftService() {
        final PackageManager packageManager = mContext.getPackageManager();
        final Intent intent = new Intent();
        intent.putExtra(ANTI_THEFT_MODE_CALLED_KEY, true);
        intent.setComponent(new ComponentName(ANTI_THEFT_PACKAGE_NAME, ANTI_THEFT_PACKAGE_NAME
                + "." + ANTI_THEFT_CLASS_NAME));
        mContext.startService(intent);
    }

    @Override
    public void onClick(RecyclerView.ViewHolder holder, View view) {
        int adapterPosition = holder.getAdapterPosition();

        String logString = String.format(Locale.US, "onClick(%s, %s); position = %d; this = %s",
                holder, view, adapterPosition, this);
        GLog.d(LOG_TAG, logString);

        final NavBarItem navBarItem = findItemBy(adapterPosition);

        if (navBarItem != null) {
            LocalBroadcastManager.getInstance(mContext)
                    .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
            if (isEnabled(navBarItem)) {
                GLog.d(LOG_TAG, "onClick, select app: " + adapterPosition + " isActive=true");
                if (navBarItem.getId() != null) {
                    String itemId = navBarItem.getId();
                    switch (itemId) {
                        case ITEM_MEDIA:
                        case ITEM_PHONE:
                            sendAppSpecificIntent(navBarItem);
                            break;
                    }
                }
                boolean isHomeReSelected = isHomeReSelected(navBarItem);
                boolean isAppsReSelected = isAppsReSelected(navBarItem);
                if (mAppClickListener != null && (isClickable(navBarItem, adapterPosition)
                        || isHomeReSelected || isAppsReSelected)) {
                    GLog.d(LOG_TAG, "onClick, select app: " + adapterPosition + " isHomeReSelected:" + isHomeReSelected);
                    if (isAppsReSelected && PACKAGE_APP_DRAWER.equals(mTopPackageName)) {
                        mContext.sendBroadcast(new Intent(Constants.APP_DRAWER_RESET_TAB));
                    }
                    mAppClickListener.onClickByApp(view, navBarItem, adapterPosition, isHomeReSelected);
                    mStopHighlightActiveApps = false;
                    setApplicationActive(adapterPosition);

                    String highlightedItemPackageName = navBarItem.getPriorityPackageName();
                    notifyApplicationChangedByUser(highlightedItemPackageName);
                }
            } else {
                GLog.d(LOG_TAG, "onClick, select app: " + adapterPosition + " isActive=false");
                if (navBarItem.isDisabledByOta()) {
                    GLog.d(LOG_TAG, "Ota Disabled item clicked");
                    holder.itemView
                            .getContext()
                            .sendBroadcast(new Intent(ROV_FOTA_ACTION));
                    GLog.d(LOG_TAG, "Sent broadcast action:" + ROV_FOTA_ACTION);
                    holder.itemView
                            .getContext()
                            .sendBroadcast(new Intent(HU_FOTA_ACTION));
                    GLog.d(LOG_TAG, "Sent broadcast action:" + HU_FOTA_ACTION);
                }
                if (mIsAntiTheftOn && !checkNotAntiThiefListApp(navBarItem)) {
                    GLog.d(LOG_TAG, "Call AntiTheft service" + mIsAntiTheftOn);
                    callAntiTheftService();
                    return;
                }
            }
        }
    }

    // Flag to identify home application re-selected for manage last mode functionality
    private boolean isHomeReSelected(NavBarItem navbarItem) {
        return Objects.equals(navbarItem.getId(), ITEM_HOME) && Objects.equals(mCurrentSelectedId, ITEM_HOME);
    }

    // Flag to identify apps application re-selected for manage last mode functionality
    private boolean isAppsReSelected(NavBarItem navbarItem) {
        return Objects.equals(navbarItem.getId(), ITEM_APPS) && Objects.equals(mCurrentSelectedId, ITEM_APPS);
    }

    /**
     * Sends an intent with predefined action to an application associated with the given navBarItem
     * in order to notify that the corresponding item in the MenuBar was clicked once again
     *
     * @param navBarItem representation of MenuBar item
     */
    private void sendAppSpecificIntent(NavBarItem navBarItem) {
        String logString = String.format(Locale.US, "sendAppSpecificIntent(%s)",
                navBarItem);
        GLog.d(LOG_TAG, logString);

        Intent intent = new Intent();

        String intentAction = navBarItem.getIntentAction();
        if (intentAction != null) {
            GLog.i(LOG_TAG, "intentAction = " + intentAction);
            intent.setAction(intentAction);
        }

        NavBarItem.Extra intentExtra = navBarItem.getIntentExtra();
        if (intentExtra != null) {
            GLog.i(LOG_TAG, "intentExtra = " + intentExtra);
            intent.putExtra(intentExtra.getKey(), intentExtra.getValue());
        }

        if (mContext != null) {
            GLog.d(LOG_TAG, "sendAppSpecificIntent: item id = " + navBarItem.getId());
            Starter.getInstance().sendBroadCast(mContext, intent);
        }
    }

    private boolean isClickable(NavBarItem navBarItem, int adapterPosition) {
        if (navBarItem == null || !isIndexAcceptable(adapterPosition)) {
            String logString = String.format(Locale.US, "isClickable(%s, %d); => %b; this = %s",
                    navBarItem, adapterPosition, false, this);
            GLog.d(LOG_TAG, logString);
            return false;
        }
        boolean result = isSelected(adapterPosition);
        if (navBarItem.hasDynamicPackage() && navBarItem.getDynamicPackageName() != null) {
            String logString = String.format(Locale.US, "mTopPackageName(%s)", mTopPackageName);
            GLog.d(LOG_TAG, logString);
            result &= navBarItem.getDynamicPackageName().equals(mTopPackageName);
        }

        String logString = String.format(Locale.US, "isClickable(%s, %d); => %b; this = %s",
                navBarItem, adapterPosition, !result, this);
        GLog.d(LOG_TAG, logString);
        return !result;
    }

    public NavBarItem findItemBy(int position) {
        NavBarItem result = null;
        if (isIndexAcceptable(position)) {
            result = mApps.get(position);
        }

        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "findItemBy(%d) => %s; this = %s",
                    position, result, this);
            GLog.d(LOG_TAG, logString);
        }
        return result;
    }

    private boolean isIndexAcceptable(int index) {
        boolean result = index >= 0 && index < mApps.size();

        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "isIndexAcceptable(%d) => %b; this = %s",
                    index, result, this);
            GLog.d(LOG_TAG, logString);
        }

        return result;
    }

    private void subscribeTopPackageChanged() {
        String logString = String.format(Locale.US, "subscribeTopPackageChanged(); this = %s",
                this);
        GLog.d(LOG_TAG, logString);

        mPackageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                //For updating top package name, TaskNotificationProvider.subscribeTopPackageChange() is registered
                GLog.d(LOG_TAG, "subscribeTopPackageChanged onReceive top package :"
                        + intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE));
            }
        };
        mContext.registerReceiverAsUser(mPackageReceiver, UserHandle.ALL, new IntentFilter(TOP_TASK_CHANGED_ACTION), null, null);
        //Subscribe the top package change listener from TaskNotificationProvider.
    }

    public void clearDrugIndexSettings() {
        mStartDragPosition = UNDEFINED;
        mNewPosition = UNDEFINED;
    }

    private void unsubscribeTopPackageChanged() {
        if (mPackageReceiver != null) {
            GLog.d(LOG_TAG, "unsubscribeTopPackageChanged()");
            mContext.unregisterReceiver(mPackageReceiver);
            mPackageReceiver = null;
        }
        mLockOtaApps.onDestroy();
    }

    public void onDestroy() {
        Dependency.get(LeakDetector.class).trackGarbage(this);
        String logString = String.format(Locale.US, "onDestroy(); this = %s", this);
        GLog.d(LOG_TAG, logString);
        unsubscribeTopPackageChanged();
        unsubscribeMeaaStatusBarService();
        mSubscribeAppManagerHelper
                .unsubscribeOnDisabledByAppManagerListener(mDisabledByAppManagerListener);
    }

    public void onTopPackageNameChange(final String packageName, final String activityName) {
        String logString = String.format(Locale.US, "onTopPackageNameChange(%s); " +
                        "mStopHighlightActiveApps = %b; this = %s",
                packageName, mStopHighlightActiveApps, this);
        GLog.d(LOG_TAG, logString);

        mTopPackageName = packageName;
        if (!mStopHighlightActiveApps) {
            setApplicationActive(indexOf(packageName));
        }
    }

    private int indexOf(final String packageName) {
        NavBarItem navBarItem = findByPackageName(packageName);
        int result = UNDEFINED;
        if (navBarItem != null) {
            result = mApps.indexOf(navBarItem);
        }

        if (result == UNDEFINED || Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "indexOf(%s) => %d; this = %s",
                    packageName, result, this);
            GLog.d(LOG_TAG, logString);
        }

        if (result == UNDEFINED && (PACKAGE_PROJECTION.equals(packageName)
                        || PACKAGE_ASSIST.equals(packageName)
                        || PACKAGE_SOS.equals(packageName))) {
            AtomicReference<NavBarItem> item = new AtomicReference<>();
            mApps.stream()
                .filter(i -> ITEM_PHONE.equals(i.getId()))
                .findFirst()
                .ifPresent(item::set);
            result = mApps.indexOf(item.get());
        }
        return result;
    }

    @Nullable
    private NavBarItem findByPackageName(final String packageName) {
        NavBarItem result = mApps.stream()
                .filter(item -> containPackage(item, packageName))
                .findFirst()
                .orElse(null);

        if (result == null || Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "findByPackageName(%s) => %s; this = %s",
                    packageName, result, this);
            GLog.d(LOG_TAG, logString);
        }

        return result;
    }

    @Nullable
    private NavBarItem findByNavBarItemId(final String itemId) {
        if (itemId == null) {
            return null;
        }

        NavBarItem result = mApps.stream()
                                 .filter(item -> itemId.equals(item.getId()))
                                 .findFirst()
                                 .orElse(null);

        if (result == null || Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "findByNavBarItemId(%s) => %s; this = %s",
                    itemId, result, this);
            GLog.d(LOG_TAG, logString);
        }

        return result;
    }

    private boolean containPackage(@NonNull NavBarItem item, String packageName) {
        final String dynamicPackageName = item.getDynamicPackageName();
        final String defaultPackageName = item.getDefaultPackageName();

        boolean result = item.hasDynamicPackage() && Objects.equals(dynamicPackageName,
                packageName) ||
                defaultPackageName != null && Objects.equals(defaultPackageName, packageName);

        if (Utils.isDebug(LOG_TAG)) {
            String logString = String.format(Locale.US, "containPackage(%s, %s) => %b; this = %s",
                    item, packageName, result, this);
            GLog.d(LOG_TAG, logString);
        }

        return result;
    }

    private void postApplicationActive(final int selectedIndex) {
        String logString = String.format(Locale.US, "postApplicationActive(%d); this = %s",
                selectedIndex, this);
        GLog.d(LOG_TAG, logString);
        synchronized (mApps) {
            mTempSelectedId = findItemBy(selectedIndex).getId();
            mIsApplicationActive = false;
        }
        mUiHandler.post(() -> {
            GLog.d(LOG_TAG,
                    "mUIHandler.post() at " + new Throwable().getStackTrace()[0].getLineNumber());
            setApplicationActive(selectedIndex);
            mIsApplicationActive = true;
        });
    }

    public void setShowAllTitles(boolean showAllTitles) {
        String logString = String.format(Locale.US, "setShowAllTitles(%b); mShowAllTitles = %b; " +
                        "this = %s",
                showAllTitles, mShowAllTitles, this);
        GLog.d(LOG_TAG, logString);

        if (showAllTitles != mShowAllTitles) {
            mShowAllTitles = showAllTitles;
            notifyItemRangeChanged(0, mApps.size(), SHOW_TITLE_CHANGED_MARKER);
        }
    }

    private void subscribeMeaaStatusBarService() {
        GLog.d(LOG_TAG, "subscribeMeaaStatusBarService()");
        unsubscribeMeaaStatusBarService();

        mStatusBarServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mMeaaStatusBarService = IMeaaStatusBarService.Stub.asInterface(service);
                try {
                    mMeaaStatusBarService.subscribeShortcutsCallbacks(mShortcutCallbacks);
                } catch (RemoteException e) {
                    GLog.w(LOG_TAG, "subscribeShortcutsCallbacks() failed");
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                mMeaaStatusBarService = null;
            }
        };

        mContext.bindService(
                new Intent(mContext, MeaaStatusBarService.class),
                mStatusBarServiceConnection, Context.BIND_FOREGROUND_SERVICE);
    }

    private void unsubscribeMeaaStatusBarService() {
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.unsubscribeShortcutsCallbacks(mShortcutCallbacks);
            } catch (RemoteException e) {
                GLog.w(LOG_TAG, "unsubscribeShortcutsCallbacks() failed");
            }
        }
        if (mStatusBarServiceConnection != null) {
            GLog.d(LOG_TAG, "unsubscribeMeaaStatusBarService()");
            mContext.unbindService(mStatusBarServiceConnection);
            mStatusBarServiceConnection = null;
        }
    }

    private final IShortcutsCallbacks.Stub mShortcutCallbacks = new IShortcutsCallbacks.Stub() {
        @Override
        public void favoritesChanged(String[] favoritesIds) {
            //no-op
        }

        @Override
        public void shortcutsCleared() {
        }

        @Override
        public void shortcutAdded(StatusBarShortcut s) {
        }

        @Override
        public void shortcutUpdated(StatusBarShortcut s) {
        }

        @Override
        public void shortcutRemoved(StatusBarShortcut s) {
        }

        @Override
        public void shortcutClicked(StatusBarShortcut s) {
            new Handler(Looper.getMainLooper()).post(() -> {
                GLog.d(LOG_TAG, "Looper.getMainLooper()).post() at " +
                                new Throwable().getStackTrace()[0].getLineNumber() +
                                "; package: " + s.getPackageName() +
                                "; mStopHighlightActiveApps: " + mStopHighlightActiveApps);
                if (!mStopHighlightActiveApps) {
                    populateTopActivity();
                }
            });
        }
    };

    private void postStopHighlightingActiveApp(boolean value) {
        String logString = String.format(Locale.US, "postStopHighlightingActiveApp(%b); this = %s",
                value, this);
        GLog.d(LOG_TAG, logString);

        mUiHandler.post(() -> {
            GLog.d(LOG_TAG,
                    "mUIHandler.post() at " + new Throwable().getStackTrace()[0].getLineNumber());
            mStopHighlightActiveApps = value;
        });
    }

    public boolean highlightMenuBarItem(String itemPackageName) {
        int selectedIndex;
        postStopHighlightingActiveApp(true);
        synchronized (mApps) {
            selectedIndex = indexOf(itemPackageName);
        }
        boolean result = selectedIndex != UNDEFINED;
        if (result) {
            postApplicationActive(selectedIndex);
        }

        String logString = String.format(Locale.US, "highlightMenuBarItem(%s) => %b; this = %s",
                itemPackageName, result, this);
        GLog.d(LOG_TAG, logString);
        return result;
    }

    public boolean removeMenuBarItemHighlighting(String itemPackageName) {
        final boolean result;
        postStopHighlightingActiveApp(false);
        synchronized (mApps) {
            final NavBarItem item = findByPackageName(itemPackageName);
            if (mIsApplicationActive) {
                result = item != null && Objects.equals(item.getId(), mCurrentSelectedId);
            } else {
                result = item != null && Objects.equals(item.getId(), mTempSelectedId);
                mIsApplicationActive = true;
                mTempSelectedId = null;
            }
        }
        if (result) {
            mUiHandler.post(this::populateTopActivity);
        }

        String logString = String.format(Locale.US, "removeMenuBarItemHighlighting(%s) => %b; " +
                        "this = %s",
                itemPackageName, result, this);
        GLog.d(LOG_TAG, logString);
        return result;
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        NavBarItemTitleAnimation animationNavBarItem;
        OnItemViewClickListener onItemViewClickListener;
        TextView appTitle;
        ImageView appImageView;
        ImageView appCaretImageView;
        FrameLayout appImageContainer;
        View content;
        boolean isBinded = false;

        ViewHolder(View appItem) {
            super(appItem);
            appItem.setOnClickListener(this);
            appItem.setOnLongClickListener(this);
            appTitle = appItem.findViewById(R.id.item_title);
            appImageView = appItem.findViewById(R.id.item_icon);
            appCaretImageView = appItem.findViewById(R.id.item_caret_icon);
            appImageContainer = appItem.findViewById(R.id.item_icon_container);
            content = appItem.findViewById(R.id.item_content);
            animationNavBarItem = new IconTitleAnimation(appTitle, appImageContainer);
            itemView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    itemView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    int position = getAdapterPosition();
                    boolean isSelected = isSelected(position);
                    setupNavItemAnimation(ViewHolder.this, position, isSelected);
                    applySelection(ViewHolder.this, position, isSelected);
                }
            });
        }

        private void setupNavItemAnimation(ViewHolder holder, int position, boolean isSelected) {
            if (Utils.isDebug(LOG_TAG)) {
                String logString = String.format(Locale.US, "setupNavItemAnimation(%s, %d); this = %s",
                        holder, position, this);
                GLog.d(LOG_TAG, logString);
            }
            boolean isShowTitle = isShowTitle(position, isSelected);
            holder.animationNavBarItem.setup(isShowTitle, holder.itemView.getHeight());
        }

        void titleShowingAnimation(boolean show) {
            if (Utils.isDebug(LOG_TAG)) {
                GLog.d(LOG_TAG, "titleShowingAnimation: show = " + show + " lines " + appTitle.getLineCount());
            }
            if (show) {
                animationNavBarItem.startTitleShowingAnimation();
            } else {
                animationNavBarItem.startTitleHidingAnimation();
            }
        }

        @Override
        public void onClick(View v) {
            if (onItemViewClickListener != null) {
                onItemViewClickListener.onClick(this, v);
            }
        }

        @Override
        public boolean onLongClick(View v) {
            if (onItemViewClickListener != null) {
                onItemViewClickListener.onLongClick(this, v);
            }
            return true;
        }
    }
}

interface OnItemViewClickListener {
    void onClick(RecyclerView.ViewHolder holder, View view);

    void onLongClick(RecyclerView.ViewHolder holder, View view);
}

