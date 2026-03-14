package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehiclecontrol;


import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class)
public class NormalRvcVehicleControlManagerTest {

    @Mock
    NormalRvcVehicleControlManager normalRvcVehicleControlManager;
    @Mock
    Context context;
    @Mock
    LogUtility mLogUtility;
    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        normalRvcVehicleControlManager = new NormalRvcVehicleControlManager();
        context = mock(Context.class);
        mLogUtility = mock(LogUtility.class);
        Field field = normalRvcVehicleControlManager.getClass().getDeclaredField("mLogUtility");
        field.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mLogUtility);

    }

    @Test
    public void test_Init() {
        normalRvcVehicleControlManager.init(context);
    }

    @Test
    public void test_BindVehicleControlService() throws Exception {
        normalRvcVehicleControlManager.bindVehicleControlService(context);
    }

    @Test
    public void test_UnbindService() throws Exception {
        Field field = normalRvcVehicleControlManager.getClass().getDeclaredField("mIsServiceConnected");
        field.setAccessible(true);
        field.set(normalRvcVehicleControlManager, true);
        Field field_mControlsServiceInterface = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field_mControlsServiceInterface.setAccessible(true);
        field_mControlsServiceInterface.set(normalRvcVehicleControlManager, mock(IVehicleControlsServiceInterface.class));
        normalRvcVehicleControlManager.unbindService(context);

    }

    @Test
    public void test_SetVehicleCameraIconStatus() throws Exception {
        Field field = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mock(IVehicleControlsServiceInterface.class));
        normalRvcVehicleControlManager.setVehicleCameraIconStatus(1, 2);
    }

    @Test
    public void test_SetVehicleCameraIconStatus_remoteException() throws Exception {
        Field field = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mock(IVehicleControlsServiceInterface.class));
        IVehicleControlsServiceInterface mControlsServiceInterface = mock(IVehicleControlsServiceInterface.class);
        Field field_mControlsServiceInterface = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field_mControlsServiceInterface.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mControlsServiceInterface);
        Mockito.doThrow(RemoteException.class).when(mControlsServiceInterface).setCameraStatus(1, 2);
        normalRvcVehicleControlManager.setVehicleCameraIconStatus(1, 2);
    }

    @Test
    public void test_GetVehicleCameraFavoriteStatus() throws Exception {
        Field field = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mock(IVehicleControlsServiceInterface.class));
        IVehicleControlsServiceInterface mControlsServiceInterface = mock(IVehicleControlsServiceInterface.class);
        Field field_mControlsServiceInterface = normalRvcVehicleControlManager.getClass().getDeclaredField("mControlsServiceInterface");
        field_mControlsServiceInterface.setAccessible(true);
        field.set(normalRvcVehicleControlManager, mControlsServiceInterface);
        Mockito.doThrow(RemoteException.class).when(mControlsServiceInterface).getVehicleCameraFavoriteStatus(1);
        normalRvcVehicleControlManager.getVehicleCameraFavoriteStatus(1);

    }
}