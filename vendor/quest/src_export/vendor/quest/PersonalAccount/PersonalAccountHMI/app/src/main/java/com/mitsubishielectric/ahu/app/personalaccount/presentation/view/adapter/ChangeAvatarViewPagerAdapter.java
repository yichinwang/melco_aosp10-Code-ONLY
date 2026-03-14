/**
 * @file        ChangeAvatarAdapter.java
 * @brief       Adapter class used to show avatar list.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;



/**
 * @brief Class used to manage change avatar list.
 */
public class ChangeAvatarViewPagerAdapter extends FragmentPagerAdapter {

    /* ArrayList to store the List of fragment to be displayed in the ViewPager.
     */
    private final List<Fragment> mFragmentList = new ArrayList<>();

    /**
     * ArrayList to store the status of fragment to be displayed in the ViewPager.
     */
    private final List<Boolean> mFragmentStateList = new ArrayList<>();

    /**
     * Instance of Log utility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);


    public ChangeAvatarViewPagerAdapter(FragmentManager fragmentManager) {
        super(fragmentManager);
    }

    // Returns total number of pages
    @Override
    public int getCount() {
        return mFragmentList.size();
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE;
    }

    // Returns the fragment to display for that page
    @Override
    public Fragment getItem(int position) {
        int correctedPosition = position;
        if (position < CommonControlConstants.FIRST_PAGE) {
            correctedPosition = CommonControlConstants.FIRST_PAGE;
        } else if (getCount() <= position) {
            correctedPosition = getCount() - 1;
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHNG_AVATAR_VIEWPAGER_ADAPTER_GET_ITEM_POS_INVALID);
        }
        return mFragmentList.get(correctedPosition);
    }

    /**
     * @param position : Position to which the fragment to be added.
     * @param fragment : Fragment to be added.
     * @brief Function to add the fragment to the array of fragments.
     */
    public void addFragment(int position, Fragment fragment) {
        if (position >= CommonControlConstants.FIRST_PAGE && position <= getCount()) {
            mFragmentList.add(position, fragment);
            mFragmentStateList.add(position, true);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHNG_AVATAR_VIEWPAGER_ADAPTER_ADD_FRAGMNT_FAILED);
        }
    }

    /**
     * @brief Function to clear fragment list.
     */
    public void clearFragments() {
        mFragmentList.clear();
        mFragmentStateList.clear();
    }
}
