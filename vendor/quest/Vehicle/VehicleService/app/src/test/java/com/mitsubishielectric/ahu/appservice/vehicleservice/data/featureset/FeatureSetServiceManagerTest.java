package com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset;


import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({FeatureSetServiceManager.class, ComfortSeatServiceManager.class,
        HvacServiceManager.class})
public class FeatureSetServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    private  FeatureSetServiceManager mFeatureSetServiceManager ;


    /**
     * Member variable to hold the instance of Hvac Feature availability.
     */
    private HashMap<Integer, Boolean> mHvacSubfunctionMap;

    /**
     * Member variable to hold the instance of Comfort Feature availability.
     */
    private ConcurrentHashMap<Integer, Object> mComfortFeatureMap = new ConcurrentHashMap<>();

    /**
     * Member variable to hold the instance of Control options availability.
     */
    private HashMap<Integer, Boolean> mControlOptionMap;

    /**
     * Member variable to hold the instance of Vsm features availability.
     */
    private HashMap<Integer, Object> mVsmFeaturesMap;
    /**
     * Mock Instance of Context class.
     */
    @Mock
    private Context mContext;

    @Mock
    ComfortSeatServiceManager comfortSeatServiceManager;

    /**
     * Mock variable to hold the instance on IFeatureSetService.
     */
    @Mock
    private IFeatureSetService mIFeatureSetService;

    /**
     * Mock Variable to store object of Util.
     */
    @Mock
    private Util mUtil;


    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mFeatureSetServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mFeatureSetServiceManager, value);

    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneServiceManager
     */
    private Object createInnerClassobject( String innerClassName ) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.vehicleservice.data.FeatureSetServiceManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(FeatureSetServiceManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mFeatureSetServiceManager);
    }
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(comfortSeatServiceManager);
        setPrivateField("mIFeatureSetService",mIFeatureSetService);
    }


    /**
     * @brief Private method to create Object of FeatureSetServiceManager
     */
    @Test
    public void testgetInstance() {
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        Assert.assertNotNull(mFeatureSetServiceManager);
    }

    /**
     * @brief Method to get HvacSubfunctionMap.
     */

    @Test
    public void testgetHvacSubfunctionMap() {
        mHvacSubfunctionMap = new HashMap<>();
        mHvacSubfunctionMap = mFeatureSetServiceManager.getHvacSubfunctionMap();
        Assert.assertNotNull(mHvacSubfunctionMap);
    }
    /**
     * @brief Method to get ComfortFeatureMap.
     */

    @Test
    public void testgetComfortFeatureMap() {

        mComfortFeatureMap = mFeatureSetServiceManager.getComfortFeatureMap();
        Assert.assertNotNull(mComfortFeatureMap);
    }

    /**
     * @brief Method to get ControlOptionMap.
     */
    @Test
    public void testgetControlOptionMap() {
        mControlOptionMap = new HashMap<>();
        mControlOptionMap = mFeatureSetServiceManager.getControlOptionMap();
        Assert.assertNotNull(mControlOptionMap);
    }

    /**
     * @brief Method to get VsmFeaturesMap.
     */
    @Test
    public void testgetVsmFeaturesMap() {
        mVsmFeaturesMap = new HashMap<>();
        mVsmFeaturesMap = mFeatureSetServiceManager.getVsmFeaturesMap();
        Assert.assertNotNull(mVsmFeaturesMap);
    }

    /**
     * @brief Method to test bindFeatureSetService.
     */
    @Test
    public void testbindFeatureSetService() {
        mFeatureSetServiceManager.bindFeatureSetService(mContext);
    }

    /**
     * @brief Method to test onServiceConnected.
     */
    @Test
    public void testonServiceConnected() throws  Exception{
        HvacServiceManager hvacServiceManager = Mockito.mock(HvacServiceManager.class);
        PowerMockito.mockStatic(HvacServiceManager.class);
        when(HvacServiceManager.getInstance()).thenReturn(hvacServiceManager);
        Method onServiceConnected=mFeatureSetServiceManager.getClass()
                .getDeclaredMethod("onServiceConnected", ComponentName.class,
                        IBinder.class);
        IBinder iBinder=mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(mFeatureSetServiceManager,null,iBinder);
    }

    /**
     * @brief Method to test onServiceConnected with Vehicle Model DT25.
     */
    @Test
    public void test_onServiceConnected_dT25() throws  Exception{
        HvacServiceManager hvacServiceManager = Mockito.mock(HvacServiceManager.class);
        PowerMockito.mockStatic(HvacServiceManager.class);
        when(HvacServiceManager.getInstance()).thenReturn(hvacServiceManager);
        mUtil = new Util();
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.DT);
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
                VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE);
        Method onServiceConnected = mFeatureSetServiceManager.getClass()
                .getDeclaredMethod("onServiceConnected", ComponentName.class,IBinder.class);
        IBinder iBinder= mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(mFeatureSetServiceManager,null,iBinder);
    }

    /**
     * @brief Method to test onServiceConnected with vehicle model WL23.
     */
    @Test
    public void test_onServiceConnected_wL23() throws  Exception{
        HvacServiceManager hvacServiceManager = Mockito.mock(HvacServiceManager.class);
        PowerMockito.mockStatic(HvacServiceManager.class);
        when(HvacServiceManager.getInstance()).thenReturn(hvacServiceManager);
        mUtil = new Util();
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE);
        mUtil.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
                VsmServiceInterfaceConstants.ModelYear.TWENTYTHREE);
        Method onServiceConnected = mFeatureSetServiceManager.getClass()
                .getDeclaredMethod("onServiceConnected", ComponentName.class,
                        IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        onServiceConnected.invoke(mFeatureSetServiceManager,null,iBinder);
    }


    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Method onServiceConnected=mFeatureSetServiceManager.getClass()
                .getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName=mock(ComponentName.class);
        onServiceConnected.invoke(mFeatureSetServiceManager,componentName);
    }

    /**
     * @brief Method to test requestVsmFeaturesAvailability.
     */
    @Test
    public void testrequestComfortFeatureAvailability() throws Exception {
        Method requestVsmFeaturesAvailability=mFeatureSetServiceManager.getClass().getDeclaredMethod("requestComfortFeatureAvailability");

        requestVsmFeaturesAvailability.setAccessible(true);

        requestVsmFeaturesAvailability.invoke(mFeatureSetServiceManager);
    }

    /**
     * @brief Method to test requestVsmFeaturesAvailability.
     */
    @Test
    public void testrequestVsmFeaturesAvailability() throws Exception {
        Method requestVsmFeaturesAvailability=mFeatureSetServiceManager.getClass().getDeclaredMethod("requestVsmFeaturesAvailability");

        requestVsmFeaturesAvailability.setAccessible(true);

        requestVsmFeaturesAvailability.invoke(mFeatureSetServiceManager);
    }

    /**
     * @brief Method to test isControlTabAvailable.
     */
    @Test
    public void test_isControlTabAvailable() {
        mFeatureSetServiceManager.isControlTabAvailable();
    }

    /**
     * @brief Method to test getAuxFeatureValue.
     */
    @Test
    public void test_getAuxFeatureValue() {
       int auxFeatureValue = mFeatureSetServiceManager.getAuxFeatureValue();
       Assert.assertEquals(0, auxFeatureValue);
    }

    /**
     * @brief Method to test getAuxFeatureValue with exception.
     */
    @Test
    public void test_getAuxFeatureValue_exception() throws RemoteException {
        when(mIFeatureSetService.getIntFeature(
                FeatureSet.FEATURE_AUX_SWITCH_TYPE.getFeatureId()))
                .thenThrow(new RemoteException());
        mFeatureSetServiceManager.getAuxFeatureValue();
    }

    /**
     * @brief Method to test isControlFunctionAvailable.
     */
    @Test
    public void test_isControlFunctionAvailable() {
        boolean auxFeatureValue = mFeatureSetServiceManager
                .isControlFunctionAvailable(12);
        Assert.assertFalse(auxFeatureValue);
    }

    /**
     * @brief Method to test requestCameraListFunctionAvailability.
     */
    @Test
    public void test_requestCameraListFunctionAvailability() {
        mFeatureSetServiceManager
                .requestCameraListFunctionAvailability();
    }

    /**
     * @brief Method to test getComfortShortcutOptionMap.
     */
    @Test
    public void test_getComfortShortcutOptionMap() {
        mFeatureSetServiceManager
                .getComfortShortcutOptionMap();
    }

    /**
     * @brief Method to test getControlsShortcutOptionMap.
     */
    @Test
    public void test_getControlsShortcutOptionMap() {
        mFeatureSetServiceManager
                .getControlsShortcutOptionMap();
    }
}