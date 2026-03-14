/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.managers.IUserComfortManager;
import com.fca.uconnect.managers.IUserComfortManager.FCAIUserComfortCallback;
import com.fca.uconnect.managers.IUserComfortManager.BolsterBackStatus;
import com.fca.uconnect.managers.IUserComfortManager.BolsterThighStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControlStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarInOutStatus;
import com.fca.uconnect.managers.IUserComfortManager.LumbarUpDownStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;
import com.fca.uconnect.managers.IUserComfortManager.MassageIntensity;
import com.fca.uconnect.managers.IUserComfortManager.MassageType;

import com.fca.uconnect.testapp.IResultObjectParsingFunction;
import com.fca.uconnect.testapp.FcaCallback;
import com.fca.uconnect.testapp.ResponsePrinter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class UserComfortManagerTest extends ManagerTest {

    private static final class UserComfortManagerCallback extends FcaCallback
            implements IUserComfortManager.FCAIUserComfortCallback {

        public void onLumbarInOutRequestChange(boolean isDriver,
                LumbarInOutStatus lumbarInOutStatus) { }

        public void onLumbarUpDownRequestChange(boolean isDriver,
                LumbarUpDownStatus lumbarUpDownStatus) { }

        public void onBolsterBackRequestChange(boolean isDriver,
                BolsterBackStatus bolsterBackStatus) { }

        public void onBolsterThighRequestChange(boolean isDriver,
                BolsterThighStatus bolsterThighStatus) { }

        public void onMassageRequestChange(boolean isDriver,
                MassageControlStatus massageControlStatus, MassageType massageType,
                MassageIntensity massageIntensity, MassageControl massageControl) { }
    }


    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static UserComfortManagerCallback sCallback = new UserComfortManagerCallback();
    private boolean isFcaCallbackInteractedWith = false;

    @Override
    public FcaCallback getFcaCallback() {
        if (!isFcaCallbackInteractedWith) {
            return null;
        } else {
            return sCallback;
        }
    }

    // "null" is allowed to be passed as a value of the "jsonArguments" parameter
    // only if a value of the "isDefArgsRequested" parameter is "true".
    protected Object[] parseArguments(Method method, JSONArray jsonArguments,
            boolean isDefArgsRequested) {
        Class<?>[] paramsTypes = method.getParameterTypes();
        ArrayList<Object> arguments = new ArrayList<>();
        int i = 0;

        isFcaCallbackInteractedWith = false;
        try {
            stopParsing:
            for (i = 0; i < method.getParameterCount(); ++i) {
                switch (paramsTypes[i].getSimpleName()) {
                    case "FCAIUserComfortCallback":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "boolean":
                        if (isDefArgsRequested)
                            arguments.add(i, false);
                        else
                            arguments.add(i, jsonArguments.getBoolean(i));
                        break;
                    default:
                        mErrorMsg = "ManagerTest does not support arguments with " +
                                paramsTypes[i].getSimpleName() + " type.";
                        break stopParsing;
                }
            }
        } catch (NumberFormatException | JSONException e) {
            mErrorMsg = "The " + i + " parameter cannot be parsed. Expected type is " +
                    paramsTypes[i].getSimpleName() +
                    " Exception message: " + e.getMessage();
        }

        if (arguments.size() != method.getParameterCount()) {
            // some arguments have not been parsed and input is considered invalid
            return null;
        } else {
            return arguments.toArray();
        }
    }
}
