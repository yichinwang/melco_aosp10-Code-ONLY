/**
 * @file      SearchInProgressFragment.java
 * @brief     Fragment class shows search in progress screen.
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
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class used to show search in progress.
 *
 */
public class SearchInProgressFragment extends Fragment {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Variable used for setting the active status.
     */
    private boolean mIsActive = false;

    /**
     * @brief Constructor
     */
    public SearchInProgressFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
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
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                SearchInProgressFragment.class.getSimpleName());
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_search_in_progress, container, false);
        mIsActive = true;
        TextView textViewSearchInProgress = view.findViewById(R.id.text_view_search_progress);
        textViewSearchInProgress.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneBookScreen.CONTACTS_SEARCH_IN_PROGRESS));
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method invoked on page selection.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on destroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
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
        mLogUtility.info(PhoneHmiLogIds.SEARCH_PROGRESS_FRAGMENT_GET_STATUS, mIsActive,
                "mIsActive " + mIsActive);
        TraceLog.exitLog();
        return mIsActive;
    }
}
