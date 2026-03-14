/**
 * @file       TabAdapter.java
 * @brief      Adapter class for tab view.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.MediaFragment;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.view.PhoneFragment;


public class TabAdapter extends FragmentStatePagerAdapter {

    private int mNumOfTabs;

    public TabAdapter(@NonNull FragmentManager fm, int tabCount) {
        super(fm, tabCount);
        this.mNumOfTabs = tabCount;
    }

    /**
     * Method to get the fragment.
     * @param position : position.
     * @return fragment.
     */
    @NonNull
    @Override
    public Fragment getItem(int position) {
        Fragment fragment = new MediaFragment();
        switch (position) {
            case 0:
                fragment = new MediaFragment();
                break;
            case 1:
                fragment = new PhoneFragment();
                break;
            default:
                break;
        }
        return fragment;
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
