/**
 * @file        ClimateSeatBasePresenter.java
 * @brief       ClimateSeatBasePresenter provide interface for the Climate seat page ans model class
 *              for view changes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateSeatBaseModelInterface;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.IClimateSeatBaseModelNotify;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimateSeatBaseView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif ClimateSeatBasePresenter class to provide interface between Climate seat view and model class.
 */
public class ClimateSeatBasePresenter implements IClimateSeatBasePresenter {

    /**
     * Instance for the  Climate base seat view.
     */
    private IClimateSeatBaseView mClimateSeatBaseView;

    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;


    /**
     * Instance for the  Climate base seat mode notifier.
     */
    private IClimateSeatBaseModelInterface mIClimateSeatBaseModel;

    /**
     * Instance for the  Climate seat base model notify.
     */
    private IClimateSeatBaseModelNotify mClimateSeatBaseModelNotify = new IClimateSeatBaseModelNotify() {
        /**
         * @breif Method gets called on service connection.
         */
        @Override
        public void onServiceConnected() {
            updateInitialState();
        }

        /**
         * @breif Method gets called on service disconnection.
         */
        @Override
        public void onServiceConnectionError() {
            TraceLog.log(Log.INFO, Constants.TAG, " Service disconnected");
        }

        /**
         * @breif Method gets called on status update completed.
         */
        @Override
        public void statusUpdateCompleted(int status) {
            if (mIClimateSeatBaseModel.isSeatAvailable()) {
                int position = mIClimateSeatBaseModel.getDriverPosition();
                if (position == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                    mLogUtility.info(Constants.LOG_CLIMATE_LEFT_HAND_DRIVE, position);
                    mClimateSeatBaseView.loadLeftHandDrive();
                } else {
                    mLogUtility.info(Constants.LOG_CLIMATE_RIGHT_HAND_DRIVE, position);
                    mClimateSeatBaseView.loadRightHandDrive();
                }

                /**
                 * @breif Method to animate view details
                 */
                mClimateSeatBaseView.onInitViewAnimation();
            }
        }
    };

    /**
     * @biref Constructor for the Presenter class.
     * @param climateSeatBaseView View interface instance.
     */
    public ClimateSeatBasePresenter(IClimateSeatBaseView climateSeatBaseView) {
        mClimateSeatBaseView = climateSeatBaseView;
        mIClimateSeatBaseModel = new  ClimateSeatBaseModel();
        mIClimateSeatBaseModel.addPresenterListener(mClimateSeatBaseModelNotify);
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @breif method load the view and bind the initiate the climate bind service.
     * @param context Current activity context.
     */
    @Override
    public void loadView(Context context) {
        mIClimateSeatBaseModel.bindService(context);
    }

    /**
     * @brief Method to update the fragment stop observer.
     * @param context Current activity context.
     */
    @Override
    public void deActivePage(Context context) {
        mIClimateSeatBaseModel.unBindService(context);
    }

    /**
     * @breif Method to update the initial state.
     */
    @Override
    public void updateInitialState() {
        mIClimateSeatBaseModel.updateInitialState();
    }

    /**
     * @brief Interface to notify start of climate property observation.
     */
    @Override
    public void startObserving() {
        mIClimateSeatBaseModel.startObserving();
    }

    /**
     * @brief Interface to notify stop of climate property observation.
     */
    @Override
    public void stopObserving() {
        mIClimateSeatBaseModel.stopObserving();
    }



    /**
     * @brief Method to set the climate visibility status.
     * @param visibilityStatus : Visibility status.
     */
    @Override
    public void setClimateVisibility(boolean visibilityStatus) {
        mIClimateSeatBaseModel.setClimateVisibility(visibilityStatus);
    }
}