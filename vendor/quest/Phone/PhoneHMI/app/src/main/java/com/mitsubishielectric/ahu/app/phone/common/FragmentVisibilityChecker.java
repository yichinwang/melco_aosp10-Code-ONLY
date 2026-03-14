/**
 * @file      FragmentVisibilityChecker.java
 * @brief     This class is a fragment class used to handle fragment visibilty for widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Class to keep visible, not visible phone widget fragments in homepage
 */
public class FragmentVisibilityChecker {

    /**
     * Delay to update status bar
     */
    private static final int DELAY_STATUS_BAR = 400;

    /**
     * Singleton instance of FragmentVisibilityChecker.
     */
    private static FragmentVisibilityChecker sSingletonInstance;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Map to store visible recent widget fragments
     */
    private final Map<Integer, Boolean> mRecentFragmentToVisibilityMap = new ConcurrentHashMap<>();

    /**
     * Map to store visible favorite widget fragments
     */
    private final Map<Integer, Boolean> mFavoriteFragmentToVisibilityMap = new ConcurrentHashMap<>();

    /**
     * Map to store recent fragments which enters in resume state
     */
    private final Map<Integer, Boolean> mRecentIsResumeMap = new ConcurrentHashMap<>();

    /**
     * Map to store favorite widget fragments which enters resume state
     */
    private final Map<Integer, Boolean> mFavoriteIsResumeMap = new ConcurrentHashMap<>();

    /**
     * Variable to identify whether already handler started to update status bar
     */
    private boolean mStatusBarUpdateHandlerStarted = false;

    /**
     * Variable to hold context
     */
    private Context mContext;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Constructor of FragmentVisibilityChecker.
     */
    private FragmentVisibilityChecker() {
        //Empty default constructor
    }

    /**
     * @brief Constructor fot FragmentVisibilityChecker.
     * @param context : Context
     */
    private FragmentVisibilityChecker(Context context) {
        mContext = context;
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
    }

    /**
     * @brief To get the instance of FragmentVisibilityChecker.
     * @param context : Context
     * @return FragmentVisibilityChecker : FragmentVisibilityChecker instance.
     */
    public static FragmentVisibilityChecker getInstance(Context context) {
        TraceLog.entryLog();
        if (sSingletonInstance == null) {
            sSingletonInstance = new FragmentVisibilityChecker(context);
            sLogUtility.info(PhoneHmiLogIds.FVC_GET_INSTANCE_NEW_INSTANCE_CREATED);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FragmentVisibilityChecker New instance created");
        } else {
            sSingletonInstance.setContext(context);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FragmentVisibilityChecker here");
        }
        TraceLog.exitLog();
        return sSingletonInstance;
    }

