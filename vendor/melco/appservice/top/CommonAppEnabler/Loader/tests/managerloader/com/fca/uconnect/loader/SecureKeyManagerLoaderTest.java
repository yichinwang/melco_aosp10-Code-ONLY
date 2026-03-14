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
 * Tests for SecureKeyManagerLoader class The name of the function is
 * defined as MRL_18317_UT_YYY_NNN 18317 - The unit number (Tests for
 * SecureKeyManager class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 09.25.2019
 */
class SecureKeyManagerLoaderTest {

    @Test
    void MRL_18317_UT_001_test_createManager() {
        SecureKeyManagerLoader secureKeyManagerLoader = new SecureKeyManagerLoader(
            SECURE_KEY_MANAGER_NAME,
            PKG_FCA_SECURE_KEY_SERVICE,
            CLS_FCA_SECURE_KEY_SERVICE);
        secureKeyManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_18317_UT_002_test_createServiceConnection() {
        SecureKeyManagerLoader secureKeyManagerLoader = new SecureKeyManagerLoader(
            SECURE_KEY_MANAGER_NAME,
            PKG_FCA_SECURE_KEY_SERVICE,
            CLS_FCA_SECURE_KEY_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        secureKeyManagerLoader.getManager(SECURE_KEY_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = secureKeyManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        secureKeyManagerLoader.getManager(SECURE_KEY_MANAGER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_18317_UT_003_test_getManager() {
        SecureKeyManagerLoader secureKeyManagerLoader = new SecureKeyManagerLoader(
            SECURE_KEY_MANAGER_NAME,
            PKG_FCA_SECURE_KEY_SERVICE,
            CLS_FCA_SECURE_KEY_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        ServiceConnection serviceConnection = secureKeyManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        secureKeyManagerLoader.getManager(SECURE_KEY_MANAGER_NAME, iLoaderCallback, context);
    }
}
