/**
 * @file       PresetPopupPagerListAdapterFragment.java.
 * @brief      This file contains implementation
 *             of PresetPopupPagerListAdapterFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Archana VG.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.view.PresetPopupPageFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PresetPopupPagerListFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * State pager adapter class to handle the items in the view pager.
 * @param <T> Generic implementation for the adapter.
 */
public class PresetPopupPagerListAdapter<T> extends FragmentStatePagerAdapter {

    /**
     * Constant default value for vertical spacing.
     */
    private static int sDefaultVerticalSpacing = 16;

    /**
     * Constant default value for horizontal spacing.
     */
    private static int sDefaultHorizondalSpacing = 16;

    /**
     * Default constant value for list item.
     */
    private static final String DEFAULT_ITEM = "Sample Item";

    /**
     * Instance of the pager fragment.
     */
    private PresetPopupPagerListFragment mPagerListFragment;

    /**
     * Array list to hold the fragment object.
     */
    private List<PresetPopupPageFragment> mPageFragments = new ArrayList<PresetPopupPageFragment>();

    /**
     * Array list to hold the custom adapter object.
     */
    private List<RecyclerView.Adapter> mCustomListAdapters = new ArrayList<>();

    /**
     * Instance of the view pager.
     */
    private ViewPager mPager;

    /**
     * ArrayList to create the list items.
     */
    private ArrayList<T> mListItems = new ArrayList<>();

    /**
     * Variable to update the list item count.
     */
    private int mItemCount = MediaConstants.DIGIT_ZERO;

    /**
     * Variable to update the list item size in a single page.
     */
    private int mItemPerPageCount = MediaConstants.DIGIT_ZERO;

    /**
     * Variable to update the row span count of the grid.
     */
    private int mSpanCount = MediaConstants.CONST_ZERO;

    /**
     * Variable to update the vertical spacing of the list item.
     */
    private int mVerticalSpacing = sDefaultVerticalSpacing;

    /**
     * Variable to update the horizontal spacing of the list item.
     */
    private int mHorizontalSpacing = sDefaultHorizondalSpacing;

    /**
     * Variable to display the default list item.
     */
    private Object mDefaultItem = DEFAULT_ITEM;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method for PresetPopupPagerListAdapter.
     * @param pagerListFragment : PresetPopupPagerListFragment instance.
     * @param fragmentManager   : FragmentManager instance.
     * @param pager             : ViewPager instance.
     */
    public PresetPopupPagerListAdapter(PresetPopupPagerListFragment pagerListFragment, FragmentManager fragmentManager,
                                       ViewPager pager) {
        super(fragmentManager);
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPagerListFragment = pagerListFragment;
        this.mPager = pager;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for PresetPopupPagerListAdapter.
     */
    public PresetPopupPagerListAdapter(PresetPopupPagerListFragment pagerListFragment, FragmentManager fragmentManager,
                                       ViewPager pager, ArrayList<T> itemList) {
        super(fragmentManager);
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPagerListFragment = pagerListFragment;
        this.mPager = pager;
        this.mListItems = (ArrayList<T>) itemList.clone();
        TraceLog.exitLog();
    }

    public PresetPopupPagerListAdapter(FragmentManager fm) {
        super(fm);
    }

    @Override
    public Fragment getItem(int position) {
        return mPageFragments.get(position);
    }

    /**
     * @brief  Method to get the item count of the pager adapter.
     * @return int : total item.
     */
    @Override
    public int getCount() {
        return mPageFragments.isEmpty() ? Constants.DEFAULT_INT_VALUE_ZERO : mPageFragments.size();
    }

    /**
     * @brief  Called when the host view is attempting to determine if an item's position
     *         has changed.
     * @param  object : Object representing an item
     * @return int    : Returns POSITION_UNCHANGED if the object's position has not changed,
     *                  or POSITION_NONE if the item is no longer present.
     */
    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE;
    }

    /**
     * @brief Method to get the item count.
     * @return int : item count.
     */
    public int getItemCount() {
        return mListItems.isEmpty() ? Constants.DEFAULT_INT_VALUE_ZERO : mListItems.size();
    }

    /**
     * @brief Method to add list fragment.
     */
    public void addListFragment() {
        addListFragment(mListItems);
    }

