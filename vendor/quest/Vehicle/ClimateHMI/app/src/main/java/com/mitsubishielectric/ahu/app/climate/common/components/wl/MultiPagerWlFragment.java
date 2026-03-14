/**
 * @file MultiPagerWlFragment.java
 * @brief MultiPagerWlFragment provide the tab according to the given view the
 *       {@link pagegroupview_wl_fragment.xml } and arrange the tab according to that.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.wl;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlLoggerConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.ViewPagerAdapter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @breif MultiPagerWlFragment class to provide the different view arrangement for the wl
 *        vehicle model*/
public class MultiPagerWlFragment extends Fragment {

    /**
     * String variable to store out of bound exception log.
     */
    private static final String POSITION_OUT_OF_BOUND = "Position out of bound";

    /**
     * String variable to store multipager is not initialised log.
     */
    private static final String MULTIPAGER_IS_NOT_INITIALISED = "multipager is not initialised";

    /**
     * String variable to store current tab position in log.
     */
    private static final String AND_CURRENT_TAB_IS = "and Current tab is";

    /**
     * Instance of CustomMultiPager to display the fragment.
     */
    private WlCustomMultiPager mCustomMultiPager;

    /**
     * ArrayList objects to store the list of fragments to be displayed.
     */
    private ArrayList<WlPagerFragment> mFragments;

    /**
     * Instance of ViewPagerAdapter class to manage the views.
     */
    private ViewPagerAdapter mViewPagerAdapter;

    /**
     * Instance of IPageChangeListener to notify the page change.
     */
    private MultiPagerFragment.IPageChangeListener mPageChangeListener;

    /**
     * Instance of TabView to display the pager tabs.
     */
    private WlTabView mCustomTabView;

    /**
     * Instance of Parent view that contain the Tabview .
     */
    private RelativeLayout mTabViewParentLayout;

    /**
     * Variable to store initialised status of viewpager.
     */
    private boolean mIsInitialised;

    /**
     * Variable to store initial tab when multipager is loaded.
     */
    private int mInitialPage = CommonControlConstants.FIRST_PAGE;
    /**
     * Common control log instance
     */
    private LogUtility mLogDoginstance;

    /**
     * Variable to to store currently selected tab.
     */
    private int mCurrentTab = CommonControlConstants.FIRST_PAGE;

    /**
     *Variable for multipagerFragment add  callback
     */
    private MultiPagerFragment.IMultiPagerAddListener mMultiPagerAddCallback;

    /**
     *Variable for multipager selection highlight width
     */
    private int mTabHighlightWidth = CommonControlConstants.BANK_SCROLLER_INDEX_RESET;

    /**
     * Variable to store initialised status of viewpager.
     */
    private int mTabVisibility = View.VISIBLE;

