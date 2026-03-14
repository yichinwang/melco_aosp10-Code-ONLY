/**
 * @file      ClimateNavDefrostPopupBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Point;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupDisplayType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant.PopupType;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;

/**
 * @breif Method to update the climate power view.
 */
public class ClimateNavDefrostPopupBuilder extends PopupConfiguration {

    /**
     * Instance of the Request info.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ClimateNavOffOnViewBuilder
     */
    private ClimateNavDefrostViewBuilder mClimateAutoPopupView;

    /**
     * @brief Default constructor.*/
    public ClimateNavDefrostPopupBuilder(Context context) throws PopupBuilderException {
        super(context, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_DEFROST_POPUP,
                PopupId.NAV_DEFROST);
    }

    /**
     * @brief Default constructor.*/
    private ClimateNavDefrostPopupBuilder(Builder builder) throws PopupBuilderException {
        super(builder.mContext, PopupDisplayType.NAV_POPUP, PopupType.NAV_BAR_DEFROST_POPUP,  PopupId.NAV_DEFROST);

        TraceLog.entryLog();
        createDefView(builder.mContext, builder.mDefType);
        mReqInfo = constructorMethodCall();
        if (builder.mPoint != null) {
            updatePosition(builder.mPoint);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     * @param type auto status value
     */
    private void createDefView(Context context, int type) throws PopupBuilderException {
        TraceLog.entryLog();
        mClimateAutoPopupView = ClimateNavDefrostViewBuilder.Builder
                .newInstance(context)
                .setDefrostType(type)
                .build();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Climate off view
     * @return ExtPopupReqInfo object.
     */
    private ExtPopupReqInfo constructorMethodCall() {
        ExtPopupReqInfo reqInfo;
        reqInfo = addDefaultReqInfo();
        return reqInfo;
    }

    /**
     * @breif Method to create request data.
     */
    public ExtPopupReqInfo addDefaultReqInfo() {
        TraceLog.entryLog();

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(POP_UP_DEFAULT_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(NAV_DEFAULT_DISPLAY_TIME)
                .setContent(mClimateAutoPopupView.getRemoteViews())
                .setUserOperation(true);
        reqInfo.setDisplayPosition(getDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method to update the display points.
     * @param point Current popup view position.
     */
    public final void updatePosition(Point point) {
        TraceLog.entryLog();

        mReqInfo.setDisplayPosition(point, true);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to check the supported type changed to this pop up.
     * @param type Value change type.
     * @return Support or not.
     */
    @Override
    public boolean isSupportedValueType(int type) {
        return false;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        /**
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the type.
         */
        private int mDefType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the Pointer.
         */
        private Point mPoint = null;

        /**
         * Default constructor
         */
        private Builder(Context context) {
            this.mContext = context;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance(Context context) {
            return new Builder(context);
        }

        /**
         * @brief Method to set the command.
         * @param type set auto status value.
         * @return Class instance.
         */
        public Builder setDefType(int type) {
            this.mDefType = type;
            return this;
        }

        /**
         * @breif Method to set the points details.
         * @param point Current points.
         * @return Current instance.
         */
        public Builder setPosition(Point point) {
            this.mPoint = point;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateNavDefrostPopupBuilder build() throws PopupBuilderException {
            return new ClimateNavDefrostPopupBuilder(this);
        }
    }

    /**
     * @breif Method to set request info.
     * @param info Info data.
     */
    public void  setReqInfo(ExtPopupReqInfo info) {
        mReqInfo = info;
    }

    /**
     * @breif Method to get the request info.
     * @return ExtPopupReqInfo details.
     */
    public ExtPopupReqInfo getReqInfo() {
        return mReqInfo;
    }

    /**
     * @breif Method to get the intent list.
     * @return Action intent list.
     */
    @Override
    public List<Intent> getIntentList() {
        return Collections.emptyList();
    }
}
