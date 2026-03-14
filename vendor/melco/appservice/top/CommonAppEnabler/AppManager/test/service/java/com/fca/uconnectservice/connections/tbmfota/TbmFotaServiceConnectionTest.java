/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.ComponentName;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({
        ComponentName.class,
        IBinder.class,
        MLog.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@RunWith(PowerMockRunner.class)
public class TbmFotaServiceConnectionTest {
    private TbmFotaServiceConnection mTbmFotaServiceConnectionMock = null;
    private ComponentName mComponentNameMock = null;
    private IBinder mIBinderMock = null;

    @Before
    public void createInstance() {
        mTbmFotaServiceConnectionMock = TbmFotaServiceConnection.getInstance();
        mComponentNameMock = mock(ComponentName.class);
        mIBinderMock = mock(IBinder.class);

        mockStatic(MLog.class);
    }

    @Test
    public void REF_30804_UT_001_onServiceConnected() {
        mTbmFotaServiceConnectionMock.onServiceConnected(mComponentNameMock, mIBinderMock);
    }

    @Test
    public void REF_30804_UT_002_onServiceDisconnected() {
        mTbmFotaServiceConnectionMock.onServiceDisconnected(mComponentNameMock);
    }
}
