/**
 * @file       VehicleControlServiceManagerTest.java
 * @brief      This file contains the Junit test cases for VehicleControlServiceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import android.content.Context;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManagerTest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for VehicleControlServiceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({VehicleControlServiceManager.class, VehicleCpuComManager.class, VehicleCfgManager.class,FeatureSetServiceManager.class,
        VehiclePwrManager.class, Context.class, ISystemStateListener.class,AbstractCommand.class,
        VsmServiceManager.class, BodyCntrl3ResponseStructure.class, RadioB8SettingRequest.class,
        LogUtility.class, IPersonalAccountListener.Stub.class, IsmManager.class, TelematicSettingReq.class,VehicleControlsFormatter.class,Util.class,PersonalAccountSettingsManager.class})
public class VehicleControlServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store object of VehicleCpuComManager
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;


    @Mock
    VehicleControlsFormatter vehicleControlsFormatter;

    /**
     * Variable to store object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store object of RemoteCallbackList
     */
    @Mock
    RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList;

    /**
     * Variable to store instance of VsmServiceManager
     */
    @Mock
    VsmServiceManager mVsmServiceManager;

    /**
     * Variable to store instance of VsmFormatter
     */
    @Mock
    VsmFormatter mVsmFormatter;

    /**
     * Variable to store instance of VsmFormatter
     */
    @Mock
    Util mUtil;

    /**
     * Variable to store object of Context
     */
    VehicleControlServiceManager vehicleControlServiceManager;

    /**
     * Instance of the class.
     */
    FeatureSetServiceManager featureSetServiceManager;

    /**
     * Instance of the class.
     */
    @Mock
    LinkedHashMap<Integer, Boolean> controlOptionsMap;
    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = vehicleControlServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(vehicleControlServiceManager, value);

    }


    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        when(remoteCallbackList.beginBroadcast()).thenReturn(2);

        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        FieldSetter.setField(mVsmServiceManager,
                VsmServiceManager.class.getDeclaredField("sVehicVsmServiceManager"),
                mVsmServiceManager);

        PowerMockito.whenNew(VehicleControlsFormatter.class).withNoArguments().thenReturn(vehicleControlsFormatter);
        PowerMockito.whenNew(Util.class).withNoArguments().thenReturn(mUtil);

        vehicleControlServiceManager = VehicleControlServiceManager.getInstance();
        PowerMockito.mockStatic(FeatureSetServiceManager.class);
        featureSetServiceManager=PowerMockito.mock(FeatureSetServiceManager.class);
        when(FeatureSetServiceManager.getInstance()).thenReturn(featureSetServiceManager);
        when(featureSetServiceManager.requestShortcutControlFunctionAvailability()).thenReturn(controlOptionsMap);
        setPrivateField("mLoggerInstance",mLogUtility);
    }

    /**
     * @brief Method to test GetInstance.
     * @throws Exception : exception
     */
    @Test
    public void testGetInstance() throws Exception {

        VehicleControlServiceManager result = VehicleControlServiceManager.getInstance();
        Assert.assertEquals(vehicleControlServiceManager, result);
    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        vehicleControlServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test SetContext with null.
     * @throws Exception : exception
     */
    @Test
    public void testSetContextNull() throws Exception {
        vehicleControlServiceManager.setContext(null);
    }

    /**
     * @brief Method to test Subscribe.
     * @throws Exception : exception
     */
    @Test(expected = Exception.class)
    public void testSubscribe() throws Exception {
        IVehicleControlsServiceListener vehicleControlsServiceListener = mock(IVehicleControlsServiceListener.class);
        vehicleControlServiceManager.subscribe(vehicleControlsServiceListener);
    }

    /**
     * @brief Method to test subscribe.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeNull() throws Exception {
        vehicleControlServiceManager.subscribe(null);
    }

    /**
     * @brief Method to test Unsubscribe.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribe() throws Exception {
        IVehicleControlsServiceListener vehicleControlsServiceListener = mock(IVehicleControlsServiceListener.class);
        vehicleControlServiceManager.unsubscribe(vehicleControlsServiceListener);
    }

    /**
     * @brief Method to test unsubscribe.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeNull() throws Exception {
        vehicleControlServiceManager.unsubscribe(null);
    }

    /**
     * @brief Method to test subscribeControlServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeControlServiceListenerContains() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(VsmServiceInterfaceConstants.Kind
                    .EC_MIRROR_STATUS, new RemoteCallbackList());
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }

        IVehicleControlsServiceListener vehicleControlsServiceListener = mock(IVehicleControlsServiceListener.class);
        vehicleControlServiceManager.subscribeControlServiceListener(VsmServiceInterfaceConstants.Kind
                .EC_MIRROR_STATUS, vehicleControlsServiceListener);
    }

    /**
     * @brief Method to test subscribeVehicleControlServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeControlServiceListenerContainsNotContains() throws Exception {
        IVehicleControlsServiceListener vehicleControlsServiceListener = mock(IVehicleControlsServiceListener.class);
        vehicleControlServiceManager.subscribeControlServiceListener(VsmServiceInterfaceConstants.Kind
                .EC_MIRROR_STATUS, vehicleControlsServiceListener);
    }

    /**
     * @brief Method to test unsubscribeControlServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeControlServiceListener() throws Exception {
        IVehicleControlsServiceListener vehicleControlsServiceListener = mock(IVehicleControlsServiceListener.class);
        vehicleControlServiceManager.unsubscribeControlServiceListener(1, vehicleControlsServiceListener);
    }

    /**
     * @brief Method to test getEcMirrorStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetEcMirrorStatus() throws Exception {
        try {
            ConcurrentHashMap<Integer, Integer> mControlFucntionValueMap =  mock(ConcurrentHashMap.class);
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mControlFucntionValueMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, mControlFucntionValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        int result = vehicleControlServiceManager.getEcMirrorStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setEcMirrorStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetEcMirrorStatus() throws Exception {
        try {
            ConcurrentHashMap<Integer, Integer> mControlFucntionValueMap = mock(ConcurrentHashMap.class);
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mControlFucntionValueMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, mControlFucntionValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        TelematicSettingReq tele =mock(TelematicSettingReq.class);

        when(mVsmServiceManager.getTelemtaicSettingReq()).thenReturn(tele);
        Thread.sleep(1000);
        vehicleControlServiceManager.setEcMirrorStatus(VehicleControlServiceInterfaceConstants.EcMirrorStatus.LEVEL1,true);

    }

    /**
     * @brief Method to test getEcMirrorWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testGetEcMirrorWorkingCondition() throws Exception {
        boolean result = vehicleControlServiceManager.getEcMirrorWorkingCondition();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test SetTirePressureValue.
     * @throws Exception : exception
     */
    @Test
    public void testSetTirePressureValue() throws Exception {
        try {
            ConcurrentHashMap<Integer, Integer> mControlFucntionValueMap = mock(ConcurrentHashMap.class);
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mControlFucntionValueMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, mControlFucntionValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        vehicleControlServiceManager.setTirePressureValue(new TirePressureValue(0, 0),true);
    }

    /**
     * @brief Method to test GetPlacardTirePressure.
     * @throws Exception : exception
     */
    @Test
    public void testGetPlacardTirePressure() throws Exception {
        try {
            ConcurrentHashMap<Integer, Integer> mControlFucntionValueMap =  mock(ConcurrentHashMap.class);
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mControlFucntionValueMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, mControlFucntionValueMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        List<PlacardTirePressure> result = vehicleControlServiceManager.getUserPlacardTirePressure();
        Assert.assertEquals(result, result);
    }

    /**
     * @brief Method to test GetTirePressureWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testGetTirePressureWorkingCondition() throws Exception {
        int result = vehicleControlServiceManager.getTirePressureWorkingCondition();
       // Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test GetTirePressureAvailabilityStatus.
     * @throws Exception : exception
     */
    @Test
    public void testGetTirePressureAvailabilityStatus() throws Exception {
        boolean result = vehicleControlServiceManager.getTirePressureAvailabilityStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test GetControlsTabAvailability.
     * @throws Exception : exception
     */
    @Test
    public void testGetControlsTabAvailability() throws Exception {
        boolean result = vehicleControlServiceManager.getControlsTabAvailability();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test NotifyEcMirrorStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyEcMirrorStatus() throws Exception {
        vehicleControlServiceManager.notifyEcMirrorStatus(0);
    }

    /**
     * @brief Method to test NotifyEcMirrorWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyEcMirrorWorkingCondition() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(VsmServiceInterfaceConstants.Kind
                    .EC_MIRROR_STATUS, new RemoteCallbackList());
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        vehicleControlServiceManager.notifyEcMirrorWorkingCondition(true);
    }

    /**
     * @brief Method to test NotifyPlacardTirePressure.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyPlacardTirePressure() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT,
                    new RemoteCallbackList());
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }

        vehicleControlServiceManager.notifyPlacardTirePressure(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TIRE_FILL_ALERT, new PlacardTirePressure(0, 0));

    }

    /**
     * @brief Method to test NotifyTirePressureWorkingCondition.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyTirePressureWorkingCondition() throws Exception {
        try {
            HashMap<Integer, RemoteCallbackList> propertyCallBackHashMap = new HashMap<Integer,
                    RemoteCallbackList>();
            propertyCallBackHashMap.put(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TIRE_FILL_ALERT, new RemoteCallbackList());
            Field stepExprField = vehicleControlServiceManager.getClass().getDeclaredField("mPropertyCallBackHashMap");
            FieldSetter.setField(vehicleControlServiceManager, stepExprField, propertyCallBackHashMap);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, "Test", e.getMessage());
        }
        vehicleControlServiceManager.notifyWorkingCondition(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TIRE_FILL_ALERT, 0);
    }

    /**
     * @brief Method to test getVehicleCameraFavoriteStatus.
     */
    @Test
    public void test_getVehicleCameraFavoriteStatus() throws Exception {
        setPrivateField("mContext",mContext);
        vehicleControlServiceManager.getVehicleCameraFavoriteStatus(0);
    }
}
