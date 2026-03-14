package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.PowerModeManagerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for PowerModeManagerLoader class The name of the function is
 * defined as MRL_10686_UT_YYY_NNN 10686 - The unit number (Tests for
 * PowerModeManagerLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 08.28.2019
 */
class PowerModeManagerLoaderTest {
    @Test
    void MRL_10686_UT_001_test_createManager() {
        PowerModeManagerLoader powerModeManagerLoader = new PowerModeManagerLoader(
            POWER_MODE_MANAGER_NAME,
            PKG_FCA_POWER_MODE_SERVICE,
            CLS_FCA_POWER_MODE_SERVICE);
        powerModeManagerLoader.createManager("managerName");
    }

    @Test
    void MRL_10686_UT_001_test_createServiceConnection() {
        PowerModeManagerLoader powerModeManagerLoader = new PowerModeManagerLoader(
            POWER_MODE_MANAGER_NAME,
            PKG_FCA_POWER_MODE_SERVICE,
            CLS_FCA_POWER_MODE_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        powerModeManagerLoader.getManager(POWER_MODE_MANAGER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = powerModeManagerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        powerModeManagerLoader.getManager(POWER_MODE_MANAGER_NAME, iLoaderCallback, context);
    }
}
