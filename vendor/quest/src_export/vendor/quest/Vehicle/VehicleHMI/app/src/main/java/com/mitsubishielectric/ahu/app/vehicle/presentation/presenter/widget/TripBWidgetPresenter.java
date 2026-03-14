/**
 * @file        TripBWidgetPresenter.java
 * @brief       TripBWidgetPresenter class act as a interface between TripBWidgetPresenter and
 *              TripBWidgetPresenter.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripBWidgetModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief TripBWidgetPresenter class act as a interface between TripBWidgetFragment and
 *        TripBWidgetPresenter.
 */
public class TripBWidgetPresenter implements ITripBWidgetPresenter {

    /**
     * Instance of ITripWidgetBaseView interface.
     */
    private ITripWidgetBaseView mTripWidgetBaseView;

    /**
     * Instance of TripBWidgetModel class.
     */
    private TripBWidgetModel mTripBWidgetModel;

    /**
     * @brief  Constructor of TripWidgetPresenter
     * @param  tripWidgetBaseView : instance of TripWidgetFragment
     */
    public TripBWidgetPresenter(ITripWidgetBaseView tripWidgetBaseView) {
        TraceLog.entryLog();
        mTripWidgetBaseView = tripWidgetBaseView;
        mTripBWidgetModel = new TripBWidgetModel();
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set presenter.
     */
    private void setListener() {
        TraceLog.entryLog();
        mTripBWidgetModel.addTripBWidgetPresenter(this);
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
        mTripBWidgetModel.initializeService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    @Override
    public void unInitializeService(Context context) {
        TraceLog.entryLog();
        mTripBWidgetModel.unInitializeService(context);
        TraceLog.exitLog();
    }
}