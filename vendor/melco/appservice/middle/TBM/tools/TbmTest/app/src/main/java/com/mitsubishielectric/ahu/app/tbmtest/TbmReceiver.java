package com.mitsubishielectric.ahu.app.tbmtest;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkAgent;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.tbm.ITbmService;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

public class TbmReceiver extends BroadcastReceiver {

    private static final String TAG = "TBM.TbmTester";
    private static final String WIFI_CONNECTED_DEVICE_REQUEST = "getWifiConnectedDeviceList";
    private static final String NETWORK_ON = "on";
    private static final String NETWORK_OFF = "off";
    private static final String NETWORK_INFO = "info";
    private static final int DEFAULT_NET_SCORE = 50;
    private static final int DEFAULT_NET_TYPE = 9;
    private static final int DEFAULT_NET_SUBTYPE = 0;
    private final Context mContext;
    private final ConnectivityManager mConnectivity;
    private boolean mIsNetworkOn;
    private ITbmService mTbmService;
    private String mMethod;
    private String mStringParam;
    private String mBoolParam;
    private String mNetworkStatus;
    private int mEnumIndex;
    private ExtNetworkAgent mNetworkAgent;

    private final ConnectivityManager.NetworkCallback mCallback = new ConnectivityManager.NetworkCallback() {
        @Override
        public void onAvailable(Network network) {
            NetworkInfo info = mConnectivity.getNetworkInfo(network);
            Log.d(TAG, "NetworkRequest is satisfied for " + info.toString());
        }
    };

    public TbmReceiver(Context context) {
        mContext = context;
        mConnectivity =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public void setTbmService(ITbmService tbmService) {
        mTbmService = tbmService;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.i(TAG, "Received intent");
        if (MainActivity.API_INTENT_ACTION.equals(intent.getAction())) {
            handleApiRequest(intent);
        } else if (MainActivity.TBM_NETWORK_ACTION.equals(intent.getAction())) {
            handleTbmNetworkRequest(intent);
        } else {
            Log.e(TAG, "Error: Unknown intent received");
        }
    }

    private void handleApiRequest(Intent intent) {
        mMethod = intent.getStringExtra("method");
        mStringParam = intent.getStringExtra("string_param");
        mBoolParam = intent.getStringExtra("boolean_param");
        mEnumIndex = intent.getIntExtra("param", -1);

        Log.i(TAG, "method is: " + mMethod);
        if (mEnumIndex != -1) {
            Log.i(TAG, "param is: " + mEnumIndex);
        }
        if (mStringParam != null) {
            Log.i(TAG, "string param is: " + mStringParam);
        }
        if (mBoolParam != null) {
            Log.i(TAG, "boolean param is: " + mBoolParam);
        }

        try {
            final Method m = findRequestedMethod();

            if (m == null) {
                Log.i(TAG, "No such method: '" + mMethod + "'");
                return;
            }

            Object result = executeRequestedMethod(m);
            String resultRepresentation = null;
            if (result != null) {
                resultRepresentation = isWifiConnectedDeviceRequest(m.getName())
                        ? Arrays.toString((String[]) result)
                        : result.toString();
            }

            Log.d(TAG, mMethod + " returned '" + resultRepresentation + "'");

        } catch (Exception e) {
            Log.e(TAG, "Caught an exception in receiver: " + e.toString());
            e.printStackTrace();
        }
    }

    private void handleTbmNetworkRequest(Intent intent) {
        mNetworkStatus = intent.getStringExtra("status");
        Log.d(TAG, "Received request for TBM Network: " + mNetworkStatus);
        if (NETWORK_ON.equalsIgnoreCase(mNetworkStatus)) {
            turnTbmNetworkOn();
        } else if (NETWORK_OFF.equalsIgnoreCase(mNetworkStatus)) {
            turnTbmNetworkOff();
        } else if (NETWORK_INFO.equalsIgnoreCase(mNetworkStatus)) {
            obtainTbmNetworkInfo();
        } else {
            Log.e(TAG, "Error: Wrong Network status passed (on/off/info is expected)");
        }
    }

    private void turnTbmNetworkOn() {
        if (!mIsNetworkOn) {
            int capabilityTcu = 61;
            @SuppressLint("WrongConstant")
            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .addCapability(capabilityTcu)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_FOTA)
                    .build();
            mConnectivity.requestNetwork(request, mCallback);
            NetworkInfo networkInfo = new NetworkInfo(
                    DEFAULT_NET_TYPE,
                    DEFAULT_NET_SUBTYPE,
                    "ETHERNET",
                    "dummy_tbm_net");
            networkInfo.setIsAvailable(true);
            NetworkCapabilities caps = new NetworkCapabilities();
            caps.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            caps.addCapability(NetworkCapabilities.NET_CAPABILITY_FOTA); // Additional capability
            caps.addCapability(capabilityTcu);
            LinkProperties props = new LinkProperties();
            mNetworkAgent = new ExtNetworkAgent(mContext, networkInfo, caps, props);
            mIsNetworkOn = true;
        } else {
            Log.w(TAG, "TBM Network already created");
        }
    }

