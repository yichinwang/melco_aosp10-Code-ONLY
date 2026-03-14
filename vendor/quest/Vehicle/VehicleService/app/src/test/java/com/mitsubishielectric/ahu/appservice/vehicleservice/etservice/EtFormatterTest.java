/**
 * @file       EtFormatterTest.java
 * @brief      This file contains the Junit test cases for EtFormatter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate1ResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate3ResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.Climate8ResponseStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.IHvacDataChangeNotify;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.TelematicsClimateSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.RadioB8Request;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for EtFormatter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
@PrepareForTest({Context.class,PopupControlManager.class,VehicleCpuComManager.class,
        VehiclePwrManager.class,IVehiclePowerServiceListener.class,
        AbstractCommand.class})
public class EtFormatterTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of VehicleCpuComManager
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Variable to store object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store object of EtFormatter
     */
    EtFormatter etFormatter;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in EtFormatter class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = etFormatter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(etFormatter, value);

    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));

        etFormatter = new EtFormatter();

    }

    /**
     * @brief Method to test setContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        etFormatter.setContext(mContext);
    }

    /**
     * @brief Method to test subscribeVehiclePwrListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehiclePwrListener() throws Exception {
        Field field = etFormatter.getClass()
                .getDeclaredField("mVehiclePwrServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(etFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyAppStart");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppRestart");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppStop");
        method.setAccessible(true);
        method.invoke(privateField);

        method = privateField.getClass()
                .getDeclaredMethod("notifyAppResume");
        method.setAccessible(true);
        method.invoke(privateField);

        etFormatter.subscribeVehiclePwrListener();
    }

    /**
     * @brief Method to test subscribeVehicleCfgListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehicleCfgListener() throws Exception {

        Field field = etFormatter.getClass()
                .getDeclaredField("mVehicleCfgServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(etFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, VehicleServiceConstants.VehicleProxy.COUNTRY_CODE, 0);

        String vehicleModel = "";
        Field fieldReq = etFormatter.getClass()
                .getDeclaredField("mVehicleModelValue");
        FieldSetter.setField(etFormatter, fieldReq, vehicleModel);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, VehicleServiceConstants.VehicleProxy.TEMPERATURE_DISPLAY, 0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR, 0);

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", String.class, String.class);
        method.setAccessible(true);
        method.invoke(privateField, VehicleServiceConstants.VehicleProxy.VEHICLE_MODEL,
                "");

        method = privateField.getClass()
                .getDeclaredMethod("onConfigValueReceived", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField,0, 0);

        etFormatter.subscribeVehicleCfgListener();
    }

    /**
     * @brief Method to test subscribeCpuComListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeCpuComListener() throws Exception {
        setPrivateField("mVehicleModelValue","G.Cher");
        Field field = etFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(etFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, true);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, int.class);
        method.setAccessible(true);
        for(int i=18;i<=20;i++) {
            method.invoke(privateField, i, 0);
            method.invoke(privateField, i, -1000);

        }


        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, String[].class);
        method.setAccessible(true);
        method.invoke(privateField, 0, new String[0]);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField, 52, new byte[5]);



        etFormatter.subscribeCpuComListener();
    }

    /**
     * @brief Method to test IpcInterfaceManagerListener.
     * @throws Exception : exception
     */
    @Test
    public void testIpcInterfaceManagerListener() throws Exception {
        setPrivateField("mVehicleModelValue", "G.Cher");
        Field field = etFormatter.getClass()
                .getDeclaredField("mIpcInterfaceManagerListener");
        field.setAccessible(true);
        Object privateField = field.get(etFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, EtServiceConstants.EtCpuComKindConstants.WORKING_CONDITION, 1);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);

        for(int i=1;i<=3;i++) {
            method.invoke(privateField, i, new byte[20]);


        }
    }

        /**
         * @brief Method to test subscribeEtFormatListener.
         * @throws Exception : exception
         */
    @Test
    public void testSubscribeEtFormatListener() throws Exception {
        IEtFormatDataChangeNotify listener = mock(IEtFormatDataChangeNotify.class);
        etFormatter.subscribeEtFormatListener(listener);
    }

    /**
     * @brief Method to test unsubscribeEtFormatListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeEtFormatListener() throws Exception {
        IEtFormatDataChangeNotify listener = mock(IEtFormatDataChangeNotify.class);
        etFormatter.unsubscribeEtFormatListener(listener);
    }

    /**
     * @brief Method to test notifyStatus.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyStatus() throws Exception {
        etFormatter.notifyStatus(0, 0);
    }

    /**
     * @brief Method to test getTemperatureValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetTemperatureValueUK() throws Exception {
        boolean workingModeStatus = true;
        Field stepExprField = etFormatter.getClass().getDeclaredField("mWorkingModeStatus");
        FieldSetter.setField(etFormatter, stepExprField, workingModeStatus);

        int countryCode = VsmServiceInterfaceConstants.CountryCode.UNITED_KINGDOM;
        Field field = etFormatter.getClass().getDeclaredField("mCountryCodeValue");
        FieldSetter.setField(etFormatter, field, countryCode);

        Method privateMethod = etFormatter.getClass().
                getDeclaredMethod("getTemperatureValue");
        privateMethod.setAccessible(true);
        privateMethod.invoke(etFormatter);
    }

    /**
     * @brief Method to test setTemperatureUnit.
     * @throws Exception : exception
     */
    @Test
    public void testSetTemperatureValue() throws Exception {
        int unit = EtServiceInterfaceConstants.Unit.UNIT_CELSIUS;
        Method privateMethod = etFormatter.getClass().
                getDeclaredMethod("setTemperatureUnit", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(etFormatter, unit);
    }

    /**
     * @brief Method to test setTemperatureUnit.
     * @throws Exception : exception
     */
    @Test
    public void testSetTemperatureValueInvalid() throws Exception {
        int unit = EtServiceInterfaceConstants.Unit.INVALID;
        Method privateMethod = etFormatter.getClass().
                getDeclaredMethod("setTemperatureUnit", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(etFormatter, unit);
    }

    /**
     * @brief Method to test getTemperatureValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetTemperatureValueOtherCelsius() throws Exception {
        boolean workingModeStatus = true;
        Field stepExprField = etFormatter.getClass().getDeclaredField("mWorkingModeStatus");
        FieldSetter.setField(etFormatter, stepExprField, workingModeStatus);

        int unit = EtServiceInterfaceConstants.Unit.UNIT_CELSIUS;
        stepExprField = etFormatter.getClass().getDeclaredField("mExtTempUnit");
        FieldSetter.setField(etFormatter, stepExprField, unit);

        int countryCode = VsmServiceInterfaceConstants.CountryCode.BELGIUM;
        Field field = etFormatter.getClass().getDeclaredField("mCountryCodeValue");
        FieldSetter.setField(etFormatter, field, countryCode);

        Method privateMethod = etFormatter.getClass().
                getDeclaredMethod("getTemperatureValue");
        privateMethod.setAccessible(true);
        privateMethod.invoke(etFormatter);
    }

    /**
     * @brief Method to test getTemperatureValue.
     * @throws Exception : exception
     */
    @Test
    public void testGetTemperatureValueOtherFahrenheit() throws Exception {
        boolean workingModeStatus = true;
        Field stepExprField = etFormatter.getClass().getDeclaredField("mWorkingModeStatus");
        FieldSetter.setField(etFormatter, stepExprField, workingModeStatus);

        int unit = EtServiceInterfaceConstants.Unit.UNIT_FAHRENHEIT;
        stepExprField = etFormatter.getClass().getDeclaredField("mExtTempUnit");
        FieldSetter.setField(etFormatter, stepExprField, unit);

        int countryCode = VsmServiceInterfaceConstants.CountryCode.BELGIUM;
        Field field = etFormatter.getClass().getDeclaredField("mCountryCodeValue");
        FieldSetter.setField(etFormatter, field, countryCode);

        Method privateMethod = etFormatter.getClass().
                getDeclaredMethod("getTemperatureValue");
        privateMethod.setAccessible(true);
        privateMethod.invoke(etFormatter);
    }

    /**
     * @brief Method to test notifyConfigValue.
     * @throws Exception : exception
     */
    @Test
    public void testNotifyConfigValue() throws Exception {
        etFormatter.notifyConfigValue("kind", 0);
    }
}
