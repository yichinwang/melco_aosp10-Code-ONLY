/**
 * @file        LoadingFragment.java
 * @brief       Fragment class used to show Loading screen
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy S Nair
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used for showing loading fragment.
 */
public class LoadingFragment extends Fragment {

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;


    /**
     * Variable used for storing status of loading
     */
    private boolean mIsActive = false;

    /**
     * Instance of loading text view
     */
    private TextView mLoadingTextView;

    /**
     * Instance of please wait text view
     */
    private TextView mWaitLoadingTextView;

    /**
     * @brief Default constructor.
     */
    public LoadingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                LoadingFragment.class.getSimpleName());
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
        View view = inflater.inflate(R.layout.initial_loading, container, false);
        mLoadingTextView = view.findViewById(R.id.main_activity_loading_txt);
        mWaitLoadingTextView = view.findViewById(R.id.main_activity_pls_wait_txt);
        mIsActive = true;
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method invoked on destroy.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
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
        mLogUtility.info(PhoneHmiLogIds.LOADING_FRAGMENT_GET_IS_ACTIVE_IS_ACTIVE, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }
}
