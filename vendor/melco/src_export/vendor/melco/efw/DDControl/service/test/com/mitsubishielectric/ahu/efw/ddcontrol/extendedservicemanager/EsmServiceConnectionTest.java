/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.ComponentName;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EsmServiceConnectionTest {
    @Mock private IEsmConnectionSubscriber mIEsmConnectionSubscriber;

    @Mock private IBinder mBinder;

    private EsmServiceConnection uut;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        uut = new EsmServiceConnection(mIEsmConnectionSubscriber);
    }

    @Test(expected = NullPointerException.class)
    public void EsmServiceConnection_nullArg() {
        new EsmServiceConnection(null);
    }

    @Test
    public void onServiceConnected() {
        // when
        uut.onServiceConnected(mock(ComponentName.class), mBinder);

        // then
        verify(mIEsmConnectionSubscriber).onEsmConnection(mBinder);
    }

    @Test
    public void onServiceConnected_nullBinder() {
        // when
        uut.onServiceConnected(mock(ComponentName.class), null);

        // then
        verifyZeroInteractions(mIEsmConnectionSubscriber);
    }

    @Test
    public void onServiceDisconnected() {
        // when
        uut.onServiceDisconnected(mock(ComponentName.class));

        // then
        verifyZeroInteractions(mIEsmConnectionSubscriber);
    }
}
