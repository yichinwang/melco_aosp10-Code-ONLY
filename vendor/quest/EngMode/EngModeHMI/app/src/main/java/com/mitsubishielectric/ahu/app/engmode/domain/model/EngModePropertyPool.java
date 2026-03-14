/**
 * @file        EngModePropertyPool.java
 * @brief       EngModePropertyPool class keep all the profile properties
 *              and broadcast the changes to all observer classes.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC.
 *              CORPORATION ALL RIGHTS RESERVED
 * @author      Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief EngModePropertyPool class keep all the profile properties
 *        and broadcast the changes to all observer classes
 */
public class EngModePropertyPool {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    /**
     * Instance of EngModePropertyPool Class.
     */
    private static EngModePropertyPool sInstance;

    /**
     * Instance of EngModeView EngineeringProperty.
     */
    private EngModeProperty mEngModeView;

    /**
     * Instance of EngMode ID EngineeringProperty.
     */
    private EngModeProperty mPropertyId;

    /**
     * Instance of EngMode ID EngineeringProperty.
     */
    private EngModeProperty mChangedpropertyId;

    /**
     * Instance of EngModeListItem.
     */
    private List<EngModeListItem> mEngModeListItems;

    /**
     * @brief Constructor of EngModePropertyPool Class.
     */
    private EngModePropertyPool() {
        TraceLog.entryLog();
        mEngModeView = new EngModeProperty(EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW);
        mPropertyId = new EngModeProperty(EngModeHmiConstants.EngModePropertyId.ENG_MODE_ID);
        mChangedpropertyId = new EngModeProperty(EngModeHmiConstants
                .EngModePropertyId.ENG_MODE_CHANGED_ID);
        mEngModeView.setPropertyData(EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW);
        mPropertyId.setPropertyData(EngModeHmiConstants.EngModePropertyId.ENG_MODE_ID);
        mChangedpropertyId.setPropertyData(EngModeHmiConstants
                .EngModePropertyId.ENG_MODE_CHANGED_ID);
        mEngModeListItems = new ArrayList<>();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get instance of EngModePropertyPool Class.
     * @return EngModePropertyPool.
     */
    public static EngModePropertyPool getInstance() {
        TraceLog.entryLog();
        EngModePropertyPool localInstance = sInstance;
        if (localInstance == null) {
            synchronized (EngModePropertyPool.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new EngModePropertyPool();
                }
            }
        } else {
            sLogerInstance.warn(EngModeLogIds.ENG_MODE_LOCAL_INSTANCE_NULL);
        }
        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @brief Method to get the profile observable property object.
     * @param propertyType : profile property type.
     * @return EngineeringProperty object.
     */
    public EngModeProperty getObservable(int propertyType) {
        return getEngineeringProperty(propertyType);
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType : profile property type.
     * @return EngineeringProperty object.
     */
    private EngModeProperty getEngineeringProperty(int propertyType) {
        TraceLog.entryLog();
        sLogerInstance.debug(EngModeLogIds.ENG_MODE_PROPERTY_POOL_PROPERTY_TYPE,
                "getEngineeringProperty : " + propertyType);
        EngModeProperty property = null;
        switch (propertyType) {
            case EngModeHmiConstants.EngModePropertyId.ENG_MODE_VIEW:
                property = mEngModeView;
                break;

            case EngModeHmiConstants.EngModePropertyId.ENG_MODE_ID:
                property = mPropertyId;
                break;

            case EngModeHmiConstants.EngModePropertyId.ENG_MODE_CHANGED_ID:
                property = mChangedpropertyId;
                break;

            default:
                sLogerInstance.warn(EngModeLogIds.ENG_MODE_PROPERTY_POOL_OBSERVER_NOT_SUPPORTED,
                        "Observer not supported " + propertyType);
                break;
        }
        TraceLog.exitLog();
        return property;
    }

    /**
     * @brief To set the EngMode detail list.
     * @param engModeDetailList : object of List of EngModeListItem.
     */
    public void setEngModeDetailList(List<EngModeListItem> engModeDetailList) {
        mEngModeListItems.clear();
        mEngModeListItems.addAll(engModeDetailList);
    }

    /**
     * @brief To get the EngMode detail list.
     * @return List of EngModeListItem : engModeDetailList
     */
    public List<EngModeListItem> getEngModeDetailList() {
        return new ArrayList<>(mEngModeListItems);
    }
}