/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsCallback;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.TbmFotaActualUpdateSts;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        MLog.class,
        Binder.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class TbmFotaActualUpdateStsCallbackTest {
    private TbmFotaActualUpdateSts mTbmFotaActualUpdateStsMock = null;

    @Before
    public void createInstance() {
        mTbmFotaActualUpdateStsMock = mock(TbmFotaActualUpdateSts.class);

        mockStatic(MLog.class);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
    }

    @Test
    public void REF_30801_UT_001_TbmFotaActualUpdateStsCallback() throws RemoteException {
        TbmFotaActualUpdateStsCallback tbmFotaActualUpdateStsCallback =
                new TbmFotaActualUpdateStsCallback();
        ITbmFotaActualUpdateStsCallback iTbmFotaActualUpdateStsCallback =
                tbmFotaActualUpdateStsCallback.getCallback();
        iTbmFotaActualUpdateStsCallback.onTbmFotaActualUpdateStsChange(mTbmFotaActualUpdateStsMock);
    }
}
