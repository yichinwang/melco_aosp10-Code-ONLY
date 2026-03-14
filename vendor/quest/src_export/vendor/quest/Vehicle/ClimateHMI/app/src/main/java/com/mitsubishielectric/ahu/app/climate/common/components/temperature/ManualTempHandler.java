/**
 * @file ManualTempHandler.java
 * @brief ManualTempHandler class provides the automatic temp view data changed handler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.temperature;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress.VerticalProgress;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the data details changed handler.
 */
class ManualTempHandler implements View.OnTouchListener, VerticalProgress.ProgressListener, ITouchToneListener {

    /**
     * Context reference.
     */
    private Context mContext;

    /**
     * View reference.
     */
    private View mView;

    /**
     * Instance of view
     */
    private CustomRelativeLayout mUpArrowButton;

    /**
     * Instance of view
     */
    private ImageButton mImgUpArrowButton;

    /**
     * Instance of view
     */
    private CustomRelativeLayout mDownArrowButton;

    /**
     * Instance of view
     */
    private ImageButton mImgDownArrowButton;

    /**
     * Instance of view
     */
    private VerticalProgress mVerticalProgress;

    /**
     * Instance of Util
     */
    private IUtil mUtil;

    /**
     * Instance of action
     */
    private boolean mActionDown;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;


    /**
     * @breif Default constructor.
     */
    ManualTempHandler(Context context) {
        mContext = context;
        mView = null;
        mUtil = Util.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif  Default method to init view.
     * @return View reference.
     */
    View initView() {

        mView = LayoutInflater.from(mContext)
                .inflate(R.layout.comfort_manual_temp_view, null);
        mUpArrowButton = mView.findViewById(R.id.up_arrow_button);
        mUpArrowButton.setOnTouchListener(this);
        mUpArrowButton.setOnTouchToneListener(this);

        mImgUpArrowButton = mView.findViewById(R.id.button_img_up_arrow);
        mImgUpArrowButton.setImageDrawable(mUtil.getTempUpArrow(mContext));

        mDownArrowButton = mView.findViewById(R.id.down_arrow_button);
        mDownArrowButton.setOnTouchListener(this);
        mDownArrowButton.setOnTouchToneListener(this);


        mImgDownArrowButton = mView.findViewById(R.id.button_img_down_arrow);
        mImgDownArrowButton.setImageDrawable(mUtil.getTempDownArrow(mContext));

        mVerticalProgress = mView.findViewById(R.id.progressbar_temp);
        updateIconThumb(mVerticalProgress);
        mVerticalProgress.setListener(this);
        return mView;
    }

    /**
     * @breif  Default method to handler for message queue.
     */
    void setHandler(Handler handler) {
        mHandler = handler;
    }

    /**
     * @breif  Default method to enable view.
     */
    void setEnable() {
        if (mView == null) {
            return;
        }

        mUpArrowButton.setEnabled(true);
        mUpArrowButton.setOnTouchListener(this);
        mImgUpArrowButton.setEnabled(true);

        mDownArrowButton.setEnabled(true);
        mDownArrowButton.setOnTouchListener(this);
        mImgDownArrowButton.setEnabled(true);
        mVerticalProgress.setEnabled(true);

    }

    /**
     * @breif  Default method to disable view.
     */
    void setDisable() {
        if (mView == null) {
            return;
        }

        mUpArrowButton.setEnabled(false);
        mUpArrowButton.setOnTouchListener(null);
        mImgUpArrowButton.setEnabled(false);

        mDownArrowButton.setEnabled(false);
        mDownArrowButton.setOnTouchListener(null);
        mImgDownArrowButton.setEnabled(false);
        mVerticalProgress.setEnabled(false);
    }

    /**
     * @breif  Default method to update progress.
     */
    void updateTempProgress(int index) {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_PROGRESS_VIEW, index);
        if (mView == null) {
            return;
        }
        mVerticalProgress.updateProgress(index);
    }

