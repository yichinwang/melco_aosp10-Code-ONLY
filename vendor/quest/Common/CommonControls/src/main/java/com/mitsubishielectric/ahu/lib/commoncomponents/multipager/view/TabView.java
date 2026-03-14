/**
 * @file        TabView.java
 * @brief       This class creates a tab view to work with multipager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jerin Jose
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view;

import static androidx.viewpager.widget.ViewPager.SCROLL_STATE_IDLE;
import static androidx.viewpager.widget.ViewPager.SCROLL_STATE_SETTLING;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.database.DataSetObserver;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;

import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.ViewCompat;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.lib.commoncomponents.R;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;


/**
 * @brief This class creates tab view to work complementary with CustomMultiPager class
 */
public class TabView extends LinearLayout {

    /**
     * Starting index of pager adapter
     */
    private static final int PAGER_ADAPTER_START_INDEX = 0;

    /**
     * Empty count of pager adapter
     */
    private static final int PAGER_ADAPTER_EMPTY_COUNT = 0;

    /**
     * Width of tab item to match layout weight constraints
     */
    private static final int TAB_ITEM_WIDTH_MATCH_CONSTRAINTS = 0;

    /**
     * layout Weight of single tabItem
     */
    private static final int TAB_ITEM_WEIGHT = 1;

    /**
     * Tab Count when no tabs items are present.
     */
    private static final int TAB_COUNT_EMPTY = 0;

    /**
     * Animation duration for tab switching
     */
    private static final int ANIMATION_DURATION = 300;

    /**
     * Invalid start and end position of tab item
     */
    private static final int INVALID_POSITION = -1;

    /**
     * Default position offset for tab position indicator
     */
    private static final float DEFAULT_TAB_POSITION_OFFSET = 0F;

    /**
     * Variable to keep pager adapter of multipager
     */
    ViewPagerAdapter mPagerAdapter;

    /**
     * Tab indicator Default width
     */
    private int mTabIndicatorDefaultWidth = (int) getResources().getDimension(R.dimen.tab_indicator_default_width);

    /**
     * Tab indicator Margin
     */
    private int mTabIndicatorMargin = (int) getResources()
            .getDimension(hmi.common.resources.R.dimen.dimen_master_tab_bt_highlighted_padding);

    /**
     * List of listeners for tab selection events.
     */
    private final ArrayList<ITabSelectedListener> mTabSelectionListeners = new ArrayList<>();

    /**
     * Variable for storing reference to associated multipager.
     */
    private CustomMultiPager mMultiPager;

    /**
     * Listener implementation for page change events for multipager.
     */
    private TabViewOnPageChangeListener mTabViewOnPageChangeListener;

    /**
     * Tab selection listener for multipager
     */
    private ITabSelectedListener mTabSelectedListenerForViewPager;

    /**
     * Adapter change listener of multipager for responding to adapter change events.
     */
    private AdapterChangeListener mAdapterChangeListenerForViewPager;

    /**
     * Observer to respond to the changes in pager adapter of multipager
     */
    private DataSetObserver mPagerAdapterObserver;

    /**
     * Variable to track currently selected tab.
     */
    private int mCurrentTab = CommonControlConstants.INVALID_PAGE;

    /**
     * Paint object for drawing Active tab indicator
     */
    private final Paint mSelectedIndicatorPaint;
    /**
     * Logger instance
     */
    private LogUtility mLogUtility;

    /**
     * Page selection offset in the range [0,1) while scrolling
     */
    private double mSelectionOffset;

    /**
     * Variable to track currently selected tab position for animation
     */
    private int mSelectedPosition = CommonControlConstants.INVALID_PAGE;

    /**
     * Tab indicator Default width
     */
    private int mTabWidthFor5Tab = (int) getResources().getDimension(R.dimen.multipager_tab_width_5_tab);

    /**
     * Default tab count
     */
    private int mDefaultTabCount = 4;

    /**
     * Active tab indicator height
     */
    private float mSelectedIndicatorHeight;

    /**
     * Animator object animation of Active tab indicator while tab switching
     */
    private ValueAnimator mIndicatorAnimator;

    /**
     * Active tab indicator left position
     */
    private int mIndicatorLeft = -1;

    /**
     * Active tab indicator right position
     */
    private int mIndicatorRight = -1;

    private int mHidedTabPosition = CommonControlConstants.INVALID_PAGE;

    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;


    /**
     * @brief Constructor for TabItemView.
     * @param context : Application context.
     */
    public TabView(Context context) {
        this(context, null);
        mScreenResolution = ScreenResolution.getInstance(context);
        mLogUtility = LogUtility.getLogInstance();
    }

    /**
     * @brief Constructor for TabView.
     * @param context : Application context.
     * @param attrs : Layout attributes.
     */
    public TabView(Context context, AttributeSet attrs) {
        super(context, attrs);
        TraceLog.entryLog();
        mScreenResolution = ScreenResolution.getInstance(context);
        mLogUtility = LogUtility.getLogInstance();
        setOrientation(LinearLayout.HORIZONTAL);
        setGravity(Gravity.FILL_HORIZONTAL);
        setWillNotDraw(false);
        mSelectedIndicatorPaint = new Paint();
        float tabIndicatorHeight =
                getResources().getDimension(R.dimen.tab_selected_indicator_height);
        setSelectedIndicatorHeight(tabIndicatorHeight);
        setSelectedIndicatorColor(context.getResources()
                .getColor(hmi.common.resources.R.color.color_master_tab_bt_highlight));
        TraceLog.exitLog();
    }

    /**
     * @brief Linear interpolation between startValue and endValue by fraction.
     * @param startValue start value of interpolation range
     * @param endValue end value of interpolation range
     * @param fraction fraction for calculating interpolation
     * @return int: linearly interpolated value by fraction between start and end value
     */
    public static int linearInterpolatedValue(int startValue, int endValue, float fraction) {
        return startValue + Math.round(fraction * (endValue - startValue));
    }

