/**
 * @file        RecentsListObserver.java
 * @brief       Class used for observing recent list status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.content.Context;
import android.content.CursorLoader;
import android.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CallLog;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used for observing recent list status change in CallLog provider class.
 */
public class RecentsListObserver implements Loader.OnLoadCompleteListener<Cursor> {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of CursorLoader class to observe the change in the recent list content provider.
     */
    private CursorLoader mCallLogCursorLoader;

    /**
     * Instance of Context
     */
    private final Context mContext;

    /**
     * Instance of IChangeListener class.
     */
    private  IChangeListener mChangeListener;

    /**
     * @brief Constructor for RecentsListObserver.
     * @param context : Context of the application.
     * @param listener : Instance of IChangeListener.
     */
    public RecentsListObserver(Context context, IChangeListener listener) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mChangeListener = listener;
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start recent list CursorLoader
     */
    public void startRecentObserver() {
        TraceLog.entryLog();
        mCallLogCursorLoader = fetchCallLog(mContext, this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when recent list fetch completes.
     * @param loader : Instance of Loader class.
     * @param data : Instance of Cursor class.
     */
    @Override
    public void onLoadComplete(Loader<Cursor> loader, Cursor data) {
        TraceLog.entryLog();
        if (mChangeListener != null) {
            //Notifies the RecentCallsManager when recent list fetch completes.
            mChangeListener.onRecentsListChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface class used for handling recent list change.
     */
    public interface IChangeListener {
        /**
         * @brief Method used for nofifying recents model class when a change is happened
         *        in recents list.
         */
        void onRecentsListChanged();
    }

    /**
     * @brief Method to reset the recent list CursorLoader.
     */
    public void resetRecentLoader() {
        TraceLog.entryLog();
        if (mCallLogCursorLoader != null) {
            mCallLogCursorLoader.reset();
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CALL_LOG_CURSOR_LOADER,
                    "IChangeListener CallLogCursorLoader resetRecentLoaderinstance is null!",
                    "IChangeListener resetRecentLoader CallLogCursorLoader instance is null!");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    " CallLogCursorLoader instance is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called to start observing the changes in the recent list content provider.
     * @param context : Context of the application.
     * @param listener : Listener to to discover when a Loader has finished loading its data.
     * @return CursorLoader: Object of CursorLoader class.
     */
    private static CursorLoader fetchCallLog(Context context,
                                             Loader.OnLoadCompleteListener<Cursor> listener) {
        TraceLog.entryLog();
        Uri uri = CallLog.Calls.CONTENT_URI;

        CursorLoader loader = new CursorLoader(context, uri, null, null,
                null, CallLog.Calls.DEFAULT_SORT_ORDER);
        loader.registerListener(PhoneServiceConstants.DEFAULT_INDEX_ZERO, listener);
        loader.startLoading();
        TraceLog.exitLog();
        return loader;
    }
}