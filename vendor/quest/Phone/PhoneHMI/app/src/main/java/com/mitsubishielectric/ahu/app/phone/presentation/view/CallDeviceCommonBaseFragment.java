/**
 * @file      CallDeviceCommonBaseFragment.java
 * @brief     Class used to show Call Device Common BaseFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class is used to show CallDeviceCommonBaseFragment.
 */
public class CallDeviceCommonBaseFragment extends Fragment implements IBasePager {

    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Variable for screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of DeviceDetailsFragment.
     */
    private DeviceDetailsFragment mDeviceDetailsFragment;

    /**
     * Instance of CallDetailsFragment.
     */
    private CallDetailsFragment mCallDetailsFragment;

    /**
     * Instance of CallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * @brief Constructor used to set instance of DeviceDetailsFragment.
     */
    public CallDeviceCommonBaseFragment() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mDeviceDetailsFragment = new DeviceDetailsFragment();
        mCallDetailsFragment = new CallDetailsFragment();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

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
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                CallDeviceCommonBaseFragment.class.getSimpleName());
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_call_device_base, container, false);

        //Fix for CACDF-114934 >> Device list is loaded while call is in progress.
        if (mCallDetailsPresenter != null && mCallDetailsPresenter.checkActiveCallIsInProgress()) {
            addCallDetailsFragment();
        } else {
            addDeviceDetailsFragment();
        }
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
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_GET_ACTIVE_STATUS, mIsActive);
        return mIsActive;
    }

    /**
     * @brief Get function for call screen active status
     * @return boolean: Return the call screen active status
     */
    public boolean getCallTabActiveStatus() {
        boolean callTabActiveStatus;
        callTabActiveStatus = mCallDetailsFragment.getActiveStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "callTabActiveStatus " + callTabActiveStatus);
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_GET_CALL_ACTIVE_STATUS, callTabActiveStatus);
        return callTabActiveStatus;
    }

    /**
     * @brief Get function for Device screen active status
     * @return boolean: Return the Device screen active status
     */
    public boolean getDeviceTabActiveStatus() {
        boolean deviceTabActiveStatus;
        deviceTabActiveStatus = mDeviceDetailsFragment.getActiveStatus();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "deviceTabActiveStatus " + deviceTabActiveStatus);
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_GET_DEVICE_ACTIVE_STATUS, deviceTabActiveStatus);
        return deviceTabActiveStatus;
    }

    /**
     * @brief This is an overridden function called when page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onPageSelected");
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_SELECTED);
        if (mDeviceDetailsFragment != null && mDeviceDetailsFragment.getActiveStatus()) {
            mDeviceDetailsFragment.onPageSelected();
        } else {
            if (mDeviceDetailsFragment == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsFragment null ");
                mLogerInstance.warn(PhoneHmiLogIds.CDCBF_OPS_MDVC_DTLS_FRGMNT_NULL);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceDetailsFragment.getActiveStatus() :  "
                                + mDeviceDetailsFragment.getActiveStatus());
                mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_SELECTED_ACTIVE_STATUS_DEVICE,
                        mDeviceDetailsFragment.getActiveStatus());
            }
        }
        if (mCallDetailsFragment != null && mCallDetailsFragment.getActiveStatus()) {
            mCallDetailsFragment.onPageSelected();
        } else {
            if (mCallDetailsFragment == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetailsFragment null ");
                mLogerInstance.warn(PhoneHmiLogIds.CDCBF_OPS_MCALL_DTLS_FRGMNT_NULL);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mCallDetailsFragment.getActiveStatus() :  "
                                + mCallDetailsFragment.getActiveStatus());
                mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_SELECTED_ACTIVE_STATUS_CALL,
                        mCallDetailsFragment.getActiveStatus());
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
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_UNSELECTED);
        if (mDeviceDetailsFragment != null && mDeviceDetailsFragment.getActiveStatus()) {
            mDeviceDetailsFragment.onPageUnSelected();
        } else {
            if (mDeviceDetailsFragment == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsFragment null ");
                mLogerInstance.warn(PhoneHmiLogIds.CDCBF_OPUS_MDVC_DTLS_FRGMNT_NULL);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mDeviceDetailsFragment.getActiveStatus() :  "
                                + mDeviceDetailsFragment.getActiveStatus());
                mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_UNSELECTED_ACTIVE_STATUS_DEVICE,
                        mDeviceDetailsFragment.getActiveStatus());
            }
        }

        if (mCallDetailsFragment != null && mCallDetailsFragment.getActiveStatus()) {
            mCallDetailsFragment.onPageUnSelected();
        } else {
            if (mCallDetailsFragment == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetailsFragment null ");
                mLogerInstance.warn(PhoneHmiLogIds.CDCBF_OPUS_MCALL_DTLS_FRGMNT_NULL);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mCallDetailsFragment.getActiveStatus() :  "
                                + mCallDetailsFragment.getActiveStatus());
                mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ON_PAGE_UNSELECTED_ACTIVE_STATUS_CALL,
                        mCallDetailsFragment.getActiveStatus());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    private void setActiveStatus(boolean isActive) {
        this.mIsActive = isActive;
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_SET_ACTIVE_STATUS, mIsActive);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
    }

    /**
     * @brief Function used to add DeviceDetailsFragment.
     */
    public void addDeviceDetailsFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ADD_DEVICE_DETAILS_FRAGMENT, mIsActive);
        if (mIsActive) {
            mDeviceDetailsFragment.setDeviceListInstanceDetails(PhoneHmiConstants.DDF_IN_7_TAB);
            FragmentManager fragmentManager = getChildFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_call_device, mDeviceDetailsFragment)
                    .commitNowAllowingStateLoss();
            mCallDetailsFragment.setActiveStatus(false);
            mDeviceDetailsFragment.setActiveStatus(true);
            if (!fragmentManager.isStateSaved()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isStateSaved false");
                fragmentManager.popBackStackImmediate();
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add CallDetailsFragment after receiving the call.
     */
    public void addCallDetailsFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive " + mIsActive);
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_ADD_CALL_DETAILS_FRAGMENT, mIsActive);
        if (mIsActive) {
            FragmentManager fragmentManager = getChildFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_call_device, mCallDetailsFragment)
                    .commitAllowingStateLoss();
            mCallDetailsFragment.setActiveStatus(true);
            mDeviceDetailsFragment.setActiveStatus(false);
            // CACDF-32648 - Pairing popups canceled when call available.
            IPopupServicePresenter popupServicePresenter
                    = PopupServicePresenter.getInstance(getActivity().getApplicationContext());
            popupServicePresenter.cancelAllPairingPopups();
            if (!fragmentManager.isStateSaved()) {
                fragmentManager.popBackStackImmediate();
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to get the current call details.
     * @return List&lt;CallData&gt; : Return current call details.
     */
    public List<CallData> getCurrentCallDetails() {
        TraceLog.entryLog();
        List<CallData> callDataList = mCallDetailsFragment.getCurrentCallDetails();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList : " + callDataList);
        if (callDataList != null) {
            mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_GET_CURRENT_CALL_DETAILS,
                    callDataList.toString());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
            mLogerInstance.warn(PhoneHmiLogIds.CDCBF_GCCD_CALLDATA_LIST_NULL);
        }
        TraceLog.exitLog();
        return callDataList;
    }

    /**
     * @brief Function used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList : " + callDataList);
        if (callDataList != null) {
            mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_CALL_STATUS_CHANGED, callDataList.toString());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList is null");
            mLogerInstance.warn(PhoneHmiLogIds.CDCBF_CSC_CALLDATA_LIST_NULL);
        }
        if (mCallDetailsFragment.getCreatedStatus()) {
            mCallDetailsFragment.callStatusChanged(callDataList);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "call screen not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set arguments for Device Details fragment.
     * @param bundle : Contains the Bundle.
     */
    public void setArguments(@Nullable Bundle bundle) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setArguments");
        mLogerInstance.info(PhoneHmiLogIds.PH_CDCBF_SET_ARGUMNTS);
        mDeviceDetailsFragment.setArguments(bundle);
    }

    /**
     * @brief Method to set device manager active status.
     * @param activeStatus : represent the active status.
     */
    public void setDeviceManagerActive(boolean activeStatus) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setPhoneActiveStatus" + activeStatus);
        if (mDeviceDetailsFragment != null) {
            mDeviceDetailsFragment.setDeviceManagerActiveStatus(activeStatus);
        }
    }
}
