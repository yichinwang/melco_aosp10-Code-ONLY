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
public class RadioCyclicLog_UnitTest {

    /*
     * UnitTest_putString8Byte_1
     */
    @Test
    public void UnitTest_putString8Byte_1() throws Exception {
        RadioCyclicLog.RadioCyclicData radioCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE);
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            radioCyclicData.putString8Byte("test");
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_putString8Byte_2
     */
    @Test
    public void UnitTest_putString8Byte_2() throws Exception {
        RadioCyclicLog.RadioCyclicData radioCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE);
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            radioCyclicData.putString8Byte(null);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_putString16Byte_1
     */
    @Test
    public void UnitTest_putString16Byte_1() throws Exception {
        RadioCyclicLog.RadioCyclicData radioCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE);
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            radioCyclicData.putString16Byte("test");
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_putString16Byte_2
     */
    @Test
    public void UnitTest_putString16Byte_2() throws Exception {
        RadioCyclicLog.RadioCyclicData radioCyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_TUNE);
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            radioCyclicData.putString16Byte(null);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_initializeCyclicLog_1
     */
    @Test
    public void UnitTest_initializeCyclicLog1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_initializeCyclicLog_2
     */
    @Test
    public void UnitTest_initializeCyclicLog_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.initializeCyclicLog(LogdogCyclic.ID_ERROR);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_initializeCyclicLog_3
     */
    @Test
    public void UnitTest_initializeCyclicLog_3() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.initializeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_RadioServiceLog_1
     */
    @Test
    public void UnitTest_RadioServiceLog_1() throws Exception {
        boolean result = true;
        final String APPLICATION_NAME = "extendedradioframework";
        try {
            new RadioCyclicLog.RadioServiceLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, APPLICATION_NAME);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_RadioConnectionLog_1
     */
    @Test
    public void UnitTest_RadioConnectionLog_1() throws Exception {
        boolean result = true;
        final String APPLICATION_NAME = "extendedradioframework";
        try {
            new RadioCyclicLog.RadioConnectionLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, APPLICATION_NAME);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_terminateCyclicLog_1
     */
    @Test
    public void UnitTest_terminateCyclicLog_1() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_terminateCyclicLog_2
     */
    @Test
    public void UnitTest_terminateCyclicLog_2() throws Exception {
        boolean result = true;
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.terminateCyclicLog(LogdogCyclic.ID_ERROR);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_terminateCyclicLog_3
     */
    @Test
    public void UnitTest_terminateCyclicLog_3() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.terminateCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_writeCyclicLog_1
     */
    @Test
    public void UnitTest_writeCyclicLog_1() throws Exception {
        boolean result = true;
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SERVICEDIED);
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData,  RadioCyclicLog.LOG_LEVEL_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_writeCyclicLog_2
     */
    @Test
    public void UnitTest_writeCyclicLog_2() throws Exception {
        boolean result = true;
        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SERVICEDIED);
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.writeCyclicLog(LogdogCyclic.ID_ERROR, cyclicData,  RadioCyclicLog.LOG_LEVEL_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_writeCyclicLog_3
     */
    @Test
    public void UnitTest_writeCyclicLog_3() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        RadioCyclicLog.RadioCyclicData cyclicData = new RadioCyclicLog.RadioCyclicData(LogConstId.LOGID_FUNC_HAL_TUNER_SERVICEDIED);
        try {
            RadioCyclicLog.writeCyclicLog(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, cyclicData,  RadioCyclicLog.LOG_LEVEL_INFO);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_exception_1
     */
    @Test
    public void UnitTest_exception_1() throws Exception {
        boolean result = true;
        final short EXCEPTION_CODE_LOCAL = 0;
        set_enable_log_cyclic(true);
        try {
            RadioCyclicLog.exception(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION,  EXCEPTION_CODE_LOCAL);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_exception_2
     */
    @Test
    public void UnitTest_exception_2() throws Exception {
        boolean result = true;
        final short EXCEPTION_CODE_LOCAL = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.exception(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION,  EXCEPTION_CODE_LOCAL);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_1
     */
    @Test
    public void UnitTest_errorRoute_1() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_2
     */
    @Test
    public void UnitTest_errorRoute_2() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_3
     */
    @Test
    public void UnitTest_errorRoute_3() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_4
     */
    @Test
    public void UnitTest_errorRoute_4() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_5
     */
    @Test
    public void UnitTest_errorRoute_5() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_6
     */
    @Test
    public void UnitTest_errorRoute_6() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_7
     */
    @Test
    public void UnitTest_errorRoute_7() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;
        final int ERROR_ROUTE_PARAM_3 = 2;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2, ERROR_ROUTE_PARAM_3);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_8
     */
    @Test
    public void UnitTest_errorRoute_8() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;
        final int ERROR_ROUTE_PARAM_3 = 2;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2, ERROR_ROUTE_PARAM_3);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_9
     */
    @Test
    public void UnitTest_errorRoute_9() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;
        final int ERROR_ROUTE_PARAM_3 = 2;
        final int ERROR_ROUTE_PARAM_4 = 3;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2, ERROR_ROUTE_PARAM_3, ERROR_ROUTE_PARAM_4);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_10
     */
    @Test
    public void UnitTest_errorRoute_10() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;
        final int ERROR_ROUTE_PARAM_2 = 1;
        final int ERROR_ROUTE_PARAM_3 = 2;
        final int ERROR_ROUTE_PARAM_4 = 3;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.errorRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1, ERROR_ROUTE_PARAM_2, ERROR_ROUTE_PARAM_3, ERROR_ROUTE_PARAM_4);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_1
     */
    @Test
    public void UnitTest_warningRoute_1() throws Exception {
        boolean result = true;
        final boolean ERROR_ROUTE_PARAM_1 = true;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.warningRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_2
     */
    @Test
    public void UnitTest_warningRoute_2() throws Exception {
        boolean result = true;
        final boolean ERROR_ROUTE_PARAM_1 = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.warningRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_errorRoute_3
     */
    @Test
    public void UnitTest_warningRoute_3() throws Exception {
        boolean result = true;
        final boolean ERROR_ROUTE_PARAM_1 = false;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.warningRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_1
     */
    @Test
    public void UnitTest_apiRoute_1() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_2
     */
    @Test
    public void UnitTest_apiRoute_2() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_3
     */
    @Test
    public void UnitTest_apiRoute_3() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_4
     */
    @Test
    public void UnitTest_apiRoute_4() throws Exception {
        boolean result = true;
        final int ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_5
     */
    @Test
    public void UnitTest_apiRoute_5() throws Exception {
        boolean result = true;
        final byte ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_6
     */
    @Test
    public void UnitTest_apiRoute_6() throws Exception {
        boolean result = true;
        final byte ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_7
     */
    @Test
    public void UnitTest_apiRoute_7() throws Exception {
        boolean result = true;
        final boolean ERROR_ROUTE_PARAM_1 = true;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_apiRoute_8
     */
    @Test
    public void UnitTest_apiRoute_8() throws Exception {
        boolean result = true;
        final boolean ERROR_ROUTE_PARAM_1 = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.apiRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_startArrayDataRoute_1
     */
    @Test
    public void UnitTest_startArrayDataRoute_1() throws Exception {
        boolean result = true;
        final byte ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_startArrayDataRoute_2
     */
    @Test
    public void UnitTest_startArrayDataRoute_2() throws Exception {
        boolean result = true;
        final byte ERROR_ROUTE_PARAM_1 = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.startArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, ERROR_ROUTE_PARAM_1);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_endArrayDataRoute_1
     */
    @Test
    public void UnitTest_endArrayDataRoute_1() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_endArrayDataRoute_2
     */
    @Test
    public void UnitTest_endArrayDataRoute_2() throws Exception {
        boolean result = true;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.endArrayDataRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_methodRoute_1
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_methodRoute_1()  throws Exception  {
        boolean result = true;
        final short COUNT = 0;

        set_enable_log_cyclic(true);

        try {
            RadioCyclicLog.methodRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, COUNT);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_methodRoute_2
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_methodRoute_2() throws Exception {
        boolean result = true;
        final short COUNT = 0;

        set_enable_log_cyclic(false);

        try {
            RadioCyclicLog.methodRoute(LogConstId.RADIO_CYCLIC_ID_TUNER_FW_SRV_INFO, LogConstId.LOGID_FUNC_HAL_TUNER_GETPROGRAMINFORMATION, COUNT);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    private void set_enable_log_cyclic(boolean enable_log_cyclic) throws Exception {


        Field field = RadioCyclicLog.class.getDeclaredField("ENABLE_LOG_CYCLIC");
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.PRIVATE & ~Modifier.FINAL);
        field.set(null, enable_log_cyclic);

    }

}