    /**
     * @breif Method gets called on the touch of the view attached to the listener,
     *        and handel the user touch in and touch up event, When touch in Method sends a
     *        press status to the Service and on touch up it sends not pressed status to the
     *        service.
     * @param v Currently touched view.
     * @param event Touch event related to the user action.
     * @return boolean.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        int id = v.getId();
        boolean isHandled = false;

        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            mViewRect = new Rect(v.getLeft(), v.getTop(), v.getRight(), v.getBottom());
            mActionDown = true;
            v.setPressed(true);
            isHandled = onTouchUpdate(id, HvacServiceInterfaceConstants.PressStatus.PRESSED);
        } else if ((event.getAction() == MotionEvent.ACTION_UP
                || event.getAction() == MotionEvent.ACTION_CANCEL) && mActionDown) {
            mActionDown = false;
            v.setPressed(false);
            isHandled = onTouchUpdate(id, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
        } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
            if (mViewRect != null && !mViewRect.contains(v.getLeft() + (int) event.getX(),
                    v.getTop() + (int) event.getY()) && mActionDown) {
                TraceLog.log(Log.INFO,  Constants.TAG, " ACTION_MOVE onViewTouchEvent sent");

                // User moved outside bounds, trigger Not Pressed
                mActionDown = false;
                v.setPressed(false);
                isHandled = onTouchUpdate(id, HvacServiceInterfaceConstants.PressStatus.NOT_PRESSED);
            }
        }  else {
            TraceLog.log(Log.DEBUG,  Constants.TAG, " Not valid Action");
        }
        TraceLog.exitLog();
        return isHandled;
    }

    /**
     * @breif  Default method to handle and update status.
     */
    private boolean onTouchUpdate(int id, int mAction) {
        boolean isHandled;
        TraceLog.log(Log.INFO, Constants.TAG, "PressStatus " + mAction);
        if (mHandler == null) {
            isHandled = false;
        } else if (id == R.id.up_arrow_button) {
            isHandled = true;
            prepaireMessage(IInternalConstant.ACTION_UP_ARROW, mAction);
        } else if (id == R.id.down_arrow_button) {
            isHandled = true;
            prepaireMessage(IInternalConstant.ACTION_DOWN_ARROW, mAction);
        } else {
            isHandled = false;
        }
        return isHandled;
    }

    /**
     * @brief Method to create the thumb icon.
     * @param progress VerticalProgress.
     */
    private void updateIconThumb(VerticalProgress progress) {
        Drawable drawable = Util.getDrawableResource(mContext,
                ResourceConstants.IC_TEMP_CONTROL_THUMB_BG);

        int iconWidth = (int) mContext.getResources().getDimension(R.dimen.circle_thumb_image_width);
        int iconHeight = (int) mContext.getResources().getDimension(R.dimen.circle_thumb_image_height);
        if (drawable != null) {
            progress.setThumb(drawable, iconWidth, iconHeight);
        }
    }

    /**
     * @breif  Default method of progress.
     */
    @Override
    public void onPressed() {

    }

    /**
     * @breif  Default method of progress.
     */
    @Override
    public void onProgress(int value) {
        prepaireMessage(IInternalConstant.ACTION_PROGRESS_STATUS, value);
    }

    /**
     * @breif  Default method of progress.
     */
    @Override
    public void onReleased(int value) {
        TraceLog.log(Log.INFO, "ManualTempHandler", "onReleased progress: " + value);
        prepaireMessage(IInternalConstant.ACTION_PROGRESS, value);
    }

    /**
     * @breif  Default method of create and send message.
     */
    private void prepaireMessage(int action, int status) {
        Bundle data = new Bundle();
        data.putInt(TemperatureEventHandler.sAction, action);
        data.putInt(TemperatureEventHandler.sStatus, status);
        Message message = new Message();
        message.setData(data);
        if (mHandler != null) {
            mHandler.sendMessage(message);
        }
    }

    @Override
    public boolean onTouched(View view) {
        return Util.getInstance().playSoundEffect(mContext, view);
    }
}
