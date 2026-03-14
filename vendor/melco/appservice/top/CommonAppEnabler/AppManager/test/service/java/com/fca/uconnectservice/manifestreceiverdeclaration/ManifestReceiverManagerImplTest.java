/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.IManifestReceiverCallback;
import com.fca.uconnectservice.IManifestReceiverManager;
import com.fca.uconnectservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({MLog.class, ManifestReceiverCallbacks.class, ManifestReceiverEntryHolder.class,
        Utils.class, AppManagerService.class, Binder.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverCallbacks"})
@RunWith(PowerMockRunner.class)
public class ManifestReceiverManagerImplTest {

    @Mock private IManifestReceiverCallback mIManifestReceiverCallbackMock;
    @Mock private ManifestReceiverCallbacks mManifestReceiverCallbacksMock;
    @Mock private ManifestReceiverEntryHolder mManifestReceiverEntryHolderMock;

    private IManifestReceiverManager.Stub mBinder;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(Utils.class);
        mockStatic(AppManagerService.class);

        mockStatic(ManifestReceiverCallbacks.class);
        when(ManifestReceiverCallbacks.getInstance()).thenReturn(mManifestReceiverCallbacksMock);

        mockStatic(ManifestReceiverEntryHolder.class);
        when(ManifestReceiverEntryHolder.getInstance()).
                thenReturn(mManifestReceiverEntryHolderMock);

        mBinder = (IManifestReceiverManager.Stub)new ManifestReceiverManagerImpl().getBinder();
    }

    @Test
    public void REF_30589_UT_001_getBinder() {
        assertNotNull(new ManifestReceiverManagerImpl().getBinder());
    }

    @Test
    public void REF_30589_UT_002_registerListener() throws Exception {
        mBinder.registerListener(mIManifestReceiverCallbackMock);

        verify(mManifestReceiverCallbacksMock).registerCallback(mIManifestReceiverCallbackMock);
        verify(mManifestReceiverCallbacksMock).notifyEntriesAll();
    }

    @Test
    public void REF_30589_UT_003_unregisterListener() throws Exception {
        mBinder.unregisterListener(mIManifestReceiverCallbackMock);

        verify(mManifestReceiverCallbacksMock).unregisterCallback(mIManifestReceiverCallbackMock);
    }
}
