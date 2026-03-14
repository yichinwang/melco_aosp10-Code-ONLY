/**
 * @file        TripAWidgetPresenter.java
 * @brief       TripAWidgetPresenter class act as a interface between TripAWidgetFragment and
 *              TripAWidgetModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief TripAWidgetPresenter class act as a interface between TripAWidgetFragment and
 *        TripAWidgetPresenter.
 */
public class TripAWidgetPresenter implements ITripAWidgetPresenter {

    /**
     * Instance of ITripWidgetBaseView interface.
     */
    private ITripWidgetBaseView mTripWidgetBaseView;

    /**
     * Instance of TripAWidgetModel class.
     */
    private TripAWidgetModel mTripAWidgetModel;

    /**
     * Instance of TripAWidgetModel class.
     */
    private Data mData = Data.getInstance();

    /**
     * @brief  Constructor of TripAWidgetPresenter
     * @param  tripWidgetBaseView : instance of TripWidgetFragment
     */
    public TripAWidgetPresenter(ITripWidgetBaseView tripWidgetBaseView) {
        TraceLog.entryLog();
        mTripWidgetBaseView = tripWidgetBaseView;
        mTripAWidgetModel = new TripAWidgetModel();
        setListener();
        mData.setmTripLoadStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set trip A widget presenter.
     */
    private void setListener()  {
        TraceLog.entryLog();
        mTripAWidgetModel.addTripAWidgetPresenter(this);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to load tab of widget.
     */
    @Override
    public void addTrip() {
        TraceLog.entryLog();
        mData.setmTripLoadStatus(true);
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
        mTripAWidgetModel.initializeService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    @Override
    public void unInitializeService(Context context) {
        TraceLog.entryLog();
        mTripAWidgetModel.unInitializeService(context);
        TraceLog.exitLog();
    }
}
