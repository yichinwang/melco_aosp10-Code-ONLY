/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.tcclient;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import java.util.Base64;

import com.fca.uconnect.global.GlobalUconnectControl;
import com.fca.uconnect.global.GlobalUconnectExtFOTA;
import com.jdmconsulting.tcclient.ITCClient;
import com.jdmconsulting.tcclient.ITCApplication;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.WifiUpdateService;

import com.google.protobuf.InvalidProtocolBufferException;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.redbend.app.Event;
import com.redbend.app.EventVar;

import java.util.List;

public class TCClientManager {

    private static String TC_APP_ACTION = "com.jdmconsulting.tcclient.AIDL";
    private static String TC_APP_PACKAGE = "com.fca.uconnect.tc";
    private static String EXPECTED_MESSAGE_TYPE = "FIRMWAREUPDATENOTIFICATION";
    private ITCClient mService;
    private Context mContext;
    private OuterFacade mFacade;

    private final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Service connected");
            mService =  ITCClient.Stub.asInterface(service);
            registerCallback();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Service disconnected");
        }
    };

    public TCClientManager(Context context, OuterFacade facade) {
        init(context);
        mContext = context;
        mFacade = facade;
    }


    private void init(Context context) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "init");
        Intent intent = new Intent(TC_APP_ACTION);
        intent.setPackage(TC_APP_PACKAGE);
        context.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
    }

    private void registerCallback() {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "registerCallback");
        try {
            mService.registerCallback(mContext.getPackageName(), new TCApplicationCallback());
        } catch (RemoteException e) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Failed to register callback: " + e.toString());
        }

        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "registerCallbackExt");
        try {
            mService.registerCallbackExt(mContext.getPackageName(), new TCApplicationCallbackExt(), new String[]{"fcasdp/{clientid}/FOTA"}, WifiUpdateService.class.getName());
        } catch (RemoteException e) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Failed to register callbackExt: " + e.toString());
        }
    }

    class TCApplicationCallback extends ITCApplication.Stub {

        @Override
        public void callback(String topic, String messageType, byte[] message) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "callback: topic: " + topic
                    + " messageType: " + messageType + " message: " + message);
            if (EXPECTED_MESSAGE_TYPE.equals(messageType)) {
                parseResponse(message);
            } else {
                OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Ignore callback, messageType not equals to expected value");
            }
        }
    }

    class TCApplicationCallbackExt extends ITCApplication.Stub {

        @Override
        public void callback(String topic, String messageType, byte[] message) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "callbackExt: topic: " + topic
                    + " messageType: " + messageType + " message: " + message);
            if (EXPECTED_MESSAGE_TYPE.equals(messageType)) {
                parseResponse(message);
            } else {
                OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Ignore callback, messageType not equals to expected value");
            }
        }
    }

    private void parseResponse(byte[] message) {
        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "message.length: " + message.length);
        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "message: " + Base64.getEncoder().encodeToString(message));

        try {
            List<GlobalUconnectControl.UconnectAny> list = GlobalUconnectControl.UconnectMessage.parseFrom(message).getMessagesList();

            for (GlobalUconnectControl.UconnectAny item: list) {
                List<GlobalUconnectExtFOTA.FirmwareUpdateNotification.FirmwareDescriptor>  descriptors =
                        item.getFirmwareUpdateNotification().getFirmwareDescriptorList();
                if (descriptors.isEmpty()) {
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "descriptors list is empty");
                } else {
                    OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "try to get description...");
                    for (GlobalUconnectExtFOTA.FirmwareUpdateNotification.FirmwareDescriptor descriptor : descriptors) {
                        OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "description: " + descriptor.getDescription());
                        mFacade.getSmmAdapter().sendEventToSmm(createNetNiaEvent(descriptor.getDescription()));
                    }
                }
            }
        } catch (InvalidProtocolBufferException e) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.TCClientManager, "Failed to parse data: " + e.toString());
        }
    }

    private Event createNetNiaEvent(String description) {
        Event event = new Event("D2B_NET_NIA")
                .addVar(new EventVar("DMA_VAR_NIA_MSG", description));

        return event;
    }
}
