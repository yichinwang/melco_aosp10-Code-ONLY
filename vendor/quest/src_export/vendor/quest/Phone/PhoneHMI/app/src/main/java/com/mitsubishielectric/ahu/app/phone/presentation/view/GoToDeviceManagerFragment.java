/**
 * @file        GoToDeviceManagerFragment.java
 * @brief       Class used to show Go To Device Manager Fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen John Abraham
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;
import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used to show Go To Device Manager Fragment
 */
public class GoToDeviceManagerFragment extends Fragment implements IRootUpdater {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Go to device manager text view
     */
    private TextView mGoToDeviceManagerTextView;

    /**
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * @brief Constructor for BottomBarFragment.
     */
    public GoToDeviceManagerFragment() {
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                GoToDeviceManagerFragment.class.getSimpleName());
    }

    /**
     * @brief The system calls this when creating the fragment.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     *
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view.
     * @param inflater           : LayoutInflater object that can be used to inflate any views in the
     *                           fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                GoToDeviceManagerFragment.class.getSimpleName());
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_go_to_device_manager_message, container, false);
        mFragmentLog.logOnCreateView();
        mGoToDeviceManagerTextView = view.findViewById(R.id.text_view_pair_a_phone);
        updateTextView();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT,
                true);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_SHOW_STATUS_OF_GO_TO_DEVICE_MANAGER_FRAGMENT,
                false);
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to handle theme change
     */
    @Override
    public void onRootViewUpdate() {
        notifyDatachanges();
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_INVALID_CONTEXT);
        }
    }


    /**
     * @brief Method used for updating screen in handler
     */
    private void notifyDatachanges() {
        NotifyRunnable updateListThread = new NotifyRunnable();
        mHandler.post(updateListThread);
    }

    /**
     * @brief Used for background processing for notifyItemChanged.
     */
    private class NotifyRunnable implements Runnable {

        public NotifyRunnable() {
        }

        /**
         * @brief Used for refreshing the data set.
         */
        @Override
        public void run() {
            updateTextView();
        }
    }


    /**
     * @brief Method to update textView.
     */
    private void updateTextView() {
        TraceLog.entryLog();
        if (mGoToDeviceManagerTextView != null) {
            mGoToDeviceManagerTextView.setText(PhoneUtilities.getResourceString(getContext(), PhoneStringConstants
                    .GO_TO_DEVICE_MANAGER));
        }
        TraceLog.exitLog();
    }

}
