/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.xmlpull.v1.XmlPullParser.END_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.END_TAG;
import static org.xmlpull.v1.XmlPullParser.START_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.START_TAG;
import static org.xmlpull.v1.XmlPullParser.TEXT;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.net.INetworkManagementEventObserver;
import android.net.INetworkPolicyManager;
import android.net.INetworkPolicyManagerExt;
import android.net.NetworkPolicyManagerCallback;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.RemoteException;
import android.os.ServiceManager;
import org.junit.Before;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

/** Structural mock. Contain AOSP {@link android.os} and {@link android.content} stubs. */
public class AndroidOsCumulativeMock implements IEnsEnvironment {

    @Mock public IBinder mBinder;
    @Mock private Bundle mBundle;
    @Mock private Intent mIntent;
    @Mock private Handler mHandler;

    @Mock private Context mContext;
    @Mock private Resources mResources;
    @Mock private XmlResourceParser mResourceParser;

    @Mock private INetworkManagementService mNetworkManagementService;
    @Mock private INetworkPolicyManager mNetworkPolicyManager;
    @Mock private INetworkPolicyManagerExt mNetworkPolicyManagerExt;

    private BroadcastReceiver mBroadcastReceiver;
    private INetworkManagementEventObserver mNetworkManagementEventObserver;

    @Override
    @Before
    public void before() {
        MockitoAnnotations.initMocks(this);

        when(mIntent.getExtras()).thenReturn(mBundle);
        when(mBundle.getBinder(any())).thenReturn(mBinder);

        doAnswer(
                        invocation -> {
                            mBroadcastReceiver = invocation.getArgument(0);
                            return null;
                        })
                .when(mContext)
                .registerReceiver(any(BroadcastReceiver.class), any(IntentFilter.class));

        when(mContext.getResources()).thenReturn(mResources);
        when(mResources.getXml(anyInt())).thenReturn(mResourceParser);

        try {
            when(mResourceParser.getEventType())
                    .thenReturn(START_DOCUMENT)
                    .thenReturn(START_TAG)
                    .thenReturn(START_TAG)
                    .thenReturn(TEXT)
                    .thenReturn(END_TAG)
                    .thenReturn(END_TAG)
                    .thenReturn(END_DOCUMENT);
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getMessage());
        }

        when(mResourceParser.getName()).thenReturn("TAG1").thenReturn("TAG2");
        when(mResourceParser.getAttributeCount()).thenReturn(0);
        when(mResourceParser.getText()).thenReturn("tagValue");

        doAnswer(
                        invocation -> {
                            Runnable r = invocation.getArgument(0);
                            r.run();
                            return null;
                        })
                .when(mHandler)
                .post(any(Runnable.class));

        IBinder nmsBinder = mock(IBinder.class);
        Mockito.when(nmsBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mNetworkManagementService);
        PowerMockito.mockStatic(ServiceManager.class);
        PowerMockito.when(ServiceManager.getService(Context.NETWORKMANAGEMENT_SERVICE))
                .thenReturn(nmsBinder);

        IBinder npmBinder = mock(IBinder.class);
        Mockito.when(npmBinder.queryLocalInterface(Mockito.anyString()))
                .thenReturn(mNetworkPolicyManager);

        PowerMockito.when(ServiceManager.getService(Context.NETWORK_POLICY_SERVICE))
                .thenReturn((npmBinder));
        try {
            doAnswer(
                            invocation -> {
                                mNetworkManagementEventObserver = invocation.getArgument(0);
                                return null;
                            })
                    .when(mNetworkManagementService)
                    .registerObserver(any());

            doAnswer(
                            invocation -> {
                                NetworkPolicyManagerCallback callback =
                                        (NetworkPolicyManagerCallback) invocation.getArguments()[0];
                                callback.onConnect(mNetworkPolicyManagerExt);
                                return 0;
                            })
                    .when(mNetworkPolicyManager)
                    .getNetworkPolicyManagerExt(any());

        } catch (RemoteException e) {
            fail();
        }
    }

    public Intent getIntent() {
        return mIntent;
    }

    public IBinder getBinder() {
        return mBinder;
    }

    public Context getContext() {
        return mContext;
    }

    public Bundle getBundle() {
        return mBundle;
    }

    public BroadcastReceiver getBroadcastReceiver() {
        return mBroadcastReceiver;
    }

    public Handler getHandler() {
        return mHandler;
    }

    public Resources getResources() {
        return mResources;
    }

    public XmlResourceParser getResourcesParser() {
        return mResourceParser;
    }

    public INetworkManagementEventObserver getLinkMonitor() {
        return mNetworkManagementEventObserver;
    }

    public INetworkPolicyManagerExt getNetworkPolicyManagerExt() {
        return mNetworkPolicyManagerExt;
    }

    public INetworkManagementService getNetworkManagementService() {
        return mNetworkManagementService;
    }
}
