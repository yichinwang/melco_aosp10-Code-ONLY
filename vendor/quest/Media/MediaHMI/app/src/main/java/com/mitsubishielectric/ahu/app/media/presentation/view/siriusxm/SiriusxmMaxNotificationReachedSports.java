/**
 * @file        SiriusxmSportsLeagueFragment.java
 * @brief       This file contains the implementation of siriusxm maximum
 *              notification reached fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This file contains the implementation of siriusxm maximum
 *        notification reached fragment.
 */
public class SiriusxmMaxNotificationReachedSports extends DialogFragment implements View
        .OnClickListener {

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store context.
     */
    private Context mContext;

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * Variable to store ISiriusxmMaxNotReached.
     */
    private ISiriusxmMaxNotReached mSiriusxmMaxNotReachedListener;

    /**
     * @brief Constructor for SiriusxmMaxNotificationReachedSports class.
     */
    public SiriusxmMaxNotificationReachedSports() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }

    /**
     * @brief This method is used to set the ISiriusxmMaxNotReached listener.
     * @param siriusxmMaxNotReachedListener : Object of ISiriusxmMaxNotReached.
     */
    public void setSiriusxmMaxNotReachedListener(ISiriusxmMaxNotReached siriusxmMaxNotReachedListener) {
        mSiriusxmMaxNotReachedListener = siriusxmMaxNotReachedListener;
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.siriusxm_max_notification_reached, container, false);
        mContext = view.getContext();
        if (getArguments() != null && getArguments().containsKey(MediaConstants
                .MAX_NOT_REACHED_LISTENER)) {
            mSiriusxmMaxNotReachedListener = getArguments().getParcelable(MediaConstants
                    .MAX_NOT_REACHED_LISTENER);
        }
        initView(view);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief  Over-ride method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                              onSaveInstanceState(Bundle).
     * @return Dialog             : Returns dialog instance.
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
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            mDialogDecorView = getDialog().getWindow().getDecorView();
            if (isFullScreen()) {
                getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                        .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_MAX_NOTIFICATION_FRAGMENT_ON_START);
        super.onStart();
        if (isFullScreen()) {
            Dialog dialog = getDialog();
            if (dialog != null && dialog.getWindow() != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setLayout(width, height);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to handle the click inside view.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_MAX_NOTIFICATION_FRAGMENT_ON_CLICK);
        if (((view.getId() == R.id.image_close_btn) || (view.getId() == R.id.relative_layout_close_button)
                || (view.getId() == R.id.btn_sxm_done)) && (getDialog() != null)) {
            getDialog().dismiss();
            if (mSiriusxmMaxNotReachedListener != null) {
                mSiriusxmMaxNotReachedListener.onDialogClosed();
            }
        } else if ((view.getId() == R.id.btn_sxm_manage) && (getDialog() != null)) {
            getDialog().dismiss();
            if (mSiriusxmMaxNotReachedListener != null) {
                mSiriusxmMaxNotReachedListener.dismissDialog(true);
            }

        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "button press not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to pass the events from SiriusxmMaxNotificationReachedSports to
     *        SiriusxmSportsTeamFragment.
     */
    public interface ISiriusxmMaxNotReached {

        /**
         * @brief This method is used to dismiss the dialogs during manage click.
         */
        void dismissDialog(boolean isManageClicked);

        /**
         * @brief This method is invoked when the dialog closes.
         */
        void onDialogClosed();
    }

    /**
     * @brief  This method is used to check whether keyboard should display in full screen or not.
     * @return boolean : Returns true if fullscreen is required or else false.
     */
    protected boolean isFullScreen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief This method is used to initialise the widgets.
     * @param view : Object of view.
     */
    private void initView(View view) {
        TraceLog.entryLog();
        TextView textDescriptionHeader = view.findViewById(R.id.text_max_not_reached_text);
        TextView textDescription = view.findViewById(R.id.text_max_not_reached_sub);
        textDescriptionHeader.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_maximum_notification_reached));
        textDescription.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_maximum_notification_reached_team_msg));
        if (MediaUtils.isSeven(mContext)) {
            RelativeLayout btnClose = view.findViewById(R.id.relative_layout_close_button);
            btnClose.setOnClickListener(this);
        } else {
            ImageButton btnClose = view.findViewById(R.id.image_close_btn);
            btnClose.setOnClickListener(this);
        }
        Button btnDone = view.findViewById(R.id.btn_sxm_done);
        Button btnManage = view.findViewById(R.id.btn_sxm_manage);
        btnDone.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_text_done));
        btnManage.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_text_manage));
        btnDone.setOnClickListener(this);

        btnManage.setOnClickListener(this);
        TraceLog.exitLog();
    }
}
