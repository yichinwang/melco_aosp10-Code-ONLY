/**
 * @file      FotaAudioModeManagerTest.java
 * @brief     Test class for testing FotaAudioModeManagerTest
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Subin Suresh
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.class, ExtSrvManager.class, StatusBarSupport.class, VehicleConfigManager.class, PackageManager.class, ResourceHandler.class, ScreenResolution.class})
public class FotaAudioModeManagerTest {

    @Mock
    LogUtility mLogUtility;

    @Mock
    FotaAudioModeManager fotaAudioModeManager;

    @Mock
    Context context;

    @Mock
    StatusBarSupport statusBarSupport;

    @Mock
    ExtSrvManager extSrvManager;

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
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);

        context = mock(Context.class);
        when(StatusBarSupport.getInstance(context)).thenReturn(statusBarSupport);
        fotaAudioModeManager = FotaAudioModeManager.getInstance();
    }

    @Test
    public void test_init_if() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));

        IBinder iBinder = mock(IBinder.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(iBinder);
        fotaAudioModeManager.init();
    }

    @Test
    public void test_init_ifElse() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.AUDIO_MODE_SERVICE)).thenReturn(null);
//        AudioModeManager.setBinder(iBinder);
//        doNothing().when(AudioModeManager.setBinder(iBinder))
        fotaAudioModeManager.init();
    }


    @Test
    public void test_init_else() throws Exception {
        when(ExtSrvManager.getInstance()).thenReturn(null);
        fotaAudioModeManager.init();
    }

    @Test
    public void test_playNotificationTone() throws Exception {
        Field field = fotaAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
        field.setAccessible(true);
        field.set(fotaAudioModeManager, mock(AudioModeManager.class));
        fotaAudioModeManager.playNotificationTone();
    }



    @Test
    public void test_initAudioModeManagerInstance() throws Exception {
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));

        Field field = fotaAudioModeManager.getClass().getDeclaredField("mAudioModeManager");
        field.setAccessible(true);
        field.set(fotaAudioModeManager, null);

        Method method = fotaAudioModeManager.getClass().getDeclaredMethod("initAudioModeManagerInstance");
        method.setAccessible(true);
        method.invoke(fotaAudioModeManager);
    }
}