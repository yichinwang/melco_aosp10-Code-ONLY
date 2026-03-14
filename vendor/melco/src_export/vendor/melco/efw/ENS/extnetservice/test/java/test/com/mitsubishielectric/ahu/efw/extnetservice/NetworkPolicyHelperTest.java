package com.mitsubishielectric.ahu.efw.extnetservice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.INetworkPolicyListener;
import android.net.INetworkPolicyManager;
import android.net.INetworkPolicyManagerExt;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicy;
import android.net.NetworkPolicyManagerCallback;
import android.net.NetworkPolicyRule;
import android.net.NetworkPolicyType;
import android.net.NetworkQuotaInfo;
import android.net.NetworkState;
import android.net.NetworkTemplate;
import android.os.IBinder;
import android.os.RemoteException;
import android.telephony.SubscriptionPlan;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class NetworkPolicyHelperTest {

    private NetworkPolicyHelper mNetworkPolicyHelper;
    private INetworkPolicyManager mINetworkPolicyManager;
    private static final int VALID_TYPE = ConnectivityManager.MAX_NETWORK_TYPE;
    private static final int INVALID_TYPE = ConnectivityManager.MAX_NETWORK_TYPE + 1;
    private final NetworkCapabilities mCapabilities = new NetworkCapabilities();

    @Test
    public void testSetDefaultPolicy() {
        Assert.assertEquals(
                "SetDefaultPolicyPass",
                ResultCode.RC_OK.getCode(),
                mNetworkPolicyHelper.setDefaultPolicy(VALID_TYPE, mCapabilities, true));
        Assert.assertEquals(
                "SetDefaultPolicyFail1",
                ResultCode.RC_ERROR.getCode(),
                mNetworkPolicyHelper.setDefaultPolicy(INVALID_TYPE, mCapabilities, true));
    }

    @Test
    public void testReplacePolicies() {
        List<NetworkPolicyRule> netRuleList = new ArrayList<>();
        netRuleList.add(
                new NetworkPolicyRule(
                        NetworkPolicyType.PACKAGE_BELONGS,
                        "com.mitsubishielectric.ahu.efw.extnetservice",
                        true));
        Assert.assertEquals(
                "ReplacePoliciesPass",
                ResultCode.RC_OK.getCode(),
                mNetworkPolicyHelper.replacePolicies(VALID_TYPE, mCapabilities, netRuleList));
        Assert.assertEquals(
                "ReplacePoliciesFail1",
                ResultCode.RC_ERROR.getCode(),
                mNetworkPolicyHelper.replacePolicies(
                        INVALID_TYPE, mCapabilities, new ArrayList<>()));
    }

    @Test
    public void testRemoteException() {
        MockNetworkPolicyManagerExt policyManagerExt = spy(new MockNetworkPolicyManagerExt());
        doAnswer(
                        invocation -> {
                            throw new RemoteException();
                        })
                .when(policyManagerExt)
                .replacePolicies(anyInt(), any(), any());
        doAnswer(
                        invocation -> {
                            throw new RemoteException();
                        })
                .when(policyManagerExt)
                .setDefaultPolicy(anyInt(), any(), anyBoolean());
        INetworkPolicyManager iNetworkPolicyManager =
                spy(new MockNetworkPolicyManager(policyManagerExt));
        Context context = mock(Context.class);
        IBinder iBinder = mock(IBinder.class);
        when(context.getSystemService(anyString())).thenReturn(iBinder);
        when(INetworkPolicyManager.Stub.asInterface(iBinder)).thenReturn(iNetworkPolicyManager);
        NetworkPolicyHelper networkPolicyHelper = new NetworkPolicyHelper(context);
        List<Integer> validTypes =
                Arrays.asList(
                        ConnectivityManager.TYPE_MOBILE,
                        ConnectivityManager.TYPE_ETHERNET,
                        ConnectivityManager.TYPE_VPN);
        for (int networkType : validTypes) {
            Assert.assertEquals(
                    "RemoteExceptionReplacePolicy",
                    ResultCode.RC_ERROR.getCode(),
                    networkPolicyHelper.replacePolicies(
                            networkType, mCapabilities, new ArrayList<>()));
            Assert.assertEquals(
                    "RemoteExceptionSetDefaultPolicyTrue",
                    ResultCode.RC_ERROR.getCode(),
                    networkPolicyHelper.setDefaultPolicy(networkType, mCapabilities, true));
            Assert.assertEquals(
                    "RemoteExceptionSetDefaultPolicyFalse",
                    ResultCode.RC_ERROR.getCode(),
                    networkPolicyHelper.setDefaultPolicy(networkType, mCapabilities, false));
        }
    }

    @Test
    public void testConstructorFailed() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mINetworkPolicyManager)
                .getNetworkPolicyManagerExt(any());
        Context context = mock(Context.class);
        IBinder iBinder = mock(IBinder.class);
        when(context.getSystemService(anyString())).thenReturn(iBinder);
        when(INetworkPolicyManager.Stub.asInterface(iBinder)).thenReturn(mINetworkPolicyManager);
        mNetworkPolicyHelper = new NetworkPolicyHelper(context);
        verify(INetworkPolicyManager.Stub.asInterface(iBinder), times(2))
                .getNetworkPolicyManagerExt(any());
    }

    @Test
    public void testNetworkPolicyManagerExtNull() {
        INetworkPolicyManager iNetworkPolicyManager =
                spy(
                        new MockNetworkPolicyManager() {
                            @Override
                            public void getNetworkPolicyManagerExt(
                                    NetworkPolicyManagerCallback networkPolicyManagerCallback)
                                    throws RemoteException {
                                networkPolicyManagerCallback.onConnect(null);
                            }
                        });
        Context context = mock(Context.class);
        IBinder iBinder = mock(IBinder.class);
        when(context.getSystemService(anyString())).thenReturn(iBinder);
        when(INetworkPolicyManager.Stub.asInterface(iBinder)).thenReturn(iNetworkPolicyManager);
        NetworkPolicyHelper networkPolicyHelper = new NetworkPolicyHelper(context);

        Assert.assertEquals(
                "SetDefaultPolicyFail3",
                ResultCode.RC_ERROR.getCode(),
                networkPolicyHelper.setDefaultPolicy(VALID_TYPE, mCapabilities, true));
        Assert.assertEquals(
                "ReplacePolicyFail3",
                ResultCode.RC_ERROR.getCode(),
                networkPolicyHelper.replacePolicies(VALID_TYPE, mCapabilities, new ArrayList<>()));
    }

    @Before
    public void setUp() throws Exception {
        mINetworkPolicyManager = spy(new MockNetworkPolicyManager());
        Context context = mock(Context.class);
        IBinder iBinder = mock(IBinder.class);
        when(context.getSystemService(anyString())).thenReturn(iBinder);
        when(INetworkPolicyManager.Stub.asInterface(iBinder)).thenReturn(mINetworkPolicyManager);
        mNetworkPolicyHelper = new NetworkPolicyHelper(context);
    }

    private class MockNetworkPolicyManager extends INetworkPolicyManager.Stub {
        private final MockNetworkPolicyManagerExt mNetworkPolicyManagerExt;

        public MockNetworkPolicyManager() {
            this(new MockNetworkPolicyManagerExt());
        }

        public MockNetworkPolicyManager(MockNetworkPolicyManagerExt networkPolicyManagerExt) {
            mNetworkPolicyManagerExt = networkPolicyManagerExt;
        }

        @Override
        public void setUidPolicy(int i, int i1) throws RemoteException {}

        @Override
        public void addUidPolicy(int i, int i1) throws RemoteException {}

        @Override
        public void removeUidPolicy(int i, int i1) throws RemoteException {}

        @Override
        public int getUidPolicy(int i) throws RemoteException {
            return 0;
        }

        @Override
        public int[] getUidsWithPolicy(int i) throws RemoteException {
            return new int[0];
        }

        @Override
        public void registerListener(INetworkPolicyListener iNetworkPolicyListener)
                throws RemoteException {}

        @Override
        public void unregisterListener(INetworkPolicyListener iNetworkPolicyListener)
                throws RemoteException {}

        @Override
        public void setNetworkPolicies(NetworkPolicy[] networkPolicies) throws RemoteException {}

        @Override
        public NetworkPolicy[] getNetworkPolicies(String s) throws RemoteException {
            return new NetworkPolicy[0];
        }

        @Override
        public void snoozeLimit(NetworkTemplate networkTemplate) throws RemoteException {}

        @Override
        public void setRestrictBackground(boolean b) throws RemoteException {}

        @Override
        public boolean getRestrictBackground() throws RemoteException {
            return false;
        }

        @Override
        public void onTetheringChanged(String s, boolean b) throws RemoteException {}

        @Override
        public int getRestrictBackgroundByCaller() throws RemoteException {
            return 0;
        }

        @Override
        public void setDeviceIdleMode(boolean b) throws RemoteException {}

        @Override
        public void setWifiMeteredOverride(String s, int i) throws RemoteException {}

        @Override
        public NetworkQuotaInfo getNetworkQuotaInfo(NetworkState networkState)
                throws RemoteException {
            return null;
        }

        @Override
        public SubscriptionPlan[] getSubscriptionPlans(int i, String s) throws RemoteException {
            return new SubscriptionPlan[0];
        }

        @Override
        public void setSubscriptionPlans(int i, SubscriptionPlan[] subscriptionPlans, String s)
                throws RemoteException {}

        @Override
        public String getSubscriptionPlansOwner(int i) throws RemoteException {
            return null;
        }

        @Override
        public void setSubscriptionOverride(int i, int i1, int i2, long l, String s)
                throws RemoteException {}

        @Override
        public void factoryReset(String s) throws RemoteException {}

        @Override
        public boolean isUidNetworkingBlocked(int i, boolean b) throws RemoteException {
            return false;
        }

        @Override
        public void getNetworkPolicyManagerExt(
                NetworkPolicyManagerCallback networkPolicyManagerCallback) throws RemoteException {
            networkPolicyManagerCallback.onConnect(mNetworkPolicyManagerExt);
        }
    }

    private static class MockNetworkPolicyManagerExt extends INetworkPolicyManagerExt.Stub {
        @Override
        public IBinder asBinder() {
            return null;
        }

        @Override
        public int setDefaultPolicy(int i, NetworkCapabilities capabilities, boolean b) {
            int ret = 0;
            if (i == INVALID_TYPE) ret = 1;
            return ret;
        }

        @Override
        public int replacePolicies(
                int i, NetworkCapabilities capabilities, List<NetworkPolicyRule> list) {
            int ret = 0;
            if (i == INVALID_TYPE) ret = 1;
            return ret;
        }
    }
}
