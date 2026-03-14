package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.verifyPrivate;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.HashMap;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    ExtSrvManager.class,
    VehiclePowerServiceManager.class,
    VehicleConfigManager.class,
    AudioModeManager.class,
    ExtNetworkManager.class,
    IBinder.class,
    EsmAdapter.class,
    MLog.class
})
public class EsmAdapterTest {

    @Mock private ExtSrvManager mExtSrvMngServiceMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;
    @Mock private ExtNetworkManager mExtNetworkManagerMock;
    @Mock private AudioModeManager mAudioModeManagerMock;
    @Mock private IBinder mIBinderMock;
    @Mock private IBinder mBinderAnotherMock;

    private EsmAdapter esmAdapter;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(
                VehiclePowerServiceManager.class,
                VehicleConfigManager.class,
                ExtNetworkManager.class,
                AudioModeManager.class,
                MLog.class);

        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManagerMock);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManagerMock);
        when(ExtNetworkManager.getInstance()).thenReturn(mExtNetworkManagerMock);
        when(AudioModeManager.getInstance()).thenReturn(mAudioModeManagerMock);

        when(mExtSrvMngServiceMock.getService(anyString())).thenReturn(mIBinderMock);
        esmAdapter = spy(new EsmAdapter(mExtSrvMngServiceMock));
    }

    @Test(expected = NullPointerException.class)
    public void constructorMustThrowExceptionIfAcceptedNullPointerParameters() {
        new EsmAdapter(null);
    }

    @Test
    public void getVehiclePowerServiceManager() {
        assertEquals(mVehiclePowerServiceManagerMock, esmAdapter.getVehiclePowerServiceManager());
    }

    @Test
    public void getVehicleConfigManager() {
        assertEquals(mVehicleConfigManagerMock, esmAdapter.getVehicleConfigManager());
    }

    @Test
    public void getExtNetworkManager() {
        assertEquals(mExtNetworkManagerMock, esmAdapter.getExtNetworkManager());
    }

    @Test
    public void getAudioModeManager() {
        assertEquals(mAudioModeManagerMock, esmAdapter.getAudioModeManager());
    }

    @Test
    public void onEfwServiceRestarted() throws Exception {
        IBinder audioBinderBefore =
                ((HashMap<String, IBinder>) Whitebox.getInternalState(esmAdapter, "mBinders"))
                        .get(AUDIO_MODE_SERVICE);
        esmAdapter.onEfwServiceRestarted(Const.AUDIO_MODE_SERVICE, mBinderAnotherMock);
        verifyPrivate(esmAdapter).invoke("setBinder", anyString(), any(IBinder.class));
        IBinder audioBinderAfter =
                ((HashMap<String, IBinder>) Whitebox.getInternalState(esmAdapter, "mBinders"))
                        .get(AUDIO_MODE_SERVICE);
        assertNotEquals(audioBinderBefore, audioBinderAfter);
    }

    @Test
    public void onEfwServiceRestartedNullArgs() throws Exception {
        IBinder audioBinderBefore =
                ((HashMap<String, IBinder>) Whitebox.getInternalState(esmAdapter, "mBinders"))
                        .get(AUDIO_MODE_SERVICE);
        esmAdapter.onEfwServiceRestarted(null, null);
        verifyPrivate(esmAdapter).invoke("setBinder", null, null);
        IBinder audioBinderAfter =
                ((HashMap<String, IBinder>) Whitebox.getInternalState(esmAdapter, "mBinders"))
                        .get(AUDIO_MODE_SERVICE);
        assertEquals(audioBinderBefore, audioBinderAfter);
    }

    @Test
    public void onEfwServiceRestartedTitleIsNullNoException() throws Exception {
        HashMap<String, IBinder> originalBindersDeepCopy = new HashMap<>();
        originalBindersDeepCopy.putAll(Whitebox.getInternalState(esmAdapter, "mBinders"));
        esmAdapter.onEfwServiceRestarted(null, mIBinderMock);
        assertEquals(originalBindersDeepCopy, Whitebox.getInternalState(esmAdapter, "mBinders"));
    }

    @Test
    public void onEfwServiceRestartedAnotherServiceName() throws Exception {
        String serviceName = "ServiceName";
        HashMap<String, IBinder> originalBindersDeepCopy = new HashMap<>();
        originalBindersDeepCopy.putAll(Whitebox.getInternalState(esmAdapter, "mBinders"));
        esmAdapter.onEfwServiceRestarted(serviceName, mIBinderMock);
        assertNotEquals(originalBindersDeepCopy, Whitebox.getInternalState(esmAdapter, "mBinders"));
    }

    @Test
    public void onEfwServiceRestartedBinderIsNullNoException() throws Exception {
        HashMap<String, IBinder> originalBindersDeepCopy = new HashMap<>();
        originalBindersDeepCopy.putAll(Whitebox.getInternalState(esmAdapter, "mBinders"));
        esmAdapter.onEfwServiceRestarted(Const.AUDIO_MODE_SERVICE, null);
        assertEquals(originalBindersDeepCopy, Whitebox.getInternalState(esmAdapter, "mBinders"));
    }
}
