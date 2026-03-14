/**
 * @file AutomaticTempHandler.java
 * @brief AutomaticTempHandler class provides the manual temp view data changed handler.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.temperature;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.common.components.CustomRelativeLayout;
import com.mitsubishielectric.ahu.app.climate.common.components.ITouchToneListener;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the data details changed handler.
 */
class AutomaticTempHandler implements View.OnTouchListener, ITouchToneListener {

    /**
     * View reference.
     */
    private View mView;

    /**
     * Instance of IUtil.
     */
    private IUtil mUtil;

    /**
     * View reference.
     */
    private CustomRelativeLayout mUpArrowButton;

    /**
     * View reference.
     */
    private ImageButton mImgUpArrowButton;

    /**
     * View reference.
     */
    private CustomRelativeLayout mDownArrowButton;

    /**
     * View reference.
     */
    private ImageButton mImgDownArrowButton;

    /**
     * Context reference.
     */
    private Context mContext;

    /**
     * View reference.
     */
    private TextView mTempText;

    /**
     * View action.
     */
    private boolean mActionDown;

    /**
     * Variable to hold the bounds of view.
     */
    private Rect mViewRect;

    /**
     * View handler.
     */
    private Handler mHandler;

    /**
     * @breif Default constructor.
     */
    AutomaticTempHandler(Context context) {
        mView = null;
        mContext = context;
        mUtil = Util.getInstance();
    }

    /**
     * @breif  Default method to init view.
     * @return View reference.
     */
    View initView() {
        mView = LayoutInflater.from(mContext)
                .inflate(R.layout.comfort_automatic_temp_view, null);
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

        mTempText = mView.findViewById(R.id.temp_text);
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
        mTempText.setEnabled(true);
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
        mTempText.setEnabled(false);
    }

    /**
     * @breif  Default method to update progress.
     */
    void updateTempText(String temp) {
        if (mView == null) {
            return;
        }
        mTempText.setText(temp);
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

        TraceLog.log(Log.INFO, Constants.TAG, "Auto EventAction " + event.getAction());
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
        TraceLog.log(Log.INFO, Constants.TAG, "Auto PressStatus " + mAction);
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
