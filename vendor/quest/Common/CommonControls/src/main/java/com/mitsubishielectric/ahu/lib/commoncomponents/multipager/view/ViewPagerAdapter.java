/**
 * @file        ViewPagerAdapter.java
 * @brief       This class is the adapter for View pager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Tony Augustine
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view;

import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class is the adapter for View pager.
 */
public class ViewPagerAdapter extends FragmentStatePagerAdapter {

    /**
     * String variable to store fragment is not available in log.
     */
    private static final String FRAGMENT_NOT_AVAILABLE_IN_POSITION
                                = "Fragment not available in position";

    /**
     * ArrayList to store the List of fragment to be displayed in the ViewPager.
     */
    private final List<Fragment> mFragmentList = new ArrayList<>();

    /**
     * List of titles to be displayed in the tabs.
     */
    private final List<String> mFragmentTitleList = new ArrayList<>();

    /**
     * ArrayList to store the status of fragment to be displayed in the ViewPager.
     */
    private final List<Boolean> mFragmentStateList = new ArrayList<>();

    /**
     * Constructor for ViewPagerAdapter.
     * @param fragmentManager : instance of FragmentManager.
     */
    public ViewPagerAdapter(FragmentManager fragmentManager) {
        super(fragmentManager);
    }

    /**
     * @brief Function which returns the Fragment in the given position.
     * @param position : Position of the currently selected tab.
     * @return Fragment : Instance of the Fragment to be displayed.
     */
    @Override
    public Fragment getItem(int position) {
        TraceLog.entryLog();
        int correctedPosition = position;
        if (position < CommonControlConstants.FIRST_PAGE) {
            correctedPosition = CommonControlConstants.FIRST_PAGE;
            TraceLog.log(Log.DEBUG, CommonControlConstants.TAG, "position less than lower bound "
                    + "returning first item");
        } else if (getCount() <= position) {
            correctedPosition = getCount() - 1;
            TraceLog.log(Log.DEBUG, CommonControlConstants.TAG, "position greater than upper bound"
                    + " returning last item");
        } else {
            TraceLog.log(Log.DEBUG, CommonControlConstants.TAG, "position not greater/less than upper bound"
                    + " returning last item");
        }
        TraceLog.exitLog();
        return mFragmentList.get(correctedPosition);
    }

    /**
     * @brief Function which returns total count of fragments to be displayed.
     * @return int : Count of fragments
     */
    @Override
    public int getCount() {
        return mFragmentList.size();
    }

    /**
     * @brief Function which returns whether the state of the fragment has been changed or not.
     * @param object : Object representing an item in the adapter.
     * @return int : Whether the fragment state is changed or not.
     */
    @Override
    public int getItemPosition(Object object) {
        TraceLog.entryLog();
        IBasePager currentFragment;
        int position = PagerAdapter.POSITION_NONE;
        try {
            currentFragment = (IBasePager) object;
        } catch (ClassCastException e) {
            currentFragment = null;
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "" + e);
        }
        if (null != currentFragment) {
            position =  currentFragment.getPagePosition();
        }
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Function which returns the title of the page.
     * @param position : Position of the fragment.
     * @return CharSequence : Name of the tab.
     */
    @Override
    public CharSequence getPageTitle(int position) {
        String pageTitle = mFragmentTitleList.get(position);
        return (null == pageTitle ? CommonControlConstants.EMPTY_STRING : pageTitle);
    }

    /**
     * @brief Function which sets the title of the page.
     * @param position : Position of the fragment.
     * @param title : Name of the tab.
     */
    public void setPageTitle(int position, String title) {
        if (title != null) {
            mFragmentTitleList.set(position, title);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "null object received for title");
        }
    }

    /**
     * @brief Function which gets the status of the page.
     * @param position : Position of the fragment.
     * @return boolean : True if tab is enabled, False if otherwise.
     */
    public boolean getPageStatus(int position) {
        boolean pageStatus = false;
        if (position >= CommonControlConstants.FIRST_PAGE && mFragmentStateList.size() > position) {
            pageStatus = mFragmentStateList.get(position);
        }
        return pageStatus;
    }

    /**
     * @brief Function which sets the status of the page.
     * @param position : Position of the fragment.
     */
    public void setPageStatus(int position, boolean status) {
        if (position >= CommonControlConstants.FIRST_PAGE && mFragmentStateList.size() > position) {
            mFragmentStateList.set(position, status);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION
                    + position);
        }
    }

    /**
     * @brief Function to add the fragment to the array of fragments.
     * @param position : Position to which the fragment to be added.
     * @param fragment : Fragment to be added.
     * @param title : Title of the new fragment.
     */
    public void addFragment(int position, Fragment fragment, String title) {
        TraceLog.entryLog();
        if (position >= CommonControlConstants.FIRST_PAGE && position <= getCount()) {
            mFragmentList.add(position, fragment);
            mFragmentTitleList.add(position, title);
            mFragmentStateList.add(position, true);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION
                    + position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to replace an already existing fragment.
     * @param position : Index to be replaced.
     * @param fragment : Fragment to be replaced.
     * @param title : Title of the replaced fragment.
     * @param status : Status of replaced fragment.
     */
    public void replaceFragment(int position, Fragment fragment, String title, boolean status) {
        TraceLog.entryLog();
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentList.size()) {
            mFragmentList.set(position, fragment);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION
                    + position);
        }
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentTitleList.size()) {
            mFragmentTitleList.set(position, title);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, "Fragment title not added");
        }
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentStateList.size()) {
            mFragmentStateList.set(position, status);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to remove an already existing fragment.
     * @param position : Position of the fragment to be removed.
     */
    public void removeFragment(int position) {
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentList.size()) {
            mFragmentList.remove(position);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION
                    + position);
        }
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentTitleList.size()) {
            mFragmentTitleList.remove(position);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG,
                    "Fragment title not available in position");
        }
        if (position >= CommonControlConstants.FIRST_PAGE && position < mFragmentStateList.size()) {
            mFragmentStateList.remove(position);
        } else {
            TraceLog.log(Log.WARN, CommonControlConstants.TAG, FRAGMENT_NOT_AVAILABLE_IN_POSITION);
        }
    }

    /**
     * @brief Function returns next enabled tab in tabview
     * @param currentPosition : current tab position
     * @return int: Position of next enabled tab.
     */
    public int getNextTitlePosition(int currentPosition) {
        int nextTitlePosition = currentPosition;
        if ((currentPosition + 1) < mFragmentStateList.size()) {
            nextTitlePosition = currentPosition + 1;
        }
        return nextTitlePosition;
    }
}
