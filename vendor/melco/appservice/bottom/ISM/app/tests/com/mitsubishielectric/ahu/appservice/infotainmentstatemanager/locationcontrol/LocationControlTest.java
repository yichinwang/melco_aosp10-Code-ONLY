/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.when;

import android.content.ContentResolver;
import android.content.Context;
import android.os.SystemProperties;
import android.provider.Settings;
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
@PrepareForTest({Settings.class, Settings.Secure.class, SystemProperties.class})
public class LocationControlTest {
    @Mock private Context mContextMock;

    @Mock private ContentResolver mContentResolverMock;

    @InjectMocks private LocationControl mLocationControl;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(SystemProperties.class));
        PowerMockito.mockStatic(Settings.class);
        PowerMockito.mockStatic(Settings.Secure.class);
    }

    @Test
    public void enableLocation() {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);

        mLocationControl.enableLocation();
        PowerMockito.verifyStatic(Settings.Secure.class);
        Settings.Secure.putInt(
                mContentResolverMock,
                Settings.Secure.LOCATION_MODE,
                Settings.Secure.LOCATION_MODE_ON);
    }

    @Test
    public void disableLocation() {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);

        mLocationControl.disableLocation();
        PowerMockito.verifyStatic(Settings.Secure.class);
        Settings.Secure.putInt(
                mContentResolverMock,
                Settings.Secure.LOCATION_MODE,
                Settings.Secure.LOCATION_MODE_OFF);
    }

    @Test
    public void getCurrentLocationState() throws Settings.SettingNotFoundException {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);
        when(Settings.Secure.getInt(
                        mContextMock.getContentResolver(), Settings.Secure.LOCATION_MODE))
                .thenReturn(1);

        assertEquals(ELocationState.ENABLED, mLocationControl.getCurrentLocationState());
    }

    @Test
    public void getCurrentLocationStateLocationIsDisabled() {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);
        assertEquals(ELocationState.DISABLED, mLocationControl.getCurrentLocationState());
    }

    @Test
    public void getCurrentLocationStateSettingNotFoundException()
            throws Settings.SettingNotFoundException {
        when(mContextMock.getContentResolver()).thenReturn(mContentResolverMock);

        given(
                        Settings.Secure.getInt(
                                mContextMock.getContentResolver(), Settings.Secure.LOCATION_MODE))
                .willAnswer(
                        invocation -> {
                            throw new Settings.SettingNotFoundException("Settings Not Found");
                        });

        mLocationControl.getCurrentLocationState();
    }
}
