/**
 * @file       CompassPresenter.java
 * @brief      CompassPresenter class act as a interface between CompassFragment and
 *  *          CompassModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.presentation.presenter;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;

import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiLogIds;
import com.mitsubishielectric.ahu.app.compass.domain.model.CompassModel;
import com.mitsubishielectric.ahu.app.compass.presentation.view.ICompassView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

/**
 * @brief CompassPresenter class act as a interface between
 *        CompassMainActivity and CompassModel.
 */
public class CompassPresenter implements ICompassPresenter {

    /**
     * Instance of CompassView interface.
     */
    private ICompassView mCompassView;

    /**
     * Instance of CompassModel class.
     */
    private CompassModel mCompassModel;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;


    /**
     * @brief Constructor of CompassPresenter
     * @param compassView : Instance of ICompassView interface
     */
    public CompassPresenter(ICompassView compassView) {

        entryLog();

        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
        mCompassView = compassView;
        mCompassModel = new CompassModel();
        mCompassModel.addCompassPresenter(CompassPresenter.this);

        exitLog();

    }

    /**
     * @brief Method to set day and date.
     * @param day : Current day.
     * @param date : Current date.
     */
    @Override
    public void updateDate(String day, String date) {
        entryLog();
        if (day != null && !day.isEmpty() && date != null && !date.isEmpty()) {
            mCompassView.setDayAndDate(day, date);
        } else {
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_PRESENTER_UPDATE_DATE_NO_DATA,
                    "Model has returned null day or date.");
        }
        exitLog();
    }

    /**
     * @brief Method to update direction change.
     * @param direction : Current direction in which vehicle is moving.
     * @param degree : Current degree of direction.
     * @param latitude : Current latitude.
     * @param longitude : Current longitude.
     */
    @Override
    public void updateDirectionChange(String direction, int degree, String latitude, String longitude) {
        entryLog();
        mCompassView.updateDirection(direction, degree);
        mCompassView.updateLatitudeAndLongitude(latitude, longitude);
        exitLog();
    }

    /**
     * @brief Method for binding compass service.
     * @param context : Context.
     */
    @Override
    public void bindService(Context context) {
        mCompassModel.bindService(context);
    }

    /**
     * @brief Method to unbind service.
     * @param context : Context.
     */
    @Override
    public void unbindService(Context context) {
        mCompassModel.unbindService(context);
    }

    /**
     * @brief Method for locale change
     */
    @Override
    public void onLocaleChange() {
        mCompassModel.onLocaleChanged();
    }

    /**
     * @brief Method to reset view on locale change
     */
    @Override
    public void reSetView() {
        mCompassView.reSetView();
    }


    /**
     * @brief Method for Day change
     */
    @Override
    public void onDayChange() {
        mCompassModel.onDayChange();
    }


}