    /**
     * @brief This function to set the tab highlight with.
     * @param  highlightWidth : width of tab highlight .
     */
    public void setTabHighlightWidth(int highlightWidth) {
        if (highlightWidth != CommonControlConstants.BANK_SCROLLER_INDEX_RESET) {
            mTabIndicatorDefaultWidth = highlightWidth;
        }
    }

    /**
     * @param tabTitle : Title of new tab.
     * @brief Function to add new tab at the end.
     */
    public void addTabItem(String tabTitle) {
        TraceLog.entryLog();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT);
        layoutParams.width = TAB_ITEM_WIDTH_MATCH_CONSTRAINTS;
        layoutParams.weight = TAB_ITEM_WEIGHT;
        addView(new TabItemView(getContext(),
                null, this, tabTitle, getTabCount()), layoutParams);
        invalidate();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to add new tab at given index.
     * @param index : Index of new tab.
     * @param tabTitle : Title of new tab.
     */
    public void addTabItem(int index, String tabTitle) {
        addTabItem(index, tabTitle, true);
    }

    /**
     * @brief Function to add new tab with given state in particular index.
     * @param index : Index of new tab.
     * @param tabTitle : Title of new tab.
     * @param status : Status of added tab,True for enabled False otherwise
     */
    public void addTabItem(int index, String tabTitle, boolean status) {
        TraceLog.entryLog();
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                     FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT);
        layoutParams.width = TAB_ITEM_WIDTH_MATCH_CONSTRAINTS;
        layoutParams.weight = TAB_ITEM_WEIGHT;
        addView(new TabItemView(getContext(), null, this, tabTitle, index),
                index, layoutParams);
        invalidate();
        setTabState(index, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to remove a tab from tab view.
     * @param index : Index of tab to be removed.
     */
    public void removeTabItem(int index) {
        TraceLog.entryLog();
        if (index >= CommonControlConstants.FIRST_PAGE && index < getTabCount()) {
            removeViewAt(index);
            if (index < mCurrentTab) {
                mCurrentTab--;
                if (mCurrentTab == CommonControlConstants.INVALID_PAGE
                        && getTabCount() > TAB_COUNT_EMPTY) {
                    mCurrentTab = CommonControlConstants.FIRST_PAGE;
                }
                if (mCurrentTab >= CommonControlConstants.FIRST_PAGE
                        && mCurrentTab < getTabCount()) {
                    dispatchTabSelected(getTabAtIndex(mCurrentTab));
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to add new tab with given state in particular index.
     */
    public void updateTabItem(int index, boolean update) {
        TraceLog.entryLog();
        setTabWidthWhileTabHiding(update, index);
        LinearLayout.LayoutParams layoutParams1;
        TabItemView view = getTabAtIndex(index);
        if (update) {
            mHidedTabPosition = index;
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "updateTabItem hiding Tab at : " + index);
            layoutParams1 = new LinearLayout.LayoutParams(
                    0, FrameLayout.LayoutParams.MATCH_PARENT);
        } else {
            mHidedTabPosition = CommonControlConstants.INVALID_PAGE;
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "updateTabItem un hiding Tab at : " + index);
            layoutParams1 = new LinearLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT);
            layoutParams1.width = TAB_ITEM_WIDTH_MATCH_CONSTRAINTS;
            layoutParams1.weight = TAB_ITEM_WEIGHT;
        }
        view.setLayoutParams(layoutParams1);
        TraceLog.exitLog();
    }

    void setTabWidthWhileTabHiding(boolean isTabHiding, int hideTabIndex) {
        int tabCount = mPagerAdapter.getCount();
        if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            if (tabCount > mDefaultTabCount && !isTabHiding) {
                for (int i = 0; i < tabCount; i++) {
                    TabItemView view = getTabAtIndex(i);
                    ConstraintLayout constraintLayout = view
                            .findViewById(R.id.constraint_layout_main);
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) constraintLayout.getLayoutParams();
                    params.width = mTabWidthFor5Tab;
                    constraintLayout.setLayoutParams(params);
                }
            } else {
                for (int i = 0; i < tabCount; i++) {
                    TabItemView view = getTabAtIndex(i);
                    ConstraintLayout constraintLayout = view
                            .findViewById(R.id.constraint_layout_main);
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) constraintLayout.getLayoutParams();
                    params.width = (int) getResources().getDimension(R.dimen.multipager_tab_width);
                    constraintLayout.setLayoutParams(params);
                }
            }
        }
    }

    /**
     * @brief Function returning number of tabs in TabView.
     * @return int : Number of tabs.
     */
    public int getTabCount() {
        return getChildCount();
    }

    /**
     * @brief Function to set tab title at index.
     * @param index : Index of tab.
     * @param tabTitle : tab title at index.
     */
    public void setTabTitleAtIndex(int index, String tabTitle) {
        TraceLog.entryLog();
        if (tabTitle.equals(CommonControlConstants.EMPTY_STRING)) {
            mLogUtility.warn(CommonControlLoggerConstants.TAB_VIEW_TITLE_NOT_SET_EMPTY_TITLE);
            return;
        }
        if (index >= CommonControlConstants.FIRST_PAGE && index < getTabCount()) {
            TabItemView tabItemView = getTabAtIndex(index);
            tabItemView.setTabTitle(tabTitle);
            tabItemView.invalidate();
        } else {
            mLogUtility.warn(CommonControlLoggerConstants.TAB_VIEW_INDEX_OUT_OF_BOUND);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get tab title at index.
     * @param index : Index of tab.
     * @return String : tab title at index.
     */
    public String getTabTitleAtIndex(int index) {
        TraceLog.entryLog();
        String tabTitle = CommonControlConstants.EMPTY_STRING;
        if (index >= CommonControlConstants.FIRST_PAGE && index < getTabCount()) {
            TabItemView tabItemView = getTabAtIndex(index);
            if (tabItemView != null) {
                tabTitle = tabItemView.getTabTitle();
            }
        }
        TraceLog.exitLog();
        return tabTitle;
    }

    /**
     * @brief Function to set tab state.
     * @param index : index of tab.
     * @param isEnabled : True for Enabling tab, False otherwise.
     */
    public void setTabState(int index, boolean isEnabled) {
        TraceLog.entryLog();
        if (getTabCount() > index && index >= CommonControlConstants.FIRST_PAGE) {
            TabItemView tabItemView = getTabAtIndex(index);
            if (tabItemView != null) {
                if (isEnabled && !tabItemView.isEnabled()) {
                    getTabAtIndex(index).setEnabled(true);
                } else if (!isEnabled && tabItemView.isEnabled()) {
                    getTabAtIndex(index).setEnabled(false);
                } else {
                    TraceLog.log(Log.WARN, CommonControlConstants.TAG, "invalid state");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Add a {@link ITabSelectedListener} that will be invoked when tab selection
     *        changes. Components that add a listener should take care to remove it when finished via
     * {@link #removeOnTabSelectedListener(ITabSelectedListener)}
     * @param listener : Listener to add.
     */
    public void addOnTabSelectedListener(@NonNull ITabSelectedListener listener) {
        TraceLog.entryLog();
        if (!mTabSelectionListeners.contains(listener)) {
            mTabSelectionListeners.add(listener);
        } else {
            mLogUtility.warn(CommonControlLoggerConstants.TAB_VIEW_LISTENER_ALREADY_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Remove the given {@link ITabSelectedListener} that was previously added via
     * {@link #addOnTabSelectedListener(ITabSelectedListener)}.
     * @param listener : Listener to remove.
     */
    public void removeOnTabSelectedListener(@NonNull ITabSelectedListener listener) {
        TraceLog.entryLog();
        mTabSelectionListeners.remove(listener);
        TraceLog.exitLog();
    }

    /**
     * @brief Remove all previously added {@link ITabSelectedListener}s.
     */
    public void clearOnTabSelectedListeners() {
        mTabSelectionListeners.clear();
    }

    /**
     * @brief Function to get tab at given index.
     * @param index : Index of tab.
     * @return TabItemView : tab at given index.
     */
    public TabItemView getTabAtIndex(int index) {
        return (TabItemView) getChildAt(index);
    }

    /**
     * @brief Function to initialise tabview with multipager.
     * @param multiPager : Instance of MultiPager class.
     */
    public void setupWithMultiPager(@Nullable final CustomMultiPager multiPager) {
        TraceLog.entryLog();
        setupWithMultiPager(multiPager, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initialise tabview with multipager.
     * @param multiPager : Instance of MultiPager class.
     * @param autoRefresh : True for reflecting changes in multipager adapter.
     */
    public void setupWithMultiPager(@Nullable final CustomMultiPager multiPager,
                                    boolean autoRefresh) {
        TraceLog.entryLog();
        if (mMultiPager != null) {
            // If we've already been setup with a ViewPager, remove us from it
            if (mTabViewOnPageChangeListener != null) {
                mMultiPager.removeOnPageChangeListener(mTabViewOnPageChangeListener);
            }
            if (mAdapterChangeListenerForViewPager != null) {
                mMultiPager.removeOnAdapterChangeListener(mAdapterChangeListenerForViewPager);
            }
        }

        if (mTabSelectedListenerForViewPager != null) {
            // If we already have a tab selected listener for the ViewPager, remove it
            removeOnTabSelectedListener(mTabSelectedListenerForViewPager);
            mTabSelectedListenerForViewPager = null;
        }

        if (multiPager != null) {
            mMultiPager = multiPager;
            final PagerAdapter adapter = multiPager.getAdapter();

            // Add our custom OnPageChangeListener to the ViewPager
            if (mTabViewOnPageChangeListener == null) {
                mTabViewOnPageChangeListener =
                        new TabView.TabViewOnPageChangeListener(this, adapter);
            }

            mTabViewOnPageChangeListener.reset();
            multiPager.addOnPageChangeListener(mTabViewOnPageChangeListener);

            // Now we'll add a tab selected listener to set ViewPager's current item
            mTabSelectedListenerForViewPager =
                    new ViewPagerITabSelectedListener(multiPager,
                            (ViewPagerAdapter) adapter, this);
            addOnTabSelectedListener(mTabSelectedListenerForViewPager);


            if (adapter != null) {
                // Now we'll populate ourselves from the pager adapter, adding an observer if
                // autoRefresh is enabled
                setPagerAdapter(adapter, autoRefresh);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Multipager Adapter");
            }

            // Add a listener so that we're notified of any adapter changes
            if (mAdapterChangeListenerForViewPager == null) {
                mAdapterChangeListenerForViewPager = new TabView.AdapterChangeListener();
            }
            mAdapterChangeListenerForViewPager.setAutoRefresh(autoRefresh);
            multiPager.addOnAdapterChangeListener(mAdapterChangeListenerForViewPager);

        } else {
            // We've been given a null ViewPager so we need to clear out the internal state,
            // listeners and observers
            mMultiPager = null;
            setPagerAdapter(null, false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set multipager adapter to tab layout.
     * @param adapter : Multipager adapter to add.
     * @param addObserver : True for adding observer ,False otherwise.
     */
    public void setPagerAdapter(@Nullable final PagerAdapter adapter, final boolean addObserver) {
        TraceLog.entryLog();
        if (mPagerAdapter != null && mPagerAdapterObserver != null) {
            // If we already have a PagerAdapter, unregister our observer
            mPagerAdapter.unregisterDataSetObserver(mPagerAdapterObserver);
        }
        mPagerAdapter = (ViewPagerAdapter) adapter;
        if (addObserver && adapter != null) {
            // Register our observer on the new adapter
            if (mPagerAdapterObserver == null) {
                mPagerAdapterObserver = new TabView.PagerAdapterObserver();
            }
            adapter.registerDataSetObserver(mPagerAdapterObserver);
        }

        // Finally make sure we reflect the new adapter
        populateFromPagerAdapter();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to know whether an tab is Enabled/Disabled.
     * @param index : index of tab.
     * @return boolean : True if tab is enabled ,False otherwise.
     */
    public boolean getTabStatusAtIndex(int index) {
        boolean tabStatus = false;
        if (index >= CommonControlConstants.FIRST_PAGE && index < getTabCount()) {
            tabStatus = getTabAtIndex(index).isEnabled();
        }
        return tabStatus;
    }

    /**
     * @brief Function called when tab item is selected.
     * @param tabItemView : View of tab item which is selected by user,
     */
    public void tabSelected(TabItemView tabItemView) {
        if (tabItemView != null) {
            if (tabItemView.getTabStatus()) {
                int pageIndex = tabItemView.getIndex();
                mMultiPager.setCurrentItem(pageIndex);
                setSelectedTab(tabItemView.getIndex(), true);
            }
            dispatchTabClicked(tabItemView, tabItemView.getTabStatus());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Tabitemview");
        }
    }

    /**
     * @brief Function called when tab item is selected.
     * @param tabItemView : View of tab item which is selected by user,
     */
    public void tabTouched(TabItemView tabItemView) {
        if (tabItemView != null) {
            dispatchTabTouch(tabItemView, tabItemView.getTabStatus());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Tabitemview");
        }
    }

    /**
     * @brief Function to get selected tab position
     * @return int : Currently selected tab.
     */
    public int getSelectedTab() {
        return mCurrentTab;
    }

    /**
     * @brief Function to select a new tab.
     * @param position : Position of newly selected tab.
     */
    private void setSelectedTab(int position) {
        TraceLog.entryLog();
        if (mCurrentTab != position) {
            if (mCurrentTab == CommonControlConstants.INVALID_PAGE
                             && position >= CommonControlConstants.FIRST_PAGE
                             && position < getTabCount()) {
                mCurrentTab = position;
                getTabAtIndex(position).setSelectedStatus(true);
            } else if (position >= CommonControlConstants.FIRST_PAGE
                                && position < getTabCount()
                                && mCurrentTab != CommonControlConstants.INVALID_PAGE) {
                getTabAtIndex(mCurrentTab).setSelectedStatus(false);
                mCurrentTab = position;
                getTabAtIndex(position).setSelectedStatus(true);
            } else {
                mLogUtility.warn(CommonControlLoggerConstants.TAB_VIEW_INDEX_OUT_OF_BOUND,
                        position);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to select a new tab.
     * @param position : Position of newly selected tab.
     */
    private void setSelectedTab(int position, boolean updateIndicator) {
        TraceLog.entryLog();
        if (!(position >= CommonControlConstants.FIRST_PAGE && position < getTabCount())) {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "tab position out of bound");
            TraceLog.exitLog();
            return;
        }

        final int currentTab = mCurrentTab;
        if (currentTab == position) {
            dispatchTabReselected(getTabAtIndex(position));
            animateToTab(position);
        } else {
            if (updateIndicator) {
                if (currentTab == CommonControlConstants.INVALID_PAGE) {
                    // If we don't currently have a tab, just draw the indicator
                    setScrollPosition(position, DEFAULT_TAB_POSITION_OFFSET, true);
                } else {
                    animateToTab(position);
                    dispatchTabUnselected(getTabAtIndex(currentTab));
                }
                getTabAtIndex(position).setSelected(true);
            }
            mCurrentTab = position;
            dispatchTabSelected(getTabAtIndex(position));

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overriding draw of Linear layout to draw active tab indicator
     * @param canvas : Canvas to draw on.
     */
    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        // Thick colored underline below the current selection
        if (mIndicatorLeft >= 0 && mIndicatorRight > mIndicatorLeft) {
            float top = getHeight() - mSelectedIndicatorHeight;
            float bottom = getHeight();
            canvas.drawRect(mIndicatorLeft, top - mTabIndicatorMargin,
                    mIndicatorRight, bottom - mTabIndicatorMargin, mSelectedIndicatorPaint);
        }
    }

    /**
     * @brief : This method will be called when a page in the view pager start swiping
     * @param position : Currently selected page position
     */
    private void viewPagerSwipeInitiated(int position) {
        if (null != mMultiPager) {
            mMultiPager.onPageSwipeInitiated(position);
        }
    }

    /**
     * @brief :Set the scroll position of the tabs. Calling this method does not update
     *        the selected tab, it is only used for drawing purposes.
     * @param position       : current scroll position
     * @param positionOffset : Value from [0, 1) indicating the offset from position.
     */
    public void setScrollPosition(int position, float positionOffset) {
        TraceLog.entryLog();
        setScrollPosition(position, positionOffset, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Set the scroll position of the tabs. Calling this method does not update
     *        the selected tab, it is only used for drawing purposes.
     * @param position : current scroll position
     * @param positionOffset : Value from [0, 1) indicating the offset from position.
     * @param updateIndicatorPosition : True to update indicator position ,false otherwise.
     */
    private void setScrollPosition(int position,
                                   float positionOffset,
                                   boolean updateIndicatorPosition) {
        TraceLog.entryLog();
        final int roundedPosition = Math.round(position + positionOffset);
        if (roundedPosition < 0 || roundedPosition >= getTabCount()) {
            return;
        }
        // Set the indicator position, if enabled
        if (updateIndicatorPosition) {
            setIndicatorPositionFromTabPosition(position, positionOffset);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to remove all tabs from tab view.
     */
    private void removeAllTabs() {
        TraceLog.entryLog();
        for (int idx = getTabCount() - 1; idx >= CommonControlConstants.FIRST_PAGE; idx--) {
            removeViewAt(idx);
        }
        mCurrentTab = CommonControlConstants.INVALID_PAGE;
        mSelectedPosition = CommonControlConstants.INVALID_PAGE;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to trigger onTabSelected listeners of TabView.ITabSelectedListener.
     * @param tab : TabItem on which listener is acting.
     */
    private void dispatchTabSelected(@NonNull final TabItemView tab) {
        TraceLog.entryLog();
        for (int i = mTabSelectionListeners.size() - 1;
                i >= CommonControlConstants.FIRST_PAGE; i--) {
            mTabSelectionListeners.get(i).onTabSelected(tab);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to trigger onTabClicked listeners of TabView.ITabSelectedListener.
     * @param tab : TabItem on which listener is acting.
     */
    private void dispatchTabClicked(@NonNull final TabItemView tab, boolean tabStatus) {
        TraceLog.entryLog();
        for (int i = mTabSelectionListeners.size() - 1;
             i >= CommonControlConstants.FIRST_PAGE; i--) {
            mTabSelectionListeners.get(i).onTabClicked(tab.getIndex(), tabStatus);
            mTabSelectionListeners.get(i).onTabClicked(tab, tab.getIndex(), tabStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to trigger onTabTouch listeners of TabView.ITabSelectedListener.
     * @param tab : TabItem on which listener is acting.
     */
    private void dispatchTabTouch(@NonNull final TabItemView tab, boolean tabStatus) {
        TraceLog.entryLog();
        for (int i = mTabSelectionListeners.size() - 1;
             i >= CommonControlConstants.FIRST_PAGE; i--) {
            mTabSelectionListeners.get(i).onTabTouched(tab, tab.getIndex(), tabStatus);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Function to trigger onTabUnselected listeners of TabView.ITabSelectedListener.
     * @param tab : TabItem on which listener is acting.
     */
    private void dispatchTabUnselected(@NonNull final TabItemView tab) {
        TraceLog.entryLog();
        for (int i = mTabSelectionListeners.size() - 1;
                i >= CommonControlConstants.FIRST_PAGE; i--) {
            mTabSelectionListeners.get(i).onTabUnselected(tab);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to trigger onTabReselected listeners of TabView.ITabSelectedListener.
     * @param tab : TabItem on which listener is acting.
     */
    private void dispatchTabReselected(@NonNull final TabItemView tab) {
        TraceLog.entryLog();
        for (int i = mTabSelectionListeners.size() - 1;
                i >= CommonControlConstants.FIRST_PAGE; i--) {
            mTabSelectionListeners.get(i).onTabReselected(tab);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to add tabs from pager adapter.
     */
    private void populateFromPagerAdapter() {
        TraceLog.entryLog();
        removeAllTabs();
        TraceLog.log(Log.WARN, CommonControlConstants.TAG, "populateFromPagerAdapter");
        TraceLog.log(Log.WARN, CommonControlConstants.TAG, "populateFromPagerAdapter updating view pager");
        TraceLog.log(Log.WARN, CommonControlConstants.TAG, "populateFromPagerAdapter Hided tab position : "
                + mHidedTabPosition);
        mLogUtility.warn(CommonControlLoggerConstants
                .MULTIPAGER_FRAGMENT_HIDE_TAB, "populateFromPagerAdapter Hided tab position : " + mHidedTabPosition);


        if (mPagerAdapter != null) {
            final int adapterCount = mPagerAdapter.getCount();
            for (int pagerAdapterIndex = PAGER_ADAPTER_START_INDEX;
                 pagerAdapterIndex < adapterCount;
                 pagerAdapterIndex++) {
                String pageTitle = mPagerAdapter.getPageTitle(pagerAdapterIndex).toString();
                boolean pageStatus = mPagerAdapter.getPageStatus(pagerAdapterIndex);
                addTabItem(pagerAdapterIndex, pageTitle, pageStatus);
            }

            if (mMultiPager != null && adapterCount > PAGER_ADAPTER_EMPTY_COUNT) {
                final int currentPageItem = mMultiPager.getCurrentItem();
                if (currentPageItem != getSelectedTab() && currentPageItem < getTabCount()) {
                    setSelectedTab(currentPageItem, true);
                }
            }
            if (mHidedTabPosition != CommonControlConstants.INVALID_PAGE) {
                updateTabItem(mHidedTabPosition, true);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Pager Adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function updates indicator position.
     */
    private void updateIndicatorPosition() {
        final TabItemView selectedTitle = getTabAtIndex(mSelectedPosition);
        int left;
        int right;
        if (selectedTitle != null && selectedTitle.getWidth() > 0) {
            left = selectedTitle.getLeft() + selectedTitle.getTitleLeft();
            right = selectedTitle.getLeft() + selectedTitle.getTitleRight();
            if (mSelectionOffset > 0F && mSelectedPosition < getTabCount() - 1) {
                // Draw the selection partway between the tabs
                int nextTitlePosition = mPagerAdapter.getNextTitlePosition(mSelectedPosition);
                TabItemView nextTitle = getTabAtIndex(nextTitlePosition);
                double nextTitleLeft = nextTitle.getLeft() + nextTitle.getTitleLeft();
                double nextTitleRight = nextTitle.getLeft() + nextTitle.getTitleRight();
                left = (int) (mSelectionOffset * nextTitleLeft + (1.0F - mSelectionOffset) * left);
                right = (int) (mSelectionOffset * nextTitleRight
                        + (1.0F - mSelectionOffset) * right);
            }
        } else {
            left = right = INVALID_POSITION;
            if (selectedTitle == null) {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG, "selectedTitle is NULL");
            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        "selectedTitle width is " + selectedTitle.getWidth());
            }
        }
        setIndicatorPosition(left, right);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set Indicator Color
     * @param color : Color of tab indicator
     */
    public void setSelectedIndicatorColor(@ColorInt int color) {
        TraceLog.entryLog();
        if (mSelectedIndicatorPaint.getColor() != color) {
            mSelectedIndicatorPaint.setColor(color);
            ViewCompat.postInvalidateOnAnimation(this);
        }
    }

    /**
     * @brief Sets the tab indicator's height for the currently selected tab.
     * @param height : Height to use for the indicator in pixels
     */
    private void setSelectedIndicatorHeight(float height) {
        TraceLog.entryLog();
        if (mSelectedIndicatorHeight != height) {
            mSelectedIndicatorHeight = height;
            ViewCompat.postInvalidateOnAnimation(this);
        }
    }

    /**
     * @brief Function to set indicator position while scrolling
     * @param position : Position of tab from which offset is calculated
     * @param positionOffset : offset from tab position in range [0,1)
     */
    private void setIndicatorPositionFromTabPosition(int position, float positionOffset) {
        TraceLog.entryLog();
        if (mIndicatorAnimator != null && mIndicatorAnimator.isRunning()) {
            mIndicatorAnimator.cancel();
        }

        mSelectedPosition = position;
        mSelectionOffset = positionOffset;
        updateIndicatorPosition();
    }

    /**
     * @brief Function to update left and right of tab item indicator
     * @param left : Left position of tab item indicator
     * @param right : Right position of tab item indicator
     */
    private void setIndicatorPosition(int left, int right) {
        TraceLog.entryLog();
        if (left != mIndicatorLeft || right != mIndicatorRight) {
            // If the indicator's left/right has changed, invalidate
            int absDiff = Math.abs(right - left);
            if (absDiff > mTabIndicatorDefaultWidth || absDiff
                    < mTabIndicatorDefaultWidth) {
                int diff = (mTabIndicatorDefaultWidth - (right - left));
                left = left - diff / 2;
                right = right + diff / 2;
            }
            mIndicatorLeft = left;
            mIndicatorRight = right;
            ViewCompat.postInvalidateOnAnimation(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function updating indicator new tab position
     * @param position : New position to which tab must be updated.
     * @param duration : Duration for animation.
     */
    private void animateIndicatorToPosition(final int position, int duration) {
        TraceLog.entryLog();
        if (mIndicatorAnimator != null && mIndicatorAnimator.isRunning()) {
            mIndicatorAnimator.cancel();
        }

        final boolean isRtl = ViewCompat.getLayoutDirection(this)
                == ViewCompat.LAYOUT_DIRECTION_RTL;

        final TabItemView targetView = getTabAtIndex(position);
        if (targetView == null) {
            // If we don't have a view, just update the position now and return
            updateIndicatorPosition();
            return;
        }


        final int targetLeft = targetView.getLeft() + targetView.getTitleLeft();
        final int targetRight = targetView.getLeft() + targetView.getTitleRight();
        final int startLeft;
        final int startRight;

        if (Math.abs(position - mSelectedPosition) <= 1) {
            // If the views are adjacent, we'll animate from edge-to-edge
            startLeft = mIndicatorLeft;
            startRight = mIndicatorRight;
        } else {
            // Else, we'll just grow from the nearest edge
            if (position < mSelectedPosition) {
                // We're going end-to-start
                if (isRtl) {
                    startLeft = startRight = targetLeft;
                } else {
                    startLeft = startRight = targetRight;
                }
            } else {
                // We're going start-to-end
                if (isRtl) {
                    startLeft = startRight = targetRight;
                } else {
                    startLeft = startRight = targetLeft;
                }
            }
        }

        if (startLeft != targetLeft || startRight != targetRight) {
            ValueAnimator animator = mIndicatorAnimator = new ValueAnimator();

            FastOutSlowInInterpolator fastOutSlowInInterpolator = new FastOutSlowInInterpolator();
            animator.setInterpolator(fastOutSlowInInterpolator);
            animator.setDuration(duration);
            animator.setFloatValues(0, 1);
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {

                /**
                 * @brief Notifies the occurrence of another frame of the animation.
                 * @param animator : The animation which was repeated.
                 */
                @Override
                public void onAnimationUpdate(ValueAnimator animator) {
                    final float fraction = animator.getAnimatedFraction();
                    setIndicatorPosition(
                            linearInterpolatedValue(startLeft, targetLeft, fraction),
                            linearInterpolatedValue(startRight, targetRight, fraction));
                }
            });
            animator.addListener(new AnimatorListenerAdapter() {

                /**
                 * @brief Notifies the end of the animation.
                 * @param animator : The animation which reached its end.
                 */
                @Override
                public void onAnimationEnd(Animator animator) {
                    mSelectedPosition = position;
                    mSelectionOffset = 0F;
                }
            });
            animator.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function animating tab view indicator to new position.
     * @param newPosition : new position of tab indicator
     */
    private void animateToTab(int newPosition) {
        TraceLog.entryLog();
        if (newPosition >= CommonControlConstants.FIRST_PAGE && newPosition < getTabCount()) {
            if (getWindowToken() == null || !ViewCompat.isLaidOut(this)) {
                // If we don't have a window token, or we haven't been laid out yet
                // just draw the new position now
                setScrollPosition(newPosition, 0F, true);
                TraceLog.exitLog();
                return;
            }
            // Now animate the indicator
            animateIndicatorToPosition(newPosition, ANIMATION_DURATION);
            TraceLog.exitLog();
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "tab position out of bound");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Called from parent layout when this view should
     *        assign a size and position to each of its children.
     * @param changed : This is a new size or position for this view
     * @param left : Left position, relative to parent
     * @param top : Top position, relative to parent
     * @param right : Right position, relative to parent
     * @param bottom : Bottom position, relative to parent
     */
    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);

        if (mIndicatorAnimator != null && mIndicatorAnimator.isRunning()) {
            // If we're currently running an animation, lets cancel it and start a
            // new animation with the remaining duration
            mIndicatorAnimator.cancel();
            final long duration = mIndicatorAnimator.getDuration();
            animateIndicatorToPosition(mSelectedPosition,
                    Math.round((1F - mIndicatorAnimator.getAnimatedFraction()) * duration));
        } else {
            // If we've been layed out, update the indicator position
            updateIndicatorPosition();
        }
    }

    /**
     * @brief Callback interface invoked when a tab's selection state changes.
     */
    public interface ITabSelectedListener {

        /**
         * @brief Called when a tab enters the selected state.
         * @param tab : The tab that was selected.
         */
        void onTabSelected(TabItemView tab);

        /**
         * @brief Called when a tab exits the selected state.
         * @param tab : The tab that was unselected.
         */
        void onTabUnselected(TabItemView tab);

        /**
         * @brief Called when a tab that is already selected is chosen again by the user.
         *        Some applications may use this action to return to the top level of a category.
         * @param tab The tab that was reselected.
         */
        void onTabReselected(TabItemView tab);

        /**
         * @brief : Called when a tab is clicked.Click may happen to enabled or disabled tab.
         * @param tabPosition : The tab that was clicked.
         * @param tabStatus : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab
         */
        void onTabClicked(int tabPosition, boolean tabStatus);

        /**
         * @brief : This function will be invoked when a tab is clicked in the Multi Pager view.tab may
         *           be in enabled or disabled state.If enabled, status-True and False otherwise.
         * @param tab : Tabview
         * @param tabPosition : Tab position
         * @param status :Status of the tab.true-Enabled, false otherwise
         */
        void onTabClicked(TabItemView tab, int tabPosition, boolean status);

        /**
         * @brief : This method will be called when a page in the view pager start swiping
         * @param tabPosition : Currently selected page position
         */
        void onPageSwipeInitiated(int tabPosition);

        /**
         * @brief : This method will be invoked when a tab in the MultiPager is touched.
         * @param tabPosition : Position of the selected Tab
         * @param status : Status of the tab. tabStatus - True, enabled Else false.
         */
        void onTabTouched(TabItemView tab, int tabPosition, boolean status);
    }

    /**
     * @brief A {@link CustomMultiPager.OnPageChangeListener} class which contains the
     *       necessary calls back to the provided {@link TabView} so that the tab position is
     *       kept in sync.
     * <p>This class stores the provided TabView weakly, meaning that you can use
     * {@link CustomMultiPager#addOnPageChangeListener(CustomMultiPager.OnPageChangeListener)
     * addOnPageChangeListener(OnPageChangeListener)} without removing the listener and
     * not cause a leak.</p>
     */
    public static class TabViewOnPageChangeListener
            implements CustomMultiPager.OnPageChangeListener {
        /**
         * Variable to keep ViewPagerAdapter instance associated with multipager.
         */
        private final ViewPagerAdapter mPagerAdapter;

        /**
         * Variable to keep tabView instance associated with tabView multipager.
         */
        private final WeakReference<TabView> mTabViewRef;

        /**
         * Variable to keep previous scroll state
         */
        private int mPreviousScrollState;

        /**
         * Variable to keep current scroll state
         */
        private int mScrollState;

        /**
         * @brief Constructor with tabView parameter.
         * @param tabView : TabView for receiving.
         */
        public TabViewOnPageChangeListener(TabView tabView, PagerAdapter pagerAdapter) {
            mTabViewRef = new WeakReference<>(tabView);
            mPagerAdapter = (ViewPagerAdapter) pagerAdapter;
        }

        /**
         * @brief Called when the scroll state changes. Useful for discovering when the user
         *        begins dragging, when the pager is automatically settling to the current page,
         *        or when it is fully stopped/idle.
         * @param state : The new scroll state.
         * @see ViewPager#SCROLL_STATE_IDLE
         * @see ViewPager#SCROLL_STATE_DRAGGING
         * @see ViewPager#SCROLL_STATE_SETTLING
         */
        @Override
        public void onPageScrollStateChanged(final int state) {
            mPreviousScrollState = mScrollState;
            mScrollState = state;
        }

        /**
         * @brief This method will be invoked when the current page is scrolled, either as part
         *        of a programmatically initiated smooth scroll or a user initiated touch scroll.
         * @param position : Position index of the first page currently being displayed.
         *                 Page position+1 will be visible if positionOffset is nonzero.
         * @param positionOffset : Value from [0, 1) indicating the offset from the page at position.
         * @param positionOffsetPixels : Value in pixels indicating the offset from position.
         */
        @Override
        public void onPageScrolled(final int position, final float positionOffset,
                                   final int positionOffsetPixels) {
            TraceLog.entryLog();
            final TabView tabView = mTabViewRef.get();
            if (tabView != null) {
                // Update the indicator if we're not settling after being idle. This is caused
                // from a setCurrentItem() call and will be handled by an animation from
                // onPageSelected() instead.
                final boolean updateIndicator = !(mScrollState == SCROLL_STATE_SETTLING
                        && mPreviousScrollState == SCROLL_STATE_IDLE);
                tabView.setScrollPosition(position, positionOffset, updateIndicator);
                tabView.viewPagerSwipeInitiated(position);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function called when a page is selected.
         * @param position : Index of page selected.
         */
        @Override
        public void onPageSelected(final int position) {
            TraceLog.entryLog();
            final TabView tabView = mTabViewRef.get();
            if (tabView != null && tabView.getSelectedTab() != position
                    && position < tabView.getTabCount()) {
                final boolean updateIndicator = mScrollState == SCROLL_STATE_IDLE
                        || (mScrollState == SCROLL_STATE_SETTLING
                        && mPreviousScrollState == SCROLL_STATE_IDLE);
                tabView.setSelectedTab(position, updateIndicator);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function reset scroll state of viewpager
         */
        void reset() {
            mPreviousScrollState = mScrollState = SCROLL_STATE_IDLE;
        }
    }

    /**
     * @brief A {@link ITabSelectedListener} class which contains the necessary calls back
     *        to the provided {@link CustomMultiPager} so that the tab position is kept in sync.
     */
    public static class ViewPagerITabSelectedListener implements ITabSelectedListener {

        /**
         * Variable to keep multipager instance associated with tabView.
         */
        private final CustomMultiPager mCustomMultiPager;

        /**
         * Variable to keep ViewPagerAdapter instance associated with tabView.
         */
        private final ViewPagerAdapter mViewPagerAdapter;

        /**
         * Weak Reference to tabView instance
         */
        private final WeakReference<TabView> mTabViewRef;

        /**
         * @brief Constructor for ViewPagerITabSelectedListener.
         * @param multiPager : multipager instance associated with tabView.
         * @param tabView : TabView instance associated with multipager.
         * @param viewPagerAdapter : ViewpagerAdapter instance associated with viewpager.
         */
        public ViewPagerITabSelectedListener(CustomMultiPager multiPager,
                                             ViewPagerAdapter viewPagerAdapter,
                                             TabView tabView) {
            mCustomMultiPager = multiPager;
            mViewPagerAdapter = viewPagerAdapter;
            mTabViewRef = new WeakReference<>(tabView);
        }

        /**
         * @brief Function called when an tab is selected.
         * @param tab : The tab that was selected.
         */
        @Override
        public void onTabSelected(TabItemView tab) {
            // Overridden method. No functionality as per current scope
        }

        /**
         * @brief Function called when an tab is unselected.
         * @param tab : The tab that was unselected.
         */
        @Override
        public void onTabUnselected(TabItemView tab) {
            // Overridden method. No functionality as per current scope
        }

        /**
         * @brief Function called when an tab is reselected.
         * @param tab : The tab that was reselected.
         */
        @Override
        public void onTabReselected(TabItemView tab) {
            // Overridden method. No functionality as per current scope
        }

        /**
         * Called when a tab is clicked.Click may happen to enabled or disabled tab.
         * @param tabPosition : The tab that was clicked.
         * @param tabStatus : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab
         */
        @Override
        public void onTabClicked(int tabPosition, boolean tabStatus) {
            mCustomMultiPager.onTabClicked(tabPosition, tabStatus);
        }

        /**
         * @brief : This function will be invoked when a tab is clicked in the Multi Pager view.tab may
         *           be in enabled or disabled state.If enabled, status-True and False otherwise.
         * @param tab : Tabview on which click event happened.
         * @param tabPosition : Tab position that was clicked.
         * @param status : Status of the tab.true-Enabled, false otherwise.
         */
        @Override
        public void onTabClicked(TabItemView tab, int tabPosition, boolean status) {
            if (null != mCustomMultiPager) {
                mCustomMultiPager.onTabClicked(tab, tabPosition, status);
            }
        }

        /**
         * @brief : This method will be called when a page in the view pager start swiping
         * @param tabPosition : Currently selected page position
         */
        @Override
        public void onPageSwipeInitiated(int tabPosition) {
            if (null != mCustomMultiPager) {
                mCustomMultiPager.onPageSwipeInitiated(tabPosition);
            }
        }

        /**
         * @brief : Called when a tab is touched. Touch may happen to enabled or disabled tab.
         * @param tabPosition : The tab that was clicked.
         * @param tabStatus   : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab
         */
        @Override
        public void onTabTouched(TabItemView tab, int tabPosition, boolean tabStatus) {
            if (null != mCustomMultiPager) {
                mCustomMultiPager.onTabTouched(tab, tabPosition, tabStatus);
            }
        }
    }

    /**
     * @brief This class is used for observing changes in pager adapter of multipager.
     */
    private class PagerAdapterObserver extends DataSetObserver {

        /**
         * @brief Function called when pager adapter is updated.
         */
        @Override
        public void onChanged() {
            new Handler().post(TabView.this::populateFromPagerAdapter);
        }

        /**
         * @brief Function called when pager adapter is invalidated.
         */
        @Override
        public void onInvalidated() {
            new Handler().post(TabView.this::populateFromPagerAdapter);
        }
    }

    /**
     * @brief This class implements OnAdapterChangeListener interface for multipager.
     */
    private class AdapterChangeListener implements CustomMultiPager.OnAdapterChangeListener {
        /**
         * True for tracking changes in Viewpager adapter, false otherwise.
         */
        private boolean mAutoRefresh;

        /**
         * @brief Function called when multipager adapter is changed.
         * @param viewPager : mulipager instance.
         * @param oldAdapter : old pager adapter.
         * @param newAdapter : new pager adapter.
         */
        @Override
        public void onAdapterChanged(@NonNull ViewPager viewPager,
                                     @Nullable PagerAdapter oldAdapter,
                                     @Nullable PagerAdapter newAdapter) {
            TraceLog.entryLog();
            if (mMultiPager == viewPager) {
                setPagerAdapter(newAdapter, mAutoRefresh);
            }
        }

        /**
         * @brief Function set whether adapter should respond to adapter change events.
         * @param autoRefresh : True for responding ,False otherwise.
         */
        void setAutoRefresh(boolean autoRefresh) {
            TraceLog.entryLog();
            mAutoRefresh = autoRefresh;
        }
    }

}
