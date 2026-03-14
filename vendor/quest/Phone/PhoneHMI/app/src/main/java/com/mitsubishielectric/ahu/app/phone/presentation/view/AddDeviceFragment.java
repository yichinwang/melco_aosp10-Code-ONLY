/**
 * @file      AddDeviceFragment.java
 * @brief     Class used to show Add device fragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is used to show Add device fragment.
 */
public class AddDeviceFragment extends Fragment {

    private FragmentLog mFragmentLog;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of DeviceListFragment.
     */
    private DeviceListFragment mDeviceListFragment;

    /**
     * Instance of DeviceSettingsFragment.
     */
    private DeviceSettingsFragment mDeviceSettingsFragment;

    /**
     * Instance of DndSettingsListFragment.
     */
    private DndSettingsListFragment mDndSettingsListFragment;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                   fragment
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
        setActiveStatus(true);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, AddDeviceFragment.class.getSimpleName());
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_add_device, container, false);
        initializeDeviceDetails();
        TraceLog.exitLog();
        return view;
    }

    /**
     * Update the device list when the control is returned to fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        /*Fix for CACDF-6634 Start*/
        /*initializeDeviceDetails();*/
        /*Fix for CACDF-6634 End*/

        /* As part of CACAQ-9706 : Need to initialize Device Details when ever
         * HMI is active and switching within the module inorder to reload
         * device list fragment */
        /* if (mPhoneFragmentPresenter != null && !mPhoneFragmentPresenter.getIsModuleSwitch()) {
               initializeDeviceDetails();
         }*/
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        setActiveStatus(false);
        mDndSettingsListFragment = null;
        mDeviceSettingsFragment = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        return mIsActive;
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        if (mDeviceListFragment != null && mDeviceListFragment.getActiveStatus()) {
            mDeviceListFragment.onPageSelected();
        } else {
            if (mDeviceListFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceListFragment.getActiveStatus() :  "
                                + mDeviceListFragment.getActiveStatus());
            }
        }
        if (mDeviceSettingsFragment != null &&  mDeviceSettingsFragment.getActiveStatus()) {
            mDeviceSettingsFragment.onPageSelected();
        } else {
            if (mDeviceSettingsFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceSettingsFragment.getActiveStatus() :  "
                                + mDeviceSettingsFragment.getActiveStatus());
            }
        }
        if (mDndSettingsListFragment != null &&  mDndSettingsListFragment.getActiveStatus()) {
            mDndSettingsListFragment.onPageSelected();
        } else {
            if (mDndSettingsListFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsListFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDndSettingsListFragment.getActiveStatus() :  "
                                + mDndSettingsListFragment.getActiveStatus());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden function called when page unselected
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageUnSelected");
        if (mDeviceListFragment != null && mDeviceListFragment.getActiveStatus()) {
            mDeviceListFragment.onPageUnSelected();
        } else {
            if (mDeviceListFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceListFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceListFragment.getActiveStatus() :  "
                                + mDeviceListFragment.getActiveStatus());
            }
        }
        if (mDeviceSettingsFragment != null && mDeviceSettingsFragment.getActiveStatus()) {
            mDeviceSettingsFragment.onPageUnSelected();
        } else {
            if (mDeviceSettingsFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceSettingsFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceSettingsFragment.getActiveStatus() :  "
                                + mDeviceSettingsFragment.getActiveStatus());
            }
        }
        if (mDndSettingsListFragment != null && mDndSettingsListFragment.getActiveStatus()) {
            mDndSettingsListFragment.onPageUnSelected();
        } else {
            if (mDndSettingsListFragment == null) {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDndSettingsListFragment null ");
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mDndSettingsListFragment.getActiveStatus() :  "
                                + mDndSettingsListFragment.getActiveStatus());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
        if (mDeviceListFragment != null) {
            mDeviceListFragment.setIsShowing(isActive);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
    }

    /**
     * @brief Function used to initialize device details.
     */
    private void initializeDeviceDetails() {
        TraceLog.entryLog();
        IDeviceDetailsPresenter deviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        DeviceDetailsFragment deviceDetailsFragment = DeviceDetailsFragment.getInstance();
        if (deviceDetailsFragment != null && deviceDetailsPresenter != null
                && (deviceDetailsPresenter.getPairedDeviceList() != null)) {
            addDeviceListFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add DeviceListFragment after successful completion of pairing.
     */
    private void addDeviceListFragment() {
        TraceLog.entryLog();
        if (mDeviceListFragment == null) {
            mDeviceListFragment = new DeviceListFragment();
        }
        if (mDeviceSettingsFragment == null) {
            mDeviceSettingsFragment = new DeviceSettingsFragment();
        }
        if (mDndSettingsListFragment == null) {
            mDndSettingsListFragment = new DndSettingsListFragment();
        }
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_device_list, mDeviceListFragment)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }
}
