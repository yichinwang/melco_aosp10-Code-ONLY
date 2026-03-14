/**
 * @file      CarPlayWidgetFragment.java
 * @brief     CarPlay widget Fragment using to display carplay widget
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;




/**
 * CarPlay widget Screen class shown when CP projection is on background
 */
public class CarPlayWidgetFragment extends MeaaFragment implements View.OnClickListener {


    /**
     * Instance of IProjectionDetailsPresenter
     */
    private IProjectionDetailsPresenter mProjectionDetailsPresenter;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor used to set CarPlayWidgetFragment values.
     */
    public CarPlayWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                CarPlayWidgetFragment.class.getSimpleName());
        mProjectionDetailsPresenter = ProjectionDetailsPresenter.getInstance();
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_carplay_widget, container,
                false);
        Button buttonCarPlay = view.findViewById(R.id.button_widget_carplay);
        Button buttonDevices = view.findViewById(R.id.button_phone_widget_cp_devices);
        TextView textViewMessage = view.findViewById(R.id.text_view_carplay_message);
        textViewMessage.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneWidget.WIDGET_CAR_PLAY_CONNECTED_MESSAGE));
        buttonCarPlay.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneWidget.CAR_PLAY));
        buttonDevices.setText(PhoneUtilities.getResourceString(getContext(),
                PhoneStringConstants.PhoneWidget.DEVICES));
        buttonDevices.setOnClickListener(this);
        buttonCarPlay.setOnClickListener(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden method of view click listener.
     * @param view : Instance of view
     */
    @Override
    public void onClick(View view) {
        mLogUtility.info(PhoneHmiLogIds.PHONE_CARPLAY_WIDGET_FRAGMENT_ON_CLICK_HANDLED);
        int screenId;
        if (view.getId() == R.id.button_widget_carplay) {
            switchToProjection();
        } else if (view.getId() == R.id.button_phone_widget_cp_devices) {
            screenId = PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE;
            switchToPhone(screenId);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid buttonid");
        }
    }

    /**
     * @brief Method to launch projection screen.
     */
    private void switchToProjection() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_CARPLAY_WIDGET_FRAGMENT_SWITCH_TO_PROJECTION);
        if (mProjectionDetailsPresenter != null) {
            mProjectionDetailsPresenter.showProjection(DeviceConstants.ProjectionLastMode.MIRROR_PHONE);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_CARPLAY_WIDGET_FRAGMENT_SWITCH_PROJECTION_DEVICE_SETTINGS_PRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone module.
     * @param screenId : screen to display
     */
    private void switchToPhone(int screenId) {
        Bundle deviceBundle = new Bundle();
        mLogUtility.info(PhoneHmiLogIds.PHONE_CARPLAY_WIDGET_FRAGMENT_INVOKE_PHONE,
                " invoke phone called");
        deviceBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                PhoneHmiConstants.TAB_ID_DEVICE);
        deviceBundle.putInt(PhoneHmiConstants.KEY_SCREEN_ID,
                screenId);
        launchActivity(getApplicationContext(), PhoneHmiConstants.EXTRA_WIDGET, deviceBundle);
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    private void launchActivity(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();
        if (context != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_CARPLAY_WIDGET_FRAGMENT_PHONE_LAUNCHED,
                    "carplayWidgetFragment >>launchActivity >>  invoked");
            //create intent to send broadcast
            Intent intent = new Intent();
            intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
            intent.putExtra(extra, bundle);
            createExplicitFromImplicitIntent(context, intent, bundle);

            //Invoke activity
            Intent activityIntent = context.getPackageManager()
                    .getLaunchIntentForPackage(
                            PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
            context.startActivity(activityIntent);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_CARPLAY_WIDGET_FRAGMENT_CONTEXT_NULL);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Invalid State");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    private void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);

        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");
            mLogUtility.info(PhoneHmiLogIds.CARPLAY_WIDGET_FRAGMENT_CREATE_EXPLICIT_FROM_IMPLICIT_INTENENT,
                    "No Receivers found", "No Receivers found");
        } else {
            mLogUtility.info(PhoneHmiLogIds.CARPLAY_WIDGET_FRAGMENT_RECEIPT_RECEIVERS_FOUND,
                    "Receivers found");
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(PhoneHmiConstants.EXTRA_WIDGET, bundle);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        super.onPause();
    }

    /**
     * @brief Fragment life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        TraceLog.exitLog();
    }
}
