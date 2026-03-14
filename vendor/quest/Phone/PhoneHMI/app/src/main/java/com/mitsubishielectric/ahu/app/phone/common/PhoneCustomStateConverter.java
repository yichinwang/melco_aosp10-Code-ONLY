/**
 * @file      PhoneCustomStateConverter.java
 * @brief     Class for fetching attribute value based on custom states and
 *            custom state based on attribute value.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief Class for fetching attribute value based on custom states and
 *        custom state based on attribute value.
 */
public class PhoneCustomStateConverter {

    /**
     * @brief Constructor for PhoneCustomStateConverter.
     */
    private PhoneCustomStateConverter() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
    * @brief Function used to fetch attribute value from function icon state.
     * @param context : Context of the using class.
    * @param state : Contains the custom state value.
    * @return int : This method return the attribute value in int format
    */
    @NonNull
    public static int[] fetchFunctionIconAttribute(Context context, @NonNull int state) {
        int[] attributeValue;
        switch (state) {
            case PhoneHmiConstants.FUNCTION_AVAILABLE:
                int[] stateAvailable = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.AVAILABLE)};
                attributeValue = stateAvailable;
                break;

            case PhoneHmiConstants.FUNCTION_ACTIVE:
                int[] stateActive = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.ACTIVE)};
                attributeValue = stateActive;
                break;

            case PhoneHmiConstants.FUNCTION_DISABLED:
                int[] stateDisabled = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.DISABLED)};
                attributeValue = stateDisabled;
                break;

            case PhoneHmiConstants.FUNCTION_CHARGING:
                int[] stateCharging = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.CHARGING)};
                attributeValue = stateCharging;
                break;

            case PhoneHmiConstants.FUNCTION_DND_MODE:
                int[] stateDnd = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.DO_NOT_DISTURB)};
                attributeValue = stateDnd;
                break;

            default:
                int[] stateDefault = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.DISABLED)};
                attributeValue = stateDefault;
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled mFunctionState");
                break;
        }
        return attributeValue;
    }

    /**
     * @brief Function used to fetch function icon state from attribute value.
     * @param context : Context of the using class.
     * @param attributeValue : Contains the attribute value of function icon.
     * @return int : This method return the custom state in int format
     *              If attribute value is available, then return PhoneHmiConstants.FUNCTION_AVAILABLE
     *              If attribute value is active, then return PhoneHmiConstants.FUNCTION_ACTIVE
     *              If attribute value is disabled, then return PhoneHmiConstants.FUNCTION_DISABLED
     *              If attribute value is charging, then return PhoneHmiConstants.FUNCTION_CHARGING
     *              If attribute value is DND mode, then return PhoneHmiConstants.FUNCTION_DND_MODE
     */
    public static int getFunctionIconState(Context context, final int[] attributeValue) {
        int customState;
        // The constants are not final in a library project.
        // Therefore the code would no longer compile.
        // So we are using the if-else statement instead of switch statement.
        if (Arrays.equals(attributeValue, new int[]{ PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.AVAILABLE)})) {
            customState = PhoneHmiConstants.FUNCTION_AVAILABLE;
        } else if (Arrays.equals(attributeValue, new int[]{ PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.ACTIVE)})) {
            customState = PhoneHmiConstants.FUNCTION_ACTIVE;
        } else if (Arrays.equals(attributeValue, new int[]{ PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.DISABLED)})) {
            customState = PhoneHmiConstants.FUNCTION_DISABLED;
        } else if (Arrays.equals(attributeValue, new int[]{ PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.CHARGING)})) {
            customState = PhoneHmiConstants.FUNCTION_CHARGING;
        } else if (Arrays.equals(attributeValue, new int[]{ PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.DO_NOT_DISTURB)})) {
            customState = PhoneHmiConstants.FUNCTION_DND_MODE;
        } else {
            customState = PhoneHmiConstants.FUNCTION_DISABLED;
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled mFunctionState");
        }
        return customState;
    }

    /**
     * @brief Function used to fetch attribute value from projection function icon state.
     * @param context : Context of the using class.
     * @param state : Contains the custom state value.
     * @return int : This method return the attribute value in int format
     */
    public static int[] fetchProjectionIconAttribute(Context context, int state) {
        int[] attributeValue;
        switch (state) {
            case PhoneHmiConstants.ProjectionStatus.STATE_AVAILABLE:
                int[] stateAvailable = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.AVAILABLE)};
                attributeValue = stateAvailable;
                break;

            case PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE:
                int[] stateActive = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.ACTIVE)};
                attributeValue = stateActive;
                break;

            case PhoneHmiConstants.ProjectionStatus.STATE_DISABLED:
                int[] stateDisabled = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.DISABLED)};
                attributeValue = stateDisabled;
                break;

            case PhoneHmiConstants.ProjectionStatus.STATE_CHARGING:
                int[] stateCharging = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.CHARGING)};
                attributeValue = stateCharging;
                break;

            default:
                int[] stateDefault = new int[]{PhoneUtilities.getAttributeId(context,
                        PhoneHmiConstants.AttributeConst.DISABLED)};
                attributeValue = stateDefault;
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled Projection "
                        + "Function State");
                break;
        }
        return attributeValue;
    }

    /**
     * @brief Function used to get projection function icon state from attribute value.
     * @param context : Context of the using class.
     * @param attributeValue : Contains the attribute value of projection function icon.
     * @return int : This method return the custom state in int format
     *              If attribute value is available, then return STATE_AVAILABLE
     *              If attribute value is active, then return STATE_ACTIVE
     *              If attribute value is disabled, then return STATE_DISABLED
     *              If attribute value is charging, then return STATE_CHARGING
     */
    public static int getProjectionIconAttribute(Context context, final int[] attributeValue) {
        int customState;
        // The constants are not final in a library project.
        // Therefore the code would no longer compile.
        // So we are using the if-else statement instead of switch statement.
        if (Arrays.equals(attributeValue, new int[]{PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.AVAILABLE)})) {
            customState = PhoneHmiConstants.ProjectionStatus.STATE_AVAILABLE;
        } else if (Arrays.equals(attributeValue, new int[]{PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.ACTIVE)})) {
            customState = PhoneHmiConstants.ProjectionStatus.STATE_ACTIVE;
        } else if (Arrays.equals(attributeValue, new int[]{PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.DISABLED)})) {
            customState = PhoneHmiConstants.ProjectionStatus.STATE_DISABLED;
        } else if (Arrays.equals(attributeValue, new int[]{PhoneUtilities.getAttributeId(context,
                PhoneHmiConstants.AttributeConst.CHARGING)})) {
            customState = PhoneHmiConstants.ProjectionStatus.STATE_CHARGING;
        } else {
            customState = PhoneHmiConstants.ProjectionStatus.STATE_DISABLED;
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled Projection Function State");
        }
        return customState;
    }
}
