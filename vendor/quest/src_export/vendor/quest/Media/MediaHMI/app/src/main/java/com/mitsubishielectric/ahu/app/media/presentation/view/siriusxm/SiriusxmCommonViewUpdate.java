/**
 * @file        SiriusxmCommonViewUpdate.java
 * @brief       This file contains the methods commonly used for view update.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandra
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SiriusxmCommonViewUpdate class.
 *          This class contains the methods commonly used for view update.
 */
public class SiriusxmCommonViewUpdate {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of ViewTreeObserver
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Constructor for sxm common view updates.
     */
    public SiriusxmCommonViewUpdate() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Function to register globalLayout listener
     * @param globalLayoutListener : Instance of ViewTreeObserver.OnGlobalLayoutListener
     * @param recyclerView         : Instance of View
     */
    public void registerGlobalLayoutListener(ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener,
                                             View recyclerView) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener" + mIsGlobalListenerRegistered);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_REGISTER_GLOBAL_LAYOUT, mIsGlobalListenerRegistered);
        if (globalLayoutListener != null && recyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RESGISTER_GLOBAL_LAYOUT_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_REGISTER_GLOBAL_LAYOUT_NEWOBJ);
                mViewTreeObserver = recyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(globalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SetLstFrg:registerGlobalLayoutListener is_null");
            TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     * @param globalLayoutListener : Instance of ViewTreeObserver.OnGlobalLayoutListener
     * @param recyclerView         : Instance of View
     */
    public void unRegisterGlobalLayoutListener(ViewTreeObserver.OnGlobalLayoutListener
                                                       globalLayoutListener, View recyclerView) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_UNREGISTER_GLOBAL_LAYOUT);
        if (globalLayoutListener != null && recyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_UNRESGISTER_GLOBAL_LAYOUT_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(globalLayoutListener);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_UNREGISTER_GLOBAL_LAYOUT_NEWOBJ);
                mViewTreeObserver = recyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(globalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SetLstFrg:UnregisterGlobalLayoutListener is_null");

        }
        TraceLog.exitLog();
    }
}
