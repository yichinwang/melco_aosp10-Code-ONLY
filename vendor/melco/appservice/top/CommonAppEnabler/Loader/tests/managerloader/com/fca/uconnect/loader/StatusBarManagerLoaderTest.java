package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.StatusBarManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for StatusBarManagerLoader class The name of the function is
 * defined as MRL_12935_UT_YYY_NNN 12767 - The unit number (Tests for
 * StatusBarManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 09.25.2019
 */
class StatusBarManagerLoaderTest {
    @Test
    void MRL_12935_UT_001_test_createManager() {
        StatusBarManagerLoader statusBarManagerLoader = new StatusBarManagerLoader(
            STATUSBAR_MANAGER_NAME,
            PKG_FCA_STATUSBAR_MANAGER,
            CLS_FCA_STATUSBAR_MANAGER);
        statusBarManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_12935_UT_001_test_createServiceConnection() {
        StatusBarManagerLoader statusBarManagerLoader = new StatusBarManagerLoader(
            STATUSBAR_MANAGER_NAME,
            PKG_FCA_STATUSBAR_MANAGER,
            CLS_FCA_STATUSBAR_MANAGER);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        statusBarManagerLoader.getManager(STATUSBAR_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = statusBarManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        statusBarManagerLoader.getManager(STATUSBAR_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_12935_UT_002_test_createServiceConnection() {
        StatusBarManagerLoader statusBarManagerLoader = new StatusBarManagerLoader(
            STATUSBAR_MANAGER_NAME,
            PKG_FCA_STATUSBAR_MANAGER,
            CLS_FCA_STATUSBAR_MANAGER);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        statusBarManagerLoader.getManager(STATUSBAR_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = statusBarManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        statusBarManagerLoader.getManager(STATUSBAR_MANAGER_NAME, iLoaderCallback, context);
        serviceConnection.onServiceConnected(null, binder);
    }

}
