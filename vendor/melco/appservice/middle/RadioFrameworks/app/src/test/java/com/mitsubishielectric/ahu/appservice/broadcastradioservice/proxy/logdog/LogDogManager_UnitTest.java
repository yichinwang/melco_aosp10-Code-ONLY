package com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.CyclicLog;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog.LogDogManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;

import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.IBinderStub;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({LogUtil.class, CyclicLog.class, Context.class, CyclicLogCommon.class, ExtSrvManager.class})

public class LogDogManager_UnitTest {


    /*
     * UnitTest_initialize_1
     */
    @Test
    public void UnitTest_initialize_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        boolean result = true;

        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        try {
            mManager.initialize();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_initialize_2
     */
    @Test
    public void UnitTest_initialize_2() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.initialize();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onCreate_1
     */
    @Test
    public void UnitTest_onCreate_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();
        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onCreate();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onCreate_2
     */
    @Test
    public void UnitTest_onCreate_2() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onCreate();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }
    /*
     * UnitTest_onCreate_3
     */
    @Test
    public void UnitTest_onCreate_3() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_minitialized(mManager, false);

        boolean result = true;
        try {
            mManager.onCreate();
        }
        catch (Exception e){
            result = false;
        }
        set_minitialized(mManager, true);
        assertEquals(true , result);
    }
    /*
     * UnitTest_onStartCommand_1
     */
    @Test
    public void UnitTest_onStartCommand_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();
        Intent intent = new Intent(Const.ESM_PACKAGE);

        boolean result = true;
        try {
            mManager.onStartCommand(intent, 0, 0);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onStartCommand_2
     */
    @Test
    public void UnitTest_onStartCommand_2() throws Exception {
        LogDogManager mManager = new LogDogManager();
        Intent intent = new Intent(Const.ESM_PACKAGE);

        set_enable_log_cyclic(false);

        boolean result = true;
        try {
            mManager.onStartCommand(intent, 0, 0);
        }
        catch (Exception e){
            result = false;
        }
        set_enable_log_cyclic(true);
        assertEquals(true , result);
    }

    /*
     * UnitTest_onStartCommand_3
     */
    @Test
    public void UnitTest_onStartCommand_3() throws Exception {
        LogDogManager mManager = new LogDogManager();
        Intent intent = new Intent(Const.ESM_PACKAGE);
        set_enable_log_cyclic(true);

        set_minitialized(mManager, false);

        boolean result = true;
        try {
            mManager.onStartCommand(intent, 0, 0);
        }
        catch (Exception e){
            result = false;
        }
        set_minitialized(mManager, true);
        assertEquals(true , result);
    }

    /*
     * UnitTest_onBind_1
     */
    @Test
    public void UnitTest_onBind_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();
        Intent intent = new Intent(Const.ESM_PACKAGE);
        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onBind(intent);
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onBind_2
     */
    @Test
    public void UnitTest_onBind_2() throws Exception {
        LogDogManager mManager = new LogDogManager();
        Intent intent = new Intent(Const.ESM_PACKAGE);

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onBind(intent);
        }
        catch (Exception e){
            result = false;
        }
        set_enable_log_cyclic(true);
        assertEquals(true , result);
    }

    /*
     * UnitTest_onBind_3
     */
    @Test
    public void UnitTest_onBind_3() throws Exception {
        LogDogManager mManager = new LogDogManager();
        Intent intent = new Intent(Const.ESM_PACKAGE);
        set_enable_log_cyclic(true);
        set_minitialized(mManager, false);

        boolean result = true;
        try {
            mManager.onBind(intent);
        }
        catch (Exception e){
            result = false;
        }
        set_minitialized(mManager, true);
        assertEquals(true , result);
    }

    /*
     * UnitTest_onDestroy_1
     */
    @Test
    public void UnitTest_onDestroy_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();

        boolean result = true;
        try {
            mManager.onDestroy();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onDestroy_2
     */
    @Test
    public void UnitTest_onDestroy_2() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();

        boolean result = true;
        try {
            mManager.onDestroy();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onDestroy_3
     */
    @Test
    public void UnitTest_onDestroy_3() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onDestroy();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceConnected_1
     */
    @Test
    public void UnitTest_onServiceConnected_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        set_enable_log_cyclic(true);

        mManager.initialize();
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onServiceConnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceConnected_2
     */
    @Test
    public void UnitTest_onServiceConnected_2() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();
        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onServiceConnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceConnected_3
     */
    @Test
    public void UnitTest_onServiceConnected_3() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onServiceConnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceDisconnected_1
     */
    @Test
    public void UnitTest_onServiceDisconnected_1() throws Exception {
        LogDogManager mManager = new LogDogManager();
        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        mManager.initialize();

        boolean result = true;
        try {
            mManager.onServiceDisconnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceDisconnected_2
     */
    @Test
    public void UnitTest_onServiceDisconnected_2() throws Exception {
        LogDogManager mManager = new LogDogManager();
        mManager.initialize();
        set_enable_log_cyclic(true);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onServiceDisconnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    /*
     * UnitTest_onServiceDisconnected_3
     */
    @Test
    public void UnitTest_onServiceDisconnected_3() throws Exception {
        LogDogManager mManager = new LogDogManager();

        set_enable_log_cyclic(false);
        set_minitialized(mManager, true);

        boolean result = true;
        try {
            mManager.onServiceDisconnected();
        }
        catch (Exception e){
            result = false;
        }
        assertEquals(true , result);
    }

    private void set_enable_log_cyclic(boolean enable_log_cyclic) throws Exception {
        Field field = RadioCyclicLog.class.getDeclaredField("ENABLE_LOG_CYCLIC");
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.PRIVATE & ~Modifier.FINAL);
        field.set(null, enable_log_cyclic);
    }

    private void set_minitialized(LogDogManager logDogManager, boolean initialized) throws Exception {
        Field field = logDogManager.getClass().getDeclaredField("mInitialized");
        field.setAccessible(true);
        field.set(logDogManager, initialized);
    }





}
