/**
 * @file        DealerModePropertyPool.java
 * @brief       DealerModePropertyPool class keep all the profile properties
 *              and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief DealerModePropertyPool class keep all the profile properties
 *        and broadcast the changes to all observer classes
 */
public class DealerModePropertyPool {

    /**
     * Instance of DealerModePropertyPool Class.
     */
    private static DealerModePropertyPool sInstance;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);

    /**
     * Instance of DealerModeView DealerModeProperty.
     */
    private DealerModeProperty mDealerModeView;

    /**
     * Instance of DealerMode ID DealerModeProperty.
     */
    private DealerModeProperty mPropertyId;

    /**
     * Instance of DealerMode ID DealerModeProperty.
     */
    private DealerModeProperty mChangedpropertyId;

    /**
     * Instance of  DealerModeListItem.
     */
    private ArrayList<DealerModeListItem> mDealerModeListItems;

    /**
     * @brief Constructor of DealerModePropertyPool Class.
     */
    private DealerModePropertyPool() {
        TraceLog.entryLog();
        mDealerModeView = new DealerModeProperty(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW);
        mPropertyId = new DealerModeProperty(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_ID);
        mChangedpropertyId = new DealerModeProperty(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        mDealerModeView.setPropertyData(
                DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_LIST_VIEW);
        mPropertyId.setPropertyData(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_ID);
        mChangedpropertyId.setPropertyData(
                DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        mDealerModeListItems = new ArrayList<>();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of DealerModePropertyPool Class.
     * @return DealerModePropertyPool : DealerModePropertyPool instance.
     */
    public static DealerModePropertyPool getInstance() {
        TraceLog.entryLog();
        DealerModePropertyPool localInstance = sInstance;
        if (localInstance == null) {
            synchronized (DealerModePropertyPool.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new DealerModePropertyPool();
                }
            }
        }
        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @brief Method to get the profile observable property object.
     * @param propertyType : profile property type.
     * @return DealerModeProperty : DealerModeProperty object.
     */
    public DealerModeProperty getObservable(int propertyType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getDealerModeProperty(propertyType);
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType : profile property type.
     * @return DealerModeProperty : DealerModeProperty object.
     */
    public DealerModeProperty getDealerModeProperty(int propertyType) {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_GET_DEALER_MODE_PROPERTY, propertyType);
        DealerModeProperty property = null;
        switch (propertyType) {
            case DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW:
                property = mDealerModeView;
                break;

            case DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_ID:
                property = mPropertyId;
                break;

            case DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_CHANGED_ID:
                property = mChangedpropertyId;
                break;

            default:
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_GET_DEALER_MODE_PROPERTY_DEF, propertyType);
                break;
        }
        TraceLog.exitLog();
        return property;
    }

    /**
     * @brief To set the DealerMode detail list.
     * @param dealerModeDetailList : object of ArrayList<> dealerModeDetailList.
     */
    public void setDealerModeDetailList(List<DealerModeListItem> dealerModeDetailList) {
        TraceLog.entryLog();
        mDealerModeListItems.clear();
        mDealerModeListItems.addAll(dealerModeDetailList);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the DealerMode detail list.
     * @return ArrayList : DealerModeListItems .
     */
    public List<DealerModeListItem> getDealerModeDetailList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new ArrayList<>(mDealerModeListItems);
    }
}