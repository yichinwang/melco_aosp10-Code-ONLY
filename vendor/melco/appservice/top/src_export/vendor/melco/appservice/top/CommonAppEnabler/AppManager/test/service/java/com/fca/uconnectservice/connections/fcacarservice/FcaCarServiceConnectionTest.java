/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.fcacarservice;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.ComponentName;
import android.os.IBinder;

import com.fca.uconnectservice.connections.AppManagerLoader;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({MLog.class, FcaCarServiceConnection.class, FcaCarServiceManager.class,
        AppManagerLoader.class, ComponentName.class, ILidDataProvider.Stub.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class FcaCarServiceConnectionTest {

    @Mock private FcaCarServiceManager mFcaCarServiceManagerMock;
    @Mock private AppManagerLoader mAppManagerLoaderMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private IBinder mIBinderMock;

    @Before
    public void setup() {
        mockStatic(MLog.class);
    }

    @Test
    public void REF_30509_UT_001_getInstance() {
        // coverage when the instance is null
        assertNotNull(FcaCarServiceConnection.getInstance());
        // coverage when the instance is non null
        assertNotNull(FcaCarServiceConnection.getInstance());
    }

    @Test
    public void REF_30509_UT_002_onServiceConnected() throws Exception {
        mockStatic(ILidDataProvider.Stub.class);
        mockStatic(AppManagerLoader.class);

        whenNew(FcaCarServiceManager.class).withAnyArguments().
                thenReturn(mFcaCarServiceManagerMock);
        when(AppManagerLoader.getInstance()).thenReturn(mAppManagerLoaderMock);

        FcaCarServiceConnection.getInstance().onServiceConnected(mComponentNameMock, mIBinderMock);

        verify(mFcaCarServiceManagerMock).setFcaCarService(any());
        verify(mAppManagerLoaderMock).launch();
    }

    @Test
    public void REF_30509_UT_003_onServiceDisconnected() {
        FcaCarServiceConnection.getInstance().onServiceDisconnected(mComponentNameMock);
    }

}