    /**
     * @brief Method to set context
     * @param context : Context
     */
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method to update recent fragment visibility
     * @param hashcode : hashcode
     * @param visibility : visibility status
     */
    public void updateRecentFragmentVisibility(int hashcode, boolean visibility) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateRecentFragmentVisibility hashcode : "
                + hashcode + "visibility : " + visibility);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_RECENT_FRAGMENT_VISIBILITY_HASHCODE, hashcode);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_RECENT_FRAGMENT_VISIBILITY_STATUS, visibility);
        mRecentFragmentToVisibilityMap.put(hashcode, visibility);
        updateStatusBarInfo();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update recent on resume status
     * @param hashcode : hashcode
     * @param isOnresume : onresume status
     */
    public void updateRecentOnresume(int hashcode, boolean isOnresume) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateRecentOnresume hashcode : "
                + hashcode + "isOnresume : " + isOnresume);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_RECENT_ONRESUME_HASHCODE, hashcode);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_RECENT_ONRESUME_ISONRESUME, isOnresume);
        if (isOnresume) {
            mRecentIsResumeMap.put(hashcode, isOnresume);
        } else {
            mRecentIsResumeMap.remove(hashcode);
            mRecentFragmentToVisibilityMap.remove(hashcode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update favorite on resume status
     * @param hashcode : hashcode
     * @param isOnresume : onresume status
     */
    public void updateFavoriteOnresume(int hashcode, boolean isOnresume) {
        TraceLog.entryLog();
        if (isOnresume) {
            mFavoriteIsResumeMap.put(hashcode, isOnresume);
        } else {
            mFavoriteIsResumeMap.remove(hashcode);
            mFavoriteFragmentToVisibilityMap.remove(hashcode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Favorite fragment visibility
     * @param hashcode : hashcode
     * @param visibility : visibility status
     */
    public void updateFavoriteFragmentVisibility(int hashcode, boolean visibility) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updateFavoriteFragmentVisibility hashcode : "
                + hashcode + "visibility : " + visibility);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_FAVORITE_FRAGMENT_VISIBILITY_HASHCODE, hashcode);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_FAVORITE_FRAGMENT_VISIBILITY_STATUS, visibility);
        mFavoriteFragmentToVisibilityMap.put(hashcode, visibility);
        updateStatusBarInfo();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear all maps
     */
    public void clearAllMaps() {
        TraceLog.entryLog();
        mFavoriteFragmentToVisibilityMap.clear();
        mRecentFragmentToVisibilityMap.clear();
        mFavoriteIsResumeMap.clear();
        mRecentIsResumeMap.clear();
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                "FVC clearAllMaps key: ");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mFavoriteFragmentToVisibilityMap : " + mFavoriteFragmentToVisibilityMap
                        + " mRecentFragmentToVisibilityMap : " + mRecentFragmentToVisibilityMap
                        + " mFavoriteIsResumeMap : " + mFavoriteIsResumeMap
                        + " mRecentIsResumeMap : " + mRecentIsResumeMap);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check at least one recent fragment is visible
     * @return boolean : returns true if at least one recent fragment is visible
     */
    public boolean isAtLeastOneRecentFragmentVisible() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.FVC_ATLEAST_ONE_RECENT_VISIBLE, mRecentFragmentToVisibilityMap.toString());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mRecentFragmentToVisibilityMap : " + mRecentFragmentToVisibilityMap.toString());
        TraceLog.exitLog();
        return mRecentFragmentToVisibilityMap.containsValue(true);
    }

    /**
     * @brief Method to check at least one favorite fragment is visible
     * @return boolean : returns true if at least one favorite fragment is visible
     */
    public boolean isAtLeastOneFavoriteFragmentVisible() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mFavoriteFragmentToVisibilityMap : " + mFavoriteFragmentToVisibilityMap.toString());
        TraceLog.exitLog();
        return mFavoriteFragmentToVisibilityMap.containsValue(true);
    }

    /**
     * @brief Method to check on resume available for Recent widget
     * @return boolean : returns true if on resume available for Recent widget
     */
    public boolean isRecentOnresumeAvailable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mRecentIsResumeMap : " + mRecentIsResumeMap.toString());
        TraceLog.exitLog();
        return mRecentIsResumeMap.containsValue(true);
    }

    /**
     * @brief Method to check on resume available for Recent widget
     * @return boolean : returns true if on resume available for Recent widget
     */
    public boolean isFavoriteOnresumeAvailable() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mFavoriteIsResumeMap : " + mFavoriteIsResumeMap.toString());
        TraceLog.exitLog();
        return mFavoriteIsResumeMap.containsValue(true);
    }

    /**
     * @brief Method to update StatusBarInfo
     */
    public void updateStatusBarInfo() {
        TraceLog.entryLog();
        boolean isAtLeastOneFavoriteFragmentVisible = isAtLeastOneFavoriteFragmentVisible();
        boolean isAtLeastOneRecentFragmentVisible = isAtLeastOneRecentFragmentVisible();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAtLeastOneFavoriteFragmentVisible() : "
                + isAtLeastOneFavoriteFragmentVisible + "isAtLeastOneRecentFragmentVisible()  : "
                + isAtLeastOneRecentFragmentVisible);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_STATUSBAR_ATLEAST_ONE_FAVORTIE_VISIBLE,
                isAtLeastOneFavoriteFragmentVisible);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_STATUSBAR_ATLEAST_ONE_RECENT_VISIBLE,
                isAtLeastOneRecentFragmentVisible);
        boolean isFavoriteOnresumeAvailable = isFavoriteOnresumeAvailable();
        boolean isRecentOnresumeAvailable = isRecentOnresumeAvailable();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isRecentOnresumeAvailable() : "
                + isRecentOnresumeAvailable + "isFavoriteOnresumeAvailable()  : "
                + isFavoriteOnresumeAvailable);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_STATUSBAR_RECENT_ON_RESUME_AVAILABLE,
                isRecentOnresumeAvailable);
        sLogUtility.info(PhoneHmiLogIds.FVC_UPDATE_STATUSBAR_FAVORITE_ON_RESUME_AVAILABLE,
                isFavoriteOnresumeAvailable);
        if (!mStatusBarUpdateHandlerStarted) {
            mStatusBarUpdateHandlerStarted = true;
            new Handler().postDelayed(() -> {
                if ((isAtLeastOneFavoriteFragmentVisible() && isFavoriteOnresumeAvailable())
                        || (isAtLeastOneRecentFragmentVisible() && isRecentOnresumeAvailable())) {
                    sendScreenIdToPhone(PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS);
                } else {
                    sendScreenIdToPhone(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
                }
                mStatusBarUpdateHandlerStarted = false;
            }, DELAY_STATUS_BAR);
        } else {
            //Already handler started. Do nothing
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Handler started to update status bar");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send current screenid via broadcast message .
     * @param screenId : Screen id to send
     */
    private void sendScreenIdToPhone(int screenId) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_PRWF_SEND_SCREENID_TO_PHONE_ENTRY);
        if (mContext != null) {
            //Send broadcast to update status bar
            Thread broadcastUiThread = new Thread(() -> {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screenId widget" + screenId);
                sLogUtility.info(PhoneHmiLogIds.FVC_SEND_SCREENID_TO_PHONE_SCREEN_ID, screenId);
                Intent intent = new Intent();
                intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
                Bundle extras = new Bundle();
                extras.putInt(PhoneHmiConstants.KEY_SCREEN_ID, screenId);
                createExplicitFromImplicitIntent(mContext, intent, PhoneHmiConstants.KEY_STATUS, extras);
            });
            broadcastUiThread.start();
            try {
                broadcastUiThread.join();
            } catch (InterruptedException exception) {
                sLogUtility.error(PhoneHmiLogIds.PH_PRWF_SEND_SCREENID_TO_PHONE_THREAD_EXCEPTION,
                        exception.getMessage());
                TraceLog.exceptionLog("RecentsbroadcastUIThread Exception", exception);
                Thread.currentThread().interrupt();
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sendScreenIdToPhone Context null");
        }
        if (mDeviceDetailsPresenter != null
                && mDeviceDetailsPresenter.isAnyProjectionActive()) {
            // Fix for CACDF-72812 Screen id is not updated properly initially
            // So we are checking, currently that particular widget is showing
            if (screenId == PhoneHmiConstants.SCREEN_ID_CALL_IN_PROGRESS) {
                sendIsCallActiveBroadcastToProjection(mContext, true);
            } else if (screenId == PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST) {
                sendIsCallActiveBroadcastToProjection(mContext, false);
            } else {
                sLogUtility.info(PhoneHmiLogIds.PH_PFWF_NOT_CALL_OR_CONTACT_FOR_PROJECTION);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not expected screen ID");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Projection not active");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send calling screen active status to projection
     * @param mContext : Context instance
     * @param isCallInProgress : status to send call active or not
     */
    private void sendIsCallActiveBroadcastToProjection(Context mContext, boolean isCallInProgress) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION,
                isCallInProgress);
        Thread broadcastProjectionThread = new Thread(() -> {
            if (mContext != null) {
                //Intent to send calling screen active status to projection
                Intent intent = new Intent();
                intent.setPackage(PhoneHmiConstants.PACKAGE_NAME_PROJECTION);
                intent.setAction(PhoneHmiConstants.INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE);
                intent.putExtra(PhoneHmiConstants.INTENT_BUNDLE_KEY_WIDGET_CALL_ACTIVE, isCallInProgress);
                intent.setFlags(Intent.FLAG_RECEIVER_REPLACE_PENDING);
                mContext.sendBroadcast(intent);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "WidgetStatusChecker projection broadcast context is null");
                sLogUtility.warn(PhoneHmiLogIds
                        .WIDGET_CALL_STATUS_CHECKER_CALL_ACTIVE_BROADCAST_TO_PROJECTION_CONTEXT_NULL);
            }
        });
        broadcastProjectionThread.start();
        try {
            broadcastProjectionThread.join();
        } catch (InterruptedException exception) {
            sLogUtility.error(PhoneHmiLogIds.PH_PFWF_SEND_CALL_TO_PROJECTION_THREAD_EXCEPTION,
                    exception.getMessage());
            TraceLog.exceptionLog("broadcastProjection InterruptedException", exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    public void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, String key, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        if (context != null) {
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                    PhoneHmiConstants.DEFAULT_INDEX_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                sLogUtility.info(PhoneHmiLogIds
                        .PHONE_HMI_PHONE_WIDGET_NO_RECEIVERS);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    explicitIntent.putExtra(key, bundle);
                    explicitIntent.setFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                    context.sendBroadcast(explicitIntent);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FVC sendBroadcast");
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FVC_CEFII_CONTEXT_IS_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FVC CEFII context null");
        }
        TraceLog.exitLog();
    }
}