    /**
     * @brief Method to add new list fragment.
     * @param itemList  : array list of radio preset items.
     */
    private void addListFragment(ArrayList<T> itemList) {
        TraceLog.entryLog();
        PresetPopupPageFragment pageFragment = new PresetPopupPageFragment();
        if (mPagerListFragment != null) {
            RecyclerView.Adapter adapter = (RecyclerView.Adapter) mPagerListFragment.getAdapter(itemList);
            mCustomListAdapters.add(adapter);
            pageFragment.setAdapter(adapter);
            pageFragment.setSpan(mSpanCount);
            pageFragment.setVerticalSpacing(mVerticalSpacing);
            pageFragment.setHorizontalSpacing(mHorizontalSpacing);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPagerListFragment is null");
        }
        mPageFragments.add(pageFragment);
        mListItems.addAll(itemList);
        addNewPage();
        mPager.setCurrentItem(mPageFragments.size() - Constants.DEFAULT_INT_VALUE_ONE);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to add new page.
     */
    private void addNewPage() {
        notifyDataSetChanged();
        mPager.setOffscreenPageLimit(mPageFragments.size());
    }

    /**
     * @brief Method to remove page.
     */
    private void removePage() {
        removeFragment();
        mPager.setOffscreenPageLimit(mPageFragments.size());
    }



    /**
     * @brief Method to get recycler view adapter for each page in view pager.
     * @param position : page position
     */
    public RecyclerView.Adapter getCustomAdapter(int position) {
        return mCustomListAdapters != null ? mCustomListAdapters.get(position) : null;
    }


    public void addFragment(int itemPerPageCount) {
        addFragment(mListItems, itemPerPageCount);
    }

    /**
     * @brief Method to add new fragment.
     * @param itemList : array list of objects.
     */
    private void addFragment(ArrayList<T> itemList, int itemPerPageCount) {
        TraceLog.entryLog();
        mItemPerPageCount = itemPerPageCount;
        if (itemList != null && !itemList.isEmpty()) {
            int pageCount = itemList.size() / mItemPerPageCount;
            int itemCount = itemList.size() % mItemPerPageCount;
            TraceLog.log(Log.INFO, TAG, "page count: " + pageCount + "item count: " + itemCount);
            for (int i = Constants.DEFAULT_INT_VALUE_ZERO; i < pageCount; i++) {
                ArrayList<T> subListItems = new ArrayList<>(itemList.subList(i * mItemPerPageCount, (i
                        + Constants.DEFAULT_INT_VALUE_ONE) * mItemPerPageCount));
                addInitialPages(subListItems);
                TraceLog.log(Log.INFO, TAG, "list item count: " + subListItems.size());
            }
            // Adding second page if preset list have more than 15 items
            if (itemCount > Constants.DEFAULT_INT_VALUE_ZERO) {
                ArrayList<T> subListItems = new ArrayList<>(itemList.subList(pageCount
                        * mItemPerPageCount, itemList.size()));
                addInitialPages(subListItems);
                TraceLog.log(Log.INFO, TAG, "list item count: " + subListItems.size());
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "itemList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to populate the list item with the initial data.
     * @param itemList : Array list to create list pages.
     */
    private void addInitialPages(ArrayList<T> itemList) {
        TraceLog.entryLog();
        PresetPopupPageFragment pageFragment = new PresetPopupPageFragment();
        if (mPagerListFragment != null) {
            RecyclerView.Adapter adapter = (RecyclerView.Adapter) mPagerListFragment.getAdapter(itemList);
            mCustomListAdapters.add(adapter);
            pageFragment.setAdapter(adapter);
            pageFragment.setSpan(mSpanCount);
            pageFragment.setVerticalSpacing(mVerticalSpacing);
            pageFragment.setHorizontalSpacing(mHorizontalSpacing);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPagerListFragment is null");
        }
        mPageFragments.add(pageFragment);
        addNewPage();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the pages from the view pager.
     */
    private void removeFragment() {
        TraceLog.entryLog();
        mPageFragments.remove(mPageFragments.size() - Constants.DEFAULT_INT_VALUE_ONE);
        mCustomListAdapters.remove(mCustomListAdapters.size() - Constants.DEFAULT_INT_VALUE_ONE);
        notifyDataSetChanged();
        mPager.setAdapter(null);
        mPager.setAdapter(this);
        mPager.setCurrentItem(mPageFragments.size() - Constants.DEFAULT_INT_VALUE_ONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add new items or pages to the view pager.
     */
    public void addItem(ArrayList<T> newItemList) {
        TraceLog.entryLog();
        if (!mPageFragments.isEmpty()) {
            PresetPopupPageFragment pageFragment = mPageFragments.get(mPageFragments.size()
                    - Constants.DEFAULT_INT_VALUE_ONE);
            if (pageFragment.getItemCount() >= mItemCount) {
                addListFragment(newItemList);
            } else {
                mListItems.addAll(newItemList);
                mPagerListFragment.addAdapterItem(mCustomListAdapters.get(
                        mCustomListAdapters.size() - Constants.DEFAULT_INT_VALUE_ONE), newItemList);
                showCurrentPage();
            }
        } else {
            addListFragment(newItemList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the page or item from the view pager.
     */
    public void removeItem() {
        TraceLog.entryLog();
        if (!mPageFragments.isEmpty()) {
            PresetPopupPageFragment pageFragment = mPageFragments.get(mPageFragments.size()
                    - Constants.DEFAULT_INT_VALUE_ONE);
            if (pageFragment.getItemCount() <= mSpanCount) {
                mListItems = new ArrayList<>(mListItems.subList(
                        Constants.DEFAULT_INT_VALUE_ZERO, mListItems.size() - mSpanCount));
                removePage();
            } else {
                mPagerListFragment.removeAdapterItem(mCustomListAdapters.get(
                        mCustomListAdapters.size() - Constants.DEFAULT_INT_VALUE_ONE),
                        mSpanCount);
                if (!mListItems.isEmpty() && mListItems.size() > mSpanCount) {
                    mListItems = new ArrayList<>(mListItems.subList(
                            Constants.DEFAULT_INT_VALUE_ZERO, mListItems.size() - mSpanCount));
                }
                notifyDataSetChanged();
                showCurrentPage();
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPagerFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display the newly added page in the view pager.
     */
    private void showCurrentPage() {
        mPager.setCurrentItem(mPageFragments.size() - Constants.DEFAULT_INT_VALUE_ONE);
    }

    /**
     * @brief Method to set the custom adapter to the list.
     * @param adapter : Object of the custom adapter.
     */
    public void setAdapter(@Nullable RecyclerView.Adapter adapter) {
        mPageFragments.get(mPageFragments.size() - Constants.DEFAULT_INT_VALUE_ONE).setAdapter(adapter);
        notifyDataSetChanged();
    }

    /**
     * @brief Method invoked when an item in the list is clicked.
     * @param item : current item.
     * @param position : position of the list item.
     */
    public void onClickItem(Object item, int position) {
        if (mPagerListFragment != null) {
            mPagerListFragment.onClick(item, position, mPager.getCurrentItem());
        }
    }

    /**
     * @brief Method invoked when a long tap occurred on the list item.
     * @param item : current item.
     * @param position : position of the list item.
     */
    public void onLongClickItem(Object item, int position) {
        if (mPagerListFragment != null) {
            mPagerListFragment.onLongClick(item, position, mPager.getCurrentItem());
        }
    }

    /**
     * @brief Method to update the adapter.
     * @param listItems : ArrayList item to be updated to the adapter.
     */
    public void updateAdapter(ArrayList<T> listItems, int itemsPerPage) {
        TraceLog.entryLog();
        this.mListItems = (ArrayList<T>) listItems.clone();
        this.mCustomListAdapters = new ArrayList<>();
        this.mPageFragments = new ArrayList<>();
        if (mPager.getAdapter() == null) {
            mLogUtility.info(MediaHmiLogIds.PRESET_POPUP_PAGER_ADAPTER_NULL);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Pager adapter null");
            this.mPager.setAdapter(this);
        } else {
            notifyDataSetChanged();
        }
        addFragment(mListItems, itemsPerPage);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the row span count of the grid layout.
     * @param span : count of the row span.
     */
    public void setSpan(int span) {
        this.mSpanCount = span;
    }

    /**
     * @brief Method to set the item count to be displayed in a page.
     * @param itemCount : count of the items in the page.
     */
    public void setItemCount(int itemCount) {
        this.mItemCount = itemCount;
    }

    /**
     * @brief Method to set the default list item.
     * @param defaultListItem : Object of the default list item class.
     */
    public void setDefaultListItem(Object defaultListItem) {
        this.mDefaultItem = defaultListItem;
    }

    /**
     * @brief Method to set the column space of the grid layout.
     * @param verticalSpacing : column spacing value.
     */
    public void setVerticalSpacing(int verticalSpacing) {
        this.mVerticalSpacing = verticalSpacing;
    }

    /**
     * @brief Method to set the coulumn spacing of the grid layout.
     * @param horizontalSpacing : row spacing value.
     */
    public void setHorizontalSpacing(int horizontalSpacing) {
        this.mHorizontalSpacing = horizontalSpacing;
    }
}
