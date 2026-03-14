/**
 * @file      TimePickerActivity.java
 * @brief     Activity class for showing Time Picker Pop-up.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Shanooj
 */

package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.mitsubishielectric.ahu.app.fotahmi.R;
import com.mitsubishielectric.ahu.app.fotahmi.SoftwareUpdateReceiver;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiLogIds;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaStringConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.view.timeselector.TimeSelector;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * An example full-screen activity that shows Time Picker Pop-up.
 */
public class TimePickerActivity extends AppCompatActivity implements TimeSelector.OnTimeSelectedListener,
        View.OnClickListener {


    /**
     * Boolean value to denote intent status.
     */
    private boolean mOutsideTouchIntentStatus = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * Instance of TimeSelector
     */
    private TimeSelector mTimeSelector;

    /**
     * Instance of close button layout
     */
    private RelativeLayout mCloseButtonLayout;

    /**
     * Instance of title textview
     */
    private TextView mTitleTextView;

    /**
     * Instance of Cancel button
     */
    private Button mCancelButton;

    /**
     * Instance of SetTime single button
     */
    private Button mSetTimeButton;

    /**
     * Instance of SetTime button
     */
    private Button mSetTimeButtonSingle;

    /**
     * Instance for Type of Popup which starts this activity
     */
    private int mSenderPopUp;

    /**
     * Instance of SoftwareUpdateReceiver.
     */
    private SoftwareUpdateReceiver mSoftwareUpdateReciever;
    /**
     * Instance of two button layout
     */
    private LinearLayout mTwoButtonLayout;

    /**
     * constant used for time settings
     */
    private int mConstantOne = 1;

    /**
     * constant used for time settings
     */
    private int mConstantZero = 0;

    /**
     * constant used for time settings
     */
    private int mConstantDeafault = -1;

    /**
     * Instance to store am / pm
     */
    private String mTimeSet;

    private LinearLayout mSingleButtonLayout;

    /**
     * Instance of SchedulerActivityBroadcastReceiver.
     */
    private SchedulerActivityBroadcastReceiver mSchedulerActivityBroadcastReceiver;


    /**
     * Life cycle method of this activity, triggered when it is created
     * @param savedInstanceState : saved instance
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        setContentView(R.layout.activity_time_select);
        initViews();
        setListeners();
        SoftwareUpdateData.setTimePickerContext(this);

        mSchedulerActivityBroadcastReceiver = new SchedulerActivityBroadcastReceiver();
        IntentFilter intentFilter = new IntentFilter(FotaHmiConstants.ACTION_CLOSE_SCHEDULER_ACTIVITY);
        registerReceiver(mSchedulerActivityBroadcastReceiver, intentFilter);

        if (getIntent() != null) {
            mSenderPopUp = getIntent().getIntExtra(FotaHmiConstants.POP_UP_SOURCE, 0);
        }
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_CREATE_CALLED);

        setUiElementsBasedOnSenderPopUp(mSenderPopUp);

        String mTextSetTime = FotaUtilities.getResourceString(this, FotaStringConstants
                .SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT);
        mSetTimeButton.setText(mTextSetTime);

        String mSetTitle = FotaUtilities.getResourceString(this,
                FotaStringConstants.SoftwareUpdateWifi.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TITLE);
        mTitleTextView.setText(mSetTitle);
        mSetTimeButtonSingle.setText(mTextSetTime);
        String mTextCancel = FotaUtilities.getResourceString(this, FotaStringConstants
                .SoftwareUpdateUsb.SOFTWARE_UPDATE_USB_CANCEL_TEXT);
        mCancelButton.setText(mTextCancel);
        TraceLog.exitLog();
    }

    /**
     * This method will initialize all the UI components to variables.
     */
    private void initViews() {
        TraceLog.entryLog();
        mTimeSelector = findViewById(R.id.time_selector);
        mCloseButtonLayout = findViewById(R.id.linear_layout_image_close);
        mCancelButton = findViewById(R.id.button_cancel);
        mSetTimeButton = findViewById(R.id.button_set_time);
        mTitleTextView = findViewById(R.id.text_software_update);
        mSetTimeButtonSingle = findViewById(R.id.button_set_time_single);
        mSingleButtonLayout = findViewById(R.id.button_update_now_single_layout);
        mTwoButtonLayout = findViewById(R.id.two_button_layout);
        TraceLog.exitLog();
    }

    /**
     * This method will set listeners for UI components.
     */
    private void setListeners() {
        TraceLog.entryLog();
        mTimeSelector.setTimeSelectedListener(this);
        mCloseButtonLayout.setOnClickListener(this);
        mCancelButton.setOnClickListener(this);
        mSetTimeButton.setOnClickListener(this);
        mSetTimeButtonSingle.setOnClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * This method will change the visibility of buttons based on the PopUp which starts the activity
     *
     * @param senderPopUp -> Id of the PopUP
     */
    private void setUiElementsBasedOnSenderPopUp(int senderPopUp) {
        TraceLog.entryLog();
        if (senderPopUp == FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE) {
            mCloseButtonLayout.setVisibility(View.GONE);
            mSingleButtonLayout.setVisibility(View.VISIBLE);
            mTwoButtonLayout.setVisibility(View.GONE);
        } else {
            mCloseButtonLayout.setVisibility(View.VISIBLE);
            mSingleButtonLayout.setVisibility(View.GONE);
            mTwoButtonLayout.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief on click method for views
     * @param v : view
     */
    @Override
    public void onClick(View v) {
        TraceLog.entryLog();
        mLogUtility.warn(FotaHmiLogIds.WIFI_SW_TIME_PICKER_START_OF_ONCLICK,
                FotaHmiConstants.TAG, "Start of onClick  called mOutsideTouchIntentStatus: "
                        + mOutsideTouchIntentStatus);
        if (v == null) {
            return;
        }
        mOutsideTouchIntentStatus = true;
        switch (v.getId()) {
            case R.id.linear_layout_image_close:
                openUpdateAvailablePopup();
                finish();
                break;
            case R.id.button_cancel:
                openUpdateAvailablePopup();
                finish();
                break;
            case R.id.button_set_time :
                sendBroadCastToSystemService();
                break;
            case R.id.button_set_time_single :
                sendBroadCastToSystemService();
                break;
            default:
                break;
        }
        mLogUtility.warn(FotaHmiLogIds.WIFI_SW_TIME_PICKER_END_OF_ONCLICK,
                FotaHmiConstants.TAG, "End of onClick  called mOutsideTouchIntentStatus: " + mOutsideTouchIntentStatus);
        TraceLog.exitLog();
    }

    /**
     * This method is used to open Update Available popup
     */
    private void openUpdateAvailablePopup() {
        WifiSoftwareUpdateAvailablePopup wifiSoftwareUpdateAvailablePopup = new
                WifiSoftwareUpdateAvailablePopup(getApplicationContext());
        wifiSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    /**
     * This method will send selected date time to system service as a broadcast intent
     * and also send broadcast for showing Confirmation Pop-up.
     */
    private void sendBroadCastToSystemService() {
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.WIFI_SW_TIME_PICKER,
                "sendBroadCastToSystemService ", FotaHmiConstants.TAG + "mTimeSet: " + mTimeSet);
        Intent popupIntent = new Intent();
        popupIntent.addCategory(FotaHmiConstants.CATEGORY_CONFIRMATION_POPUP);
        popupIntent.setAction(FotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP);
        popupIntent.putExtra(FotaHmiConstants.SELECTED_TIME_SCHEDULE, mTimeSet);
        popupIntent.putExtra("PickerType", mSenderPopUp);
        sendBroadcast(popupIntent);
        finish();
        TraceLog.exitLog();
    }

    /**
     * This interface method is used to save time values from {@link TimeSelector}
     *
     * @param time -> Hours selected in Time Picker
         */
    @Override
    public void onTimeSelected(String time) {
        this.mTimeSet = time;
        TraceLog.log(Log.INFO, FotaHmiConstants.TAG
                + " onTimeSelected ", " " + mTimeSet);
    }


    @Override
    protected void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_PAUSE_OUTSIDE_TOUCH_STATUS,
                " mOutsideTouchIntentStatus: " + mOutsideTouchIntentStatus);
        if (!mOutsideTouchIntentStatus) {
            Intent newIntent = new Intent();
            newIntent.setAction(Const.ACTION_OTA_OPERATION_SUSPENDED);
            newIntent.addCategory(Const.CATEGORY_WIFI_UPDATE);
            sendBroadcast(newIntent);
            mLogUtility.info(FotaHmiLogIds.WIFI_SW_SENDING_SUSPENDED_FROM_TIME_PICKER_POPUP,
                    "OPERATION_SUSPENDED Intent from TimePicker Popup",
                    FotaHmiConstants.TAG + " OPERATION_SUSPENDED Intent from TimePicker Popup");
        } else {
            // Do Nothing
        }
        boolean isPopupShow = isPopupShowing();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_PAUSE_CALLED, " isPopupShow"
                + isPopupShow);
        if (!isPopupShow) {
            // Stop 60 sec timer for user interaction.
            SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        SoftwareUpdateData.setTimePickerContext(null);
        unregisterReceiver(mSchedulerActivityBroadcastReceiver);
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_DESTROY_CALLED);
        TraceLog.exitLog();
    }

    @Override
    protected void onStart() {
        super.onStart();
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_START_CALLED);
        TraceLog.exitLog();
    }

    @Override
    protected void onStop() {
        super.onStop();
        TraceLog.entryLog();
        boolean isPopupShow = isPopupShowing();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_STOP_CALLED, "isConfirmationPopup "
                + isPopupShow);
        if (!isPopupShow) {
            // Stop 60 sec timer for user interaction.
            SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
        }
        finish();
        TraceLog.exitLog();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_NEW_INTENT_CALLED);
        SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
        TraceLog.exitLog();
    }

    @Override
    protected void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_ON_RESUME_CALLED);
        SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
        TraceLog.exitLog();
    }

    /**
     * Method to check whether specified popup is currenlty showing or not in foreground
     * @return
     */
    private boolean isPopupShowing() {
        TraceLog.entryLog();
        boolean isConfirmationPopup = false;
        if (SoftwareUpdatePopupPresenter.getInstance()
                .isShowing(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION)
                || SoftwareUpdatePopupPresenter.getInstance()
                        .isShowing(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_AVAILABLE)
                || SoftwareUpdatePopupPresenter.getInstance()
                        .isShowing(FotaHmiConstants.POPUP_WIFI_SOFTWARE_UPDATE_SCHEDULE)) {
            isConfirmationPopup = true;
        }
        TraceLog.exitLog();
        return isConfirmationPopup;
    }

    /**
     * @brief SchedulerActivityBroadcastReceiver is used to finish TimePickerActivity.
     */
    private class SchedulerActivityBroadcastReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null) {
                if (intent.getAction().equals(FotaHmiConstants.ACTION_CLOSE_SCHEDULER_ACTIVITY)) {
                    mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_GOING_TO_FINISH);
                    finish();
                } else {
                    mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_NOT_GOING_TO_FINISH);
                }
            } else {
                mLogUtility.info(FotaHmiLogIds.SW_UPDATE_SCHEDULER_ACTIVITY_RECEIVING_NULL_IN_RECEIVER);
            }
            TraceLog.exitLog();
        }
    }
}
