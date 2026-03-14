/**
 * @file        MediaDialogFragment.java
 * @brief       This file contains the implementation of Media Dialog for Appearance of ABC Keyboard
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for MediaDialogFragment class.
 *          MediaDialogFragment class contains dialog fragment for ABC Keyboard
 */
public class MediaDialogFragment extends DialogFragment {

    /**
     * Constant to define fail-safe time to show/hiding keyboard
     */
    protected static final int SHOW_KEYBOARD_DELAY = 500;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant to define retry count for hiding keyboard
     */
    private static final int RETRY_COUNT = 10;

    /**
     * Constant to define retrydelay for hiding keyboard
     */
    private static final int RETRY_DELAY = 10;

    /**
     * Instance of OnDismissListener.
     */
    protected OnDismissListener mOnDismissListener;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable for storing the instance of retry handler
     */
    private Handler mRetryHandler = new Handler();

    /**
     * Variable for storing the instance of retry Runnable action
     */
    private Runnable mRetryAction;

    /**
     * Variable for storing the retry count
     */
    private int mRetryCount;

    /**
     * @brief Constructor of ProfileDialogFragment.
     */
    public MediaDialogFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaDialogFragment.class.getSimpleName());
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
    }

    /**
     * @brief Method invokes when view is created.
     * @param view : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called when the Fragment is visible to the user.
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.entryLog();
        mFragmentLog.logOnStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to build custom Dialog container.
     * @param savedInstanceState : The last saved instance state of the Fragment,
     *                            or null if this is a freshly created Fragment.
     * @return Dialog : Return a new Dialog instance to be displayed by the Fragment.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief Method to dismiss the current dialog.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (getDialog() != null) {
                if (mOnDismissListener != null) {
                    mOnDismissListener.onDismiss();
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Dialog null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaDialogFragment dismiss Dialog");
            }
        }
        super.dismissAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method to retry hiding keyboard
     * @param context : context
     * @param view : view
     */
    public void retryHideKeyboard(Context context, View view) {
        TraceLog.entryLog();
        if (context != null && view != null) {
            if (mRetryAction == null) {
                mRetryAction = () -> {
                    InputMethodManager inputMethodManager = (InputMethodManager) context
                            .getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (inputMethodManager != null) {
                        boolean status = inputMethodManager.hideSoftInputFromWindow(
                                view.getWindowToken(), 0);
                        TraceLog.log(Log.WARN, TAG, "hideSoftInputFromWindow mRetryCount:"
                                + mRetryCount + "status: " + status);
                        if (!status && mRetryCount < RETRY_COUNT) {
                            mRetryHandler.postDelayed(mRetryAction, RETRY_DELAY);
                            mRetryCount++;
                        } else {
                            dismiss();
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "Activity or current focus is null ");
                    }
                };
            }
            mRetryHandler.postDelayed(mRetryAction, RETRY_DELAY);
        } else {
            TraceLog.log(Log.WARN, TAG, "context or view is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for dismiss dialog.
     */
    public interface OnDismissListener {
        void onDismiss();
    }
}
