/**
 * @file      SiriusxmWidgetPopupActivity.java
 * @brief     This file contains the implementation of the SiriusxmWidgetPopupActivity
 *            to hold  Siriuxm widget popup screens.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.widget;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBlockExplicitModalPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmGameScheduledPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmVehicleFavoriteModalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmWidgetPopupActivity class.
 */
@SuppressLint("ParcelCreator")
public class SiriusxmWidgetPopupActivity extends FragmentActivity implements IMediaView,
        SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener, PopupOnDismiss,
        SiriusxmPopupPresenterImpl.BlockExplicitModelCloseClickListener,
        SiriusxmPopupPresenterImpl.GameScheduledModelCloseClickListener {

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Instance of SiriusxmBlockExplicitModalPopup.
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;

    /**
     * Instance of SiriusxmGameScheduledPopup.
     */
    private SiriusxmGameScheduledPopup mSiriusxmGameScheduledPopup;

    /**
     * Variable to store block explicit value.
     */
    private boolean mIsBlockExplicitModel = false;

    /**
     * Instance of SiriusxmHmiChannelData.
     */
    private SiriusxmHmiChannelData mSiriusxmHmiChannelData;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of SiriusxmChannelContent.
     */
    private SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Variable to store game scheduled popup.
     */
    private boolean mIsGameScheduledPopup = false;

    /**
     * @brief Activity lifecycle method.
     * @param savedInstanceState : object of Bundle.It has the position of Current Playing preset index,
     *        passed from RadioPlayingFragment.
     */
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_media);
        mContext = SiriusxmWidgetPopupActivity.this;
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            if (bundle.getParcelable(MediaConstants.CHANNEL_CONTENT) != null) {
                mSiriusxmHmiChannelData = bundle.getParcelable(MediaConstants.CHANNEL_CONTENT);
                if (mSiriusxmHmiChannelData != null) {
                    TraceLog.log(Log.INFO, TAG, "siriusxmHmiChannelData::" + mSiriusxmHmiChannelData.toString());
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "siriusxmHmiChannelData:: is null");
                }
            }
            if (bundle.get(SiriusXmConstants.POPUP_MODEL_BLOCK_EXPLICIT) != null) {
                mIsBlockExplicitModel = (boolean) bundle.get(SiriusXmConstants.POPUP_MODEL_BLOCK_EXPLICIT);
                TraceLog.log(Log.INFO, TAG, "isBlockExplicitModel" + mIsBlockExplicitModel);
            }

            if (bundle.getParcelable(SiriusXmConstants.PRESET_INFO_CHANNEL_CONTENT) != null) {
                mSiriusxmChannelContent = bundle.getParcelable(SiriusXmConstants.PRESET_INFO_CHANNEL_CONTENT);
                if (mSiriusxmChannelContent != null) {
                    TraceLog.log(Log.INFO, TAG, "siriusxmChannelContent::" + mSiriusxmChannelContent.toString());
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "siriusxmChannelContent:: is null");
                }
            }
            if (bundle.get(SiriusXmConstants.POPUP_MODEL_GAME_SCHEDULED) != null) {
                mIsGameScheduledPopup = (boolean) bundle.get(SiriusXmConstants.POPUP_MODEL_GAME_SCHEDULED);
                TraceLog.log(Log.INFO, TAG, "isGameScheduledPopup" + mIsGameScheduledPopup);
            }

            if (getSupportFragmentManager() != null) {
                if (mIsGameScheduledPopup) {
                    if (mSiriusxmChannelContent != null) {
                        initSiriusxmGameScheduledPopup(mSiriusxmChannelContent);
                    }
                } else if (mIsBlockExplicitModel) {
                    initSiriusxmBlockExplicitModalFragment();
                } else {
                    if (mSiriusxmHmiChannelData != null) {
                        initSiriusxmVehicleFavoriteModalFragment(getSupportFragmentManager(),
                                mSiriusxmHmiChannelData, this);
                    }
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getSupportFragmentManager is null");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "bundle is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        finishAndRemoveTask();
    }

    /**
     * @brief This method is used to show the vehicle preset dialog.
     * @param  fragmentManager : Fragment Manager.
     * @param  channelContent  : Instance of channel content.
     * @param  itemSelectionClickListener :
     * {@link SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener} instance.
     */
    public void initSiriusxmVehicleFavoriteModalFragment(
            FragmentManager fragmentManager, SiriusxmHmiChannelData channelContent,
            SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener itemSelectionClickListener) {
        TraceLog.entryLog();
        SiriusxmVehicleFavoriteModalFragment siriusxmVehicleFavoriteModalFragment =
                (SiriusxmVehicleFavoriteModalFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.SIRIUSXM_VEHICLE_PRESET_TAG);
        if (siriusxmVehicleFavoriteModalFragment == null) {
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.CHANNEL_CONTENT, channelContent);
            siriusxmVehicleFavoriteModalFragment = new SiriusxmVehicleFavoriteModalFragment();
            siriusxmVehicleFavoriteModalFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            siriusxmVehicleFavoriteModalFragment.setVehicleFavItemClick(itemSelectionClickListener);
            siriusxmVehicleFavoriteModalFragment.show(fragmentTransaction,
                    SiriusXmConstants.SIRIUSXM_VEHICLE_PRESET_TAG);
        } else {
            TraceLog.log(Log.INFO, TAG, "failed to initialize");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show the vehicle preset dialog.
     * {@link SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener} instance.
     */
    public void initSiriusxmBlockExplicitModalFragment() {
        TraceLog.entryLog();
        mSiriusxmBlockExplicitModalPopup
                = new SiriusxmBlockExplicitModalPopup(mContext.getApplicationContext(), true);
        mSiriusxmBlockExplicitModalPopup.showPopup(null);
        ServiceInterfaceManager.getInstance().getMediaHmiData()
                .setApplicationType(MediaConstants.ApplicationType.MEDIA_WIDGET);
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .setBlockExplicitModelCloseClickListener(this);
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .setDismissListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to show the game scheduled popup.
     * @param siriusxmChannelContent : Instance of SiriusxmChannelContent.
     */
    public void initSiriusxmGameScheduledPopup(SiriusxmChannelContent siriusxmChannelContent) {
        TraceLog.entryLog();
        mSiriusxmGameScheduledPopup = new SiriusxmGameScheduledPopup(mContext);
        mSiriusxmGameScheduledPopup.showPopup(siriusxmChannelContent);
        ServiceInterfaceManager.getInstance().getMediaHmiData()
                .setApplicationType(MediaConstants.ApplicationType.MEDIA_WIDGET);
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .setGameScheduledModelCloseClickListener(this);
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .setDismissListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called if an item is selected from vehicle favorite modal.
     * @param item : selected item.
     */
    @Override
    public void onItemSelected(int item, SiriusxmChannelContent channelContent) {
        Intent intent = new Intent();
        intent.putExtra(MediaConstants.SXM_SPORTS_ITEM_KEY, item);
        setResult(Activity.RESULT_OK, intent);
        closePopupActivity();
    }

    /*
     * @brief Method gets notified when preset popup closes.
     * @param dialog : Object of Dialog
     */
    @Override
    public void onClose(Dialog dialog) {
        closePopupActivity();
    }

    /**
     * This method close the current activity.
     */
    private void closePopupActivity() {
        TraceLog.entryLog();
        closePopupActivity(true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method close the current activity.
     * @param shouldNavigateToWidget : boolean value to identify should navigate to widget or not.
     */
    private void closePopupActivity(boolean shouldNavigateToWidget) {
        TraceLog.entryLog();
        finish();
        if (shouldNavigateToWidget) {
            Intent launchIntent = getPackageManager()
                    .getLaunchIntentForPackage(MediaConstants.HOME_APP_PACKAGE_NAME);
            //Null pointer check in case package name was not found
            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_WIDGET_FRAGMENT_CHANNEL_CHANGE,
                    "closePopupActivity not navigating back to hmi");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the popup is dismissed.
     */
    @Override
    public void onPopupDismiss() {
        mSiriusxmBlockExplicitModalPopup = null;
    }

    /**
     * @brief Method to notify close event to parent activity.
     * @param shouldNavigateToWidget : boolean value to identify should navigate to widget or not.
     */
    @Override
    public void onBlockExplicitModelClose(boolean shouldNavigateToWidget) {
        closePopupActivity(shouldNavigateToWidget);
    }

    /**
     * @brief Method to navigate to siriusxm settings and notify close event to parent activity.
     */
    @Override
    public void onBlockExplicitModelSettingsCall() {
        TraceLog.entryLog();
        Handler handler = new Handler();
        handler.postDelayed(this::launchSiriusxmSettings, SiriusXmConstants.SXM_SETTINGS_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate to siriusxm settings.
     */
    private void launchSiriusxmSettings() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_TAB_STRING,
                MediaConstants.TabIndex.SETTINGS);
        Intent activityIntent = mContext.getPackageManager()
                .getLaunchIntentForPackage(MediaConstants.MEDIA_PACKAGE_NAME);
        if (activityIntent != null) {
            activityIntent.putExtra(MediaConstants.VEHICLE_EXTRA, bundle);
            mContext.startActivity(activityIntent);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onGameScheduledModelClose() {
        TraceLog.entryLog();
        closePopupActivity();
        TraceLog.exitLog();
    }
}