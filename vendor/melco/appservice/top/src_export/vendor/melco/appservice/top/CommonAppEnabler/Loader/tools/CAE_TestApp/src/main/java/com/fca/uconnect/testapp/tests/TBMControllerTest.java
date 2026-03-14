/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnect.testapp.tests;

import com.fca.uconnect.managers.ITBMController;

import com.fca.uconnect.testapp.ResponsePrinter;
import com.fca.uconnect.testapp.FcaCallback;

import org.json.JSONArray;
import org.json.JSONException;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class TBMControllerTest extends ManagerTest {

    private static final class TBMControllerCallback extends FcaCallback
            implements ITBMController.FcaWiFiStateChange,
            ITBMController.FcaResetCallBack,
            ITBMController.FcaPrivacyModeChange,
            ITBMController.FcaCallStateChange,
            ITBMController.FcaDeviceListChange,
            ITBMController.FcaSubscriptionChange,
            ITBMController.FcaSignalStatusChange,
            ITBMController.ErrorCallBack {

        @Override
        public void onWiFiSSIDChanged(String ssid) {
            printCallbackResult(
                    "TBMController:FcaWiFiStateChange:onWiFiSSIDChanged. ssid = " + ssid);
        }

        @Override
        public void onWiFiPasswordChanged(String password) {
            printCallbackResult(
                    "TBMController:FcaWiFiStateChange:onWiFiPasswordChanged. password = "
                    + password);
        }

        @Override
        public void onWiFiStsChanged(int wifiSts) {
            printCallbackResult(
                    "TBMController:FcaWiFiStateChange:onWiFiStsChanged. wifiSts = " + wifiSts);
        }

        @Override
        public void onResetAckReceived(final int Reset_Type) {
            printCallbackResult(
                    "TBMController:FcaResetCallBack:onResetAckReceived. Reset_Type = "
                    + Reset_Type);
        }

        @Override
        public void onResetFail(final int Reset_Type) {
            printCallbackResult(
                    "TBMController:FcaResetCallBack:onResetFail. Reset_Type = " + Reset_Type);
        }

        @Override
        public void onPrivacyModeChanged(boolean privacyMode) {
            printCallbackResult(
                    "TBMController:FcaPrivacyModeChange:onPrivacyModeChanged. privacyMode = "
                    + privacyMode);
        }

        @Override
        public void onCallStateChanged(int callType, int callState) {
            printCallbackResult(
                    "TBMController:FcaCallStateChange:onCallStateChanged. callType = " +
                    callType + "callState = " + callState);
        }

        @Override
        public void onDeviceListChanged(final String[] deviceList) {
            printCallbackResult(
                    "TBMController:FcaDeviceListChange:onDeviceListChanged. deviceList = " + deviceList);
        }

        @Override
        public void onConciergeChanged(boolean conciergeEnabled) {
            printCallbackResult(
                    "TBMController:FcaSubscriptionChange:onConciergeChanged. conciergeEnabled = "
                    + conciergeEnabled);
        }

        @Override
        public void onCallProvisioningChanged(boolean provisioningEnabled) {
            printCallbackResult(
                    "TBMController:FcaSubscriptionChange:onCallProvisioningChanged. provisioningEnabled = " + provisioningEnabled);
        }

        @Override
        public void onLTEStsChanged(int lteSts) {
            printCallbackResult(
                    "TBMController:FcaSignalStatusChange:onLTEStsChanged. lteSts = " + lteSts);
        }

        @Override
        public void onSigStatChanged(int sigStat) {
            printCallbackResult(
                    "TBMController:FcaSignalStatusChange:onSigStatChanged. sigStat = " + sigStat);
        }

        @Override
        public void onWiFiFailStsChanged(boolean wifiFailSts) {
            printCallbackResult(
                    "TBMController:ErrorCallBack:onWiFiFailStsChanged. wifiFailSts = "
                    + wifiFailSts);
        }

        @Override
        public void onBUBFailStsChanged(int bubFailSts) {
            printCallbackResult(
                    "TBMController:ErrorCallBack:onBUBFailStsChanged. bubFailSts = " + bubFailSts);
        }

        @Override
        public void onGPSFailStsChanged(boolean gpsFailSts) {
            printCallbackResult(
                    "TBMController:ErrorCallBack:onGPSFailStsChanged. gpsFailSts = " + gpsFailSts);
        }

        @Override
        public void onEcallFailStsChanged(boolean sosFailSts) {
            printCallbackResult(
                    "TBMController:ErrorCallBack:onEcallFailStsChanged. sosFailSts = " + sosFailSts);
        }

        @Override
        public void onSystemFailStsChanged(boolean systemFailSts) {
            printCallbackResult(
                    "TBMController:ErrorCallBack:onSystemFailStsChanged. systemFailSts = "
                    + systemFailSts);
        }
    }

    // this field must be static in order to ensure that the same entity of this callback
    // will be passed to unregister API later
    private static TBMControllerCallback sCallback = new TBMControllerCallback();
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
                    case "boolean":
                        if (isDefArgsRequested)
                            arguments.add(i, false);
                        else
                            arguments.add(i, Boolean.valueOf(jsonArguments.getBoolean(i)));
                        break;
                    case "FcaWiFiStateChange":
                    case "FcaResetCallBack":
                    case "FcaPrivacyModeChange":
                    case "FcaCallStateChange":
                    case "FcaDeviceListChange":
                    case "FcaSubscriptionChange":
                    case "FcaSignalStatusChange":
                    case "ErrorCallBack":
                        arguments.add(i, sCallback);
                        isFcaCallbackInteractedWith = true;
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
