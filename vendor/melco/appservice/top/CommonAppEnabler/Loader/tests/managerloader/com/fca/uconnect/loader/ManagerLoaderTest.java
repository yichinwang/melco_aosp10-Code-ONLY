
package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.ManagerLoader;
import android.content.Context;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import static com.fca.uconnect.loader.LoaderConstants.*;

/**
 * Tests for ManagerLoader class The name of the function is defined as
 * MRL-9860_UT_YYY_NNN 9860 - The unit number (Tests for ManagerLoader class)
 * YYY - The index number NNN - The original name of function
 *
 * @author Oleksandr Nikitin
 * @created 08.28.2019
 */
class ManagerLoaderTest {

    @Test
    void MRL_9018_UT_001_test_getManagerVersion() {
        ManagerLoader managerLoader = new ManagerLoader();
        String version = "3.1";
        assertSame(managerLoader.getManagerVersion(), version);
    }

    @Test
    void MRL_9018_UT_002_test_getManager() {
        ManagerLoader managerLoader = new ManagerLoader();
        assertSame(managerLoader.getManager("Name", null, null), false);
    }

    @Test
    void MRL_9018_UT_003_test_getManagerWithContext() {
        ManagerLoader managerLoader = new ManagerLoader();
        Context context = new Context();
        assertSame(managerLoader.getManager("Name", null, context), false);
    }

    @Test
    void MRL_9018_UT_004_test_getManagerWithName() {
        ManagerLoader managerLoader = new ManagerLoader();
        Context context = new Context();
        assertSame(managerLoader.getManager(TBM_CONTROLLER_NAME, null, context), true);
    }

    @Test
    void MRL_9018_UT_005_test_ManagerLoaderLog() {
        ManagerLoaderLog managerLoaderLog = new ManagerLoaderLog();
    }

    @Test
    void MRL_9018_UT_006_test_LoaderConstants() {
        LoaderConstants loaderConstants = new LoaderConstants();
    }

    @Test
    void MRL_9018_UT_007_test_MLog() {
        ManagerLoaderLog managerLoaderLog = new ManagerLoaderLog();
        MLog mlog = new MLog();
        managerLoaderLog.logMessageFormats.
                            put(managerLoaderLog.LOG_ID_MANAGERLOADER_CREATED, null);

        mlog.i(1147, managerLoaderLog.LOG_ID_MANAGERLOADER_CREATED);
        mlog.i(1147, managerLoaderLog.LOG_ID_MANAGERLOADER_CREATED, managerLoaderLog);
    }
}
