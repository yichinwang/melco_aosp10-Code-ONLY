package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.IPopupControlListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({HvacServiceManager.class, ScreenResolution.class,VehiclePwrManager.class,VehicleCpuComManager.class,
        VsmServiceManager.class,IpcInterfaceManager.class})
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class TripFormatterTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    @Mock
    LogUtility mLoggerInstance;
    @Mock
    VehicleCfgManager mVehicleCfgManager;
    @Mock
    VehiclePwrManager mVehiclePwrManager;
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;
    @Mock
    IpcInterfaceManager mIpcInterfaceManager;
    @Mock
    VsmServiceManager mVsmServiceManager;
    @Mock
    ArrayList<ITripFormatDataChangeNotify> mCallbacks;
    @Mock
    Util mUtil;
    @Mock
    PopupControlManager mPopupControlManager;
    @Mock
    Context mContext;

    @Mock
    Timer mResetTripATimer1;
    @Mock
    Timer mResetTripATimer3;
    @Mock
    Timer mTripATimer2;
    @Mock
    Timer mTripATimer4;
    @Mock
    Timer mResetTripBTimer1;
    @Mock
    Timer mResetTripBTimer3;
    @Mock
    Timer mTripBTimer2;
    @Mock
    Timer mTripBTimer4;
    @Mock
    Timer mCurrentTripTimer2;
    @Mock
    Timer mCurrentTripTimer4;
    @Mock
    IPopupControlListener mPopupControlListener;
    @Mock
    IVehicleCfgServiceListener mVehicleCfgServiceListener;
    @Mock
    IVehicleCpuComServiceListener mVehicleCpuComServiceListener;
    @Mock
    IIpcInterfaceManagerListener mIpcInterfaceManagerListener;
    @Mock
    IVehiclePwrServiceListener mVehiclePwrServiceListener;

    @Mock
    ScreenResolution screenResolution;

    TripFormatter tripFormatter;

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = tripFormatter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(tripFormatter, value);

    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehiclePwrManager.class);

        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        PowerMockito.mockStatic(IpcInterfaceManager.class);
        PowerMockito.mockStatic(VsmServiceManager.class);

        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        when(IpcInterfaceManager.getInstance()).thenReturn(mIpcInterfaceManager);
        when(VsmServiceManager.getInstance()).thenReturn(mVsmServiceManager);
        tripFormatter=new TripFormatter();

        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
    }

    @Test
    public void testSetContext() throws Exception {
        tripFormatter.setContext(null);
    }

    @Test
    public void testOnTelematicAckReceived() throws Exception {
        when(mPopupControlManager.show(anyInt(), any())).thenReturn(0);
        when(mPopupControlManager.createIntent()).thenReturn(null);
        //when(mPopupControlManager.registerIntent(any(), anyInt())).thenReturn(true);
        when(mResetTripATimer1.isRunning()).thenReturn(true);
        when(mResetTripATimer3.isRunning()).thenReturn(true);
        when(mTripATimer2.isRunning()).thenReturn(true);
        when(mTripATimer4.isRunning()).thenReturn(true);
        when(mResetTripBTimer1.isRunning()).thenReturn(true);
        when(mResetTripBTimer3.isRunning()).thenReturn(true);
        when(mTripBTimer2.isRunning()).thenReturn(true);
        when(mTripBTimer4.isRunning()).thenReturn(true);
        when(mCurrentTripTimer2.isRunning()).thenReturn(true);
        when(mCurrentTripTimer4.isRunning()).thenReturn(true);
        tripFormatter.onTelematicAckReceived(0);
    }

    @Test
    public void testResetTripA() throws Exception {
        when(mResetTripATimer1.isRunning()).thenReturn(true);
        when(mResetTripATimer3.isRunning()).thenReturn(true);
        when(mTripATimer2.isRunning()).thenReturn(true);
        when(mTripATimer4.isRunning()).thenReturn(true);
        when(mResetTripBTimer1.isRunning()).thenReturn(true);
        when(mResetTripBTimer3.isRunning()).thenReturn(true);
        when(mTripBTimer2.isRunning()).thenReturn(true);
        when(mTripBTimer4.isRunning()).thenReturn(true);
        when(mCurrentTripTimer2.isRunning()).thenReturn(true);
        when(mCurrentTripTimer4.isRunning()).thenReturn(true);
        tripFormatter.resetTripA();
    }

    @Test
    public void testResetTripB() throws Exception {
        when(mResetTripATimer1.isRunning()).thenReturn(true);
        when(mResetTripATimer3.isRunning()).thenReturn(true);
        when(mTripATimer2.isRunning()).thenReturn(true);
        when(mTripATimer4.isRunning()).thenReturn(true);
        when(mResetTripBTimer1.isRunning()).thenReturn(true);
        when(mResetTripBTimer3.isRunning()).thenReturn(true);
        when(mTripBTimer2.isRunning()).thenReturn(true);
        when(mTripBTimer4.isRunning()).thenReturn(true);
        when(mCurrentTripTimer2.isRunning()).thenReturn(true);
        when(mCurrentTripTimer4.isRunning()).thenReturn(true);
        tripFormatter.resetTripB();
    }

    @Test
    public void testGetStatus() throws Exception {
        int result = tripFormatter.getStatus(24);
        Assert.assertEquals(-1, result);
    }

    @Test
    public void testIsTripResetOngoing() throws Exception {
        when(mResetTripATimer1.isRunning()).thenReturn(true);
        when(mResetTripATimer3.isRunning()).thenReturn(true);
        when(mTripATimer2.isRunning()).thenReturn(true);
        when(mTripATimer4.isRunning()).thenReturn(true);
        when(mResetTripBTimer1.isRunning()).thenReturn(true);
        when(mResetTripBTimer3.isRunning()).thenReturn(true);
        when(mTripBTimer2.isRunning()).thenReturn(true);
        when(mTripBTimer4.isRunning()).thenReturn(true);
        when(mCurrentTripTimer2.isRunning()).thenReturn(true);
        when(mCurrentTripTimer4.isRunning()).thenReturn(true);
        boolean result = tripFormatter.isTripResetOngoing();
        Assert.assertEquals(false, result);
    }

    @Test
    public void testSubscribe() throws Exception {
        tripFormatter.subscribe(null);
    }

    @Test
    public void testUnsubscribe() throws Exception {
        tripFormatter.unsubscribe(null);
    }

    @Test
    public void testNotifyStatus() throws Exception {
        tripFormatter.notifyStatus(0, "1.2");
    }

    @Test
    public void testNotifyConfigValue() throws Exception {
        tripFormatter.notifyConfigValue("kind", 0);
    }

    @Test(expected = Exception.class)
    public void testShowPopup() throws Exception {
        when(mPopupControlManager.show(anyInt(), any())).thenReturn(0);
        when(mPopupControlManager.createIntent()).thenReturn(null);
        //when(mPopupControlManager.registerIntent(any(), anyInt())).thenReturn(true);

        setPrivateField("mContext",mContext);
        tripFormatter.showPopup(1, "title", "content", 1);
    }

    @Test
    public void testSubscribeVehiclePwrListener() throws Exception {
        tripFormatter.subscribeVehiclePwrListener();
    }

    @Test
    public void testSubscribeVehicleCpuComListener() throws Exception {
        tripFormatter.subscribeVehicleCpuComListener();
    }

    @Test
    public void testSubscribeIpcInterfaceListener() throws Exception {
        tripFormatter.subscribeIpcInterfaceListener();
    }

    @Test
    public void testSubscribeVehicleCfgListener() throws Exception {
        tripFormatter.subscribeVehicleCfgListener();
    }

    @Test
    public void testSubscribePopupControlListener() throws Exception {
        tripFormatter.subscribePopupControlListener();
    }

    @Test
    public void testGetCurrentFuelConsumption() throws Exception {
        String result = tripFormatter.getCurrentFuelConsumption("1.2", "1", "2");
        Assert.assertEquals("13.2", result);
    }
}