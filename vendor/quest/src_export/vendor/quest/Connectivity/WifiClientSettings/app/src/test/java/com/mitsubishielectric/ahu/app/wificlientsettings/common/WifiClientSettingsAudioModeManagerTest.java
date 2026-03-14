/**
 * @file WifiClientSettingsAudioModeManagerTest.java
 * @brief Class for testing WifiClientSettingsAudioModeManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.class, ExtSrvManager.class, StatusBarSupport.class, VehicleConfigManager.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})

public class WifiClientSettingsAudioModeManagerTest {


    WifiClientSettingsAudioModeManager sWifiClientSettingsAudioModeManager;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;


    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    Context context;

    @Mock
    StatusBarSupport statusBarSupport;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PackageManager.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
//        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

        context = mock(Context.class);
        when(StatusBarSupport.getInstance(context)).thenReturn(statusBarSupport);
        sWifiClientSettingsAudioModeManager = WifiClientSettingsAudioModeManager.getInstance();
    }

    @Test
    public void test_init_if() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));

        IBinder iBinder = mock(IBinder.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(iBinder);
        sWifiClientSettingsAudioModeManager.init();
    }

    @Test
    public void test_init_ifElse() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(null);
//        AudioModeManager.setBinder(iBinder);
//        doNothing().when(AudioModeManager.setBinder(iBinder))
        sWifiClientSettingsAudioModeManager.init();
    }


    @Test
    public void test_init_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        sWifiClientSettingsAudioModeManager.init();
    }

//    @Test
//    public void test_playNotificationTone() throws Exception {
//        Field field = sWifiClientSettingsAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
//        field.setAccessible(true);
//        field.set(sWifiClientSettingsAudioModeManager, mock(AudioModeManager.class));
//        sWifiClientSettingsAudioModeManager.playNotificationTone();
//    }
//
//
//    @Test
//    public void test_playDefaultConfirmationTone() throws Exception {
//        Field field = sWifiClientSettingsAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
//        field.setAccessible(true);
//        field.set(sWifiClientSettingsAudioModeManager, mock(AudioModeManager.class));
//        sWifiClientSettingsAudioModeManager.playDefaultConfirmationTone();
//    }

    @Test
    public void test_playErrorTone() throws Exception {
        Field field = sWifiClientSettingsAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
        field.setAccessible(true);
        field.set(sWifiClientSettingsAudioModeManager, mock(AudioModeManager.class));

        sWifiClientSettingsAudioModeManager.playErrorTone();
    }

    @Test
    public void test_initAudioModeManagerInstance() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));

        Field field = sWifiClientSettingsAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
        field.setAccessible(true);
        field.set(sWifiClientSettingsAudioModeManager, null);

        Method method = sWifiClientSettingsAudioModeManager.getClass().getDeclaredMethod("initAudioModeManagerInstance");
        method.setAccessible(true);
        method.invoke(sWifiClientSettingsAudioModeManager);
    }
}
