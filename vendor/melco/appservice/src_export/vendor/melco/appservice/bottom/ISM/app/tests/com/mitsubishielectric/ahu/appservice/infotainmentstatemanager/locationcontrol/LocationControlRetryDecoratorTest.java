/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({LocationControl.class})
public class LocationControlRetryDecoratorTest {
    @Mock private ILocationControl mILocationControlMock;

    @InjectMocks private LocationControlRetryDecorator mLocationControlRetryDecorator;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.mockStatic(Thread.class);
    }

    @Test
    public void enableLocation() {
        doNothing().when(mILocationControlMock).enableLocation();
        mLocationControlRetryDecorator.enableLocation();
        verify(mILocationControlMock).enableLocation();
    }

    @Test
    public void disableLocationELocationStateDisabled() {
        doNothing().when(mILocationControlMock).disableLocation();
        when(mILocationControlMock.getCurrentLocationState()).thenReturn(ELocationState.DISABLED);
        mLocationControlRetryDecorator.disableLocation();
        verify(mILocationControlMock).disableLocation();
    }

    @Test
    public void disableLocationELocationStateIsNotDisabled() {
        doNothing().when(mILocationControlMock).disableLocation();
        when(mILocationControlMock.getCurrentLocationState())
                .thenReturn(ELocationState.ENABLED, ELocationState.DISABLED);
        mLocationControlRetryDecorator.disableLocation();
        verify(mILocationControlMock, times(2)).disableLocation();
        verify(mILocationControlMock, times(2)).getCurrentLocationState();
    }

    @Test
    public void getCurrentLocationState() {
        when(mILocationControlMock.getCurrentLocationState()).thenReturn(ELocationState.ENABLED);
        assertEquals(
                ELocationState.ENABLED, mLocationControlRetryDecorator.getCurrentLocationState());
    }
}
