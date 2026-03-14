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
public class LogUtil_FwLog_UnitTest {

    private final String LOG_MESSAGE = "LOG MESSAGE";

    /*
     * UnitTest_FwLog_e_1
     */
    @Test
    public void UnitTest_FwLog_e_1() throws Exception {
        boolean result = true;

        set_enable_log_cat(true);

        try {
            LogUtil.FwLog.e(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_FwLog_w_1
     */
    @Test
    public void UnitTest_FwLog_w_1() throws Exception {
        boolean result = true;

        set_enable_log_cat(true);

        try {
            LogUtil.FwLog.w(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_FwLog_i_1
     */
    @Test
    public void UnitTest_FwLog_i_1() throws Exception {
        boolean result = true;

        set_enable_log_cat(true);

        try {
            LogUtil.FwLog.i(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_FwLog_i_2
     */
    @Test
    public void UnitTest_FwLog_i_2() throws Exception {
        boolean result = true;

        set_enable_log_cat(false);

        try {
            LogUtil.FwLog.i(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_FwLog_d_1
     */
    @Test
    public void UnitTest_FwLog_d_1() throws Exception {
        boolean result = true;

        set_enable_log_cat(true);

        try {
            LogUtil.FwLog.d(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_FwLog_v_1
     */
    @Test
    public void UnitTest_FwLog_v_1() throws Exception {
        boolean result = true;

        set_enable_log_cat(true);

        try {
            LogUtil.FwLog.v(LogUtil.RADIO_LOG_ID_BROADCAST_RADIO_SERVICE, LOG_MESSAGE);
        }catch (Exception e){
            result = false;
        }
        assertEquals(true, result);
    }

    private void set_enable_log_cat(boolean enable_log_cyclic) throws Exception {
        Field field = LogUtil.class.getDeclaredField("ENABLE_LOG_CAT");
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.PRIVATE & ~Modifier.FINAL);
        field.set(null, enable_log_cyclic);
    }

}
