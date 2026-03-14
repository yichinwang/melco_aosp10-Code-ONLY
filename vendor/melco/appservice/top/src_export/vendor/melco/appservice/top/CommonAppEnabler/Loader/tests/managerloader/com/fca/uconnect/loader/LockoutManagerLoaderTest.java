package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for LockoutManagerLoader class The name of the function is defined as
 * MRL_17096_UT_YYY_NNN 17096 - The unit number (Tests for LockoutManagerLoader
 * class) YYY - The index number NNN - The original name of function
 *
 * @author Oleksandr Nikitin
 * @created 12.23.2019
 */
class LockoutManagerLoaderTest {
    @Test
    void MRL_17096_UT_001_test_createManager() {
        LockoutManagerLoader lockoutManagerLoader = new LockoutManagerLoader(LOCKOUT_MANAGER_NAME,
                PKG_FCA_LOCKOUT_SERVICE, CLS_FCA_LOCKOUT_SERVICE);
        lockoutManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_17096_UT_002_test_createServiceConnection() {
        LockoutManagerLoader lockoutManagerLoader = new LockoutManagerLoader(VARIANT_INFO_NAME,
                PKG_FCA_VARIANT_INFO_SERVICE, CLS_FCA_VARIANT_INFO_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        lockoutManagerLoader.getManager(VARIANT_INFO_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = lockoutManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        lockoutManagerLoader.getManager(LOCKOUT_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_17096_UT_003_test_getManager() {
        LockoutManagerLoader lockoutManagerLoader = new LockoutManagerLoader(LOCKOUT_MANAGER_NAME,
        PKG_FCA_LOCKOUT_SERVICE, CLS_FCA_LOCKOUT_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        ServiceConnection serviceConnection = lockoutManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        lockoutManagerLoader.getManager(LOCKOUT_MANAGER_NAME, iLoaderCallback, context);
    }
}
