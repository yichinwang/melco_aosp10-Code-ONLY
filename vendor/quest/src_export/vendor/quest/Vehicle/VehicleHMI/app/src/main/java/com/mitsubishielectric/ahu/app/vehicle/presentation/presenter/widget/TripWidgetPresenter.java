/**
 * @file        TripWidgetPresenter.java
 * @brief       TripWidgetPresenter class act as a interface between TripWidgetFragment and
 *              TripWidgetModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripWidgetModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief TripWidgetPresenter class act as a interface between TripWidgetFragment and
 *        TripWidgetModel.
 */
public class TripWidgetPresenter implements ITripWidgetPresenter {

    /**
     * Instance of ITripWidgetBaseView interface.
     */
    private ITripWidgetBaseView mTripWidgetBaseView;

    /**
     * Instance of TripWidgetModel class.
     */
    private TripWidgetModel mTripWidgetModel;

    /**
     * @brief  Constructor of TripWidgetPresenter
     * @param  tripWidgetBaseView : instance of TripWidgetFragment
     */
    public TripWidgetPresenter(ITripWidgetBaseView tripWidgetBaseView) {
        TraceLog.entryLog();
        mTripWidgetBaseView = tripWidgetBaseView;
        mTripWidgetModel = new TripWidgetModel();
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Presenter.
     */
    private void setListener() {
        TraceLog.exitLog();
        mTripWidgetModel.addTripWidgetPresenter(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load tab of widget.
     */
    @Override
    public void addTrip() {
        TraceLog.entryLog();
        mTripWidgetBaseView.addBaseFragment();
        TraceLog.exitLog();
    }

    /**
     * @brief Request for binding trip service
     * @param context : context type
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mTripWidgetModel.initializeService(context);
        TraceLog.exitLog();
    }
}