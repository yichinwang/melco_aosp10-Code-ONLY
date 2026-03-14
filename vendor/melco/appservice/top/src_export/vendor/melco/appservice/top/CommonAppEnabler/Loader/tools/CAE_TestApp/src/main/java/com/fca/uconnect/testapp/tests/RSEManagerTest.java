/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import android.view.MotionEvent;

import com.fca.uconnect.managers.IRSEManager;

import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class RSEManagerTest extends ManagerTest {

    private static final class RSEManagerCallback extends FcaCallback
            implements IRSEManager.FcaCabinAudioStatusChange,
            IRSEManager.FcaFPDMAudioStatusChange,
            IRSEManager.FcaFPDListenInChange,
            IRSEManager.FcaRSESettingsChange,
            IRSEManager.FcaRearSeatNavigationStatusChange {

        @Override
        public void onCabinAudioStatusChanged(final int audioStatus) {
            printCallbackResult(
                "RSEManager:FcaCabinAudioStatusChange:onCabinAudioStatusChanged. audioStatus = "
                + audioStatus);
        }

        @Override
        public void onFPDMAudioStatusChanged(final int audioStatus) {
            printCallbackResult(
                "RSEManager:FcaFPDMAudioStatusChange:onFPDMAudioStatusChanged. audioStatus = "
                + audioStatus);
        }

        @Override
        public void onFPDListenInChanged(final boolean activated) {
            printCallbackResult(
                "RSEManager:FcaFPDListenInChange:onFPDListenInChanged. activated = "
                + activated);
        }

        @Override
        public void onVideoReadbackButtonChanged(final boolean videoReadbackOn) {
            printCallbackResult(
                "RSEManager:FcaRSESettingsChange:onVideoReadbackButtonChanged. videoReadbackOn = "
                + videoReadbackOn);
        }

        @Override
        public void onRearSeatNavigationChanged(final boolean rearSeatNavigationOn) {
            printCallbackResult(
                "RSEManager:FcaRSESettingsChange:onRearSeatNavigationChanged. rearSeatNavigationOn = "
                + rearSeatNavigationOn);
        }

        @Override
        public void onPassengerScreenUconnectTheaterChanged(
                final boolean passengerScreenUconnectTheaterOn) {
            printCallbackResult(
                "RSEManager:FcaRSESettingsChange:onPassengerScreenUconnectTheaterChanged. passengerScreenUconnectTheaterOn = "
                + passengerScreenUconnectTheaterOn);
        }

        @Override
        public void onRearSeatNavigationStatusChanged(final int rearSeatNavStatus) {
           printCallbackResult(
                "RSEManager:FcaRearSeatNavigationStatusChange:onRearSeatNavigationStatusChanged. rearSeatNavStatus = "
                + rearSeatNavStatus);
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static RSEManagerCallback sCallback = new RSEManagerCallback();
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
                    case "int":
                        if (isDefArgsRequested)
                            arguments.add(i, 0);
                        else
                            arguments.add(i, Integer.valueOf(jsonArguments.getInt(i)));
                        break;
                    case "String":
                        if (isDefArgsRequested)
                            arguments.add(i, "Dummy string");
                        else
                            arguments.add(i, jsonArguments.getString(i));
                        break;
                    case "FcaCabinAudioStatusChange":
                    case "FcaFPDMAudioStatusChange":
                    case "FcaFPDListenInChange":
                    case "FcaRSESettingsChange":
                    case "FcaRearSeatNavigationStatusChange":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
                        break;
                    case "MotionEvent":
                        arguments.add(i, MotionEvent.obtain(0, 0, 0, 0, 0, 0));
                        break;
                    default:
                        mErrorMsg = "ManagerTest does not support arguments with " +
                                paramsTypes[i].getSimpleName() + " type.";
                        break stopParsing;
                }
            }
        }
        catch (NumberFormatException | JSONException e) {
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
