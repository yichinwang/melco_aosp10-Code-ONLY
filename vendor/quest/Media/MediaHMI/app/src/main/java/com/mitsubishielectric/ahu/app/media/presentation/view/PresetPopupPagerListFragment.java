/**
 * @file       PresetPopupPagerListFragment.java.
 * @brief      This file contains implementation
 *             of PresetPopupPagerListFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Archana VG.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.PresetPopupPagerListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPopupPresetPagerPlayingFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

/**
 * @brief    Fragment class to implement the view pager list.
 *           It will populate the list item with with in a view pager.
 */
public class PresetPopupPagerListFragment extends Fragment implements IPresetPopupPagerListClickListener {

    /**
     * Default page limit to the view pager.
     */
    private static final int DEFAULT_PAGE_LIMIT = 100;

    /**
     * Constant used to build the bundle data.
     */
    private static final String PAGER_LIST_ITEMS = "pager_list_items";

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
     * Object of ViewPager.
     */
    private ViewPager mPager;

    /**
     * Instance of the TabLayout.
     */
    private TabLayout mTabLayout;

    /**
     * Instance of the SlidingAdapter.
     */
    private PresetPopupPagerListAdapter mPagerAdapter;

    /**
     * Instance of the click listener to handle the list click.
     */
    private OnClickListener mOnClickListener = null;

    /**
     * Instance of click listener to handle the list long click.
     */
    private OnLongClickListener mOnLongClickListener = null;

    /**
     * Instance of custom adapter to update the adapter details to UI.
     */
    private ListAdapterListener mListAdapterListener;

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
     * Variable to store number  of presets per bank.
     */
    private int mDefaultSpanCount = MediaConstants.CONST_ZERO;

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
     * @brief Default constructor of the fragment.
     */
    public PresetPopupPagerListFragment() {
        // Required empty public constructor
    }

    /**
     * @brief Singleton initialization of the fragment class to get the object.
     * @param itemList : ArrayList of items to populate the list.
     */
    public static PresetPopupPagerListFragment getInstance(ArrayList<String> itemList) {
        TraceLog.entryLog();
        PresetPopupPagerListFragment pagerListFragment = new PresetPopupPagerListFragment();
        Bundle bundleParams = new Bundle();
        bundleParams.putStringArrayList(PAGER_LIST_ITEMS, itemList);
        pagerListFragment.setArguments(bundleParams);
        TraceLog.exitLog();
        return pagerListFragment;
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param  inflater : object of LayoutInflater
     * @param  container : object of ViewGroup
     * @param  savedInstanceState : object of Bundle
     * @return View : Instance of View.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_pager_list, container, false);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param  view : Instance of View.
     * @param  savedInstanceState : object of Bundle
     */
    @Override
    @NonNull
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        TraceLog.entryLog();
        mPager = view.findViewById(R.id.view_pager_vpList);
        mPager.setId(View.generateViewId());
        RadioPopupPresetPagerPlayingFragment mRadioPopupPresetPagerPlayingFragment
                = new RadioPopupPresetPagerPlayingFragment();
        mDefaultSpanCount = MediaUtils.getMixedPresetCount(mRadioPopupPresetPagerPlayingFragment
                .getMarketArea(), getActivity());
        mItemPerPageCount = MediaUtils.getMixedPresetInitialItemCount(mRadioPopupPresetPagerPlayingFragment
                .getMarketArea(), getActivity());
        if (mTabLayout != null) {
            mTabLayout.setupWithViewPager(mPager);
        }
        Bundle bundle = getArguments();
        if (bundle != null) {
            ArrayList<String> itemList = bundle.getStringArrayList(PAGER_LIST_ITEMS);
            mPagerAdapter = new PresetPopupPagerListAdapter(this, getChildFragmentManager(), mPager, itemList);
            mPagerAdapter.setSpan(mSpanCount);
            mPagerAdapter.setItemCount(mItemCount);
            mPagerAdapter.setVerticalSpacing(mVerticalSpacing);
            mPagerAdapter.setHorizontalSpacing(mHorizontalSpacing);
            mPagerAdapter.setDefaultListItem(mDefaultItem);
            mPagerAdapter.addFragment(mItemPerPageCount);
        } else {
            mPagerAdapter = new PresetPopupPagerListAdapter(this, getChildFragmentManager(), mPager);
            mPagerAdapter.setSpan(mSpanCount);
            mPagerAdapter.setItemCount(mItemCount);
            mPagerAdapter.setVerticalSpacing(mVerticalSpacing);
            mPagerAdapter.setHorizontalSpacing(mHorizontalSpacing);
            mPagerAdapter.setDefaultListItem(mDefaultItem);
            mPagerAdapter.addListFragment();
        }

