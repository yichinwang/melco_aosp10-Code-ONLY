/**
 * @file        PhoneKeyboardDialogFragment.java
 * @brief       Fragment class used to display Keyboard.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh.
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.FullscreenSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;

/**
 * @brief Fragment class used to display Keyboard.
 */
public class PhoneKeyboardDialogFragment extends DialogFragment {

    /**
     * Constant to define fail-safe time to show/hiding keyboard
     */
    protected static final int SHOW_KEYBOARD_DELAY = 500;

    /**
     * Constant to define retry count for hiding keyboard
     */
    private static final int RETRY_COUNT = 10;

    /**
     * Constant to define retrydelay for hiding keyboard
     */
    private static final int RETRY_DELAY = 10;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IOnDismissListener.
     */
    private IOnDismissListener mOnDismissListener;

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
     * @brief Constructor method of PhoneKeyboardDialogFragment class.
     */
    public PhoneKeyboardDialogFragment() {
        TraceLog.entryLog();
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                PhoneKeyboardDialogFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This over-ride function will trigger once the particular view is created.
     * @param view : variable to hold view
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Opening Class:"
                + this.getClass().getSimpleName());
        super.onViewCreated(view, savedInstanceState);
        if (isFullScreen()) {
            Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                            .MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (isFullScreen()) {
            Dialog dialog = getDialog();
            if (dialog != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                Objects.requireNonNull(dialog.getWindow()).setLayout(width, height);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * This method is used to check whether keyboard should display in full screen or not.
     * @return boolean : Returns true if fullscreen is required or else false.
     */
    protected boolean isFullScreen() {
        TraceLog.entryLog();
        //Full screen condition check will be done when needed.
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Over-ride method to create dialog container.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     * @return Dialog : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        if (!PhoneUtilities.isTenPointOnePortraitVariant(getContext())) {
            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        if (getDialog() != null) {
            if (mOnDismissListener != null) {
                mOnDismissListener.onDismiss();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mOnDismissListener is null");
                mLogUtility.warn(PhoneHmiLogIds.PKDF_DISMISS_MON_DSMSS_LSTNR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "getDialog() is null");
            mLogUtility.warn(PhoneHmiLogIds.PKDF_DISMISS_GET_DIALOG_NULL);
        }
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to handle menu bar and status bar visibility.
     */
    private void handleSystemMenuStatusBarVisibility() {
        TraceLog.entryLog();
        if (getDialog() != null && getDialog().getWindow() != null) {
            View decorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | FullscreenSupport.MEAA_BARS_LOCK_FULLSCREEN);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PKDF_HSMSBV_GET_DIALOG_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the DismissListener.
     * @param listener : DND settings details view class reference
     */
    public void addDismissListener(@NonNull IOnDismissListener listener) {
        TraceLog.entryLog();
        mOnDismissListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Interface used for handling the dismiss event when keyboard is closed.
     */
    public interface IOnDismissListener {
        /**
         * @brief This method will be invoked when the dialog is dismissed.
         */
        void onDismiss();
    }

    /**
     * @brief Method to retry hiding keyboard
     * @param context : context
     * @param view : view
     */
    protected void retryHideKeyboard(Context context, View view) {
        TraceLog.entryLog();
        if (context != null && view != null) {
            if (mRetryAction == null) {
                mRetryAction = () -> {
                    InputMethodManager inputMethodManager = (InputMethodManager) context
                            .getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (inputMethodManager != null) {
                        boolean status = inputMethodManager.hideSoftInputFromWindow(
                                view.getWindowToken(), PhoneHmiConstants.KEYBOARD_HIDDEN_FLAG);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hideSoftInputFromWindow mRetryCount:"
                                + mRetryCount + "status: " + status);
                        //CACDF-105250 : If keyboard somehow not closed,
                        // we will try closing until RETRY_COUNT is met with time span of RETRY_DELAY
                        if (!status && mRetryCount < RETRY_COUNT) {
                            mRetryHandler.postDelayed(mRetryAction, RETRY_DELAY);
                            mRetryCount++;
                        } else {
                            dismiss();
                        }
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PKDF inputMethodManager is null");
                    }
                };
            }
            mRetryHandler.postDelayed(mRetryAction, RETRY_DELAY);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PKDF context or view is null");
        }
        TraceLog.exitLog();
    }
}