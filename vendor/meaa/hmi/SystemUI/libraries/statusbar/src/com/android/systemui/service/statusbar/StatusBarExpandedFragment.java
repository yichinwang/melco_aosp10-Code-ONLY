/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;


import static com.android.systemui.service.statusbar.StatusBar.Constants.EXPANDED_ITEM_MIME_TYPE;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.ANIMATION_EXPANDED_BAR_ACTION;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_EXPANDED_BAR_ACTION;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.COLLAPSE_START_EXPANDED_BAR;
import static com.android.systemui.service.statusbar.StatusBarStateManager.Constants.EXPAND_END_EXPANDED_BAR;
import static com.android.systemui.service.statusbar.controller.ItemIteratorController.CHANGE_FOCUS;
import static com.android.systemui.service.statusbar.controller.ItemIteratorController.CHANGE_SELECTION;
import static com.android.systemui.service.statusbar.controller.ItemIteratorController.CHANGE_TEMP;

import android.app.Fragment;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextClock;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.service.statusbar.controller.HorizontalLinearLayoutManager;

import com.android.systemui.service.statusbar.controller.HorizontalScrollController;
import com.android.systemui.service.statusbar.controller.ISMServiceConnection;
import com.android.systemui.service.statusbar.controller.ItemIteratorController;
import com.android.systemui.service.statusbar.controller.KnobServiceConnection;
import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.android.systemui.service.statusbar.notification.NotificationsStateIconController;
import com.android.systemui.service.statusbar.utils.CarInMotionManager;
import com.android.systemui.service.statusbar.utils.GraphicUtils;
import com.android.systemui.service.statusbar.utils.GridPagerUtils;
import com.android.systemui.service.statusbar.utils.GridSpacingItemDecoration;
import com.android.systemui.service.statusbar.utils.OnSwipeTouchListener;
import com.android.systemui.service.statusbar.utils.ShortcutAppearanceBinder;
import com.android.systemui.service.statusbar.utils.TwoRowDataTransform;
import com.android.systemui.service.statusbar.utils.Utils;
import com.android.systemui.service.statusbar.view.ExpandedStatusBarItemView;
import com.android.systemui.service.statusbar.view.OutsideAreaFrameLayout;
import com.android.systemui.service.statusbar.view.StatusBarItemDragShadow;
import com.android.systemui.service.statusbar.view.TabLayoutViewHandler;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.android.systemui.util.leak.LeakDetector;
import com.google.android.material.tabs.TabLayout;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;


/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Basic snippet for expanded panel status bar
 */
