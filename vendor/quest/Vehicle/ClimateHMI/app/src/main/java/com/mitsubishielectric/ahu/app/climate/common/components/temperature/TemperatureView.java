/**
 * @file TemperatureView.java
 * @brief TemperatureView class to provide the view and implementation for the Automatic and Manual
 *         temperature view.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suresh kispotta
 */

package com.mitsubishielectric.ahu.app.climate.common.components.temperature;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Class to provide the view and handle the implementations of the temperature view.
 */
public class TemperatureView extends LinearLayout {

    /**
     * Reference constant.
     */
    private ManualTempHandler mManualTempHandler;

    /**
     * Reference constant.
     */
    private AutomaticTempHandler mAutomaticTempHandler;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * Reference constant.
     */
    private int mViewId;

    /**
     * @default Default constructor.
     */
    public TemperatureView(Context context) {
        super(context);
        initView(context);
    }

    /**
     * @default Default constructor.
     */
    public TemperatureView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    /**
     * @default Default constructor.
     */
    public TemperatureView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    /**
     * @default Default constructor.
     */
    public TemperatureView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context);
    }

    /**
     * @default Method to init the required view.
     */
    private void initView(Context context) {
        mManualTempHandler = new ManualTempHandler(context);
        mAutomaticTempHandler = new AutomaticTempHandler(context);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @default Method to init the required view.
     */
    public void createView(Type type) {
        View childView;
        if (type == Type.MANUAl) {
            childView = mManualTempHandler.initView();
        } else {
            childView = mAutomaticTempHandler.initView();
        }
        mViewId = this.getId();
        updateViewChange(childView);
    }

    /**
     * @default Method to init the required view.
     */
    public void setListener(ITemperatureListener listener) {
        Handler mHandler = new TemperatureEventHandler(Looper.getMainLooper(), listener, mViewId);
        mManualTempHandler.setHandler(mHandler);
        mAutomaticTempHandler.setHandler(mHandler);
    }

    /**
     * @default Method to init the required view.
     */
    private void updateViewChange(View view) {
        if (view != null) {
            LinearLayout.LayoutParams params
                    = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,
                    LayoutParams.MATCH_PARENT);
            addView(view, params);
            requestLayout();
        }
    }

    /**
     * @default Method to set temp text.
     */
    public void setTemp(String temp) {
        mAutomaticTempHandler.updateTempText(temp);
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_RIGHT_TEMPERATURE_TEXT_VIEW, temp);
    }

    /**
     * @default Method to set temp progress.
     */
    public void updateProgress(int index) {
        TraceLog.entryLog();
        mLogUtility.info(Constants.LOG_CLIMATE_UPDATE_TEMPERATURE_PROGRESS_VIEW, index);
        mManualTempHandler.updateTempProgress(index);
        TraceLog.exitLog();
    }

    /**
     * @default Method to init the required view.
     */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (enabled) {
            mManualTempHandler.setEnable();
            mAutomaticTempHandler.setEnable();
        } else {
            mManualTempHandler.setDisable();
            mAutomaticTempHandler.setDisable();
        }
    }

    /**
     * @default Provide the type of the View.
     */
    public enum Type {
        MANUAl,
        AUTOMATIC
    }
}
