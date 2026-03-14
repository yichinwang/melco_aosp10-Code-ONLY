/**
 * @file        CarlifeNoPhoneConnectedFragment.java
 * @brief       Fragment class used for showing No carlife phone connected screen
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arya Krishna
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.CarlifeHelpPopupHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Class used to display CarLife No Phone connected Fragment.
 */
public class CarlifeNoPhoneConnectedFragment extends Fragment implements View.OnClickListener {


    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of Timer.
     */
    private Timer mTimer;

    /**
     * instance of TextView to show heading.
     */
    private TextView mTextViewHeading;

    /**
     * instance of Button to reconnect.
     */
    private Button mButtonReconnect;

    /**
     * instance of Button to exit.
     */
    private Button mButtonExit;

    /**
     * instance of Button to show Help screen.
     */
    private Button mButtonHelp;

    /**
     * Instance of IProjectionDetailsView.
     */
    private IProjectionDetailsView mProjectionDetailsView;

    /**
     * @brief Constructor of CarlifeNoPhoneConnectedFragment.
     */
    public CarlifeNoPhoneConnectedFragment() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @param inflater           : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {

        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_carlife_no_phone_connected, container, false);
        mContext = view.getContext();
        initviews(view);
        setTextView();
        mButtonReconnect.setOnClickListener(this);
        mButtonHelp.setOnClickListener(this);
        mButtonExit.setOnClickListener(this);
        checkHelpScreenShowTimer();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to set IProjectionDetailsView Listener.
     * @param iProjectionDetailsView : IProjectionDetailsView.
     */
    public void setListener(IProjectionDetailsView iProjectionDetailsView) {
        mProjectionDetailsView = iProjectionDetailsView;
    }

    /**
     * @brief This method is to initialize views
     * @param view : view
     */
    private void initviews(View view) {
        TraceLog.entryLog();
        mTextViewHeading = view.findViewById(R.id.text_view_heading);
        mButtonExit = view.findViewById(R.id.button_exit);
        mButtonHelp = view.findViewById(R.id.button_help);
        mButtonReconnect = view.findViewById(R.id.button_reconnect);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to set values to views
     */
    private void setTextView() {
        TraceLog.entryLog();
        String heading = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_NO_PHONE_CONNECTED);
        mTextViewHeading.setText(heading);

        String exit = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_EXIT);
        mButtonExit.setText(exit);

        String help = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_HELP);
        mButtonHelp.setText(help);

        String reconnect = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PHONE_CARLIFE_RECONNECT);
        mButtonReconnect.setText(reconnect);
    }

    /**
     * @brief This method is used to check Help screen show timer status.
     */
    private void checkHelpScreenShowTimer() {
        TraceLog.entryLog();
        //timerStatus - To identify whether the timer already started in an IGN cycle
        boolean timerStatus = PhoneUtilities.getTimerStatusOfCarLifeNoPhoneConnectedPopup();
        if (!timerStatus) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_STARTED);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "CarLife_No_Phone_Onstate_change_Timer_Started");
            HistoricalData.setHistoricalDataMap(PhoneHmiConstants.KEY_CL_NO_PHONE_CONNECTED_TIMER_STATUS,
                    true);
            mTimer = new Timer();
            TimerTask mTimerTask = new TimerTask() {
                @Override
                public void run() {
                    sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_ONSTATE_CHANGED_TIMER_COMPLETED);
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "CarLife_No_Phone_Onstate_change_Timer_Completed");
                    //CACDF-66850 : CarLife Connection Help page not display automatically
                    // after 30s when there is no MD connected
                    help();
                }
            };
            //Show CarLife help page after 30 seconds
            mTimer.schedule(mTimerTask, PhoneHmiConstants.TIME_DELAY_THIRTY_SECONDS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when view in the screen is clicked.
     * @param viewItem : Instance of View object.
     */
    @Override
    public void onClick(View viewItem) {
        TraceLog.entryLog();
        int id = viewItem.getId();
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "onClick Id : " + id);
        if (id == R.id.button_help) {
            help();
        } else if (id == R.id.button_reconnect) {
            reconnect();
        } else if (id == R.id.button_exit) {
            closeFragment();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Unhandled click");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for cancel the popup
     */
    private void closeFragment() {
        TraceLog.entryLog();
        if (mContext != null) {
            stopTimer();
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "closeFragment");
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_RETURN);
            if (getActivity() != null) {
                getActivity().finish();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to trigger the reconnect option
     */
    private void reconnect() {
        TraceLog.entryLog();
        if (mProjectionDetailsView != null) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_RECONNECT_DEVICE);
            mProjectionDetailsView.reconnectCarLife();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "projectionDetailsView null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to stop timer
     */
    private void stopTimer() {
        TraceLog.entryLog();
        if (mTimer != null) {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_TIMER);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Cancel_Timer");
            mTimer.cancel();
        } else {
            sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_CANCEL_TIMER_IS_NULL);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Cancel_Timer_is_Null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to trigger help popup of carlife
     */
    private void help() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CARLIFE_NO_PHONE_SHOW_HELP);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "CarLife_No_Phone_Show_Help");
        stopTimer();
        CarlifeHelpPopupHandler carlifeHelpPopupHandler = new CarlifeHelpPopupHandler(getActivity());
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE,
                PhoneHmiConstants.PhonePopupIds.CARLIFE_HELP);
        carlifeHelpPopupHandler.showPopup(bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when fragment is no longer in the foreground.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        stopTimer();
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to handle fragment destroy event
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        stopTimer();
        TraceLog.exitLog();

    }

}

