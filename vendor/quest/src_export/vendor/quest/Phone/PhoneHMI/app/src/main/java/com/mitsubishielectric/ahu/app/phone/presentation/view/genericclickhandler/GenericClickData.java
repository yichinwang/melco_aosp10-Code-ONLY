/**
 * @file      GenericClickData.java
 * @brief     Class used to store clicked data
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler;

/**
 * @brief Class to store clicked view related data
 * @param <T> Generic first argument
 * @param <V> Generic second argument
 */
public class GenericClickData<T, V> {

    /**
     * Generic arguments
     */
    private T mFirstArgument;
    private V mSecondArgument;

    public GenericClickData(T argument1, V argument2) {
        this.mFirstArgument = argument1;
        this.mSecondArgument = argument2;
    }

    /**
     * @brief Method to get first argument data
     * @return T: Type of view clicked
     */
    public T getFirstArgument() {
        return this.mFirstArgument;
    }

    /**
     * @brief Method to set first argument data
     */
    public void setFirstArgument(T firstArgument) {
        this.mFirstArgument = firstArgument;
    }

    /**
     * @brief Method to get second argument data
     * @return returns second argument data
     */
    public V getSecondArgument() {
        return this.mSecondArgument;
    }

    /**
     * @brief Method to set second argument data
     */
    public void setSecondArgument(V secondArgument) {
        this.mSecondArgument = secondArgument;
    }
}