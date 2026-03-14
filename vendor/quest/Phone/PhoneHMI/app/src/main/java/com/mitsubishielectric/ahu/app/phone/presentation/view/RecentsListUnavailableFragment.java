/**
 * @file      RecentsListUnavailableFragment.java
 * @brief     Fragment class used to show no recent list screen.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * Fragment class used to show no recent list screen.
 */
public class RecentsListUnavailableFragment extends Fragment  {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Textview instance to show "No Recents" text
     */
    private TextView mTextNorecents;

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                           fragme
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_recent_list_unavailable, container, false);
        Context context = view.getContext();
        mTextNorecents = view.findViewById(R.id.phone_no_recents_text);
        mTextNorecents.setText(PhoneUtilities.getResourceString(context,
                PhoneStringConstants.RecentScreen.RECENT_NO_CALLS_AVAILABLE));
        return view;
    }

    /**
     * @brief Method to updated "No Recents" text
     */
    public void updateNoRecentsText() {
        TraceLog.entryLog();
        Context context = getActivity();
        if (mTextNorecents != null && context != null) {
            mTextNorecents.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.RecentScreen.RECENT_NO_CALLS_AVAILABLE));
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTextNorecents/context null");
            sLogUtility.warn(PhoneHmiLogIds.RECENT_UNAVAILABLE_FRAGMENT_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }
}