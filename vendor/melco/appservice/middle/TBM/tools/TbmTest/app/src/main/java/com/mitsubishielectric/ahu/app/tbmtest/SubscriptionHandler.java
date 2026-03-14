package com.mitsubishielectric.ahu.app.tbmtest;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaDeviceListChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.ISosCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;

import java.util.Arrays;

public class SubscriptionHandler implements View.OnClickListener {
    private static final String TAG = "TBM.TbmTester";
    Button mSubscribeButton;
    Button mUnsubscribeButton;
    ITbmService mTbmService;

    IFcaCallStateChange callStatusListener = new IFcaCallStateChange.Stub() {
        @Override
        public void onCallStateChanged(ECallType callType, ECallStatus status) {
            Log.i(TAG, "Call type changed to: " + callType + ", call status changed to: " + status);
        }
    };

    IErrorCallBack errorStatusListener = new IErrorCallBack.Stub() {
        @Override
        public void onBubFailStsChanged(EBUBFailStatus ebubFailStatus) {
            Log.i(TAG, "BUB fail status changed to: " + ebubFailStatus);
        }

        @Override
        public void onGpsFailStsChanged(EFailStatus eFailStatus) {
            Log.i(TAG, "Gps fail status changed to: " + eFailStatus);
        }

        @Override
        public void onEcallFailStsChanged(EFailStatus eFailStatus) {
            Log.i(TAG, "Sos fail status changed to: " + eFailStatus);
        }

        @Override
        public void onWifiFailStsChanged(EFailStatus eFailStatus) {
            Log.i(TAG, "WiFi fail status changed to: " + eFailStatus);
        }

        @Override
        public void onSystemFailStsChanged(EFailStatus eFailStatus) {
            Log.i(TAG, "System fail status changed to: " + eFailStatus);
        }
    };

    IFcaSignalStatusChange signalStatusListener = new IFcaSignalStatusChange.Stub() {
        @Override
        public void onLTEStatusChanged(ELTEStatus elteStatus) {
            Log.i(TAG, "LTE status status changed to: " + elteStatus);
        }

        @Override
        public void onSigStatChanged(ESignalStrength eSignalStrength) {
            Log.i(TAG, "Signal strength changed to: " + eSignalStrength);
        }
    };

    IFcaSubscriptionChange subscriptionStatusListener = new IFcaSubscriptionChange.Stub() {
        @Override
        public void onCallProvisioningChanged(boolean status) {
            Log.i(TAG, "Provisioning status changed to: " + status);
        }
    };

    IFcaWiFiStateChange wiFiStateListener = new IFcaWiFiStateChange.Stub() {
        @Override
        public void onWiFiSSIDChanged(String s) {
            Log.i(TAG, "WiFi SSID changed to: " + s);
        }

        @Override
        public void onWiFiPasswordChanged(String s) {
            Log.i(TAG, "WiFi password changed to: " + s);
        }

        @Override
        public void onWiFiStsChanged(EWifiStatus eWifiStatus) {
            Log.i(TAG, "WiFi status changed to: " + eWifiStatus.toString());
        }
    };

    IFcaDeviceListChange deviceListListener = new IFcaDeviceListChange.Stub() {
        @Override
        public void onDeviceListChanged(String[] strings) {
            Log.i(TAG, "List of connected devices changed to: " + Arrays.toString(strings));
        }
    };

    ISosCallStateChange mSosCallStateChange = new ISosCallStateChange.Stub() {
        @Override
        public void onSosCallStatusChanged(SOSCallType sosCallType, SOSCallStatus sosCallStatus) {
            Log.i(TAG, "SOSCallType changed to: "
                    + sosCallType
                    + ", SOSCallStatus changed to: "
                    + sosCallStatus);
        }
    };

    SubscriptionHandler(Activity activity, ITbmService tbm) {
        mSubscribeButton = activity.findViewById(R.id.button_subcr);
        mUnsubscribeButton = activity.findViewById(R.id.button_unsubscr);
        mTbmService = tbm;

        mSubscribeButton.setOnClickListener(this);
        mUnsubscribeButton.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.button_subcr) {
            subscribeAll();
        } else if (view.getId() == R.id.button_unsubscr) {
            unsubscribeAll();
        }
    }

    private void subscribeAll() {
        try {
            mTbmService.registerSubscriptionChange(subscriptionStatusListener);
            mTbmService.registerCallChange(callStatusListener);
            mTbmService.registerErrorChange(errorStatusListener);
            mTbmService.registerSignalStatusChange(signalStatusListener);
            mTbmService.registerWiFiStateChange(wiFiStateListener);
            mTbmService.registerDeviceListChange(deviceListListener);
            mTbmService.registerSOSCallChange(mSosCallStateChange);
        } catch (RemoteException e) {
            Log.w(TAG, "Remote exception: " + e.toString());
        }
    }

    private void unsubscribeAll() {
        try {
            mTbmService.unregisterSubscriptionChange(subscriptionStatusListener);
            mTbmService.unregisterCallChange(callStatusListener);
            mTbmService.unregisterErrorChange(errorStatusListener);
            mTbmService.unregisterSignalStatusChange(signalStatusListener);
            mTbmService.unregisterWiFiStateChange(wiFiStateListener);
            mTbmService.unregisterDeviceListChange(deviceListListener);
            mTbmService.unregisterSOSCallChange(mSosCallStateChange);
            Log.i(TAG, "Unsubscribed from TBM");
        } catch (RemoteException e) {
            Log.w(TAG, "Remote exception: " + e.toString());
        }
    }
}
