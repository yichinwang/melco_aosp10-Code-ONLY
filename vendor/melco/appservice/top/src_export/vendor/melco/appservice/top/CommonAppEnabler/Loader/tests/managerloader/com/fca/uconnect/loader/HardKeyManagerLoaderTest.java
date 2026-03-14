package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.HardKeyManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for HardKeyManagerLoader class The name of the function is
 * defined as MRL_12930_UT_YYY_NNN 12930 - The unit number (Tests for
 * HardKeyManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 09.25.2019
 */
class HardKeyManagerLoaderLoaderTest {
    @Test
    void MRL_12930_UT_001_test_createManager() {
        HardKeyManagerLoader hardKeyManagerLoader = new HardKeyManagerLoader(
            HARD_KEY_MANAGER_NAME,
            PKG_FCA_HARD_KEY_SERVICE,
            CLS_FCA_HARD_KEY_SERVICE);
        hardKeyManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_12930_UT_001_test_createServiceConnection() {
        HardKeyManagerLoader hardKeyManagerLoader = new HardKeyManagerLoader(
            HARD_KEY_MANAGER_NAME,
            PKG_FCA_HARD_KEY_SERVICE,
            CLS_FCA_HARD_KEY_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        hardKeyManagerLoader.getManager(HARD_KEY_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = hardKeyManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        hardKeyManagerLoader.getManager(HARD_KEY_MANAGER_NAME, iLoaderCallback, context);
    }

}