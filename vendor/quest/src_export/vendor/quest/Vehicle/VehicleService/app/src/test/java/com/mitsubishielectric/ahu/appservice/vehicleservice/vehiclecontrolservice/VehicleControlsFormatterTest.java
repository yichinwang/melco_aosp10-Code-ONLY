/**
 * @file       VehicleControlsFormatterTest.java
 * @brief      This file contains the Junit test cases for VehicleControlsFormatter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin
 * 
 * */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountCloudDataManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;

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
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.logging.Handler;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.BODY_CNTRL3_STATUS_NOTIFICATION_SIZE;
import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for VehicleControlsFormatter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*" })
@PrepareForTest({Context.class,VehicleCpuComManager.class,VehiclePwrManager.class,VehicleCfgManager.class, IPersonalAccountListener.Stub.class,
        VehiclePwrManager.class,BodyCntrl3ResponseStructure.class,IVehiclePowerServiceListener.class,PersonalAccountSettingsManager.class,
        Context.class,AbstractCommand.class, TirePressureValue.class, VsmFormatter.class,
        ISystemStateListener.class,VsmServiceManager.class,LogUtility.class, IsmManager.class,
        TelematicSettingReq.class, PersonalAccountCloudDataManager.class})
public class VehicleControlsFormatterTest {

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
     * Variable to store instance of VsmServiceManager
     */
    @Mock
    VsmServiceManager mVsmServiceManager;


    /**
     * Variable to store object of BodyCntrl3ResponseStructure
     */
    @Mock
    BodyCntrl3ResponseStructure mBodyCntrl3ResponseStructure;

    /**
     * Variable to store object of vehicleControlsFormatter
     */
    VehicleControlsFormatter vehicleControlsFormatter;

    /**
     * Variable to store the mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * @brief Method to be called before a test case
     * @throws Exception : Exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);

        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(IPersonalAccountConnectedProfileListener
                .Stub.class));
        FieldSetter.setField(mVsmServiceManager,
                VsmServiceManager.class.getDeclaredField("sVehicVsmServiceManager"),
                mVsmServiceManager);
        PowerMockito.mockStatic(Handler.class);
        PowerMockito.whenNew(Handler.class).withNoArguments().thenReturn(mHandler);
        PowerMockito.mockStatic(PersonalAccountCloudDataManager.class);
        PowerMockito.mockStatic(PersonalAccountSettingsManager.class);

        PersonalAccountSettingsManager personalAccountSettingsManager=mock(PersonalAccountSettingsManager.class);
        when(PersonalAccountSettingsManager.getInstance()).thenReturn(personalAccountSettingsManager);
        vehicleControlsFormatter = new VehicleControlsFormatter();

    }

    /**
     * @brief Method to test SetContext.
     * @throws Exception : exception
     */
    @Test
    public void testSetContext() throws Exception {
        vehicleControlsFormatter.setContext(mContext);
    }

    /**
     * @brief Method to test subscribeControlsDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeControlsDataChangeListener() throws Exception {
        IVehicleControlsDataChangeNotify listener = mock(IVehicleControlsDataChangeNotify.class);
        vehicleControlsFormatter.subscribeControlsDataChangeListener(listener);
    }

    /**
     * @brief Method to test unsubscribeControlsDataChangeListener.
     * @throws Exception : exception
     */
    @Test
    public void testUnsubscribeControlsDataChangeListener() throws Exception {
        IVehicleControlsDataChangeNotify listener = mock(IVehicleControlsDataChangeNotify.class);
        vehicleControlsFormatter.unsubscribeControlsDataChangeListener(listener);
    }

    /**
     * @brief Method to test subscribeVehiclePwrListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeVehiclePwrListener() throws Exception {
        Field field = vehicleControlsFormatter.getClass()
                .getDeclaredField("mVehiclePwrServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(vehicleControlsFormatter);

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

        vehicleControlsFormatter.subscribeVehiclePwrListener();
    }

    /**
     * @brief Method to test subscribeCpuComListener.
     * @throws Exception : exception
     */
    @Test
    public void testSubscribeCpuComListener() throws Exception {
        vehicleControlsFormatter.subscribeCpuComListener();
    }

//    /**
//     * @brief Method to test setEcMirrorStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetEcMirrorStatus() throws Exception {
//        FieldSetter.setField(mVsmServiceManager,
//                VsmServiceManager.class.getDeclaredField("sVehicVsmServiceManager"),
//                mVsmServiceManager);
//
//        VsmFormatter vsmFormatter = mock(VsmFormatter.class);
//        Field stepExprrField = VsmServiceManager.class.getDeclaredField("mVsmFormatter");
//        FieldSetter.setField(mVsmServiceManager, stepExprrField, vsmFormatter);
//
//        when(mVsmServiceManager.getTelemtaicSettingReq()).thenReturn(new TelematicSettingReq());
//
//        vehicleControlsFormatter.setEcMirrorStatus(VehicleControlServiceInterfaceConstants.EcMirrorStatus.OFF);
//    }

