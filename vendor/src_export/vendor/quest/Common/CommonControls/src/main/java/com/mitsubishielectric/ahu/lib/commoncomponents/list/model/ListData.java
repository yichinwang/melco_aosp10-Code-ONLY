/**
 * @file ListData.java
 * @brief This file contains the Common list item class implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suvindas E
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.model;

import java.util.Map;
import java.util.function.Function;

/**
 * @brief This Class containing list items
 */
public class ListData {
    /**
     * Constant stores callback type, error.
     */
    public static final int CALLBACK_ERROR = -1;

    /**
     * Constant stores callback type, single tap.
     */
    public static final int CALLBACK_SINGLE_TAP = 0;

    /**
     * Constant stores callback type, double tap.
     */
    public static final int CALLBACK_DOUBLE_TAP = 1;

    /**
     * Constant stores callback type, value changed.
     */
    public static final int CALLBACK_VALUE_CHANGED = 2;

    /**
     * Integer to hold view type.
     */
    private int mViewType;

    /**
     * String array to hold labels in list item.
     */
    private String[] mLabels;

    /**
     * Integer array to hold icons in list item.
     */
    private int[] mIcons;

    /**
     * Object array to hold values in list item.
     */
    private Object[] mValues;

    /**
     * Map tha hold callback type and Function;
     */
    private Map<Integer, Function> mCallbackMap;


    /**
     * boolean that used to show/ hide next arrow.
     */
    private boolean mHasNext;


    /**
     * @brief Constructor for ListData
     * @param viewType : View types.
     * @param labels : Labels array.
     * @param icons : Icons array.
     * @param values : Values array.
     * @param callbackMap : Callbacks hash map.
     * @param hasNext : true if need to shoe next arrow else false.
     */
    public ListData(int viewType, String[] labels, int[] icons,
                    Object[] values, Map<Integer, Function> callbackMap, boolean hasNext) {
        this.mViewType = viewType;
        this.mLabels = labels.clone();
        this.mIcons = icons.clone();
        this.mValues = values.clone();
        this.mCallbackMap = callbackMap;
        this.mHasNext = hasNext;
    }

    /**
     * @brief Constructor for ListData
     * @param viewType : View types.
     * @param labels : Labels array.
     * @param callbackMap : Callbacks hash map.
     * @param hasNext : true if need to shoe next arrow else false.
     */
    public ListData(int viewType, String[] labels, Map<Integer,
            Function> callbackMap, boolean hasNext) {
        this.mViewType = viewType;
        this.mLabels = labels.clone();
        this.mCallbackMap = callbackMap;
        this.mHasNext = hasNext;
    }

    /**
     * @brief Constructor for ListData
     * @param viewType : View types.
     * @param labels : Labels array.
     * @param values : Values array.
     * @param callbackMap : Callbacks hash map.
     * @param hasNext : true if need to shoe next arrow else false.
     */
    public ListData(int viewType, String[] labels, Object[] values,
                    Map<Integer, Function> callbackMap, boolean hasNext) {
        this.mViewType = viewType;
        this.mLabels = labels.clone();
        this.mValues = values.clone();
        this.mCallbackMap = callbackMap;
        this.mHasNext = hasNext;
    }

    /**
     * @brief Constructor for ListData
     * @param viewType : View types.
     * @param labels : Labels array.
     * @param icons : Icons array.
     * @param callbackMap : Callbacks hash map.
     * @param hasNext : true if need to shoe next arrow else false.
     */
    public ListData(int viewType, String[] labels, int[] icons,
                    Map<Integer, Function> callbackMap, boolean hasNext) {
        this.mViewType = viewType;
        this.mLabels = labels.clone();
        this.mIcons = icons.clone();
        this.mCallbackMap = callbackMap;
        this.mHasNext = hasNext;
    }

    /**
     * @brief Constructor for ListData
     * @param viewType : View types.
     * @param labels : Labels array.
     * @param hasNext : true if need to shoe next arrow else false.
     */
    public ListData(int viewType, String[] labels, boolean hasNext) {
        this.mViewType = viewType;
        this.mLabels = labels.clone();
        this.mHasNext = hasNext;
    }


    /**
     * @brief To get show next status
     * @return: boolean True if need to show the next arrow else false.
     */
    public boolean hasNext() {
        return mHasNext;
    }

    /**
     * @brief To get Labels
     * @return String[] : Labels array
     */
    public String[] getLabels() {
        return mLabels.clone();
    }

    /**
     * @brief To get Icons array.
     * @return int[] : Icons array.
     */
    public int[] getIcons() {
        return mIcons.clone();
    }

    /**
     * @brief To get Objects array.
     * @return Object[] : Objects array
     */
    public Object[] getValues() {
        return mValues.clone();
    }

    /**
     * @brief: Function returns the view type.
     * @return int : View type
     */
    public int getViewType() {
        return mViewType;
    }

    /**
     * @brief Function returns the callbacks.
     * @return Map&lt;Integer ,Function&gt; callback map.
     */
    public Map<Integer, Function> getCallbacks() {
        return mCallbackMap;
    }

}
