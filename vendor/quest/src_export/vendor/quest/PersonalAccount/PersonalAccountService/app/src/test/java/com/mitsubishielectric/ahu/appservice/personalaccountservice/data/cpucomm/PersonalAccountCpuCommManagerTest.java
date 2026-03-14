/**
 * @file PersonalAccountDatabaseTest.java
 * @brief Test class for PersonalAccountDatabase.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.PersonalAccountService;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountVehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Timer;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NOTIFY_RECALL_RESPONSE;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountCpuCommManager.class, CpuComManager.class, VehicleFuncServiceManager.class, PersonalAccountVehicleConfigManager.class})
public class PersonalAccountCpuCommManagerTest extends TestCase {

    /**
     * Instance of PersonalAccountCpuCommManager
     */
    @Mock
    PersonalAccountCpuCommManager personalAccountCpuCommManager;

    /**
     * Instance of LogUtility
     */ @Mock
    LogUtility mLogUtility;

    /**
     * Instance of IPersonalAccountCpuComServiceListener
     */
    @Mock
    IPersonalAccountCpuComServiceListener iCpuComServiceListener;

    /**
     * Instance of PersonalAccountVehicleConfigManager
     */
    @Mock
    PersonalAccountVehicleConfigManager personalAccountVehicleConfigManager;

    /**
     * Instance of CpuComManager
     */
    @Mock
    CpuComManager cpuComManager;

    /**
     * Method to initialize all objects. It run before the test begins.
     */
    @Before
    public void setup() throws Exception {
//         PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(PersonalAccountVehicleConfigManager.class);
        PowerMockito.mockStatic(CpuComManager.class);
//        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
//                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        //suppress(constructor(PersonalAccountCpuCommManager.class));
        //  PowerMockito.mockStatic(ICpuComServiceListener.class);
        // PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        //PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(logUtility);
        personalAccountCpuCommManager = PersonalAccountCpuCommManager.getInstance();
        when(PersonalAccountVehicleConfigManager.getInstance()).thenReturn(personalAccountVehicleConfigManager);
        PowerMockito.when(personalAccountVehicleConfigManager
                .getVehicleModelString()).thenReturn(PersonalAccountConstants.VehicleModel.G_CHEROKEE);
        cpuComManager = new CpuComManager();
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        //setPrivateField("mLogUtility",mLogUtility);
    }

    /**
     * @brief Method to test sendMemorySeatActivationRequest()
     */
    @Test
    public void test_sendMemorySeatActivationRequest() throws Exception {
        personalAccountCpuCommManager.sendMemorySeatActivationRequest(1);
    }

    /**
     * @brief Method to test setPrivateField()
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, value);
    }

    /**
     * @brief Method to test setPrivateMethod()
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInnerClass()
     */
    public Object getInnerClass(String fieldName) throws Exception {
        Field field = PersonalAccountService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(personalAccountCpuCommManager);
    }

    /**
     * @brief Method to test getPassengerCommand()
     */
    @Test
    public void test_getPassengerCommand() {
        personalAccountCpuCommManager.getPassengerCommand();
    }

    /**
     * @brief Method to test cancelTimerMemorySeatNotPressed()
     */
    @Test
    public void test_cancelTimerMemorySeatNotPressed() throws Exception {
        Timer mMemoryCallTimerForNotPressed = new Timer();
        Field field = personalAccountCpuCommManager.getClass().getDeclaredField("mMemoryCallTimerForNotPressed");
        field.setAccessible(true);
        field.set(personalAccountCpuCommManager, mMemoryCallTimerForNotPressed);

        personalAccountCpuCommManager.cancelTimerMemorySeatNotPressed();
    }

    /**
     * @brief Method to test getPersonalAccountDataChangeCommandWl()
     */
    @Test
    public void test_getPersonalAccountDataChangeCommandWl() {
        personalAccountCpuCommManager.getPersonalAccountDataChangeCommandWl();
    }

    /**
     * @brief Method to test getBatteryResetResponseCommand()
     */
    @Test
    public void test_getBatteryResetResponseCommand() {
        personalAccountCpuCommManager.getBatteryResetResponseCommand();
    }

    /**
     * @brief Method to test getPersonalAccountDataChangeCommand()
     */
    @Test
    public void testgetPersonalAccountDataChangeCommand() {
        personalAccountCpuCommManager.getPersonalAccountDataChangeCommand();
    }

    /**
     * @brief Method to test getInnerClass()
     */
    @Test
    public void testgetPersonalAccountProfileManagementCommand() {
        personalAccountCpuCommManager.getPersonalAccountProfileManagementCommand();
    }

    /**
     * @brief Method to test getDriverCommand()
     */
    @Test
    public void test_getDriverCommand() {
        personalAccountCpuCommManager.getDriverCommand();
    }

    /**
     * @brief Method to test timerForMemorySeatNotPressed()
     */
    @Test
    public void test_timerForMemorySeatNotPressed() {
        personalAccountCpuCommManager.timerForMemorySeatNotPressed();
    }

    /**
     * @brief Method to test isCpuServiceConnected()
     */
    @Test
    public void test_isCpuServiceConnected() throws Exception {
        Method method = setPrivateMethod("isCpuServiceConnected");
        method.invoke(personalAccountCpuCommManager);
    }

    /**
     * @brief Method to test notifyRecallResponse()
     */
    @Test
    public void test_notifyBatteryResponse() throws Exception {
        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyRecallResponse", byte.class);
        method.setAccessible(true);
        byte a = 00;

        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);

        method.invoke(personalAccountCpuCommManager, a);
    }

    /**
     * @brief Method to test notifyBatteryRemovalStatus()
     */
    @Test
    public void test_notifyBatteryRemovalStatus() throws Exception {
        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyBatteryRemovalStatus", byte[].class);
        method.setAccessible(true);
        byte[] a = new byte[1];
        a[0] = 1;

        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);

        method.invoke(personalAccountCpuCommManager, a);
    }

    /**
     * @brief Method to test notifyDriverActionResponse()
     */
    @Test
    public void test_notifyPassengerActionResponse() throws Exception {
        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPassengerActionResponse", byte[].class);
        method.setAccessible(true);
        byte[] a = new byte[1];
        a[0] = 1;

        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);

        method.invoke(personalAccountCpuCommManager, a);
    }

    /**
     * @brief Method to test notifyDriverActionResponse()
     */
    @Test
    public void test_notifyDriverActionResponse() throws Exception {
        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyDriverActionResponse", byte[].class);
        method.setAccessible(true);
        byte[] a = new byte[1];
        a[0] = 1;

        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);

        method.invoke(personalAccountCpuCommManager, a);
    }

    /**
     * @brief Method to test getDriverRecallResponse()
     */
    @Test
    public void test_getDriverRecallResponse() throws Exception {
        Method method = setPrivateMethod("getDriverRecallResponse");
        method.invoke(personalAccountCpuCommManager);
    }

    /**
     * @brief Method to test getGeolocationValue()
     */
    @Test
    public void test_getGeolocationValue_inactive() throws Exception {
        Method method = setPrivateMethod("getGeolocationValue", int.class);
        method.invoke(personalAccountCpuCommManager, 0);
    }

    /**
     * @brief Method to test getGeolocationValue()
     */
    @Test
    public void test_getGeolocationValue_active() throws Exception {
        Method method = setPrivateMethod("getGeolocationValue", int.class);
        method.invoke(personalAccountCpuCommManager, 1);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {0, 1, 2};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_five() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {1, 1, 2, 3, 4, 1, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_2() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {1, 1, 2, 3, 4, 0, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_3() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {2, 1, 2, 8, 3, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_4() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {3, 1, 2, 8, 3, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_5() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {2, 4, 2, 8, 1, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_6() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {1, 4, 2, 8, 1, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_7() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 8, 1, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_8() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 8, 6, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 9);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_9() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 8, 6, 1, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_10() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 1, 8, 1, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_11() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 1, 8, 2, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_12() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 1, 8, 5, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_13() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 0, 1, 1, 2, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse three()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_14() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 1, 2, 8, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_15() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 1, 9, 8, 6, 7};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test notifyPersonalAccountDataChangeResponse()
     */
    @Test
    public void test_notifyPersonalAccountDataChangeResponse_16() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);

        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        byte[] data = {6, 4, 2, 6, 9, 8, 6, 1};

        Method method = personalAccountCpuCommManager.getClass().getDeclaredMethod("notifyPersonalAccountDataChangeResponse", byte[].class, int.class);
        method.setAccessible(true);
        method.invoke(personalAccountCpuCommManager, data, 3);
    }

    /**
     * @brief Method to test sendCommand()
     */
    @Test(expected = NullPointerException.class)
    public void test_sendCommand() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mCpuServiceConnected");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, true);

        personalAccountCpuCommManager.sendCommand(cpuCommand);
    }

    /**
     * @brief Method to test sendBatteryResetReq()
     */
    @Test
    public void test_sendBatteryResetReq() throws Exception {
        personalAccountCpuCommManager.sendBatteryResetReq();
    }

    /**
     * @brief Method to test sendClearPersonalDataReq()
     */
    @Test
    public void test_sendClearPersonalDataReq() throws Exception {
        personalAccountCpuCommManager.sendClearPersonalDataReq();
    }

    /**
     * @brief Method to test sendCommand null()
     */
    @Test
    public void test_sendCommand_null() throws Exception {
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mCpuServiceConnected");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, true);

        personalAccountCpuCommManager.sendCommand(null);
    }

    /**
     * @brief Method to test sendCommand()
     */
    @Test
    public void test_sendCommand_else() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mCpuServiceConnected");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, false);

        personalAccountCpuCommManager.sendCommand(null);
    }

    /**
     * @brief Method to test clearVehicleCpuComListener()
     */
    @Test
    public void test_clearVehicleCpuComListener_null() throws Exception {
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, null);

        personalAccountCpuCommManager.clearVehicleCpuComListener();
    }

    /**
     * @brief Method to test clearVehicleCpuComListener()
     */
    @Test
    public void test_clearVehicleCpuComListener() throws Exception {
        ArrayList<IPersonalAccountCpuComServiceListener> mPersonalAccountCpuComServiceListeners =
                new ArrayList<>();
        mPersonalAccountCpuComServiceListeners.add(iCpuComServiceListener);
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mPersonalAccountCpuComServiceListeners");
        privateField.setAccessible(true);
        privateField.set(personalAccountCpuCommManager, mPersonalAccountCpuComServiceListeners);
        personalAccountCpuCommManager.clearVehicleCpuComListener();
    }

    /**
     * @brief Method to test onReceiveCmd()
     */
    @Test
    public void test_mCpuComServiceListener() throws Exception {
        CpuCommand cpuCommand = mock(CpuCommand.class);
        int[] cpuSubCommands = {03, 02, 01, 00, 80, NOTIFY_RECALL_RESPONSE, 128};
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(personalAccountCpuCommManager);
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object, cpuCommand);
        byte[] data = {0, 1, 0};
        cpuCommand.data = data;
        for (int i : cpuSubCommands) {
            cpuCommand.subCmd = i;
            method.invoke(object, cpuCommand);
        }
    }

    /**
     * @brief Method to test mCpuComServiceErrorListener()
     */
    @Test
    public void test_mCpuComServiceErrorListener() throws Exception {
        Field privateField = personalAccountCpuCommManager.getClass().getDeclaredField("mCpuComServiceErrorListener");
        privateField.setAccessible(true);
    }

    /**
     * @brief Method to test subscribeVehicleCpuComListener()
     */
    @Test
    public void test_subscribeVehicleCpuComListener() throws Exception {
        personalAccountCpuCommManager.subscribeVehicleCpuComListener(iCpuComServiceListener);
    }

    /**
     * @brief Method to test subscribeVehicleCpuComListener()
     */
    @Test
    public void test_subscribeVehicleCpuComListener_null() throws Exception {
        personalAccountCpuCommManager.subscribeVehicleCpuComListener(null);
    }

    /**
     * @brief Method to test getMemorySeatNotification()
     */
    @Test
    public void test_getMemorySeatNotification() throws Exception {
        personalAccountCpuCommManager.getMemorySeatNotification();
    }



    /**
     * @brief Method to test sendPersonalAccountProfileManagementReq()
     */
    @Test
    public void test_sendPersonalAccountProfileManagementReq() throws Exception {
        personalAccountCpuCommManager.sendPersonalAccountProfileManagementReq(0, 0);
    }

    /**
     * @brief Method to test sendRestoreSettingstoDefaultReq()
     */
    @Test
    public void test_sendRestoreSettingstoDefaultReq() throws Exception {
        personalAccountCpuCommManager.sendRestoreSettingstoDefaultReq();
    }

    /**
     * @brief Method to test sendResetForClearRestore()
     */
    @Test
    public void test_sendResetForClearRestore() throws Exception {
        personalAccountCpuCommManager.sendResetForClearRestore();
    }

    /**
     * @brief Method to test startSubcription()
     */
    @Test(expected = NullPointerException.class)
    public void test_startSubcription_null() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        IBinder iBinder = mock(IBinder.class);
        personalAccountCpuCommManager.startSubcription(iBinder);
    }

    /**
     * @brief Method to test startSubcription()
     */
    @Test(expected = NullPointerException.class)
    public void test_startSubcription() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        IBinder iBinder = mock(IBinder.class);
        personalAccountCpuCommManager.startSubcription(iBinder);
    }
}