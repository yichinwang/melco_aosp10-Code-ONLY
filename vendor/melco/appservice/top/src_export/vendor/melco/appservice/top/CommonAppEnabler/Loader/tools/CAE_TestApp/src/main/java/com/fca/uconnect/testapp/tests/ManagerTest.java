/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;

import java.lang.reflect.Method;

/*
    Inheritors of this class are responsible for parsing user defined arguments that
    are stored inside JSONArray and provide real objects that can be used
    for invocations. Also, they are supposed to provide default objects-arguments if it is requested.
 */

public abstract class ManagerTest {

    protected String mErrorMsg;

    protected String mInfoMsg;

    /*
    Provides default objects-arguments for the passed method.
    */
    public Object[] getDefArgumentsByMethod(Method method) {
        return parseArguments(method, null, true);
    }

    /*
    Parses JSONObjects that represent user-defined arguments, create and return real objects
    that will be used as objects-arguments for invocation.
    If some errors occur while processing user-defined arguments (for example, if a real object
    cannot be created from the provided string representation), store error message inside internal
    field and return null. In this case, "null", as a return value, indicates that some errors
    have occured and error message can be retrieved by using special interface (see below).
    */
    public Object[] getArgumentsByMethod(Method method, JSONArray jsonArguments) {

        if (method.getParameterCount() != jsonArguments.length()) {
            mErrorMsg = "Expected number of arguments is " + method.getParameterCount() +
                    ", but provided " + jsonArguments.length();
            return null;
        }

        return parseArguments(method, jsonArguments, false);
    }

    /*
    Provides a function for parsing a resulting object of the specified method.
    If no special parsing function is defined, it is allowed to return null.
    */
    public IResultObjectParsingFunction getParsingFunctionByMethod(Method method) {
        return null;
    }

    /*
    Having indicated that some errors have occured by returning the "null" value from
    getArgumentsByMethod() API, error message can be retrieved by a client (MainService)
    with this method.
    */
    public String getErrorMessage() {
        return mErrorMsg;
    }

    /**
     * Returns an informational message that may be used by a client to indicate
     * the details of the successful request processing.
     * For example, MainService class prints this info after a successful execution
     * of an internal manager test method.
     * @return A string containing informational message from the test implementation.
     */
    public String getInfoMessage() {
        return mInfoMsg;
    }

    /*
    This method can be used by a client (MainService) in order to retrieve FcaCallback
    that is registered by a ManagerTest. Having retrieved an object of a FcaCallback,
    a client (MainService) must set rpcRequestId and Context in order to have a callback's data
    printed properly once event is triggered.

    "null" object might be returned if there is no FcaCallback registered by a ManagerTest
    DURING THE CURRENT INVOCATION REQUEST.
    */
    public FcaCallback getFcaCallback() {
        return null;
    }

    /** Returns true if the requested method is internal and has been sucseffully processed.
     */
    public boolean invokeInternalMethodIfRequested(String internalMethodName,
            JSONArray jsonArguments) {
        return false;
    }

    protected abstract Object[] parseArguments(Method method,
            JSONArray jsonArguments, boolean isDefArgsRequested);
}
