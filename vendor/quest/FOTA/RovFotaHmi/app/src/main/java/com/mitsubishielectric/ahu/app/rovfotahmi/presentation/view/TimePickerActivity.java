/**
 * @file TimePickerActivity.java
 * @brief Activity class for showing Time Picker Pop-up.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view;

import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.ACTION_FINISH;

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
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.mitsubishielectric.ahu.app.rovfotahmi.R;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiLogIds;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaStringConstants;
import com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaUtilities;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.view.timeselector.TimeSelector;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * An example full-screen activity that shows Time Picker Pop-up.
 */
public class TimePickerActivity extends AppCompatActivity implements TimeSelector.OnTimeSelectedListener,
        View.OnClickListener {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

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
     * Instance for EV Type Popup which starts this activity
     */
    private boolean mEvSenderPopUp;

    /**
     * Instance of two button layout
     */
    private LinearLayout mTwoButtonLayout;

    /**
     * Instance to store hour
     */
    private int mHour;

    /**
     * Instance to store Minute
     */
    private int mMinute;

    /**
     * Instance of connection text
     */
    private TextView mSetConnectionText;

    /**
     * Instance to store am / pm
     */
    private String mAmOrPm;

    /**
     * Boolean value to denote button click.
     */
    private boolean mIsButtonClicked = false;

    private LinearLayout mSingleButtonLayout;

    /**
     * local broadcast for finishing time picker activity
     */
    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent == null) {
                return;
            }
            TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " onReceive, finish activity "
                    + intent.getAction());
            mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_BROADCAST_RECEIVED_FOR_FINISHING, "action "
                    + intent.getAction());
            finish();
        }
    };

    /**
     * Life cycle method of this activity, triggered when it is created
     *
     * @param savedInstanceState : saved instance
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        setContentView(R.layout.activity_time_select);
        initViews();
        setListeners();
        if (getIntent() != null) {
            mSenderPopUp = getIntent().getIntExtra(RovFotaHmiConstants.POP_UP_SOURCE, 0);
            TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG + "ROVTIME PU1392 mSenderPopUp", "" + mSenderPopUp);
        }

        setUiElementsBasedOnSenderPopUp(mSenderPopUp);

        String mTextSetTime = RovFotaUtilities.getResourceString(this, RovFotaStringConstants
                .SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_SET_TIME_TEXT);
        mSetTimeButton.setText(mTextSetTime);

        String mSetTitle = RovFotaUtilities.getResourceString(this,
                RovFotaStringConstants.SoftwareUpdateRov.ROVFOTA_SOFTWARE_UPDATE_TEXT);
        mTitleTextView.setText(mSetTitle);
        mSetTimeButtonSingle.setText(mTextSetTime);
        String mTextCancel = RovFotaUtilities.getResourceString(this, RovFotaStringConstants
                .SoftwareUpdateRov.SOFTWARE_UPDATE_USB_CANCEL_TEXT);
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
        mSetConnectionText = findViewById(R.id.text_internet_connection);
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
        LocalBroadcastManager.getInstance(this).registerReceiver(mMessageReceiver,
                new IntentFilter(ACTION_FINISH));
        TraceLog.exitLog();
    }

    /**
     * This method will change the visibility of buttons based on the PopUp which starts the activity
     *
     * @param senderPopUp -> Id of the PopUP
     */
    private void setUiElementsBasedOnSenderPopUp(int senderPopUp) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG, " senderPopUp: " + senderPopUp);
        if (senderPopUp == RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_FORCED) {
            mCloseButtonLayout.setVisibility(View.GONE);
            mSingleButtonLayout.setVisibility(View.VISIBLE);
            mTwoButtonLayout.setVisibility(View.GONE);
        } else {
            mCloseButtonLayout.setVisibility(View.GONE);
            mSingleButtonLayout.setVisibility(View.GONE);
            mTwoButtonLayout.setVisibility(View.VISIBLE);
        }
        String mTextInternet;
        if (RovSoftwareUpdatePopupModel.sIsElectric) {
            mTextInternet = RovFotaUtilities.getResourceString(this, RovFotaStringConstants
                    .SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT_LONG);
        } else {
            mTextInternet = RovFotaUtilities.getResourceString(this, RovFotaStringConstants
                    .SoftwareUpdateRov.POPUP_SOFTWARE_UPDATE_WIFI_TIME_PICKER_INTERNET_TEXT);
        }
        mSetConnectionText.setText(mTextInternet);
        TraceLog.exitLog();
    }

    /**
     * @param v : view
     * @brief on click method for views
     */
    @Override
    public void onClick(View v) {
        TraceLog.entryLog();
        if (v == null) {
            return;
        }

        switch (v.getId()) {
            case R.id.linear_layout_image_close:
            case R.id.button_cancel:
                setPopupCloseAction();
                break;
            case R.id.button_set_time:
            case R.id.button_set_time_single:
                sendBroadCastToSystemService();
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * This method will send send broadcast for showing Confirmation Pop-up.
     */
    private void sendBroadCastToSystemService() {
        TraceLog.entryLog();
        mIsButtonClicked = true;
        String formattedHour = String.format("%02d", mHour);
        String formattedMinute = String.format("%02d", mMinute);
        String mTimeSet = formattedHour + ":" + formattedMinute + " " + mAmOrPm;

        mLogUtility.info(RovFotaHmiLogIds.ROV_SW_TIME_PICKER,
                " sendBroadCastToSystemService " + mTimeSet,
                RovFotaHmiConstants.TAG + " sendBroadCastToSystemService " + mTimeSet);

        // Sending broadcast to showing Confirmation Pop-up.
        TraceLog.log(Log.INFO, RovFotaHmiConstants.TAG + " ROVTIME mTimeSet : ", "HH:MM Am/Pm" + mTimeSet);
        Intent popupIntent = new Intent();
        popupIntent.addCategory(RovFotaHmiConstants.CATEGORY_CONFIRMATION_POPUP);
        popupIntent.setAction(RovFotaHmiConstants.ACTION_TYPE_CONFIRMATION_POPUP);
        popupIntent.putExtra(RovFotaHmiConstants.SELECTED_TIME_SCHEDULE, mTimeSet);
        popupIntent.putExtra("PickerType", mSenderPopUp);
        sendBroadcast(popupIntent);

        finish();
        TraceLog.exitLog();
    }

    /**
     * This method will send a broadcast intent to service
     */
    private void sendBroadCastToSystemService2() {
        TraceLog.entryLog();

        Intent intent2 = new Intent();
        intent2.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        intent2.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
        intent2.setAction(RovFotaHmiConstants.ACTION_UPDATE_LOCK);
        sendBroadcast(intent2);

        finish();
        TraceLog.exitLog();
    }

    /**
     * This interface method is used to save time values from {@link TimeSelector}
     *
     * @param hour   -> Hours selected in Time Picker
     * @param minute -> Minutes selected in Time Picker
     * @param amOrPm -> AM/PM selected in Time Picker
     */
    @Override
    public void setTimeDetails(int hour, int minute, String amOrPm) {
        TraceLog.entryLog();
        this.mHour = hour;
        this.mMinute = minute;
        this.mAmOrPm = amOrPm;
        TraceLog.exitLog();
    }

    private void setPopupCloseAction() {
        mIsButtonClicked = true;
        RovSoftwareUpdateAvailablePopup rovSoftwareUpdateAvailableSecondPopup = new
                RovSoftwareUpdateAvailablePopup(getApplicationContext());
        rovSoftwareUpdateAvailableSecondPopup.show(new SoftwareUpdateData());
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "setPopupCloseaction ");
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        RovSoftwareUpdatePopupModel.sActivityDisplayStatus = true;
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "onStart");
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_TIME_PICKER_ACTIVITY_ON_START);
        // Stop 60 sec timer for user interaction.
        SoftwareUpdatePopupPresenter.getInstance().startUserInteractionThread();
    }

    @Override
    protected void onStop() {
        super.onStop();
        RovSoftwareUpdatePopupModel.sActivityDisplayStatus = false;
        boolean isPopupShowing = SoftwareUpdatePopupPresenter.getInstance()
                .isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_SCHEDULE_CONFIRMATION)
                || SoftwareUpdatePopupPresenter.getInstance()
                        .isShowing(RovFotaHmiConstants.POPUP_ROV_SOFTWARE_UPDATE_AVAILABLE);
        TraceLog.log(Log.WARN, RovFotaHmiConstants.TAG, "onStop");
        mLogUtility.info(RovFotaHmiLogIds.ROVFOTA_HMI_TIME_PICKER_ACTIVITY_ON_STOP, "isPopupShowing "
                + isPopupShowing + " mIsButtonClicked " + mIsButtonClicked);
        if (!mIsButtonClicked) {
            sendUpdateCancelledBroadcast();
        }
        if (!isPopupShowing) {
            // Stop 60 sec timer for user interaction.
            SoftwareUpdatePopupPresenter.getInstance().cancelUserInteractionThread();
        }
    }

    /**
     * @brief Method used to handle receiving events to ROVFotaService.
     */
    public void sendUpdateCancelledBroadcast() {
        TraceLog.entryLog();
        Intent newIntent = new Intent();
        newIntent.addCategory(RovFotaHmiConstants.CATEGORY_ROV_UPDATE_NOTIFICATION);
        newIntent.setPackage(RovFotaHmiConstants.ROV_FOTA_SERVICE_PACKAGE_NAME);
        newIntent.setAction(RovFotaHmiConstants.ACTION_OTA_UPDATE_RESPONSE);
        newIntent.putExtra(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE,
                RovFotaHmiConstants.UPDATE_CANCELED_BY_USER);

        mLogUtility.info(RovFotaHmiLogIds.ROV_TIME_PICKER_ACTIVITY_ACTION_SEND_TO_SERVICE,
                "action to service: " + newIntent.getAction() + " extra value: "
                        + newIntent.getExtras().getInt(RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE),
                RovFotaHmiConstants.TAG + "action to service: "
                        + newIntent.getAction() + " extra value: " + newIntent.getExtras().getInt(
                        RovFotaHmiConstants.EXTRA_ROV_UPDATE_RESPONSE));

        sendBroadcast(newIntent);
        TraceLog.exitLog();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
    }
}
