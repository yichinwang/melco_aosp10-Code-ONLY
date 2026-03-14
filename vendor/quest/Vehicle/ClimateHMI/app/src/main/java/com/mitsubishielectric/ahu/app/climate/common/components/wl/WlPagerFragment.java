/**
 * @file        WlPagerFragment.java
 * @brief       This class is used as an argument for passing fragments from applications
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.wl;

import androidx.fragment.app.Fragment;

/**
 * @brief This class is used as an argument for passing fragments from applications
 */
public class WlPagerFragment {

    /**
     * Instance of IWlBasePager class.
     */
    private IWlBasePager mFragment;

    /**
     * variable to store page status.
     */
    private boolean mPageStatus = true;

    /**
     * String instance to store the Fragment tab name.
     */
    private String mFragmentTabName;

    /**
     * @brief Function to get page status.
     * @return boolean : True if tab is Disabled, False otherwise.
     */
    public boolean getPageStatus() {
        return mPageStatus;
    }

    /**
     * @brief Function to set page status.
     * @param pageStatus : True if tab is Disabled, False otherwise.
     */
    public void setPageStatus(boolean pageStatus) {
        mPageStatus = pageStatus;
        if (null != mFragment) {
            mFragment.onTabStateChanged(pageStatus);
        }
    }

    /**
     * @brief Function which will return the fragment tab name.
     * @return String : Name for the tab.
     */
    public String getFragmentTabName() {
        return mFragmentTabName;
    }

    /**
     * @brief Function to set the fragment name.
     * @param fragmentTabName : Name of the fragment.
     */
    public void setFragmentTabName(String fragmentTabName) {
        mFragmentTabName = fragmentTabName;
    }

    /**
     * @brief Function to get the instance of Fragment.
     * @return Fragment : Instance of Fragment.
     */
    public Fragment getFragment() {
        return (Fragment) mFragment;
    }

    /**
     * @brief Function to set the instance of Fragment.
     * @param fragment : Instance of IWlBasePager.
     */
    public void setFragment(IWlBasePager fragment) {
        mFragment = fragment;
    }

    /**
     * @brief : Function to get the instance of IWlBasePager.
     * @return : IWlBasePager - Instance of IWlBasePager.
     */
    public IWlBasePager getIBaseFragment() {
        return mFragment;
    }
}
