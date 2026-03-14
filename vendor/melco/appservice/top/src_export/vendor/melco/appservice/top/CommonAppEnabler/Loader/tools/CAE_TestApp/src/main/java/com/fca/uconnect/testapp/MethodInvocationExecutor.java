/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.CallSequenceInvalid;
import com.fca.uconnect.InvalidID;
import com.fca.uconnect.NoCallActive;
import com.fca.uconnect.PersistFileException;
import com.fca.uconnect.TimeoutException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import java.util.Map;
import java.util.HashMap;
import java.lang.StringBuilder;

public class MethodInvocationExecutor {

    // Returns the result of an invocation in a String representation
    // parsingFoo might be null, if no parsing function is provided
    public static String invokeMethod(Object instance, Method method,
            Object[] arguments, IResultObjectParsingFunction parsingFoo) {
        Object result = null;
        String resMsg = "";

        try {
            result = method.invoke(instance, arguments);
        } catch (IllegalAccessException e) {
            resMsg = "IllegalAccessException. Cause: " + e.getCause();
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof PropertyNotSupported) {
                resMsg = "PropertyNotSupported";
            }
            else if (e.getCause() instanceof SecurityException) {
                String permission = getPermissionFromError(e);
                resMsg = "Permission not granted: " + permission;
            }
            else if (e.getCause() instanceof CallSequenceInvalid) {
                resMsg = "CallSequenceInvalid";
            }
            else if (e.getCause() instanceof InvalidID) {
                resMsg = "InvalidID";
            }
            else if (e.getCause() instanceof NoCallActive) {
                resMsg = "NoCallActive";
            }
            else if (e.getCause() instanceof PersistFileException) {
                resMsg = parsePersistFileException((PersistFileException) e.getCause());
            }
            else if (e.getCause() instanceof TimeoutException) {
                resMsg = "TimeoutException";
            }
            else {
                resMsg = "InvocationTargetException. Cause: " + e.getCause()
                        + " Message: " + e.getMessage();
            }

            return resMsg;
        }

        Class<?> returnTypeCls = method.getReturnType();

        if (result == null) {
            if (returnTypeCls.equals(Void.TYPE)) {
                resMsg = "void";
            } else {
                resMsg = "null";
            }
        } else {
            // if a resulting object cannot be printed (it cannot be represented as
            // a human-readable string), then use a parsing function if it is provided
            if (returnTypeCls.isPrimitive()) {
                resMsg = result.toString();
            } else if (String.class.isAssignableFrom(returnTypeCls)) {
                resMsg = (String) result;
            } else {
                if (parsingFoo != null) {
                    resMsg = parsingFoo.parseObject(result);
                } else {
                    resMsg = method.getName() +
                            " has been invoked successfully, but the resulting object cannnot be parsed";
                }
            }
        }

        return resMsg;
    }

    private static String getPermissionFromError(InvocationTargetException e) {
        String strToSearch = "does not have ";
        String message = e.getCause().getMessage();
        String permission = "Undefined exception";
        if (message != null) {
            permission = message.substring(message.indexOf(strToSearch) + strToSearch.length());
            permission = permission.substring(0, permission.length() - 1);
        }
        else {
            permission = e.getCause().toString();
        }
        return permission;
    }

    private static String parsePersistFileException(PersistFileException e) {
        StringBuilder res = new StringBuilder();
        HashMap<String, Integer> fileListStatuses = e.getFilelist();

        for (Map.Entry<String, Integer> entry : fileListStatuses.entrySet()) {
            res.append(entry.getKey())
                .append(":")
                .append(entry.getValue())
                .append(";");
        }

        return res.toString();
    }
}
