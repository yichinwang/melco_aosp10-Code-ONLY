
package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.TBMControllerLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import java.util.TimerTask;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for TBMControllerLoader class The name of the function is defined as
 * MRL-10608_UT_YYY_NNN 10608 - The unit number (Tests for TBMControllerLoader
 * class) YYY - The index number NNN - The original name of function
 *
 * @author Oleksandr Nikitin
 * @created 08.28.2019
 */
class TBMControllerLoaderTest {

    @Test
    void MRL_10608_UT_001_test_getManagerVersion() {
        TBMControllerLoader tBMControllerLoader = new TBMControllerLoader(TBM_CONTROLLER_NAME,
                PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE);
        String version = "3.1";
        assertSame(tBMControllerLoader.getManagerVersion(), version);
    }

    @Test
    void MRL_10608_UT_002_test_createManager() {
        TBMControllerLoader tBMControllerLoader = new TBMControllerLoader(TBM_CONTROLLER_NAME,
                PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE);
        tBMControllerLoader.createManager(TBM_CONTROLLER_NAME);
    }

    @Test
    void MRL_10608_UT_003_test_createServiceConnection() {
        TBMControllerLoader tBMControllerLoader = new TBMControllerLoader(TBM_CONTROLLER_NAME,
                PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE);
        Context context = new Context();

        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        tBMControllerLoader.getManager(TBM_CONTROLLER_NAME, iLoaderCallback, context);
        ServiceConnection serviceConnection = tBMControllerLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {
            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        tBMControllerLoader.getManager(TBM_CONTROLLER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_9860_UT_004_test_catchException() {
        TBMControllerLoader tBMControllerLoader = new TBMControllerLoader(TBM_CONTROLLER_NAME,
                PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE);
        Context context = new Context();
        context.toThrow(true);

        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        tBMControllerLoader.getManager(TBM_CONTROLLER_NAME, iLoaderCallback, context);
    }

    @Test
    void MRL_9860_UT_005_test_getManagerFalse() {
        TBMControllerLoader tBMControllerLoader = new TBMControllerLoader(TBM_CONTROLLER_NAME,
                PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE);
        Context context = new Context();
        context.toThrow(true);
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {
            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        tBMControllerLoader.getManager(null, iLoaderCallback, context);
        tBMControllerLoader.getManager(null, iLoaderCallback, context);
    }

}
