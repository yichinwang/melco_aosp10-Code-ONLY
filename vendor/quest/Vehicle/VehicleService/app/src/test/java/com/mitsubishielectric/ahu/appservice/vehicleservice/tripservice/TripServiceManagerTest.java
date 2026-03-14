package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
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

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({TripServiceManager.class,TripFormatter.class,LogUtility.class})
public class TripServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * Variable to store instance of TripServiceManager
     */
    TripServiceManager mTripServiceManager;

    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store mock object of TripFormatter
     */
    @Mock
    TripFormatter mTripFormatter;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of RemoteCallbackList
     */
    @Mock
    RemoteCallbackList<ITripServiceListener> mCallbacks;

    /**
     * Variable to store mock object of ITripServiceListener
     */
    @Mock
    ITripServiceListener listener;

    /**
     * Variable to store mock object of TripServiceManager
     */
    TripServiceManager tripServiceManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID)).thenReturn(mLoggerInstance);
        whenNew(TripFormatter.class).withNoArguments().thenReturn(mTripFormatter);
        tripServiceManager = TripServiceManager.getInstance();
    }

    @Test
    public void testSetContext() throws Exception {
        tripServiceManager.setContext(mContext);
    }

    @Test
    public void testSubscribe() throws Exception {
        tripServiceManager.subscribe(listener);
    }

    @Test
    public void testUnsubscribe() throws Exception {
        tripServiceManager.unsubscribe(listener);
    }

    @Test
    public void testGetTripAAverageFuelConsumption() throws Exception {
        float result = tripServiceManager.getTripAAverageFuelConsumption();

    }

    @Test
    public void testGetTripBAverageFuelConsumption() throws Exception {
        float result = tripServiceManager.getTripBAverageFuelConsumption();

    }

    @Test
    public void testGetTripAAverageSpeed() throws Exception {
        int result = tripServiceManager.getTripAAverageSpeed();

    }

    @Test
    public void testGetTripBAverageSpeed() throws Exception {
        int result = tripServiceManager.getTripBAverageSpeed();

    }

    @Test
    public void testGetTripADistance() throws Exception {
        float result = tripServiceManager.getTripADistance();

    }

    @Test
    public void testGetTripBDistance() throws Exception {
        float result = tripServiceManager.getTripBDistance();

    }

    @Test
    public void testGetRange() throws Exception {
        int result = tripServiceManager.getRange();

    }

    @Test
    public void testGetCurrentFuelConsumption() throws Exception {
        float result = tripServiceManager.getCurrentFuelConsumption();

    }

    @Test
    public void testGetTotalDistance() throws Exception {
        float result = tripServiceManager.getTotalDistance();

    }

    @Test
    public void testGetTripATravelTimeSecond() throws Exception {
        int result = tripServiceManager.getTripATravelTimeSecond();

    }

    @Test
    public void testGetTripBTravelTimeSecond() throws Exception {
        int result = tripServiceManager.getTripBTravelTimeSecond();

    }

    @Test
    public void testGetTripATravelTimeMinute() throws Exception {
        int result = tripServiceManager.getTripATravelTimeMinute();

    }

    @Test
    public void testGetTripBTravelTimeMinute() throws Exception {
        int result = tripServiceManager.getTripBTravelTimeMinute();

    }

    @Test
    public void testGetTripATravelTimeHour() throws Exception {
        int result = tripServiceManager.getTripATravelTimeHour();

    }

    @Test
    public void testGetTripBTravelTimeHour() throws Exception {
        int result = tripServiceManager.getTripBTravelTimeHour();

    }

    @Test
    public void testResetTripA() throws Exception {
        tripServiceManager.resetTripA();
    }

    @Test
    public void testResetTripB() throws Exception {
        tripServiceManager.resetTripB();
    }

    @Test
    public void testGetStatus() throws Exception {
        when(mTripFormatter.getStatus(anyInt())).thenReturn(0);
        int result = tripServiceManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testNotifyTelematicAck() throws Exception {
        tripServiceManager.notifyTelematicAck(0);
    }

    @Test
    public void testIsTripResetOngoing() throws Exception {
        when(mTripFormatter.isTripResetOngoing()).thenReturn(true);
        boolean result = tripServiceManager.isTripResetOngoing();
        Assert.assertEquals(false, result);
    }

    @Test
    public void testNotifyStatus() throws Exception {
        for(int i=0;i<25;i++) {
            tripServiceManager.notifyStatus(i, 0f);

        }
    }

    @Test
    public void testNotifyConfigValue() throws Exception {
        tripServiceManager.notifyConfigValue("kind", 0);

    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneServiceManager
     */
    private Object createInnerClassobject( String innerClassName ) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripServiceManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(TripServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(tripServiceManager);
    }
    @Test
    public void testnotifyKindValue() throws Exception {
        Object tripNotificationHandler = createInnerClassobject("TripNotificationHandler");

        Method method=tripNotificationHandler.getClass().getDeclaredMethod("notifyKindValue",ITripServiceListener.class,int.class,float.class);
        method.setAccessible(true);
        ITripServiceListener iTripServiceListener=mock(ITripServiceListener.class);
        for(int i=0;i<25;i++) {
            try {
                method.invoke(tripNotificationHandler,iTripServiceListener,i,0f );
            }
            catch (Exception ex){
            }
        }
    }
}