    /**
     * Constructor
     */
    public MultiPagerWlFragment() {
        mLogDoginstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief This function is called while the fragment loaded in the parent fragment.
     * @param inflater           : To inflate views from this fragment.
     * @param container          : Instance of ViewGroup.
     * @param savedInstanceState : To restore a previous state.
     * @return View: the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.pagegroupview_wl_fragment, null);
        mCustomTabView = view.findViewById(R.id.custom_pager_tabs);
        mCustomMultiPager = view.findViewById(R.id.multi_pager_custom);
        mTabViewParentLayout = view.findViewById(R.id.relative_layout_tab_view);
        mViewPagerAdapter = new ViewPagerAdapter(getFragmentManager());
        mTabViewParentLayout.setVisibility(mTabVisibility);
        if (mFragments != null && !mFragments.isEmpty()) {
            for (int i = CommonControlConstants.FIRST_PAGE; i < mFragments.size(); i++) {
                mViewPagerAdapter.addFragment(i, mFragments.get(i).getFragment(),
                        mFragments.get(i).getFragmentTabName());
                mViewPagerAdapter.setPageStatus(i, mFragments.get(i).getPageStatus());
            }
            mCustomMultiPager.setOffscreenPageLimit(mFragments.size());
            mCustomMultiPager.setAdapter(mViewPagerAdapter);
            mCustomTabView.setTabHighlightWidth(mTabHighlightWidth);
            mCustomTabView.setupWithMultiPager(mCustomMultiPager);
            mTabViewParentLayout.setVisibility(mTabVisibility);
        }
        MultiPagerOnPageChangeListener multiPagerOnPageChangeListener =
                new MultiPagerOnPageChangeListener();
        MultiPagerTabSelectedListener multiPagerTabSelectedListener = new
                MultiPagerTabSelectedListener();
        mCustomMultiPager.addOnPageChangeListener(multiPagerOnPageChangeListener);
        mCustomMultiPager.addOnTabSelectedListener(multiPagerTabSelectedListener);
        BounceViewHelper.addViewPager(mCustomMultiPager);
        return view;
    }

    /**
     * @brief This function to set the tab highlight with.
     * @param  highlightWidth : width of tab highlight .
     */
    public void setTabHighlightWidth(int highlightWidth) {
        mTabHighlightWidth = highlightWidth;
    }

    /**
     * @brief This function returns whether mutipager fragment is initialised or not.
     * @return boolean : True if multipager is initialised, False otherwise.
     */
    public boolean isInitialised() {
        return mIsInitialised;
    }

    /**
     * @brief Function called when view is created.
     * @param view               : The View returned by {@link #onCreateView(LayoutInflater, ViewGroup, Bundle)}.
     * @param savedInstanceState : If non-null, this fragment is being re-constructed.
     *                           from a previous saved state as given here.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mIsInitialised = true;
        if (null != mMultiPagerAddCallback) {
            mMultiPagerAddCallback.onMultiPagerAdded();
        }
        // switching to initial page
        if (mInitialPage != CommonControlConstants.INVALID_PAGE
                && mInitialPage != getCurrentPageIndex()) {
            switchTab(mInitialPage);
        }
    }

    /**
     * @brief Called when the view previously created by {@link #onCreateView} has
     *        been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mIsInitialised = false;
    }

    /**
     * @brief Function to set the IPageChangeListener.
     * @param listener : instance of IPageChangeListener.
     */
    public void addOnPageChangeListener(MultiPagerFragment.IPageChangeListener listener) {
        if (listener != null && mPageChangeListener != listener) {
            mPageChangeListener = listener;
            mLogDoginstance.info(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_PAGE_CHANGE_LISTENER_ADDED);
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_PAGE_CHANGE_LISTENER_NOT_ADDED);
        }
    }

    /**
     * @brief Function to set the initial pager fragments.
     * @param fragments : List of fragments to be created.
     */
    public void setPagerFragments(List<WlPagerFragment> fragments) {
        if (fragments != null && !fragments.isEmpty()) {
            mFragments = (ArrayList<WlPagerFragment>) fragments;
            mLogDoginstance.info(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_PAGE_ADDED);
        } else {
            mLogDoginstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Pager Fragments");
        }
    }

    /**
     * @brief Function to replace any one of the fragment with new one.
     * @param position : Index of existing fragment to be changed.
     * @param fragment : New fragment.
     */
    public void replaceFragment(int position, WlPagerFragment fragment) {
        if (mIsInitialised) {
            if (mViewPagerAdapter.getCount() > position
                    && position >= CommonControlConstants.FIRST_PAGE) {
                mViewPagerAdapter.replaceFragment(position, fragment.getFragment(),
                        fragment.getFragmentTabName(), fragment.getPageStatus());
                int index = 0;
                for (WlPagerFragment pagerFragment : mFragments) {
                    IWlBasePager iBasePager = pagerFragment.getIBaseFragment();
                    if (index == position) {
                        iBasePager.setPagePosition(PagerAdapter.POSITION_NONE);
                    } else {
                        iBasePager.setPagePosition(index);
                    }
                    index++;
                }
                updateViewPager();
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants
                        .MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND);
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_MULTIPAGER_IS_NOT_INITIALISED);
        }
    }

    /**
     * @brief Function to switch the view to given index.
     * @param position : Index of destination page multipager.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        if (mIsInitialised) {
            if (position >= CommonControlConstants.FIRST_PAGE
                    && position < mViewPagerAdapter.getCount()) {
                if (mCustomTabView.getTabStatusAtIndex(position)) {
                    mCustomMultiPager.setCurrentItem(position, false);
                } else {
                    mLogDoginstance.warn(CommonControlLoggerConstants
                            .MULTIPAGER_TAB_SWITCHING_DISABLED_TO, position);
                }
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants.MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND,
                        POSITION_OUT_OF_BOUND);
            }
        } else if (mFragments != null && position >= CommonControlConstants.FIRST_PAGE
                && mFragments.size() > position) {
            if (mFragments.get(position).getPageStatus()) {
                mInitialPage = position;
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants
                        .MULTIPAGER_TAB_SWITCHING_DISABLED_TO, position);
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to update a ViewPager manually. To be called after each fragment update.
     */
    public void updateViewPager() {
        if (mIsInitialised) {
            mViewPagerAdapter.notifyDataSetChanged();
            if (null != mCustomTabView) {
                mCustomTabView.setSelectedIndicatorColor(getActivity().getResources()
                        .getColor(hmi.common.resources.R.color.color_master_background_highlight_1));
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
    }

    /**
     * @brief Function to remove a fragment from the current view.
     * @param position : Index of fragment to be removed.
     */
    public void removeFragment(int position) {
        boolean updateTabPosition;
        if (mIsInitialised) {
            int adapterCount = mViewPagerAdapter.getCount();
            if (adapterCount > position && position >= CommonControlConstants.FIRST_PAGE) {
                if (getCurrentPageIndex() != position) {
                    int currentPageIndex = getCurrentPageIndex();
                    // viewpager does not decrement active tab unless it was last item
                    updateTabPosition = position < currentPageIndex
                            && currentPageIndex != adapterCount - 1;
                    mViewPagerAdapter.removeFragment(position);
                    resetFragmentPositions();
                    updateViewPager();
                    if (updateTabPosition) {
                        switchTab(getCurrentPageIndex() - 1);
                    }
                } else {
                    mLogDoginstance.warn(CommonControlLoggerConstants
                            .MULTIPAGER_FRAGMENT_CANT_REMOVE_ACTIVE_TAB);
                }
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants
                        .MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND);
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
    }

    /**
     * @brief Function to add a new fragment to the list.
     * @param position : Position to which the fragment to be added.
     * @param fragment : New fragment to be added.
     */
    public void addFragment(int position, WlPagerFragment fragment) {
        int pagerCount = mViewPagerAdapter.getCount();
        if (mIsInitialised && pagerCount >= position
                && position >= CommonControlConstants.FIRST_PAGE) {
            mLogDoginstance.info(CommonControlLoggerConstants.MULTIPAGER_FRAGMENT_ADD_AND_DISPLAY_CURRENT_TAB,
                    new Integer[]{position, getCurrentPageIndex()});
            mViewPagerAdapter.addFragment(position, fragment.getFragment(),
                    fragment.getFragmentTabName());
            resetFragmentPositions();
            updateViewPager();
            mLogDoginstance.info(CommonControlLoggerConstants.MULTIPAGER_FRAGMENT_ADD_AND_DISPLAY_CURRENT_TAB,
                    new Integer[]{position, getCurrentPageIndex()});
            if (position <= getCurrentPageIndex()) {
                switchTab(getCurrentPageIndex() + 1);
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
    }

    /**
     * @brief Function to adjust the tab state enabled or disabled.
     * @param position : Index of tab to be disabled.
     * @param isEnabled : True for enabling, False for disabling.
     */
    public void setTabState(int position, boolean isEnabled) {
        TraceLog.entryLog();
        if (mIsInitialised) {
            int currentPageIndex = getCurrentPageIndex();
            int currentTabIndex = currentPageIndex;
            currentPageIndex = changeTabState(position, currentPageIndex,
                    currentTabIndex, isEnabled);
            mCustomMultiPager.setCurrentItem(currentPageIndex, false);
            mFragments.get(position).setPageStatus(isEnabled);
        } else if (mFragments != null && position >= CommonControlConstants.FIRST_PAGE
                && mFragments.size() > position) {
            if (position != mInitialPage) {
                mFragments.get(position).setPageStatus(isEnabled);
            } else if (isEnabled) {
                mFragments.get(position).setPageStatus(true);
            } else {
                TraceLog.log(Log.DEBUG, Constants.TAG, "Initila page.");
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to adjust multiple tab's state enabled or disabled.
     * @param positions : ArrayList of tab indexes to be enabled or disabled.
     * @param isEnabled : True for enabling, False for disabling.
     */
    public void setTabState(ArrayList<Integer> positions, boolean isEnabled) {
        TraceLog.entryLog();
        if (mIsInitialised) {
            int currentTabIndex = getCurrentPageIndex();
            int currentPageIndex = currentTabIndex;
            for (int position : positions) {
                currentPageIndex = changeTabState(position, currentPageIndex,
                        currentTabIndex, isEnabled);
                mFragments.get(position).setPageStatus(isEnabled);
            }
            mCustomMultiPager.setCurrentItem(currentPageIndex, false);
        } else if (mFragments != null) {
            for (int position : positions) {
                if (position >= CommonControlConstants.FIRST_PAGE
                        && mFragments.size() > position) {
                    if (position != mInitialPage) {
                        mFragments.get(position).setPageStatus(isEnabled);
                    } else if (isEnabled) {
                        mFragments.get(position).setPageStatus(true);
                    }  else {
                        TraceLog.log(Log.DEBUG, Constants.TAG, "Initila page.");
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, MULTIPAGER_IS_NOT_INITIALISED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which gets the status of the Tab.
     * @param position : Position of the fragment.
     * @return boolean : True if tab is enabled, False if otherwise.
     */
    public boolean getTabStatus(int position) {
        TraceLog.entryLog();
        boolean pageStatus = false;
        if (null != mViewPagerAdapter) {
            pageStatus = mViewPagerAdapter.getPageStatus(position);
        }
        TraceLog.exitLog();
        return pageStatus;
    }

    /**
     * @brief Function to set title of page
     * @param position : Index of tab for which title should be changed.
     * @param title : New tab title.
     */
    public void setTabTitleAt(int position, String title) {
        TraceLog.entryLog();
        if (title != null && !title.isEmpty()) {
            if (mIsInitialised) {
                if (position >= CommonControlConstants.FIRST_PAGE) {
                    if (position < mViewPagerAdapter.getCount()) {
                        mViewPagerAdapter.setPageTitle(position, title);
                    }
                    if (position < mCustomTabView.getTabCount()) {
                        mCustomTabView.getTabAtIndex(position).setTabTitle(title);
                    }
                    if (position < mFragments.size()) {
                        mFragments.get(position).setFragmentTabName(title);
                    }
                }
            } else if (mFragments != null && position >= CommonControlConstants.FIRST_PAGE
                    && mFragments.size() > position) {
                mFragments.get(position).setFragmentTabName(title);
            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG, MULTIPAGER_IS_NOT_INITIALISED);
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "page title not set, received empty title");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : For Enable/ Disable MultiPager tabView.The Multipager swipe will be
     *          enabled or disabled based on the value of tabVisibility.
     * @param tabVisibility : True-Enable the MultiPager tabView and swipe behavior
     *                        False-Disable the MultiPager tabView and swipe behavior
     */
    public void setMultiPagerTabVisibility(boolean tabVisibility) {
        mTabVisibility = (tabVisibility ? View.VISIBLE : View.GONE);
        if (mIsInitialised && null != mCustomMultiPager) {
            mCustomMultiPager.setMultiPagerSwipeEnabled(tabVisibility);
            mTabViewParentLayout.setVisibility(mTabVisibility);
        }
    }

    /**
     * @brief : For Enable/ Disable MultiPager tab.he Multipager swipe will be enabled or
     *          disabled based on the value of enableSwipe.
     * @param tabVisibility : True-Enable the MultiPager tab, False- Disable the MultiPager tab
     * @param enableSwipe : True-Enable swipe, False-Disable swipe.
     */
    public void setMultiPagerTabVisibility(boolean tabVisibility, boolean enableSwipe) {
        mTabVisibility = (tabVisibility ? View.VISIBLE : View.GONE);
        if (mIsInitialised && null != mCustomMultiPager) {
            mCustomMultiPager.setMultiPagerSwipeEnabled(enableSwipe);
            mTabViewParentLayout.setVisibility(mTabVisibility);
        }
    }

    /**
     * @brief : For Enable/ Disable  Multipager swipe.
     * @param status : True-Enable swipe, False-Disable swipe.
     */
    public void enableDisableMultiPagerSwipe(boolean status) {
        if (mIsInitialised && null != mCustomMultiPager) {
            mCustomMultiPager.setMultiPagerSwipeEnabled(status);
        }
    }

    /**
     * @brief Function to adjust multiple tab's state enabled or disabled.
     * @param position : Position of the tab to be enabled or disabled.
     * @param currentPageIndex : Index of currently selected tab
     * @param currentTabIndex : True for enabling, False for disabling.
     * @param isEnabled : True for enabling, False for disabling.
     * @return int: Index of currently selected page in multipager.
     */
    private int changeTabState(int position, int currentPageIndex,
                               int currentTabIndex, boolean isEnabled) {
        TraceLog.entryLog();
        int adapterCount = mViewPagerAdapter.getCount();
        if (adapterCount > position && position >= CommonControlConstants.FIRST_PAGE) {
            if (currentTabIndex != position) {
                if (isEnabled != mViewPagerAdapter.getPageStatus(position)) {
                    // viewpager does not decrement active tab unless it was last item
                    boolean decrementPagePosition = position < currentTabIndex
                            && currentTabIndex != adapterCount - 1
                            && !isEnabled;
                    mCustomTabView.setTabState(position, isEnabled);
                    mViewPagerAdapter.setPageStatus(position, isEnabled);
                    if (decrementPagePosition) {
                        currentPageIndex--;
                    }
                    boolean incrementPagePosition = position < currentTabIndex && isEnabled;
                    if (incrementPagePosition) {
                        currentPageIndex++;
                        TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                                "Increment Page Position on enabling tab.");
                    }
                } else {
                    TraceLog.log(Log.WARN, CommonControlConstants.TAG, "No change in tab state");
                }
            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                        "setting state of active tab is not supported");
            }
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, POSITION_OUT_OF_BOUND);
        }
        TraceLog.exitLog();
        return currentPageIndex;
    }

    /**
     * @brief Function to get title of page
     * @param position : Index of tab of which title should be changed.
     * @return String : Tab title at index.
     */
    public String getTabTitleAt(int position) {
        String tabTitle = CommonControlConstants.EMPTY_STRING;
        if (mIsInitialised) {
            if (position >= CommonControlConstants.FIRST_PAGE
                    && position < mViewPagerAdapter.getCount()) {
                tabTitle = mViewPagerAdapter.getPageTitle(position).toString();
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants
                        .MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND);
            }
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
        return tabTitle;
    }

    /**
     * @brief Function to get currently displayed page in multipager.
     * @return int : Index of currently selected tab in multipager.
     */
    public int getCurrentPageIndex() {
        int pageIndex = CommonControlConstants.INVALID_PAGE;
        if (mIsInitialised) {
            pageIndex = mCustomMultiPager.getCurrentItem();
        } else {
            mLogDoginstance.warn(CommonControlLoggerConstants
                    .MULTIPAGER_FRAGMENT_NOT_INITIALISED);
        }
        return pageIndex;
    }

    /**
     * @brief : Reset fragment positions to POSITION_NONE
     */
    private void resetFragmentPositions() {
        for (WlPagerFragment pagerFragment : mFragments) {
            IWlBasePager iBasePager = pagerFragment.getIBaseFragment();
            iBasePager.setPagePosition(PagerAdapter.POSITION_NONE);
        }
    }

    /**
     * @brief : Register for multipagerFragment addListener
     * @param iMultiPagerAddListener : Multipager Add Listener
     */
    public void setMultiPagerAddListener(MultiPagerFragment.IMultiPagerAddListener iMultiPagerAddListener) {
        mMultiPagerAddCallback = iMultiPagerAddListener;
    }

    /**
     * @brief Callback interface for responding to changing of the selected page.
     */
    public interface IPageChangeListener {
        /**
         * @brief This method will be invoked when a page is selected.
         * @param position : Position of the selected page.
         */
        void onPageSelected(int position);
    }

    /**
     * @brief Callback interface for MultiPagerFragment add.
     */
    public interface IMultiPagerAddListener {
        /**
         * @brief This method will be called when the multipager view has created.
         */
        void onMultiPagerAdded();
    }

    /**
     * @brief Class implementing OnPageChangeListener of viewpager.
     *        provide callback to multipager fragments when selected and unselected.
     */
    private class MultiPagerOnPageChangeListener implements ViewPager.OnPageChangeListener {

        /**
         * @brief This method will be invoked when a new page becomes selected.
         * @param position : Position index of the new selected page.
         */
        @Override
        public void onPageSelected(int position) {
            TraceLog.entryLog();
            int viewPagerPageSize = mViewPagerAdapter
                    .getCount();
            if (mViewPagerAdapter.getCount() > position
                    && position >= CommonControlConstants.FIRST_PAGE && mViewPagerAdapter
                    .getPageStatus(position)) {
                proceedWithTabChange(position);
            } else if (!mViewPagerAdapter
                    .getPageStatus(position)) {
                if (position < mCurrentTab && position
                        > CommonControlConstants.FIRST_PAGE) {
                    for (int index = position - 1; index
                            >= CommonControlConstants.FIRST_PAGE; index--) {
                        if (mViewPagerAdapter
                                .getPageStatus(index)) {
                            proceedWithTabChange(index);
                            break;
                        } else {
                            ViewCompat
                                    .postInvalidateOnAnimation(mCustomTabView.getTabAtIndex(index));
                        }
                    }
                } else if (position > mCurrentTab && position < viewPagerPageSize) {
                    for (int index = position + 1; index <= viewPagerPageSize; index++) {
                        if (mViewPagerAdapter
                                .getPageStatus(index)) {
                            proceedWithTabChange(index);
                            break;
                        } else {
                            ViewCompat
                                    .postInvalidateOnAnimation(mCustomTabView.getTabAtIndex(index));
                        }
                    }
                }  else {
                    TraceLog.log(Log.DEBUG, Constants.TAG, "Not valid tab.");
                }

            } else {
                TraceLog.log(Log.WARN, CommonControlConstants.TAG, POSITION_OUT_OF_BOUND);
            }
            mCustomMultiPager.setCurrentItem(mCurrentTab);
            TraceLog.exitLog();
        }

        /**
         * @brief : For animating the tab selected indicator and place it in the selected tab
         * @param position : tab position
         */
        private void proceedWithTabChange(int position) {
            if (position != mCurrentTab) {
                mCurrentTab = position;
                int size = mViewPagerAdapter.getCount();
                for (int index = CommonControlConstants.FIRST_PAGE; index < size; index++) {
                    if (position != index && mViewPagerAdapter.getPageStatus(index)) {
                        Fragment pagerFragment = mViewPagerAdapter.getItem(index);
                        ((IWlBasePager) pagerFragment).onPageUnSelected();
                        mCustomTabView.getTabAtIndex(index).setSelected(false);
                    }
                }
                ((IWlBasePager) mViewPagerAdapter.getItem(position)).onPageSelected();
                if (mPageChangeListener != null) {
                    mPageChangeListener.onPageSelected(position);
                    mCustomTabView.getTabAtIndex(position).setSelected(true);
                }
            } else {
                mLogDoginstance.warn(CommonControlLoggerConstants
                        .MULTIPAGER_FRAGMENT_POSITION_OUT_OF_BOUND);
            }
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
        public void onPageScrolled(int position, float positionOffset,
                                   int positionOffsetPixels) {
            // Overridden method. No functionality as per current scope
        }

        /**
         * @brief Called when the scroll state changes. Useful for discovering when the user
         *        begins dragging, when the pager is automatically settling to the current page,
         *        or when it is fully stopped/idle.
         * @param state : The new scroll state which can be.
         *        ViewPager.SCROLL_STATE_IDLE: Indicates that the pager is in an idle, settled state.
         *        The current page is fully in view and no animation is in progress.
         *        SCROLL_STATE_DRAGGING: Indicates that the pager is currently being dragged by the user.
         *        SCROLL_STATE_SETTLING: Indicates that the pager is in the process of settling to a final
         *        position.
         */
        @Override
        public void onPageScrollStateChanged(int state) {
            // Overridden method. No functionality as per current scope
        }
    }

    /**
     * @brief Class implementing ITabSelectedListener of TabView.
     *        provide callback to multiPager fragments when tab is clicked.
     */
    private class MultiPagerTabSelectedListener implements WlTabView.ITabSelectedListener {

        /**
         * @brief : Called when a tab enters the selected state.
         * @param tab : The tab that was selected.
         */
        @Override
        public void onTabSelected(WlTabItemView tab) {

        }

        /**
         * @brief : Called when a tab exits the selected state.
         * @param tab : The tab that was unselected.
         */
        @Override
        public void onTabUnselected(WlTabItemView tab) {

        }

        /**
         * @brief : Called when a tab that is already selected is chosen again by the user.
         *        Some applications may use this action to return to the top level of a category.
         * @param tab The tab that was reselected.
         */
        @Override
        public void onTabReselected(WlTabItemView tab) {

        }

        /**
         * @brief : Called when a tab is clicked.Click may happen to enabled or disabled tab.
         * @param tabPosition : The tab that was clicked.
         * @param tabStatus : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab.
         */
        @Override
        public void onTabClicked(int tabPosition, boolean tabStatus) {
            if (mViewPagerAdapter.getCount() > tabPosition
                    && tabPosition >= CommonControlConstants.FIRST_PAGE) {
                ((IWlBasePager) mViewPagerAdapter.getItem(tabPosition)).onTabClicked(tabStatus);
            }
        }

        /**
         * @brief : Called when a tab is clicked.Click may happen to enabled or disabled tab.
         * @param tab : Tabview on which click event happened.
         * @param tabPosition : Tab position that was clicked.
         * @param tabStatus : The status of the clicked tab.True-Enabled Tab,False-Disabled Tab.
         */
        @Override
        public void onTabClicked(WlTabItemView tab, int tabPosition, boolean tabStatus) {
            if (mViewPagerAdapter.getCount() > tabPosition
                    && tabPosition >= CommonControlConstants.FIRST_PAGE) {
                ((IWlBasePager) mViewPagerAdapter.getItem(tabPosition)).onTabClicked(tab, tabStatus);
            }
        }

        /**
         * @brief : This method will be called when a page in the view pager start swiping.
         * @param tabPosition : Currently selected page position.
         */
        @Override
        public void onPageSwipeInitiated(int tabPosition) {
            if (null != mViewPagerAdapter && mViewPagerAdapter.getCount() > tabPosition
                    && tabPosition >= CommonControlConstants.FIRST_PAGE) {
                ((IWlBasePager) mViewPagerAdapter.getItem(tabPosition)).onPageSwipeInitiated();
            }
        }

        /**
         * @brief : Called when a tab is touched.Touch may happen to enabled or disabled tab.
         * @param tabPosition : The tab that was touched.
         * @param tabStatus : The status of the touched tab.True-Enabled Tab,False-Disabled Tab.
         */
        @Override
        public void onTabTouched(WlTabItemView tab, int tabPosition, boolean tabStatus) {
            if (mViewPagerAdapter.getCount() > tabPosition
                    && tabPosition >= CommonControlConstants.FIRST_PAGE) {
                ((IWlBasePager) mViewPagerAdapter.getItem(tabPosition)).onTabTouched(tab, tabStatus);
            }
        }
    }
}
