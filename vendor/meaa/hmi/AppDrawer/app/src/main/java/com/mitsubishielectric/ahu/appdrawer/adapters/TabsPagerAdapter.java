/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.adapters;

import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.fragments.AllAppsFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.BaseTabFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.CategoryOnePanelFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.CategoryTwoPanelFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.FavoriteFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.RecentFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.SearchFragmentControl;
import com.mitsubishielectric.ahu.appdrawer.fragments.TabsFragment;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_10_1_INCH_PORT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DISPLAY_TYPE_7_INCH;

public class TabsPagerAdapter extends FragmentPagerAdapter {
    private static final String TAG = TabsPagerAdapter.class.getSimpleName();

    private final String mDisplayType;
    private final List<ItemInfo> mItemInfoListSortedByPosition;
    private SearchFragmentControl mSearchFragmentControl;
    private TabsFragment mTabsFragment;
    private BaseTabFragment mCurrentItem;
    private final int mItemIdShift;

    public TabsPagerAdapter(TabsFragment tabsFragment, SearchFragmentControl searchFragmentControl) {
        super(tabsFragment.getChildFragmentManager());
        Context context = tabsFragment.getContext();
        mTabsFragment = tabsFragment;
        mSearchFragmentControl = searchFragmentControl;
        Resources resources = context.getResources();
        mDisplayType = resources.getString(R.string.display_type);
        mItemIdShift = resources.getInteger(R.integer.item_id_shift);
        mItemInfoListSortedByPosition = Arrays.asList(
                new ItemInfo(ItemType.FAVORITE_APPS,
                        resources.getString(hmi.common.resources.R.string.favorites),
                        resources.getInteger(R.integer.position_favorite_apps)),
                new ItemInfo(ItemType.RECENT_APPS,
                        resources.getString(hmi.common.resources.R.string.recents),
                        resources.getInteger(R.integer.position_recent_apps)),
                new ItemInfo(ItemType.CATEGORIES,
                        resources.getString(hmi.common.resources.R.string.categories),
                        context.getResources().getInteger(R.integer.position_categories)),
                new ItemInfo(ItemType.ALL_APPS,
                        resources.getString(hmi.common.resources.R.string.all),
                        context.getResources().getInteger(R.integer.position_all_apps)));
        Collections.sort(mItemInfoListSortedByPosition, ItemInfo.getComparator());
        GLog.d(TAG, "TabsPagerAdapter(): mItemInfoListSortedByPosition " +
                mItemInfoListSortedByPosition.toString());
    }

    @Override
    public int getCount() {
        return mItemInfoListSortedByPosition.size();
    }

    @Override
    public long getItemId(int position) {
        // mItemIdShift is used to prevent using same fragments with another layout direction
        return super.getItemId(position) + mItemIdShift;
    }

    @Override
    public Fragment getItem(int position) {
        Fragment fragment = null;
        ItemType name = mItemInfoListSortedByPosition.get(position).mItemType;
        switch (name) {
            case FAVORITE_APPS:
                fragment = new FavoriteFragment();
                break;
            case RECENT_APPS:
                fragment = new RecentFragment();
                break;
            case CATEGORIES:
                fragment = choiceCategoryFragment();
                break;
            case ALL_APPS:
                AllAppsFragment allAppsFragment = new AllAppsFragment();
                allAppsFragment.setSearchFragmentControl(mSearchFragmentControl);
                mTabsFragment.setAllAppsSearchInterface(allAppsFragment.getAllAppsSearchInterface());
                fragment = allAppsFragment;
                break;
        }

        GLog.d(TAG, "getItem: " + fragment);
        return fragment;
    }

    private Fragment choiceCategoryFragment() {
        return TextUtils.equals(mDisplayType, DISPLAY_TYPE_7_INCH)
                || TextUtils.equals(mDisplayType, DISPLAY_TYPE_10_1_INCH_PORT)
                ? new CategoryOnePanelFragment() : new CategoryTwoPanelFragment();
    }


    @Override
    public void setPrimaryItem(ViewGroup container, int position, Object object) {
        super.setPrimaryItem(container, position, object);
        GLog.d(TAG, "setPrimaryItem: position = " + position + "; object = " + object);
        if (mCurrentItem != null && mCurrentItem != object) {
            if (mCurrentItem.getItemIteratorController() != null) {
                mCurrentItem.getItemIteratorController().unSelectAndUnsubscribe();
            }
        }
        mCurrentItem = (BaseTabFragment) object;
        updateFragmentKnobCallback();
    }

    private void updateFragmentKnobCallback() {
        if (mTabsFragment != null) {
            mTabsFragment.updateCallback();
        }
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return mItemInfoListSortedByPosition.get(position).mTitle;
    }

    public View getTabView(int position, Context context) {
        View v = LayoutInflater.from(context).inflate(R.layout.custom_tab, null);
        TextView tv = v.findViewById(R.id.app_tab_title_container);
        tv.setText(getPageTitle(position));
        return v;
    }

    @Override
    public void destroyItem(ViewGroup container, int position, Object object) {
        // No use this operation because we have only 4 tab and it's not heavy so we not detach
        // fragment when it will be far from current
        // on attach operation will not execute because item is already attached
        //super.destroyItem(container, position, object);
    }

    public void clear() {
        if (mTabsFragment != null) {
            mTabsFragment.setAllAppsSearchInterface(null);
            mTabsFragment = null;
        }
        mSearchFragmentControl = null;
    }


    public BaseTabFragment getCurrentItem() {
        GLog.d(TAG, "getCurrentItem: " + mCurrentItem);
        return mCurrentItem;
    }

    public int getDefaultTab() {
        GLog.d(TAG, "getDefaultTab()");
        for (ItemInfo info : mItemInfoListSortedByPosition) {
            if (info.mItemType == ItemType.FAVORITE_APPS) {
                return info.mPosition;
            }
        }
        return 0;
    }

    private static class ItemInfo {
        final ItemType mItemType;
        final String mTitle;
        final int mPosition;

        ItemInfo(ItemType itemType, String title, int position) {
            mItemType = itemType;
            mTitle = title;
            mPosition = position;
        }

        static Comparator<ItemInfo> getComparator() {
            return (ItemInfo i1, ItemInfo i2) -> Integer.compare(i1.mPosition, i2.mPosition);
        }

        @Override
        public String toString() {
            return "ItemInfo{" +
                    "mItemType=" + mItemType +
                    ", mTitle='" + mTitle + '\'' +
                    ", mPosition=" + mPosition +
                    '}';
        }
    }

    public enum ItemType {FAVORITE_APPS, RECENT_APPS, CATEGORIES, ALL_APPS}
}
