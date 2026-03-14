/**
 * @file ReturnModel.java
 * @brief This class is used to notify changed valued of the components to applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author Suvindas E
 */


package com.mitsubishielectric.ahu.lib.commoncomponents.list.model;

/**
 * @brief This class is used to notify changed valued of the components to applications.
 */
public class ReturnModel {
    /**
     * Variable to store list item position.
     */
    private int mListPosition;

    /**
     * Variable to store component position.
     */
    private int mComponentPosition;

    /**
     * Variable to store changed value;
     */
    private Object mChangedValue;

    /**
     * @brief This function returns items position in the list.
     * @return int : item position.
     */
    public int getListPosition() {
        return mListPosition;
    }

    /**
     * @brief This function sets item position in the list.
     * @param listPosition : Item position in the list.
     */
    public void setListPosition(int listPosition) {
        this.mListPosition = listPosition;
    }

    /**
     * @brief This function returns position of the components.
     * @return int : component position.
     */
    public int getComponentPosition() {
        return mComponentPosition;
    }

    /**
     * @brief This function sets position of the components.
     * @param componentPosition : Component position.
     */
    public void setComponentPosition(int componentPosition) {
        this.mComponentPosition = componentPosition;
    }

    /**
     * @brief This function returns the changed value of the component.
     * @return Object : value of the component
     */
    public Object getChangedValue() {
        return mChangedValue;
    }

    /**
     * @brief This function sets the changed value of the component.
     * @param changedValue : Value of the component.
     */
    public void setChangedValue(Object changedValue) {
        this.mChangedValue = changedValue;
    }
}
