package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.vehicle.TripAWidgetDetailFragment;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({TripAWidgetModel.class,  SystemSettingsInterfaceManager.class,TripServiceInterfaceManager.class, IExternalInputKeyServiceListener.Stub.class, ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, ITripServiceListener.Stub.class, LogUtility.class, VehicleMainModel.class, VehicleTripServiceInterfaceManager.class, ExtSrvManager.class, KeyPriorityPair.class,
        IExternalInputKeyServiceListener.Stub.class, SystemSettingsInterfaceManager.class, VehicleServiceInterfaceManager.class, ExternalInputKeyServiceInterfaceManager.class})
public class TripServiceInterfaceManagerTest {

    TripServiceInterfaceManager sInstance;
    @Mock
    LogUtility mLoggerInstance;
    @Mock
    ITripServiceInterface mTripServiceInterface;
    @Mock
    ArrayList<ITripDetailModelNotify> mTripDetailModel;
    @Mock
    ArrayList<ITripWidgetModelNotify> mTripWidgetModelList;
    @Mock
    Util mUtil;

    @Mock
    ITripDetailModelNotify iTripDetailModelNotify;

    @Mock
    ITripWidgetModelNotify mITripWidgetModelNotify;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * @brief Private Method used to initialize the data members in VehicleTripDetailModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripServiceInterfaceManager, value);



    }
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mTripServiceInterfaceManager = TripServiceInterfaceManager.getInstance();
        setPrivateField("mTripServiceInterface",mTripServiceInterface);
        when(mTripServiceInterface.getTripBTravelTimeHour()).thenReturn(2);
        when(mTripServiceInterface.getTripBTravelTimeMinute()).thenReturn(5);
        when(mTripServiceInterface.getTripBTravelTimeSecond()).thenReturn(50);
        setPrivateField("mUtil",mUtil);

        when(mUtil.convertToString(anyString())).thenReturn("-999");
    }

    @Test
    public void testOnServiceConnected() throws Exception {
        mTripServiceInterfaceManager.onServiceConnected(null, null);
    }

    @Test
    public void testOnServiceDisconnected() throws Exception {
        mTripServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test getStatusBasedOnKind() method with distance unit.
     */
    @Test
    public void test_getStatusBasedOnKind() throws Exception{
        Method method = mTripServiceInterfaceManager.getClass()
                .getDeclaredMethod("getStatusBasedOnKind",int.class);
        method.setAccessible(true);
        int kind[] = {0, 1, 2, 18, 20, 22, 4, 5, 6, 19, 21, 23, 9, 8, 12, 13,
                15, 14, 50, 51, 52, 53, 902, 900, 901, 903};
        for (int i = 0; i < kind.length; i++) {
            try {
                method.invoke(mTripServiceInterfaceManager,kind[i]);
            }
            catch (Exception ex){
            }
        }
    }

    /**
     * @brief Method to test getStatusBasedOnKind() method with distance unit.
     */
    @Test
    public void test_getStatusBasedOnKind_tripServiceInterfaceNull() throws Exception {
        setPrivateField("mTripServiceInterface", null);
        Method method = mTripServiceInterfaceManager.getClass()
                .getDeclaredMethod("getStatusBasedOnKind", int.class);
        method.setAccessible(true);
        method.invoke(mTripServiceInterfaceManager, 12);
    }

    /**
     * @brief Method to test bindService().
     */
    @Test
    public void test_bindService() throws Exception {
        mTripServiceInterfaceManager.bindService(null);
    }

    /**
     * @brief Method to test bindService() with context not null.
     */
    @Test
    public void test_bindService_withContextNotNull() throws Exception {
        setPrivateField("mServiceConnectionStatus", true);
        mTripServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test bindService() with context not null.
     */
    @Test
    public void test_bindService_withTripServiceInterfaceNull() throws Exception {
        setPrivateField("mTripServiceInterface", null);
        mTripServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test resetTripA().
     */
    @Test
    public void test_resetTripA() throws Exception {
        mTripServiceInterfaceManager.resetTripA();
    }

    /**
     * @brief Method to test resetTripA() with tripServiceInterface null.
     */
    @Test
    public void test_resetTripA_tripServiceInterfaceNull() throws Exception {
        setPrivateField("mTripServiceInterface", null);
        mTripServiceInterfaceManager.resetTripA();
    }

    /**
     * @brief Method to test resetTripB().
     */
    @Test
    public void test_resetTripB() throws Exception {
        mTripServiceInterfaceManager.resetTripB();
    }

    /**
     * @brief Method to test resetTripB() with tripServiceInterface null.
     */
    @Test
    public void test_resetTripB_tripServiceInterfaceNull() throws Exception {
        setPrivateField("mTripServiceInterface", null);
        mTripServiceInterfaceManager.resetTripB();
    }

    @Test
    public void testAddDetailsModelNotifier() throws Exception {
        mTripServiceInterfaceManager.addDetailsModelNotifier(iTripDetailModelNotify);
    }

    @Test
    public void testRemoveDetailsModelNotifier() throws Exception {
        mTripServiceInterfaceManager.removeDetailsModelNotifier(iTripDetailModelNotify);
    }

    @Test
    public void testAddModelNotifier() throws Exception {
        mTripServiceInterfaceManager.addModelNotifier(new TripBWidgetModel());
    }


    /**
     * @brief Method to test handelTripBTravelTime() method with distance unit.
     */
    @Test
    public void test_handelTripBTravelTime() throws Exception {
        Method method = mTripServiceInterfaceManager.getClass().getDeclaredMethod("handelTripBTravelTime");
        method.setAccessible(true);
        method.invoke(mTripServiceInterfaceManager);
    }

    /**
     * @brief Method to test handelTripBTravelTime() method with distance unit.
     */
    @Test
    public void test_handelTripATravelTime() throws Exception {
        Method method = mTripServiceInterfaceManager.getClass().getDeclaredMethod("handelTripATravelTime");
        method.setAccessible(true);
        method.invoke(mTripServiceInterfaceManager);
    }

    /**
     * @brief Method to test notifyFuelTotalDistance().
     */
    @Test
    public void test_notifyFuelTotalDistance() throws Exception {
        mTripServiceInterfaceManager.notifyFuelTotalDistance(12.1f);
    }

    /**
     * @brief Method to test notifyFuelAverageEconomy().
     */
    @Test
    public void test_notifyFuelAverageEconomy() throws Exception {
        mTripServiceInterfaceManager.notifyFuelAverageEconomy(12.1f);
    }

    /**
     * @brief Method to test notifyFuelCurrentEconomy().
     */
    @Test
    public void test_notifyFuelCurrentEconomy() throws Exception {
        mTripServiceInterfaceManager.notifyFuelCurrentEconomy(12.1f);
    }

    /**
     * @brief Method to test notifyFuelRange().
     */
    @Test
    public void test_notifyFuelRange() throws Exception {
        mTripServiceInterfaceManager.notifyFuelRange(12);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeHour().
     */
    @Test
    public void test_notifyTripBTravelTimeHour() throws Exception {
        mTripServiceInterfaceManager.notifyTripBTravelTimeHour(12);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeMinute().
     */
    @Test
    public void test_notifyTripBTravelTimeMinute() throws Exception {
        mTripServiceInterfaceManager.notifyTripBTravelTimeMinute(12);
    }

    /**
     * @brief Method to test notifyTripBTravelTimeSecond().
     */
    @Test
    public void test_notifyTripBTravelTimeSecond() throws Exception {
        mTripServiceInterfaceManager.notifyTripBTravelTimeSecond(12);
    }

    /**
     * @brief Method to test notifyTripATravelTimeHour().
     */
    @Test
    public void test_notifyTripATravelTimeHour() throws Exception {
        mTripServiceInterfaceManager.notifyTripATravelTimeHour(12);
    }

    /**
     * @brief Method to test notifyTripATravelTimeMinute().
     */
    @Test
    public void test_notifyTripATravelTimeMinute() throws Exception {
        mTripServiceInterfaceManager.notifyTripATravelTimeMinute(12);
    }

    /**
     * @brief Method to test notifyTripATravelTimeSecond().
     */
    @Test
    public void test_notifyTripATravelTimeSecond() throws Exception {
        mTripServiceInterfaceManager.notifyTripATravelTimeSecond(12);
    }


    /**
     * @brief Method to test notifyDistanceUnit().
     */
    @Test
    public void test_notifyDistanceUnit() throws Exception {
        mTripServiceInterfaceManager.notifyDistanceUnit(12);
    }


    /**
     * @brief Method to test notifySpeedUnit().
     */
    @Test
    public void test_notifySpeedUnit() throws Exception {
        mTripServiceInterfaceManager.notifySpeedUnit(12);
    }

    /**
     * @brief Method to test notifyTripBAverageSpeed().
     */
    @Test
    public void test_notifyTripBAverageSpeed() throws Exception {
        mTripServiceInterfaceManager.notifyTripBAverageSpeed(12);
    }

    /**
     * @brief Method to test notifyFuelConsumptionUnit().
     */
    @Test
    public void test_notifyFuelConsumptionUnit() throws Exception {
        mTripServiceInterfaceManager.notifyFuelConsumptionUnit(12);
    }

    /**
     * @brief Method to test notifyTripAAverageSpeed().
     */
    @Test
    public void test_notifyTripAAverageSpeed() throws Exception {
        mTripServiceInterfaceManager.notifyTripAAverageSpeed(12);
    }

    /**
     * @brief Method to test notifyTripBAverageFuelConsumption().
     */
    @Test
    public void test_notifyTripBAverageFuelConsumption() throws RemoteException {
        mTripServiceInterfaceManager.notifyTripBAverageFuelConsumption(12.2f);
    }

    /**
     * @brief Method to test notifyTripAAverageFuelConsumption().
     */
    @Test
    public void test_notifyTripAAverageFuelConsumption() throws RemoteException {
        mTripServiceInterfaceManager.notifyTripAAverageFuelConsumption(12.2f);
    }

    /**
     * @brief Method to test notifyTripADistance().
     */
    @Test
    public void test_notifyTripADistance() throws RemoteException {
        mTripServiceInterfaceManager.notifyTripADistance(12.2f);
    }

    /**
     * @brief Method to test notifyTripBDistance().
     */
    @Test
    public void test_notifyTripBDistance() throws RemoteException {
        mTripServiceInterfaceManager.notifyTripBDistance(12.2f);
    }

    /**
     * @brief Method to test notifyRange().
     */
    @Test
    public void test_notifyRange() throws RemoteException {
        mTripServiceInterfaceManager.notifyRange(12);
    }

    /**
     * @brief Method to test notifyCurrentFuelConsumption().
     */
    @Test
    public void test_notifyCurrentFuelConsumption() throws RemoteException {
        mTripServiceInterfaceManager.notifyCurrentFuelConsumption(12.1f);
    }

    /**
     * @brief Method to test notifyTotalDistance().
     */
    @Test
    public void test_notifyTotalDistance() throws RemoteException {
        mTripServiceInterfaceManager.notifyTotalDistance(12.1f);
    }

    /**
     * @brief Method to test removeModelNotifier().
     */
    @Test
    public void test_removeModelNotifier() throws RemoteException {
        mTripServiceInterfaceManager.removeModelNotifier(mITripWidgetModelNotify);
    }

}