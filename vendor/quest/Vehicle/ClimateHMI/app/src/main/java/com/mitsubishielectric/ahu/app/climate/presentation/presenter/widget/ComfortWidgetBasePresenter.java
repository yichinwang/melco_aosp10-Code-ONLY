/**
 * @file       ComfortWidgetBasePresenter.java
 * @brief      ComfortWidgetBasePresenter class to manage the communication between the HMI view and
 *             model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.ComfortWidgetBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.widget.IComfortWidgetModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.widget.IComfortWidgetFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to manage the structure of the view and model class.
 */
public class ComfortWidgetBasePresenter implements IComfortWidgetPresenter, IComfortWidgetModelNotifier {

    /**
     * Instance of the IComfortWidgetFragment class.
     */
    private IComfortWidgetFragment mComfortWidgetFragment;

    /**
     * Instance of the Context of the current activity.
     */
    private Context mContext;

    /**
     * Instance of the IComfortWidgetModel class.
     */
    private IComfortWidgetModel mComfortWidgetBaseModel;

    /**
     * @brief Default constructor fo the class.
     * @param listener View data change listener.
     * @param context Current context object.
     */
    public ComfortWidgetBasePresenter(IComfortWidgetFragment listener, Context context) {
        mComfortWidgetFragment = listener;
        mContext = context;
        mComfortWidgetBaseModel = new ComfortWidgetBaseModel();
    }

    /**
     * @brief Method to update the driver position.
     */
    @Override
    public void updateServiceConnection() {
        mComfortWidgetBaseModel.bindService(mContext);
    }

    /**
     * @brief Method to register the observer.
     */
    @Override
    public void registerObserver() {
        mComfortWidgetBaseModel.startObserving();
        mComfortWidgetBaseModel.addPresenterListener(this);
    }

    /**
     * @breif Method to unregister observer.
     */
    @Override
    public void unRegisterObserver() {
        mComfortWidgetBaseModel.stopObserving();
        mComfortWidgetBaseModel.addPresenterListener(null);

    }

    @Override
    public void unBindServiceConnection() {
        mComfortWidgetBaseModel.unBindService(mContext);
    }

    /**
     * @breif Method to unregister observer.
     */
    @Override
    public void updateWidgetVisibilityChanged(boolean isVisible) {
        mComfortWidgetBaseModel.updateWidgetVisibilityChanged(isVisible);
    }

    /**
     * @breif Method gets called on service connection.
     */
    @Override
    public void onServiceConnected() {
        mComfortWidgetFragment.loadDetailsFragment();
    }

    /**
     * @breif Method gets called on service disconnection.
     */
    @Override
    public void onServiceConnectionError() {
        TraceLog.log(Log.DEBUG, Constants.TAG, "Unable to handle service connection.");
    }
}
