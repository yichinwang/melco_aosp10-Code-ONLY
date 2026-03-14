/**
 * @file        DealerModeProperty.java
 * @brief       DealerModeProperty class provides subject used by DealerMode property observers.
 *              and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.common.components;

import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief DealerModeProperty class provides subject used by Dealer Mode observers.
 */
public class DealerModeProperty {

    /**
     * List of observers.
     */
    private List<IDealerModePropertyObserver> mObservers = new ArrayList<>();

    /**
     * Variable denoting DealerMode property data.
     */
    private int mPropertyData;

    /**
     * Variable denoting DealerMode property type.
     */
    private int mPropertyType;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;


    /**
     * @brief Constructor of class DealerModeProperty.
     * @param propertyType : Property type.
     */
    public DealerModeProperty(int propertyType) {
        mPropertyType = propertyType;
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to register observers.
     * @param observer : Instance of IDealerModePropertyObserver.
     * @return boolean : returns status of registerObserver.
     */
    public boolean registerObserver(IDealerModePropertyObserver observer) {
        boolean status;
        TraceLog.entryLog();
        if (!mObservers.contains(observer)) {
            mObservers.add(observer);
            status = true;
        } else {
            mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_PROP_REG_OBSERVER);
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to unregister observers.
     * @param observer : Instance of IDealerModePropertyObserver.
     * @return boolean : returns status of unRegisterObserver
     */
    public boolean unRegisterObserver(IDealerModePropertyObserver observer) {
        TraceLog.entryLog();
        boolean status;
        if (mObservers.contains(observer)) {
            mObservers.remove(observer);
            status = true;
        } else {
            mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_PROP_UN_REG_OBSERVER);
            status = false;

        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get Data of observer.
     * @return int : Data of corresponding property.
     */
    public int getPropertyData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPropertyData;
    }

    /**
     * @brief Method to set Data of observer.
     * @param data : Dealer Mode property data.
     */
    public void setPropertyData(int data) {
        TraceLog.entryLog();
        mPropertyData = data;
        notifyObservers();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get property type of observer.
     * @return int: Dealer Mode property type.
     */
    public int getPropertyType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPropertyType;
    }

    /**
     * @brief Method to set notify observers.
     */
    private void notifyObservers() {
        TraceLog.entryLog();
        for (IDealerModePropertyObserver observer : mObservers) {
            observer.notifyPropertyChange(mPropertyType, mPropertyData);
        }
        TraceLog.exitLog();
    }
}