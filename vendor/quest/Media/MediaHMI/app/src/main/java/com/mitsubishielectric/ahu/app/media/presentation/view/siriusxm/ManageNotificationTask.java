/**
 * @file      ManageNotificationTask.java
 * @brief     This file contains the implementation of ManageNotificationTask.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhinand P
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.presentation.view.SiriusxmSettingsListFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for ManageNotificationTask class.
 */
public class ManageNotificationTask extends AsyncTask<Void, Void, Void> {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * variable  to store FragmentTransaction.
     */
    private FragmentTransaction mFragmentTransaction;

    /**
     * variable to store  SiriusxmSettingsListFragment.
     */
    private SiriusxmSettingsListFragment mSiriusxmSettingsListFragment;

    /**
     * integer to store layout id.
     */
    private int mLayoutId;

    /**
     * integer to store click from flag.
     */
    private int mClickFrom;

    /**
     * @brief SettingsFragment constructor
     * @param fragmentTransaction : object to hold fragment transaction
     * @param clickFrom : Bundle value for sxm, it represent the navigate page is artist/sports.
     * @param layoutId : Id of the layout to set the fragment.
     */
    public ManageNotificationTask(FragmentTransaction fragmentTransaction,
                                  int layoutId, int clickFrom,
                                  SiriusxmSettingsListFragment siriusxmSettingsListFragment) {
        this.mFragmentTransaction = fragmentTransaction;
        this.mSiriusxmSettingsListFragment = siriusxmSettingsListFragment;
        this.mLayoutId = layoutId;
        this.mClickFrom = clickFrom;
    }

    /**
     * @brief Method to perform fragment transaction in background
     */
    @Override
    protected Void doInBackground(Void... voids) {
        mFragmentTransaction.replace(mLayoutId, mSiriusxmSettingsListFragment);
        TraceLog.log(Log.INFO, TAG, "MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS"
                + mClickFrom);
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_SXM_MANGE_NOTIFICATION, mClickFrom);
        mSiriusxmSettingsListFragment.setArguments(bundle);
        mFragmentTransaction.commitAllowingStateLoss();
        return null;
    }
}

