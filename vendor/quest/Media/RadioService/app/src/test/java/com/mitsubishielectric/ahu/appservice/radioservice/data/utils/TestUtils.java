/**
 * @file        TestUtils.java
 * @brief       This file contains the constants used for media hmi.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @brief  This class contains utility method for Reflection process.
 */
public class TestUtils {

    /**
     * @brief Get the field value using java reflection.
     * @param fieldName      : The field name.
     * @param objectInstance : The instance of object in which we need to perform java reflection.
     * @return Object : Object got from objectInstance.
     */
    public static Object getFieldValue(String fieldName, Object objectInstance) {
        Field field;
        Object value = null;
        try {
            field = objectInstance.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);

            value = field.get(objectInstance);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("getFieldValue: ", e);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("getFieldValue: ", e);
        } catch (IllegalArgumentException e) {
            TraceLog.exceptionLog("getFieldValue: ", e);
        }
        return value;

    }

    /**
     * @brief Set the field value using java reflection.
     * @param fieldName           : The field name.
     * @param objectInstance      : Object where actual field is present inside.
     * @param objectInstanceValue : Value of the field (to be passed from test class).
     */

    public static void setFieldValue(String fieldName, Object objectInstance,
                                     Object objectInstanceValue) {
        Field field;
        try {
            field = objectInstance.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);

            field.set(objectInstance, objectInstanceValue);
        } catch (NoSuchFieldException e) {
            TraceLog.exceptionLog("setFieldValue: ", e);
        } catch (IllegalAccessException e) {
            TraceLog.exceptionLog("setFieldValue: ", e);
        } catch (IllegalArgumentException e) {
            TraceLog.exceptionLog("setFieldValue: ", e);
        }

    }

    /**
     * @brief  Access the private method using reflection.
     * @param  methodName            : Name of the method for reflection.
     * @param  objectInstance        : Object instance for reflection.
     * @param  methodParametersTypes : Types for reflection.
     * @param  params                : Params for reflection.
     * @return Object : Object the return value from the private method.
     */
    public static Object getMethod(String methodName, Object objectInstance,
                                   Class<?>[] methodParametersTypes,
                                   Object[] params) {
        Object value = null;

        try {
            Method method = objectInstance.getClass().getDeclaredMethod(methodName,
                    methodParametersTypes);
            method.setAccessible(true);
            value = (method.invoke(objectInstance, params));

        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
        return value;
    }

    /**
     * @brief Access the private method using reflection.
     * @param methodName     : Name of the method for reflection.
     * @param objectInstance : Object instance where method is present ,for reflection.

     */
    public static void setMethod(String methodName, Object objectInstance) {
        try {

            Method refMethod = objectInstance.getClass().getDeclaredMethod(methodName);
            refMethod.setAccessible(true);
            refMethod.invoke(objectInstance);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        }
    }
}
