/**
 * @file       ClimateWidgetDetailsOffPresenter.java
 * @brief      ClimateWidgetDetailsOffPresenter class manage communication between view and model of
 *             the climate off widget.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ClimateWidgetDetailsOffModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IClimateWidgetDetailsOffModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IClimateWidgetDetailsOffInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the presenter class for the climate off page to handle the view
 *        and model communication.
 */
public class ClimateWidgetDetailsOffPresenter implements IClimateWidgetDetailsOffPresenter, ITouchUpdater {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of the IClimateWidgetDetailsOffInterface class.
     */
    private IClimateWidgetDetailsOffInterface mViewOffPageListener;

    /**
     * Instance of the IClimateWidgetDetailsOffModel class.
     */
    private IClimateWidgetDetailsOffModel mClimateWidgetDetailsOffModel;

    /**
     * Instance of the handler.
     */
    private Handler mHandler;

    /**
     * @brief Default constructor of the class.
     * @param viewListener View notifier instance.
     */
    public ClimateWidgetDetailsOffPresenter(IClimateWidgetDetailsOffInterface viewListener) {
        mViewOffPageListener = viewListener;
        mHandler = new HvacPageTouchHandler(this);
        mClimateWidgetDetailsOffModel = new ClimateWidgetDetailsOffModel();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif Method to update the Power Button press status.
     * @param pressStatus Button press status.
     */
    @Override
    public void setClimatePowerStatus(int pressStatus) {
        mClimateWidgetDetailsOffModel.setPowerButtonStatus(pressStatus);
    }

    /**
     * @brief Method for detecting the touch event.
     * @param viewId current touched view instance.
     * @param isPressed  Touch event instance.
     */
    @Override
    public void onViewTouchEvent(int viewId, boolean isPressed) {
        Bundle bundle = new Bundle();
        bundle.putInt(Constants.TouchHandler.VIEW_ID, viewId);
        bundle.putBoolean(Constants.TouchHandler.KEY_STATUS, isPressed);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_NULL);
            TraceLog.log(Log.INFO, TAG, "notifyPropertyChange: Handler NULL");
        }
    }

    /**
     * @brief Method for detecting the touch event.
     * @param viewId current touched view instance.
     * @param status  Touch event instance.
     */
    @Override
    public void updateTouchQueue(int viewId, int status) {
        mViewOffPageListener.onViewTouchEvent(viewId, status);
    }
}