public final class StatusBarExpandedFragment extends Fragment implements OnShortcutClickListener,
        View.OnClickListener, View.OnDragListener {
    public static final String TAG = StatusBarExpandedFragment.class.getSimpleName();

    private static final String KEY_FRAGMENT_MODE = "StatusBarExpandedFragment_Mode";

    private RecyclerView mStatusBarShortcutList;
    private RecyclerView.ItemDecoration mItemDecoration;
    private StatusBarShortcutAdapter mStatusBarShortcutAdapter = new StatusBarShortcutAdapter();
    private OnClockSettingsClickListener mOnClockSettingsClickListener;
    private ShortcutsChangeRequestCallBack mShortcutsChangeRequestCallBack;
    private ShortcutAppearanceBinder mShortcutBinder;

    private View mDraggedView;
    private TextView mLongReminderTextView, mShortReminderTextView;
    private BroadcastReceiver mActionExpandedBarReceiver;
    private LayoutInflater mLayoutInflater;
    private View mFooterAlphaView;
    private View mArrowLeft;
    private View mArrowRight;
    private ViewGroup mRootView;
    private List<StatusBarShortcut> mShortcutDataSet = new CopyOnWriteArrayList<>();
    private int mItemMargin;
    private int mItemRowMargin;
    private int mItemMarginInProjectionMode;
    private ServiceConnection mMeaaStatusBarServiceConnection;
    private IMeaaStatusBarService mMeaaStatusBarService;
    private CarInMotionManager mCarInMotionManager;
    private CarInMotionManager.CarInMotionListener mCarInMotionListener;
    private String mDisplayType;
    private HorizontalScrollController mHorizontalScrollController;
    private KnobServiceConnection mKnobServiceConnection;
    private ItemIteratorController mIteratorController;
    private KnobServiceConnection.KnobListener mKnobListener;
    private ISMServiceConnection mISMServiceConnection;
    private boolean mIsLeftToRight;
    private RecyclerView.LayoutManager mLayoutManager;
    private TabLayoutViewHandler mTabLayoutViewHandler;
    private TabLayout mTabLayout;
    private TabLayout.OnTabSelectedListener mTabListener;
    private int mMaxShowItemCount;
    private Space mLeftMargin;
    private Space mRightMargin;
    private int mExtendedStatusBarItemsRowCount;
    private int mExtendedStatusBarItemsSpanCount;
    private StatusBarFragment.Mode mMode = StatusBarFragment.Mode.Normal;


    void updateShortcutDataSet(@NonNull List<StatusBarShortcut> dataSet) {
        GLog.d(TAG, "updateShortcutDataSet() called with: dataSet = [" + dataSet + "]");
        if (!dataSet.isEmpty()) {
            mShortcutDataSet.clear();
            if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH) &&
                    dataSet.size() > mMaxShowItemCount) {
                int row = getResources().getInteger(R.integer.extended_statusbar_items_row_count);
                int column = mMaxShowItemCount / row;
                mShortcutDataSet = GridPagerUtils.transformAndFillEmptyData(
                        new TwoRowDataTransform<>(column), dataSet);
            } else {
                mShortcutDataSet.addAll(dataSet);
            }

            updateDataSetInternal();
            if(mTabLayoutViewHandler != null) {
                mTabLayoutViewHandler.updatePagination();
            }
        }
    }

    void updateShortcut(StatusBarShortcut item) {
        for (int i = 0; i < mShortcutDataSet.size(); i++) {
            final StatusBarShortcut shortcut = mShortcutDataSet.get(i);
            if (shortcut != null) {
                final String packageName = shortcut.getPackageName();
                if (packageName != null) {
                    if (packageName.equals(item.getPackageName())) {
                        mShortcutDataSet.set(i, item);
                        GLog.d(TAG, "updateShortcut() package" + packageName);
                        if (Utils.isTempShortcutPackage(packageName, getContext())) {
                            mStatusBarShortcutAdapter.notifyItemChanged(i, CHANGE_TEMP);
                        } else {
                            mStatusBarShortcutAdapter.notifyItemChanged(i);
                        }
                        break;
                    }
                }
            }
        }
    }

    private void updateDataSetInternal() {
        GLog.d(TAG, "updateDataSetInternal()");
        if (isShortcutDataReady()) {
            mStatusBarShortcutList.setLayoutManager(createLayoutManager());
            mStatusBarShortcutList.setHasFixedSize(true);

            updateItemDecorations();
            initHorizontalScroll();
        }
    }

    private void updateItemDecorations() {
        if (isShortcutDataReady()) {
            int minSpanCount = Math.min(mShortcutDataSet.size(), getSpanCount());
            final RecyclerView.ItemDecoration itemDecoration;

            GLog.d(TAG, "updateItemDecorations, mode=" + mMode);

            if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_7_INCH) &&
                    mMode != StatusBarFragment.Mode.Normal) {
                itemDecoration = new GridSpacingItemDecoration(
                        minSpanCount, new GridSpacingItemDecoration.
                        ItemDecorationSpaces(mItemMarginInProjectionMode, mItemRowMargin),
                        mDisplayType);
            } else {
                itemDecoration = new GridSpacingItemDecoration(
                        minSpanCount, new GridSpacingItemDecoration.
                        ItemDecorationSpaces(mItemMargin, mItemRowMargin),
                        mDisplayType);
            }

            if (mItemDecoration != null) {
                mStatusBarShortcutList.removeItemDecoration(mItemDecoration);
            }
            mItemDecoration = itemDecoration;
            mStatusBarShortcutList.addItemDecoration(itemDecoration);
            GLog.d(TAG, "updateItemDecorations, items count = " + minSpanCount);
            mStatusBarShortcutAdapter.notifyDataSetChanged();
        }
    }

    private boolean isShortcutDataReady() {
        return !mShortcutDataSet.isEmpty() && mStatusBarShortcutList != null
                && mStatusBarShortcutAdapter!=null;
    }


    private RecyclerView.LayoutManager createLayoutManager() {
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_7_INCH)) {
            mLayoutManager = new HorizontalLinearLayoutManager(getContext());
        }
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH)) {
            if (mStatusBarShortcutAdapter !=null && mStatusBarShortcutAdapter.getItemCount() > mMaxShowItemCount) {
                mLayoutManager = new GridLayoutManager(getContext(), getSpanCount(),
                        GridLayoutManager.HORIZONTAL, false);
            } else {
                mLayoutManager = new GridLayoutManager(getContext(), getSpanCount());
            }
        }
        return mLayoutManager;
    }

    private int getSpanCount() {
        if (mStatusBarShortcutAdapter !=null &&
                mStatusBarShortcutAdapter.getItemCount() > mMaxShowItemCount) {
            return mExtendedStatusBarItemsRowCount;
        } else {
            return mExtendedStatusBarItemsSpanCount;
        }
    }

    void updateNotificationIcon() {
        if (isShortcutDataReady()) {
            GLog.d(TAG, "updateNotificationIcon()");
            int notificationIconDrawableResId = NotificationsStateIconController
                    .getInstance().getCurrentExpandedDrawable();

            String targetShortcutId = getContext().getResources()
                    .getString(R.string.meaa_statusbar_shortcut_notification);
            Icon notificationShortcutIcon = Icon.createWithResource(getContext(),
                    notificationIconDrawableResId);
            updateShortcutIcon(targetShortcutId, notificationShortcutIcon);
        } else {
            GLog.d(TAG, "updateNotificationIcon(), shortcutData is not ready");
        }
    }

    private void updateShortcutIcon(String shortcutId, Icon shortcutIcon) {
        for (int i = 0; i < mShortcutDataSet.size(); i++) {
            final StatusBarShortcut shortcut = mShortcutDataSet.get(i);
            if (shortcut != null && shortcutId.equals(shortcut.getUniqueId())) {
                shortcut.setIcon(shortcutIcon);
                mStatusBarShortcutAdapter.notifyItemChanged(i);
                break;
            }
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, "onCreate() called with: savedInstanceState = [" + savedInstanceState + "]");

        mShortcutBinder = new ShortcutAppearanceBinder();
        mLayoutInflater = getContext().getSystemService(LayoutInflater.class);
        mDisplayType = getResources().getString(R.string.display_type);
        mItemMargin = getContext().getResources().getDimensionPixelSize(R.dimen.expanded_item_space);
        mItemMarginInProjectionMode = getContext().getResources().getDimensionPixelSize(R.dimen.expanded_item_space_in_projection);
        mItemRowMargin = getResources().getDimensionPixelSize(R.dimen.expanded_item_row_space);
        mIsLeftToRight = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_LTR;
        mExtendedStatusBarItemsRowCount = getResources().getInteger(R.integer.extended_statusbar_items_row_count);
        mExtendedStatusBarItemsSpanCount = getResources().getInteger(R.integer.extended_statusbar_items_span_count);
        extractInstanceState(savedInstanceState);
        mMaxShowItemCount = (mMode == StatusBarFragment.Mode.Normal) ?
                getResources().getInteger(R.integer.extended_statusbar_max_show_item_count) :
                getResources().getInteger(R.integer.extended_statusbar_max_show_item_in_projection_count);
        initCarInMotion();
    }

    @Override
    public void onResume() {
        super.onResume();
        GLog.d(TAG, "onResume");
        if (mHorizontalScrollController != null) {
            mHorizontalScrollController.resetInitialPosition();
        }
    }

    private void initCarInMotion() {
        mCarInMotionManager = CarInMotionManager.getInstance();
        mCarInMotionListener = isInMotion -> {
            new Handler(Looper.getMainLooper()).post(() -> updateVisibilityReminders(isInMotion));
            MeaaNotificationManager.getInstance().updateVisibleNotification(isInMotion);
        };
        mCarInMotionManager.addCarInMotionListener(mCarInMotionListener);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView() called with: inflater = [" + inflater + "], " +
                "container = [" + container + "], savedInstanceState = [" + savedInstanceState + "]");
        return inflater.inflate(R.layout.meaa_expanded_container, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GLog.d(TAG, "onViewCreated() called with: view = [" + view + "], savedInstanceState = [" + savedInstanceState + "]");
        if (view instanceof ViewGroup) {
            mRootView = (ViewGroup) view;
            initUI(mRootView);
            setMode(mMode);
        }
    }

    private void extractInstanceState(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            final StatusBarFragment.Mode savedMode = (StatusBarFragment.Mode) savedInstanceState.
                    getSerializable(KEY_FRAGMENT_MODE);
            if (savedMode != null) {
                GLog.d(TAG, "onCreate() restore mode: " + mMode);
                mMode = savedMode;
            }
        }
    }


    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        GLog.d(TAG, "onSaveInstanceState() " + outState + " save mode: " + mMode);
        outState.putSerializable(KEY_FRAGMENT_MODE, mMode);
    }

    private void initUI(ViewGroup rootView) {
        GLog.d(TAG, "initUI() called with: rootView = [" + rootView + "]");
        rootView.removeAllViews();
        initMeaaStatusBarService();
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (!isVisible) disableDragAndDrop();
        });
        final View view = mLayoutInflater.inflate(R.layout.meaa_expanded_layout, null);
        int layoutDirection = getResources().getConfiguration().getLayoutDirection();
        view.setLayoutDirection(layoutDirection);
        final FrameLayout settings = view.findViewById(R.id.expanded_settings);
        final TextClock date = view.findViewById(R.id.expanded_date);
        date.setOnClickListener(this);

        settings.setOnClickListener(this);
        mFooterAlphaView = view.findViewById(R.id.expanded_footer_alpha_view);
        mFooterAlphaView.setOnClickListener(this);
        mArrowLeft = view.findViewById(R.id.scroll_left_button);
        mArrowRight = view.findViewById(R.id.scroll_right_button);

        mStatusBarShortcutAdapter.setOnShortcutClickListener(this);
        mStatusBarShortcutList = view.findViewById(R.id.status_bar_shortcut_list);
        mStatusBarShortcutList.setAdapter(mStatusBarShortcutAdapter);
        mStatusBarShortcutList.setNestedScrollingEnabled(false);
        mStatusBarShortcutList.getItemAnimator().setChangeDuration(0);
        mTabLayout = view.findViewById(R.id.shortcuts_tab_layout);

        updateDataSetInternal();
        final View expandedView = view.findViewById(R.id.expanded_layout);
        mLongReminderTextView = view.findViewById(R.id.expanded_long_reminder_text);
        mShortReminderTextView = view.findViewById(R.id.expanded_short_reminder_text);
        mLongReminderTextView.setText(getResources().getString(hmi.common.resources.R.string.
                status_bar_expanded_panel_drag_info_label));
        if (mShortReminderTextView != null) {
            mShortReminderTextView.setText(getResources().getString(hmi.common.resources.R.string.
                    status_bar_expanded_panel_shortcut_info_label));
        }
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_7_INCH)) {
            // CACDF-169197 : Only need for 7" for showing 5 tiles when projection active.
            mLeftMargin = view.findViewById(R.id.left_dummy_space);
            mRightMargin = view.findViewById(R.id.right_dummy_space);
        }

        updateVisibilityReminders(mCarInMotionManager.isCarInMotion());

        expandedView.setOnTouchListener(new OnSwipeTouchListener(rootView.getContext()) {
            @Override
            public void onSwipeTop() {
                LocalBroadcastManager.getInstance(rootView.getContext())
                        .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
            }
        });
        registerActionExpandedBarReceiver();
        rootView.addView(view);
    }

     void setMode(StatusBarFragment.Mode mode) {
        mMode = mode;
        GLog.d(TAG, "setMode=" + mode);
        if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_7_INCH)) {
            GLog.d(TAG, "7inch, setup fragment for mode=: " + mode);
            final int leftMargin;
            final int rightMargin;

            if (mode != StatusBarFragment.Mode.Normal) {
                // Expanded status bar width is larger then usual when projection
                // screen is active. Removing margin layout to accommodate 5 tiles in list.
                mLeftMargin.setVisibility(View.GONE);
                mRightMargin.setVisibility(View.GONE);
                leftMargin = getResources().getDimensionPixelSize(R.dimen.expanded_button_ll_margin_start_in_projection);
                rightMargin = getResources().getDimensionPixelSize(R.dimen.expanded_button_ll_margin_end_in_projection);
                mMaxShowItemCount =
                        getResources().getInteger(R.integer.extended_statusbar_max_show_item_in_projection_count);
            } else {
                mLeftMargin.setVisibility(View.VISIBLE);
                mRightMargin.setVisibility(View.VISIBLE);
                leftMargin = 0;
                rightMargin = 0;
                mMaxShowItemCount =
                        getResources().getInteger(R.integer.extended_statusbar_max_show_item_count);
            }

            LinearLayout listView = mRootView.findViewById(R.id.status_bar_shortcut_list_lay);
            if (listView != null) {
                ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) listView.getLayoutParams();
                p.leftMargin = leftMargin;
                p.rightMargin = rightMargin;

                listView.requestLayout();
                GLog.d(TAG, "onTopPackageNameChange:margins " +
                        "left=" + leftMargin + ",right=" + rightMargin);
            }
            updateItemDecorations();
            if (mHorizontalScrollController != null) {
                mHorizontalScrollController.setMaxShowItem(mMaxShowItemCount);
            }
        }
    }

    private void initHorizontalScroll() {
        if (mArrowLeft == null || mArrowRight == null) {
            GLog.d(TAG, "initHorizontalScroll(): mArrowLeft=" +
                    mArrowLeft + ", mArrowRight=" + mArrowRight);
            return;
        }
        if (mHorizontalScrollController == null) {
            mHorizontalScrollController = new HorizontalScrollController(mStatusBarShortcutList,
                    mArrowLeft, mArrowRight, mTabLayout, mMaxShowItemCount);
            mHorizontalScrollController.setHorizontalScrollListener(() ->
                    AudioManager.getInstance().playRejectionTone());
            mStatusBarShortcutAdapter
                    .registerAdapterDataObserver(mHorizontalScrollController.getDataObserver());
        }

        OutsideAreaFrameLayout outsideAreaView = null;
        if (mRootView != null) {
            outsideAreaView = mRootView.findViewById(R.id.expanded_layout_root_view);
        }

        if (outsideAreaView != null) {
            if (mIteratorController != null) {
                mIteratorController.clear();
            }
            if (TextUtils.equals(mDisplayType, Constants.DISPLAY_TYPE_8_4_INCH) &&
                    mShortcutDataSet.size() > mMaxShowItemCount) {
                mIteratorController = new ItemIteratorController(outsideAreaView,
                        mStatusBarShortcutList, getHorizontalGridLayoutItemIterator(), !mIsLeftToRight);
                mIteratorController.setScrollOffset(mMaxShowItemCount - 1);
            } else {
                mIteratorController = new ItemIteratorController(outsideAreaView,
                        mStatusBarShortcutList, getItemIterator(), !mIsLeftToRight);
            }
        } else {
            GLog.d(TAG, "Can't create IteratorController, outsideAreaView is null");
        }
        if (mKnobServiceConnection == null) {
            mKnobServiceConnection = KnobServiceConnection.getInstance();
            subscribeOnKnobService();
        }
        if (mTabLayoutViewHandler == null) {
            mTabLayoutViewHandler =
                    new TabLayoutViewHandler(mRootView, mStatusBarShortcutList, mMaxShowItemCount);
        }
        mTabLayoutViewHandler.updatePagination();
    }

    private ItemIteratorController.SelectableItemsIterator getItemIterator() {
        return new ItemIteratorController.SelectableItemsIterator() {
            @Override
            public int getNextIndex(int currentIndex) {
                if (isOutOfBounds(currentIndex)) {
                    currentIndex = ItemIteratorController.UNDEFINED;
                }

                int newIndex = currentIndex + 1;
                if (isOutOfBounds(currentIndex)) {
                    newIndex = 0;
                }
                while (!isValid(newIndex)) {
                    newIndex++;
                    if (isOutOfBounds(newIndex)) {
                        return currentIndex;
                    }
                }
                return newIndex;
            }

            @Override
            public int getPreviousIndex(int currentIndex) {
                if (isOutOfBounds(currentIndex)) {
                    // Return first valid index if currentIndex is invalid
                    return getNextIndex(currentIndex);
                }

                int newIndex = currentIndex - 1;
                while (!isValid(newIndex)) {
                    newIndex--;
                    if (isOutOfBounds(newIndex)) {
                        return currentIndex;
                    }
                }
                return newIndex;
            }

            @Override
            public boolean isClickableIndex(int index) {
                return isClickableShortcut(index);
            }

            private boolean isValid(int index) {
                return mShortcutDataSet != null &&
                        index >= 0 && index < mShortcutDataSet.size() &&
                        mShortcutDataSet.get(index) != null &&
                        ShortcutAppearanceBinder
                                .shouldSimulateEnabledAppearance(mShortcutDataSet.get(index));
            }

            private boolean isOutOfBounds(int index) {
                return index < 0 || index >= mStatusBarShortcutAdapter.getItemCount();
            }
        };
    }

    private ItemIteratorController.SelectableItemsIterator getHorizontalGridLayoutItemIterator() {
        return new ItemIteratorController.SelectableItemsIterator() {
            private final int mSpanCount = getSpanCount();
            private final int mColumnCount = mMaxShowItemCount / mSpanCount;

            @Override
            public int getNextIndex(int currentIndex) {
                int newIndex = calculateNextIndex(currentIndex);
                for (int i = newIndex; i < mShortcutDataSet.size(); i = calculateNextIndex(i)) {
                    if (isValid(i)) {
                        return i;
                    }
                }
                return currentIndex;
            }

            @Override
            public int getPreviousIndex(int currentIndex) {
                int newIndex = calculatePreviousIndex(currentIndex);
                for (int i = newIndex; i >= 0; i = calculatePreviousIndex(i)) {
                    if (isValid(i)) {
                        return i;
                    }
                }
                return currentIndex;
            }

            @Override
            public boolean isClickableIndex(int index) {
                return isClickableShortcut(index);
            }

            private int calculateNextIndex(int currentIndex) {
                if (currentIndex == ItemIteratorController.UNDEFINED) {
                    return getCurrentPageFirstIndex();
                }

                int itemsOnPage = mSpanCount * mColumnCount;
                int pageNumber = currentIndex / itemsOnPage;
                int pageLastIndex = (pageNumber + 1) * itemsOnPage - 1;
                int column = currentIndex % mSpanCount;

                int newIndex;
                if (currentIndex == pageLastIndex) {
                    newIndex = currentIndex + 1;
                } else if (currentIndex == getLastColumnStartIndex(itemsOnPage, pageNumber)) {
                    newIndex = pageNumber * itemsOnPage + column + 1;
                } else {
                    newIndex = currentIndex + mSpanCount;
                }
                return newIndex;
            }

            private int calculatePreviousIndex(int currentIndex) {
                if (currentIndex == ItemIteratorController.UNDEFINED) {
                    return getCurrentPageFirstIndex();
                }

                int itemsOnPage = mSpanCount * mColumnCount;
                int pageNumber = currentIndex / itemsOnPage;
                int newIndex;

                if (currentIndex == getCurrentPageFirstIndex()) {
                    newIndex = currentIndex - 1;
                } else if (currentIndex == getCurrentPageFirstIndex() + 1) {
                    newIndex = getLastColumnStartIndex(itemsOnPage, pageNumber);
                } else {
                    newIndex = currentIndex - mSpanCount;
                }
                return newIndex;
            }

            private int getLastColumnStartIndex(int itemsOnPage, int pageNumber) {
                int firstPageLastColumnIndex =
                        (int)Math.ceil(itemsOnPage / ((double) mSpanCount) - 1) * mSpanCount;
                return firstPageLastColumnIndex + itemsOnPage * pageNumber;
            }

            private int getCurrentPageFirstIndex() {
                return mTabLayout.getSelectedTabPosition() * mSpanCount * mColumnCount;
            }

            private boolean isValid(int index) {
                return mShortcutDataSet != null &&
                        index >= 0 && index < mShortcutDataSet.size() &&
                        mShortcutDataSet.get(index) != null &&
                        ShortcutAppearanceBinder
                                .shouldSimulateEnabledAppearance(mShortcutDataSet.get(index));
            }
        };
    }

    private boolean isClickableShortcut(int index) {
        boolean result = true;
        final int position = index;
        if (isShortcutDataReady()) {
            final StatusBarShortcut shortcut = mShortcutDataSet.get(position);
            if (shortcut != null) {
                result = shortcut.isClickable();
            }
        }
        return result;
    }

    private void initMeaaStatusBarService() {
        GLog.d(TAG, "initMeaaStatusBarService()");
        Intent i = new Intent(getContext(), MeaaStatusBarService.class);
        mMeaaStatusBarServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                GLog.d(TAG, "IMeaaStatusBarService connected");
                mMeaaStatusBarService = IMeaaStatusBarService.Stub.asInterface(service);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                GLog.d(TAG, "IMeaaStatusBarService disconnected");
                mMeaaStatusBarService = null;
            }
        };
        getContext().bindService(i, mMeaaStatusBarServiceConnection, Context.BIND_AUTO_CREATE);
    }

    public void setShortcutsChangeRequestCallBack(ShortcutsChangeRequestCallBack c) {
        mShortcutsChangeRequestCallBack = c;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Dependency.get(LeakDetector.class).trackGarbage(mStatusBarShortcutAdapter);
        GLog.d(TAG, "onDestroy() called");
        if (mActionExpandedBarReceiver != null) {
            try {
                LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(mActionExpandedBarReceiver);
            } catch (Exception e) {
                GLog.w(TAG, "registerActionExpandedBarReceiver: ", e);
            }
        }
        if (mStatusBarShortcutList != null) {
            mStatusBarShortcutList.setAdapter(null);
            mStatusBarShortcutAdapter.setOnShortcutClickListener(null);
            mStatusBarShortcutAdapter = null;

        }
        if (mCarInMotionManager != null) {
            mCarInMotionManager.removeCarInMotionListener(mCarInMotionListener);
            mCarInMotionListener = null;
            mCarInMotionManager = null;
        }

        if (mKnobServiceConnection != null) {
            unsubscribeFromKnobService();
            mKnobServiceConnection = null;
        }

        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }

        if (mTabListener != null) {
            mTabLayout.removeOnTabSelectedListener(mTabListener);
            mTabListener = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mDraggedView != null) {
            mDraggedView.cancelDragAndDrop();
        }
        if (mMeaaStatusBarServiceConnection != null) {
            try {
                getContext().unbindService(mMeaaStatusBarServiceConnection);
            } catch (Exception ignored) {
            }
        }

        if (mHorizontalScrollController != null) {
            mHorizontalScrollController.destroy();
            mHorizontalScrollController = null;
        }

        mRootView.findViewById(R.id.expanded_settings).setOnClickListener(null);
        mRootView.findViewById(R.id.expanded_date).setOnClickListener(null);
        mRootView.findViewById(R.id.expanded_layout).setOnTouchListener(null);
        mFooterAlphaView.setOnClickListener(null);
        GLog.d(TAG, "onDestroyView() called");
    }

    public void setOnClockSettingsClickListener(OnClockSettingsClickListener onClockSettingsClickListener) {
        mOnClockSettingsClickListener = onClockSettingsClickListener;
    }

    private void registerActionExpandedBarReceiver() {
        if (mActionExpandedBarReceiver == null) {
            final IntentFilter filter = new IntentFilter(ANIMATION_EXPANDED_BAR_ACTION);
            mActionExpandedBarReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {

                    final String action = Objects.requireNonNull(intent.getExtras()).getString(ANIMATION_EXPANDED_BAR_ACTION);

                    if (TextUtils.equals(action, COLLAPSE_START_EXPANDED_BAR)) {
                        mFooterAlphaView.setVisibility(View.GONE);
                    } else if (TextUtils.equals(action, EXPAND_END_EXPANDED_BAR)) {
                        mFooterAlphaView.setVisibility(View.VISIBLE);
                    }
                }
            };
            LocalBroadcastManager.getInstance(getContext()).registerReceiver(mActionExpandedBarReceiver, filter);
        }
    }

    @Override
    public void onClick(StatusBarShortcut statusBarShortcut) {
        if (statusBarShortcut != null && mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.onShortcutClicked(statusBarShortcut);
                LocalBroadcastManager.getInstance(getContext())
                        .sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
            } catch (RemoteException e) {
                GLog.w(TAG, "onShortcutClicked() failed");
            }
        }
    }

    @Override
    public void onLongClick(StatusBarShortcut statusBarShortcut, ExpandedStatusBarItemView view) {
        if (mCarInMotionManager.isCarInMotion()) {
            return;
        }
        if (view != null && view.getAppIcon() != null) {
            ImageView shortcutIcon = new ImageView(getContext());
            mShortcutBinder.setShortcutIcon(getContext(), shortcutIcon, statusBarShortcut);
            if (shortcutIcon.getDrawable() != null) {
                final StatusBarItemDragShadow shadow = new StatusBarItemDragShadow(view, shortcutIcon.getDrawable());
                final ClipData.Item item = new ClipData.Item(statusBarShortcut.getUniqueId());
                final String[] mimeType = new String[]{EXPANDED_ITEM_MIME_TYPE};
                final ClipData appClipData = new ClipData(statusBarShortcut.getUniqueId(), mimeType, item);

                mDraggedView = view;
                view.startDragAndDrop(appClipData, shadow, null, View.DRAG_FLAG_GLOBAL);
            }
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.expanded_settings || view.getId() == R.id.expanded_date) {
            if (mOnClockSettingsClickListener != null) {
                mOnClockSettingsClickListener.onClockSettingsClicked();
            }
        }
        LocalBroadcastManager.getInstance(getContext()).sendBroadcast(new Intent(COLLAPSE_EXPANDED_BAR_ACTION));
    }

    @Override
    public boolean onDrag(View view, DragEvent dragEvent) {
        boolean result = false;
        switch (dragEvent.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                if (dragEvent.getClipDescription().hasMimeType(EXPANDED_ITEM_MIME_TYPE)) {
                    if (view.equals(mDraggedView)) {
                        onDragStarted((ExpandedStatusBarItemView) view);
                    }
                    result = true;
                }
                break;
            case DragEvent.ACTION_DRAG_ENDED:
                onDragEnded((ExpandedStatusBarItemView) view);
                mDraggedView = null;
                result = true;
                break;
            case DragEvent.ACTION_DROP:
                if (mDraggedView == null) {
                    final ClipData.Item item = dragEvent.getClipData().getItemAt(0);
                    final String droppedItemId = item.getText().toString();
                    return onItemDropped(droppedItemId, view);
                }
                break;
        }
        return result;
    }

    public void disableDragAndDrop() {
        if (mDraggedView != null) {
            GLog.d(TAG, "disableDragAndDrop");
            mDraggedView.cancelDragAndDrop();
        } else {
            GLog.d(TAG, "disableDragAndDrop failed : mDraggedView != null");
        }
    }

    private boolean onItemDropped(String droppedItemId, View view) {
        if (!TextUtils.isEmpty(droppedItemId) && mShortcutsChangeRequestCallBack != null) {
            final StatusBarShortcut shortcutFrom = findShortcutById(droppedItemId);
            if (shortcutFrom != null) {
                final int position = mStatusBarShortcutList.getChildAdapterPosition(view);
                if (position != RecyclerView.NO_POSITION) {
                    final StatusBarShortcut shortcutTo = mShortcutDataSet.get(position);
                    if (shortcutFrom.equals(shortcutTo)) {
                        mShortcutsChangeRequestCallBack.onRemovedShortcut(shortcutFrom);
                    } else {
                        mShortcutsChangeRequestCallBack.onReplaceShortcuts(shortcutFrom, shortcutTo);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private StatusBarShortcut findShortcutById(String id) {
        if (id == null) {
            GLog.w(TAG, "findShortcutById id == null");
            return null;
        }
        for (StatusBarShortcut item : mShortcutDataSet) {
            if (id.equals(item.getUniqueId())) {
                return item;
            }
        }
        return null;
    }

    private void onDragStarted(ExpandedStatusBarItemView draggedView) {
        final ImageView appIcon = draggedView.getAppIcon();
        if (appIcon != null) {
            appIcon.setVisibility(View.INVISIBLE);
        }
        final int count = mStatusBarShortcutAdapter.getItemCount();
        for (int position = 0; position < count; position++) {
            final RecyclerView.ViewHolder holder = mStatusBarShortcutList.findViewHolderForAdapterPosition(position);
            if (holder != null && holder.itemView != draggedView) {
                holder.itemView.setAlpha(0.5f);
            }
        }
    }

    private void onDragEnded(ExpandedStatusBarItemView draggedView) {
        final ImageView appIcon = draggedView.getAppIcon();
        if (appIcon != null) {
            appIcon.setVisibility(View.VISIBLE);
        }
        final int count = mStatusBarShortcutAdapter.getItemCount();
        for (int position = 0; position < count; position++) {
            final RecyclerView.ViewHolder holder = mStatusBarShortcutList.findViewHolderForAdapterPosition(position);
            if (holder != null && holder.itemView != draggedView) {
                holder.itemView.setAlpha(1f);
            }
        }
    }

    private void updateVisibilityReminders(boolean isCarInMotion) {
        mLongReminderTextView.setVisibility(isCarInMotion ? View.INVISIBLE : View.VISIBLE);
        if (isCarInMotion && mDraggedView != null) {
            mDraggedView.cancelDragAndDrop();
        }
    }

    public void setEditMode(boolean isEditMode) {
        GLog.d(TAG, "setExpanded: " + isEditMode);
        if (isEditMode) {
            if (mHorizontalScrollController != null) {
                mHorizontalScrollController.resetInitialPosition();
            }
            initKnobListener();
            subscribeOnKnobService();
        } else {
            unsubscribeFromKnobService();
            if (mIteratorController != null) {
                mIteratorController.unSelectAndUnsubscribe();
            }
            if (mHorizontalScrollController != null) {
                mHorizontalScrollController.resetInitialPosition();
            }
            disableDragAndDrop();
        }
    }

    private void unsubscribeFromKnobService() {
        if (mKnobServiceConnection != null && mKnobListener != null) {
            mKnobServiceConnection.unsubscribe(mKnobListener);
        }
        mKnobListener = null;
    }

    private void subscribeOnKnobService() {
        if (mKnobServiceConnection != null && mKnobListener != null) {
            mKnobServiceConnection.subscribe(mKnobListener);
        }
    }

    private void initKnobListener() {
        mKnobListener = new KnobServiceConnection.KnobListener() {
            @Override
            public void onMoveRight() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.moveRight();
                }
            }

            @Override
            public void onMoveLeft() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.moveLeft();
                }
            }

            @Override
            public void onPressEnter() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.pressEnter();
                }
            }

            @Override
            public void onReleaseEnter() {
                if (mISMServiceConnection.isScreenVisible()) {
                    mIteratorController.releaseEnter();
                }
            }
        };
    }

    final class StatusBarShortcutAdapter extends RecyclerView.Adapter<StatusBarShortcutAdapter.ShortcutViewHolder> implements OnViewItemClickListener {
        private OnShortcutClickListener mOnShortcutClickListener;

        void setOnShortcutClickListener(OnShortcutClickListener onShortcutClickListener) {
            mOnShortcutClickListener = onShortcutClickListener;
        }

        @NonNull
        @Override
        public ShortcutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.expanded_item, parent, false);
            final ShortcutViewHolder viewHolder = new ShortcutViewHolder(view);
            viewHolder.onViewClickListener = StatusBarShortcutAdapter.this;
            view.setOnDragListener(StatusBarExpandedFragment.this);
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(@NonNull ShortcutViewHolder holder, int position) {
            setItemView(holder, position, false);
        }

        @Override
        public void onBindViewHolder(@NonNull ShortcutViewHolder holder, int position, @NonNull List<Object> payloads) {
            if (!payloads.isEmpty() && payloads.contains(CHANGE_FOCUS)) {
                setItemViewBackground(position, holder.itemView);
                setItemTitleView(position, holder.shortcutTitle);
                setShortcutIcon(position, holder.shortcutIcon);
            } else if (!payloads.isEmpty() && payloads.contains(CHANGE_SELECTION)) {
                setItemViewBackground(position, holder.itemView);
                setItemTitleView(position, holder.shortcutTitle);
                setShortcutIcon(position, holder.shortcutIcon);
            } else if (!payloads.isEmpty() && payloads.contains(CHANGE_TEMP)) {
                setItemView(holder, position, true);
            } else {
                super.onBindViewHolder(holder, position, payloads);
            }
        }

        private void setItemViewBackground(int itemPosition, View itemView) {
            final StatusBarShortcut shortcutItem = mShortcutDataSet.get(itemPosition);
            if (shortcutItem == null) {
                return;
            }
            itemView.setBackground(ShortcutAppearanceBinder.
                    getBackground(itemView.getContext(), shortcutItem,
                            isFocused(itemPosition), isSelected(itemPosition)));
        }

        private void setItemView(@NonNull ShortcutViewHolder holder, int position, boolean isUpdateFromTemp) {
            final StatusBarShortcut shortcutItem = mShortcutDataSet.get(position);
            if (shortcutItem == null) {
                holder.itemView.setVisibility(View.GONE);
                return;
            }
            holder.itemView.setVisibility(View.VISIBLE);

            if (!isUpdateFromTemp) {
                setItemViewBackground(position, holder.itemView);
            }
            setShortcutIcon(position, holder.shortcutIcon);
            setItemTitleView(position, holder.shortcutTitle);
            holder.itemView.setSoundEffectsEnabled(ShortcutAppearanceBinder.shouldSimulateEnabledAppearance(shortcutItem));
            holder.itemView.setClickable(shortcutItem.isClickable());
            holder.itemView.setOnClickListener(shortcutItem.isClickable() ? holder : null);
        }

        private void setShortcutIcon(int itemPosition, ImageView shortcutIconView) {
            final StatusBarShortcut shortcutItem = mShortcutDataSet.get(itemPosition);
            if (shortcutItem == null) {
                return;
            }
            Context context = shortcutIconView.getContext();
            mShortcutBinder.setShortcutIcon(context, shortcutIconView, shortcutItem,
                    isFocused(itemPosition), isSelected(itemPosition));
            if (shortcutItem.isSecondPartyApp()) {
                shortcutIconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            } else {
                shortcutIconView.setScaleType(ImageView.ScaleType.CENTER);
            }
        }

        private void setItemTitleView(int itemPosition, TextView shortcutTitleView) {
            final StatusBarShortcut shortcutItem = mShortcutDataSet.get(itemPosition);
            if (shortcutItem == null) {
                return;
            }
            Context context = shortcutTitleView.getContext();

            shortcutTitleView.setText(Utils.getStatusBarShortcutTitle(context, shortcutItem));
            shortcutTitleView.setEnabled(shortcutItem.isEnabled());
            shortcutTitleView.setTextColor(ShortcutAppearanceBinder.
                    getLabelColor(context, shortcutItem, isFocused(itemPosition), isSelected(itemPosition)));
        }

        @Override
        public int getItemCount() {
            return mShortcutDataSet.size();
        }

        @Override
        public void onClick(RecyclerView.ViewHolder holder, View view) {
            if (mOnShortcutClickListener != null && holder.itemView.isClickable()) {
                final int position = holder.getAdapterPosition();
                final StatusBarShortcut shortcut = mShortcutDataSet.get(position);
                if (shortcut != null && shortcut.isClickable()) {
                    mOnShortcutClickListener.onClick(shortcut);
                }
            }
        }

        @Override
        public void onLongClick(RecyclerView.ViewHolder holder, View view) {
            if (mOnShortcutClickListener != null) {
                final int position = holder.getAdapterPosition();
                final StatusBarShortcut shortcut = mShortcutDataSet.get(position);
                if (shortcut != null && view instanceof ExpandedStatusBarItemView) {
                    mOnShortcutClickListener.onLongClick(shortcut, (ExpandedStatusBarItemView) view);
                }
            }
        }

        class ShortcutViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
            TextView shortcutTitle;
            ImageView shortcutIcon;
            OnViewItemClickListener onViewClickListener;

            ShortcutViewHolder(View view) {
                super(view);
                view.setOnLongClickListener(this);
                shortcutTitle = view.findViewById(R.id.item_title);
                shortcutIcon = view.findViewById(R.id.item_icon);
            }

            @Override
            public void onClick(View view) {
                if (onViewClickListener != null) {
                    onViewClickListener.onClick(this, view);
                }
            }

            @Override
            public boolean onLongClick(View view) {
                if (onViewClickListener != null) {
                    onViewClickListener.onLongClick(this, view);
                }
                return false;
            }
        }
    }

    private boolean isFocused(int itemPosition) {
        return mIteratorController != null && mIteratorController.isFocused(itemPosition);
    }

    private boolean isSelected(int itemPosition) {
        return mIteratorController != null && mIteratorController.isSelected(itemPosition);
    }

    interface ShortcutsChangeRequestCallBack {
        void onReplaceShortcuts(StatusBarShortcut from, StatusBarShortcut to);

        void onRemovedShortcut(StatusBarShortcut s);
    }
}

interface OnClockSettingsClickListener {
    void onClockSettingsClicked();
}

interface OnViewItemClickListener {
    void onClick(RecyclerView.ViewHolder holder, View view);

    void onLongClick(RecyclerView.ViewHolder holder, View view);
}

interface OnShortcutClickListener {
    void onClick(StatusBarShortcut statusBarShortcut);

    void onLongClick(StatusBarShortcut statusBarShortcut, ExpandedStatusBarItemView itemView);
}