        mPager.setAdapter(mPagerAdapter);
        mPager.setOffscreenPageLimit(DEFAULT_PAGE_LIMIT);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        updateIndicator();
    }

    /**
     * @brief Method to add new row/page to the to the list.
     */
    public <T> void addItem(ArrayList<T> newItemList) {
        TraceLog.entryLog();
        if (mPagerAdapter != null) {
            mPagerAdapter.addItem(newItemList);
        } else {
            TraceLog.log(Log.WARN, TAG, "addItem mPagerAdapter is null");
        }
        TraceLog.exitLog();
    }

    public RecyclerView.Adapter getCurrentPageItemAdapter(int page) {
        return mPagerAdapter.getCustomAdapter(page);
    }

    /**
     * @brief Method to remove the row/page from the list.
     */
    public void removeItem() {
        TraceLog.entryLog();
        if (mPagerAdapter != null) {
            mPagerAdapter.removeItem();
        } else {
            TraceLog.log(Log.WARN, TAG, "removeItem mPagerAdapter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the row/page from the list.
     */
    public <T> void updateAdapter(ArrayList<T> listItems) {
        TraceLog.entryLog();
        if (mPagerAdapter != null) {
            mPagerAdapter.updateAdapter(listItems, mItemPerPageCount);
        } else {
            TraceLog.log(Log.WARN, TAG, "updateAdapter mPagerAdapter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add new item to the custom adapter.
     * @param adapter : Common recycler adapter object.
     * @param item : New item to be added to the custom adapter.
     */
    public void addAdapterItem(RecyclerView.Adapter adapter, Object item) {
        TraceLog.entryLog();
        if (mListAdapterListener != null) {
            mListAdapterListener.addItem(adapter, item);
        } else {
            TraceLog.log(Log.WARN, TAG, "mListAdapterListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the item from the custom adapter.
     * @param adapter : Common recycler adapter object.
     * @param spanCount : Count of the row item to be removed.
     */
    public void removeAdapterItem(RecyclerView.Adapter adapter, int spanCount) {
        TraceLog.entryLog();
        if (mListAdapterListener != null) {
            mListAdapterListener.removeItem(adapter, spanCount);
        } else {
            TraceLog.log(Log.WARN, TAG, "mListAdapterListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the view pager load page limit.
     * @param limit : page limit value.
     */
    public void setPageLimit(int limit) {
        TraceLog.entryLog();
        if (mPager != null) {
            mPager.setOffscreenPageLimit(limit);
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get view pager.
     * @return mPager : Instance of view pager
     */
    public ViewPager getViewPager() {
        return mPager;
    }

    /**
     * @brief Method to set the row span count of the grid layout.
     * @param span : count of the row span.
     */
    public void setSpan(int span) {
        TraceLog.entryLog();
        if (span == Constants.DEFAULT_INT_VALUE_ZERO) {
            this.mSpanCount = mDefaultSpanCount;
        } else {
            this.mSpanCount = span;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the item count to be displayed in a page.
     * @param itemCount : count of the items in the page.
     */
    public void setItemCount(int itemCount) {
        TraceLog.entryLog();
        if (itemCount == Constants.DEFAULT_INT_VALUE_ZERO) {
            this.mItemCount = mItemPerPageCount;
        } else {
            this.mItemCount = itemCount;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the default list item.
     * @param defaultListItem : Object of the default list item class.
     */
    public void setDefaultListItem(Object defaultListItem) {
        TraceLog.entryLog();
        this.mDefaultItem = defaultListItem;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the custom page adapter to the view pager.
     * @param adapter : Common recycler adapter object.
     */
    public void setAdapter(@Nullable final RecyclerView.Adapter adapter) {
        TraceLog.entryLog();
        if (mPagerAdapter != null) {
            mPagerAdapter.setAdapter(adapter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the click listener for the list item click.
     * @param onClickListener : Object of the click listener.
     */
    public void setOnClickListener(OnClickListener onClickListener) {
        TraceLog.entryLog();
        this.mOnClickListener = onClickListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the long click listener for the list item.
     * @param onLongClickListener : Object of the long click listener.
     */
    public void setOnLongClickListener(OnLongClickListener onLongClickListener) {
        TraceLog.entryLog();
        this.mOnLongClickListener = onLongClickListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method will invoke while tapping the list item.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     * @param pageCount : Current page count.
     */
    public void onClick(Object item, int position, int pageCount) {
        TraceLog.entryLog();
        if (mOnClickListener != null) {
            mOnClickListener.onClickPagerItem(item, position, pageCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will invoke while tapping the list item.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     */
    @Override
    public void onClick(Object item, int position) {
        TraceLog.entryLog();
        onClick(item, position, mPager.getCurrentItem());
        TraceLog.exitLog();
    }

    /**
     * @brief Method will invoked on long click on the list item.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     * @param pageCount : Current page count.
     */
    public void onLongClick(Object item, int position, int pageCount) {
        TraceLog.entryLog();
        if (mOnLongClickListener != null) {
            mOnLongClickListener.onLongClickPagerItem(item, position, pageCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will invoked on long click.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     */
    @Override
    public void onLongClick(Object item, int position) {
        TraceLog.entryLog();
        onLongClick(item, position, mPager.getCurrentItem());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the custom adapter listener to the list.
     * @param listAdapterListener : Object of the custom adapter listener.
     */
    public void setAdapterListener(ListAdapterListener listAdapterListener) {
        TraceLog.entryLog();
        this.mListAdapterListener = listAdapterListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the page count of the view pager.
     * @return int : count of the view pager.
     */
    public int getPageCount() {
        return mPagerAdapter != null ? mPagerAdapter.getCount() : Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Method to set the column space of the grid layout.
     * @param verticalSpacing : column spacing value.
     */
    public void setVerticalSpacing(int verticalSpacing) {
        TraceLog.entryLog();
        this.mVerticalSpacing = verticalSpacing;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the coulumn spacing of the grid layout.
     * @param horizontalSpacing : row spacing value.
     */
    public void setHorizontalSpacing(int horizontalSpacing) {
        TraceLog.entryLog();
        this.mHorizontalSpacing = horizontalSpacing;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Custom adapter by passing the array list.
     * @param listItems : ArrayList items to create the adapter.
     * @param <T> : Generic implementation for the array lisr calue.
     * @return mListAdapterListener: return the Custom adapter object or null value.
     */
    public <T> Object getAdapter(ArrayList<T> listItems) {
        return mListAdapterListener != null ? mListAdapterListener.getAdapter(this, listItems) : null;
    }

    /**
     * @brief Method to get the Item count in the pager.
     * @return mPagerAdapter:return the item count.
     */
    public int getItemCount() {
        return mPagerAdapter != null ? mPagerAdapter.getItemCount() : Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Method to set tab layout.
     * @param tabLayout : Tab layout instance.
     */
    public void setTabLayout(TabLayout tabLayout) {
        TraceLog.entryLog();
        this.mTabLayout = tabLayout;
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to implement the click listener.
     */
    public interface OnClickListener {
        void onClickPagerItem(Object item, int position, int pageCount);
    }

    /**
     * @brief Interface to implement the long click listener.
     */
    public interface OnLongClickListener {
        void onLongClickPagerItem(Object item, int position, int pageCount);
    }

    /**
     * @brief Interface to access the custom adapter.
     */
    public interface ListAdapterListener {

        /**
         * @brief Method to get the Custom adapter by passing the array list
         * @param listItems : ArrayList items to create the adapter.
         * @param <T> : Generic implementation for the array lisr calue.
         * @return mListAdapterListener: return the Custom adapter object or null value.
         */
        <T> Object getAdapter(IPresetPopupPagerListClickListener pagerListClickListener, ArrayList<T> listItems);

        /**
         *@brief Method to add a new page or row to the custom adapter.
         * @param adapter : Object of the custom adapter.
         * @param item : item to be added to the adapter.
         */
        void addItem(RecyclerView.Adapter adapter, Object item);

        /**
         * @brief Method to remove the item from the custom adapter.
         * @param adapter : Object of the custom adapter.
         */
        void removeItem(RecyclerView.Adapter adapter, int spanCount);

    }

    /**
     * @brief Method to update page slider indicator.
     */
    private void updateIndicator() {
        TraceLog.entryLog();
        if (mTabLayout != null) {
            int size = getPageCount();
            LinearLayout tabStrip = (LinearLayout) mTabLayout.getChildAt(MediaConstants.INDEX_ZERO);
            if (size < MediaConstants.SIZE_TWO) {
                return;
            }
            for (int i = MediaConstants.INDEX_ZERO; i < size; i++) {
                TabLayout.Tab tab = mTabLayout.getTabAt(i);
                TraceLog.log(Log.INFO, TAG, "size " + i);
                if (tabStrip != null) {
                    tabStrip.getChildAt(i).setClickable(false);
                }
                if (tab != null) {
                    Drawable drawable = getContext().getDrawable(
                            hmi.common.resources.R.drawable.home_pagination_icon_circle_selector);
                    setIconView(tab, drawable);
                } else {
                    TraceLog.log(Log.INFO, TAG, "tab is null");
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mTabLayout is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set icon view.
     * @param tab : Tab layout instance.
     * @param drawable : Drawable image id.
     */
    private void setIconView(TabLayout.Tab tab, Drawable drawable) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setIconView");
        if (tab.getCustomView() == null) {
            TraceLog.log(Log.INFO, TAG, "adding view");
            tab.setCustomView(R.layout.item_pagination);
            tab.getCustomView().setTag(Constants.TAG);
            if (tab.getCustomView() != null) {
                View customView = tab.getCustomView().findViewById(R.id.image_view_tab_icon);
                ImageView imageView = customView.findViewById(R.id.image_view_tab_icon);
                if (getActivity() != null) {
                    if (drawable != null) {
                        imageView.setImageDrawable(null);
                        imageView.setImageDrawable(drawable);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "drawable is null");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "get activity null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll to specified position.
     * @param position specified position to be scrolled
     */
    public void scrollToPosition(int position) {
        if (mPager != null && mPagerAdapter != null) {
            mPager.setCurrentItem(position);
            mPagerAdapter.notifyDataSetChanged();
        }
    }


    /**
     * @brief Method to navigate to previous page.
     */
    public void updatePage(int page) {
        int currentPage = mPager.getCurrentItem();
        if (page != currentPage) {
            mPager.setCurrentItem(page);
        }
        mPagerAdapter.notifyDataSetChanged();
        updateIndicator();
    }
}