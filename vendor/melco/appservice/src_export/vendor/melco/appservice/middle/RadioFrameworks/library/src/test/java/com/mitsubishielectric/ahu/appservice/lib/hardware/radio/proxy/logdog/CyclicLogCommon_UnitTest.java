package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogConstId;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.test.IBinderStub;
import com.test.TestUtils;

@RunWith(RobolectricTestRunner.class )
@PrepareForTest(LogdogCyclic.class)
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class CyclicLogCommon_UnitTest {

    /*
     * UnitTest_terminateManager_1
     */
    @Test
    public void UnitTest_terminateManager_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogCommon.terminateManager();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_initializeService_1
     */
    @Test
    public void UnitTest_initializeService_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogCommon.initializeService();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_terminateService_1
     */
    @Test
    public void UnitTest_terminateService_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            CyclicLogCommon.terminateService();
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_extendedFrameworkApiBadValue_1
     */
    @Test
    public void UnitTest_extendedFrameworkApiBadValue_1() throws Exception {
        boolean result = true;
        final int ARGUMENT_NO = 1;
        final int ARGUMENT_VALUE = 0;
        set_enable_log_cyclic(true);

        try {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, ARGUMENT_NO, ARGUMENT_VALUE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_extendedFrameworkApiBadValue_2
     */
    @Test
    public void UnitTest_extendedFrameworkApiBadValue_2() throws Exception {
        boolean result = true;
        final int ARGUMENT_NO = 1;
        final int ARGUMENT_VALUE = 0;
        set_enable_log_cyclic(false);

        try {
            CyclicLogCommon.extendedFrameworkApiBadValue(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_OPENDIAGSESSION, ARGUMENT_NO, ARGUMENT_VALUE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_extendedFrameworkApiErrorRoute_1
     */
    @Test
    public void UnitTest_extendedFrameworkApiErrorRoute_1() throws Exception {
        boolean result = true;
        final int ROUTE_NO = 0;
        set_enable_log_cyclic(true);

        try {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART, ROUTE_NO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_extendedFrameworkApiErrorRoute_2
     */
    @Test
    public void UnitTest_extendedFrameworkApiErrorRoute_2() throws Exception {
        boolean result = true;
        final int ROUTE_NO = 0;
        set_enable_log_cyclic(false);

        try {
            CyclicLogCommon.extendedFrameworkApiErrorRoute(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART, ROUTE_NO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiResult_1
     */
    @Test
    public void UnitTest_halApiResult_1() throws Exception {
        boolean result = true;
        final int RESULT_NO = 0;
        set_enable_log_cyclic(true);

        try {
            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART, RESULT_NO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiResult_2
     */
    @Test
    public void UnitTest_halApiResult_2() throws Exception {
        boolean result = true;
        final int RESULT_NO = 0;
        set_enable_log_cyclic(false);

        try {
            CyclicLogCommon.halApiResult(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART, RESULT_NO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiEndCommunication_1
     */
    @Test
    public void UnitTest_halApiEndCommunication_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);

        try {
            CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiEndCommunication_2
     */
    @Test
    public void UnitTest_halApiEndCommunication_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(false);

        try {
            CyclicLogCommon.halApiEndCommunication(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiEndCommunication_1
     */
    @Test
    public void UnitTest_otherMoudleApiEndCommunication_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);

        try {
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_halApiEndCommunication_2
     */
    @Test
    public void UnitTest_otherMoudleApiEndCommunication_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(false);

        try {
            CyclicLogCommon.otherMoudleApiEndCommunication(LogConstId.LOGID_FUNC_BROADCASTRADIOSERVICE_RESTART);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * RadioCyclicLogクラスのプライベートフィールド変数のENABLE_LOG_CYCLIC
     */
    private void set_enable_log_cyclic(boolean enable_log_cyclic) throws Exception {
        Field field = RadioCyclicLog.class.getDeclaredField("ENABLE_LOG_CYCLIC");
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.PRIVATE & ~Modifier.FINAL);
        field.set(null, enable_log_cyclic);
    }
}