    private void turnTbmNetworkOff() {
        if (mIsNetworkOn) {
            if (mNetworkAgent != null) {
                mConnectivity.unregisterNetworkCallback(mCallback);
                NetworkInfo networkInfo = mNetworkAgent.getNetworkInfo();
                networkInfo.setDetailedState(NetworkInfo.DetailedState.DISCONNECTED, "", "");
                mNetworkAgent.sendNetworkInfo(networkInfo);
                mNetworkAgent = null;
                mIsNetworkOn = false;
            }
        } else {
            Log.w(TAG, "TBM Network already disabled");
        }
    }

    private void obtainTbmNetworkInfo() {
        boolean result = false;
        Network tbmNetwork = null;
        Network[] networks = mConnectivity.getAllNetworks();
        for (Network network : networks) {
            NetworkCapabilities caps = mConnectivity.getNetworkCapabilities(network);
            if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_TCU)
                    && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_FOTA)) {
                tbmNetwork = network;
                break;
            }
        }
        NetworkInfo networkInfo = mConnectivity.getNetworkInfo(tbmNetwork);
        if (networkInfo != null) {
            result = networkInfo.isAvailable();
        }
        Log.d(TAG, "Network=" + tbmNetwork + ", state=" + result);
    }

    private Method findRequestedMethod() {
        final Method[] methods = mTbmService.getClass().getDeclaredMethods();

        for (Method method : methods) {
            if (method.getName().equals(mMethod)) {
                return method;
            }
        }
        return null;
    }

    private Object executeRequestedMethod(Method method) {
        final Class<?>[] types = method.getParameterTypes();
        Object result = null;
        switch (types.length) {
            case 1:
                result = callMethodWithOneParam(types);
                break;
            case 0:
                result = callMethodWithoutParams();
                break;
            default:
                Log.i(TAG, "Handling methods with two or more arguments currently not supported!");
        }
        return result;
    }

    private Object callMethodWithoutParams() {
        try {
            final Method tbmServiceMethod = mTbmService.getClass().getDeclaredMethod(mMethod);
            return tbmServiceMethod.invoke(mTbmService);
        }  catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException | NullPointerException e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
            return null;
        }
    }

    private Object callMethodWithOneParam(Class<?>[] types) {
        try {
            if (types[0] == String.class) {
                Method tbmServiceMethod = mTbmService.getClass().getDeclaredMethod(mMethod, String.class);
                return tbmServiceMethod.invoke(mTbmService, mStringParam);
            } else if (types[0].getSimpleName().equals("boolean")) {
                Method tbmServiceMethod = mTbmService.getClass().getDeclaredMethod(mMethod, boolean.class);
                final boolean value = Boolean.valueOf(mBoolParam);
                Log.d(TAG, "Bool param from string is: " + value);
                return tbmServiceMethod.invoke(mTbmService, value);
            }
            else {
                final Method tbmServiceMethod = mTbmService.getClass().getDeclaredMethod(mMethod, types);
                final Object[] objects = types[0].getEnumConstants();
                return tbmServiceMethod.invoke(mTbmService, objects[mEnumIndex]);
            }
        }  catch (NoSuchMethodException | InvocationTargetException | IllegalAccessException | NullPointerException e) {
            Log.w(TAG, e.toString());
            e.printStackTrace();
            return null;
        }
    }

    private boolean isWifiConnectedDeviceRequest(String methodName) {
        return WIFI_CONNECTED_DEVICE_REQUEST.equals(methodName);
    }

    private static class ExtNetworkAgent extends NetworkAgent {

        private final NetworkInfo mNetworkInfo;

        public ExtNetworkAgent(
                Context context,
                NetworkInfo ni,
                NetworkCapabilities nc,
                LinkProperties lp) {
            super(Looper.getMainLooper(), context, TAG, ni, nc, lp, DEFAULT_NET_SCORE);
            mNetworkInfo = ni;
        }

        public NetworkInfo getNetworkInfo() {
            return mNetworkInfo;
        }

        @Override
        protected void unwanted() {
            Log.d(TAG, "NetworkAgent low level connection is lost");
        }
    }
}
