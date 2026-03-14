/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static android.content.Context.NETWORK_POLICY_SERVICE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkPolicyHelper.REPLACE_POLICIES;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NetworkPolicyHelper.SET_DEFAULT_POLICY;

import android.content.Context;
import android.net.INetworkPolicyManager;
import android.net.INetworkPolicyManagerExt;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyManagerCallback;
import android.net.NetworkPolicyRule;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import java.util.List;

/** Class helper for used for NetworkPolicyManagerExt. */
public class NetworkPolicyHelper {

    private INetworkPolicyManagerExt mNetworkPolicyManagerExt;

    private static final Logger mLogger =
            new Logger(NetworkPolicyHelper.class.getSimpleName(), Constants.PumlTags.TAG_SERVICE);
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();

    public NetworkPolicyHelper(Context context) {
        INetworkPolicyManager networkPolicyManager =
                INetworkPolicyManager.Stub.asInterface(
                        (IBinder) context.getSystemService(NETWORK_POLICY_SERVICE));
        if (networkPolicyManager != null) {
            NetworkPolicyManagerCallback callback =
                    new NetworkPolicyManagerCallback.Stub() {
                        @Override
                        public void onConnect(INetworkPolicyManagerExt iNetworkPolicyManagerExt) {
                            mNetworkPolicyManagerExt = iNetworkPolicyManagerExt;
                        }
                    };
            try {
                networkPolicyManager.getNetworkPolicyManagerExt(callback);
            } catch (RemoteException e) {
                mLogger.e("NetworkPolicyHelper RemoteException", e);
            }
        } else {
            mLogger.e("NetworkPolicyManager is null");
        }
    }

    public int setDefaultPolicy(
            int type, NetworkCapabilities capabilities, boolean isBlockedByDefault) {
        int result = ResultCode.RC_ERROR.getCode();
        mLogger.d(
                "setDefaultPolicy(" + type + ", " + capabilities + ", " + isBlockedByDefault + ")");
        mLogWrapper
                .d(SET_DEFAULT_POLICY)
                .add(type)
                .add(capabilities)
                .add(isBlockedByDefault)
                .write();
        if (mNetworkPolicyManagerExt != null) {
            try {
                if (mNetworkPolicyManagerExt.setDefaultPolicy(
                                type, capabilities, isBlockedByDefault)
                        == 0) {
                    result = ResultCode.RC_OK.getCode();
                }
            } catch (RemoteException e) {
                mLogger.e("setDefaultPolicy RemoteException");
                mLogWrapper.e(SET_DEFAULT_POLICY, "RemoteException").write();
            }
        } else {
            mLogger.e("setDefaultPolicy NetworkPolicyManagerExt is null");
            mLogWrapper.e(SET_DEFAULT_POLICY, "NetworkPolicyManagerExt is null").write();
        }
        mLogger.d("<- setDefaultPolicy return:" + ResultCode.getStringRepresentationFor(result));
        mLogWrapper
                .d(SET_DEFAULT_POLICY, "return=" + ResultCode.getStringRepresentationFor(result))
                .write();
        return result;
    }

    public int replacePolicies(
            int type, NetworkCapabilities capabilities, List<NetworkPolicyRule> rules) {
        int result = ResultCode.RC_ERROR.getCode();
        mLogger.d("replacePolicies(" + type + ", " + capabilities + ", " + rules + ")");
        mLogWrapper
                .d(REPLACE_POLICIES)
                .add(type)
                .add(capabilities)
                .add("number of rules=" + rules.size(), true)
                .write();
        for (NetworkPolicyRule rule : rules) {
            mLogWrapper.d(REPLACE_POLICIES, rule.toString()).write();
        }
        if (mNetworkPolicyManagerExt != null) {
            try {
                if (mNetworkPolicyManagerExt.replacePolicies(type, capabilities, rules) == 0) {
                    result = ResultCode.RC_OK.getCode();
                }
            } catch (RemoteException e) {
                mLogger.e("replacePolicies RemoteException");
                mLogWrapper.e(REPLACE_POLICIES, "RemoteException").write();
            }
        } else {
            mLogger.e("replacePolicies NetworkPolicyManagerExt is null");
            mLogWrapper.e(REPLACE_POLICIES, "NetworkPolicyManagerExt is null").write();
        }
        mLogger.d("<- replacePolicies return:" + ResultCode.getStringRepresentationFor(result));
        mLogWrapper
                .d(REPLACE_POLICIES, "return=" + ResultCode.getStringRepresentationFor(result))
                .write();
        return result;
    }
}
