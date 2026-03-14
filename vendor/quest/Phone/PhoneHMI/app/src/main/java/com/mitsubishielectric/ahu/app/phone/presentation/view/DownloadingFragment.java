/**
 * @file      DownloadingFragment.java
 * @brief     Fragment class shows when contacts downloading is ongoing.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to show contacts downloading status.
 *
 */
public class DownloadingFragment extends Fragment {

    /**
     * instance of ConnectedDeviceDetailsFragment
     */
    /*private ConnectedDeviceDetailsFragment mConnectedDeviceDetailsFragment;*/

    private boolean mIsActive = false;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor.
     */
    public DownloadingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DownloadingFragment.class.getSimpleName());
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_downloading, container, false);
        mIsActive = true;
        // to load the Connected device details view
        /*//loadConnectedDeviceDetails();*/
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method used to load connected device details view
     */
    /*private void loadConnectedDeviceDetails() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mConnectedDeviceDetailsFragment = new ConnectedDeviceDetailsFragment();
        fragmentTransaction.add(R.id.frame_layout_fragment_container_contact,
                mConnectedDeviceDetailsFragment);
        fragmentTransaction.commit();
        TraceLog.exitLog();
    }*/

    /**
     * @brief Method invoked on page selection.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        /*if (mConnectedDeviceDetailsFragment != null && mIsActive) {
            mConnectedDeviceDetailsFragment.updateActiveDevice();
        }*/
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on destroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.entryLog();
        mIsActive = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the active status of fragment.
     * @return boolean : Returns the active status.
     */
    public boolean getIsActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.DOWNLOADING_FRAGMENT_GET_IS_ACTIVE_IS_ACTIVE, mIsActive,
                 "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }
}