    /**
     * @brief Method to test setAutoTempContPressStatus.
     * @throws Exception : exception
     */
    @Test
    public void testSetTirePressureReqValue() throws Exception {
        FieldSetter.setField(mVsmServiceManager,
                VsmServiceManager.class.getDeclaredField("sVehicVsmServiceManager"),
                mVsmServiceManager);

        VsmFormatter vsmFormatter = mock(VsmFormatter.class);
        Field stepExprrField = VsmServiceManager.class.getDeclaredField("mVsmFormatter");
        FieldSetter.setField(mVsmServiceManager, stepExprrField, vsmFormatter);

        when(mVsmServiceManager.getTelemtaicSettingReq()).thenReturn(new TelematicSettingReq());

        //vehicleControlsFormatter.setTirePressureReqValue(0);

    }

//    /**
//     * @brief Method to test setTriModePressStatus.
//     * @throws Exception : exception
//     */
//    @Test
//    public void testSetTirePressureValue() throws Exception {
//        vehicleControlsFormatter.setTirePressureValue(new TirePressureValue(0, 0),true);
//    }

    /**
     * @brief Method to test setBodyCntrl3Command.
     * @throws Exception : exception
     */
    @Test
    public void testSetBodyCntrl3Command() throws Exception {
        when(mBodyCntrl3ResponseStructure.getEcMirrorStatus()).thenReturn((byte) 0);
        vehicleControlsFormatter.setBodyCntrl3Command(new byte[]{(byte) 0});
    }

    /**
     * @brief Method to test VehicleCpuComServiceListener.
     * @throws Exception : exception
     */
    @Test
    public void testVehicleCpuComServiceListener() throws Exception {
        Field field = vehicleControlsFormatter.getClass()
                .getDeclaredField("mVehicleCpuComServiceListener");
        field.setAccessible(true);
        Object privateField = field.get(vehicleControlsFormatter);

        Method method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, boolean.class);
        method.setAccessible(true);
        method.invoke(privateField, VehicleControlServiceConstants
                .ControlsCpuComKindConstants.WORKING_CONDITION, true);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, int.class);
        method.setAccessible(true);
        method.invoke(privateField, 0, 0);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, String[].class);
        method.setAccessible(true);
        method.invoke(privateField, 0, new String[0]);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField,
                VehicleControlServiceConstants.ControlsCpuComKindConstants.BODY_CNTRL3_SETTING_STATUS,
                new byte[BODY_CNTRL3_STATUS_NOTIFICATION_SIZE]);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField,
                VehicleControlServiceConstants.ControlsCpuComKindConstants.GW_B_1_SETTING_STATUS,
                new byte[BODY_CNTRL3_STATUS_NOTIFICATION_SIZE]);

        method = privateField.getClass()
                .getDeclaredMethod("notifyData", int.class, byte[].class);
        method.setAccessible(true);
        method.invoke(privateField, 0, new byte[0]);
    }

    /**0
     * @brief Method to test HandleAcknowledgeTimerNotify.
     * @throws Exception : exception
     */
    @Test
    public void testHandleAcknowledgeTimerNotify() throws Exception {
        IVehicleControlsDataChangeNotify listener = mock(IVehicleControlsDataChangeNotify.class);
        vehicleControlsFormatter.subscribeControlsDataChangeListener(listener);
        Method privateMethod = vehicleControlsFormatter.getClass().
                getDeclaredMethod("handleAcknowledgeTimerNotify", int.class, int.class);
        privateMethod.setAccessible(true);
        for (int i = 1; i <= 50; i++) {
            privateMethod.invoke(vehicleControlsFormatter, i, 0);
        }
    }

}
