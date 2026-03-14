/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.SystemProperties;
import android.os.SystemService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemProperties.class, SystemService.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.ecucertservice.ECUCertConnector")
public class ECUCertConnectorUnitTest {
    private ECUCertConnector mECUCertConnector;

    @Before
    public void init() {
        suppress(MemberMatcher.methodsDeclaredIn(SystemProperties.class));
        suppress(MemberMatcher.methodsDeclaredIn(SystemService.class));
        suppress(method(ECUCertConnector.class, "nativeCopyKey"));
        suppress(method(ECUCertConnector.class, "nativeRestoreKey"));
        suppress(method(ECUCertConnector.class, "nativeStoreKey"));
        suppress(method(ECUCertConnector.class, "nativeRemoveKey"));
        mECUCertConnector = spy(new ECUCertConnector());
    }

    @Test
    public void copyKey() {
        int appUID = 1, managerUID = 1;
        String alias = "test";
        assertEquals(Boolean.FALSE, mECUCertConnector.copyKey(appUID, managerUID, alias));
    }

    @Test
    public void storeKey() {
        int managerUID = 1;
        String alias = "test";
        assertEquals(Boolean.FALSE, mECUCertConnector.storeKey(managerUID, alias));
    }

    @Test
    public void restoreKey() {
        int managerUID = 1;
        String alias = "test";
        assertEquals(Boolean.FALSE, mECUCertConnector.restoreKey(managerUID, alias));
    }

    @Test
    public void removeKey() {
        int managerUID = 1;
        String alias = "test";
        Boolean removeBackupRequired = true;
        assertEquals(
                Boolean.FALSE,
                mECUCertConnector.removeKey(managerUID, alias, removeBackupRequired));
    }

    //    @Test
    //    public void safeStartServiceTimeoutException() throws Exception {
    //        PowerMockito.mockStatic(SystemService.class);
    //        doThrow(new TimeoutException()).when(SystemService.class, "waitForState",
    // any(String.class), any(SystemService.State.class), any(long.class));
    //        int appUID = 1, managerUID = 1;
    //        String alias = "test";
    //        assertEquals(Boolean.FALSE, mECUCertConnector.copyKey(appUID, managerUID, alias));
    //    }
}
