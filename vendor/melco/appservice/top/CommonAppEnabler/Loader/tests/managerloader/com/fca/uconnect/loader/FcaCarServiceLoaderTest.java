package com.fca.uconnect.loader;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fca.uconnect.loader.FcaCarServiceLoader;
import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import android.content.ServiceConnection;
import java.lang.reflect.Field;
import com.fca.uconnect.loader.BaseLoader;
import android.os.IBinder;

/**
 * Tests for FcaCarServiceLoader class The name of the function is defined as
 * MRL-10607_UT_YYY_NNN 10607 - The unit number (Tests for
 * FcaCarServiceLoader class) YYY - The index number NNN - The original
 * name of function
 *
 * @author Oleksandr Nikitin
 * @created 08.28.2019
 */
class FcaCarServiceLoaderTest {

	private final String[] FCA_CAR_SERVICE_MANAGERS = {
            IEV_MANAGER,
            ISRT_MANAGER,
            IVEHICLE_ACN_MANAGER,
            IVEHICLE_COMFORT_MANAGER,
            IVEHICLE_CONGIG_MANAGER,
            IVEHICLE_CRUISE_CONTROL_MANAGER,
            IVEHICLE_DRIVE_STATUS_MANAGER,
            IVEHICLE_EXTRAS_MANAGER,
            IVEHICLE_HVAC_MANAGER,
            IVEHICLE_INPUT_MANAGER,
            IVEHICLE_POWER_TRAIN_MANAGER,
            IVEHICLE_STATUS_MANAGER,
            IVEHICLE_TRIP_MANAGER,
            IVEHICLE_UNITS_MANAGER,
            IVEHICLE_WARNING_MANAGER
        };
    @Test
    void MRL_10607_UT_001_test_createManagers() {
        FcaCarServiceLoader fcaCarServiceLoader = new FcaCarServiceLoader(FCA_CAR_SERVICE_MANAGERS, PKG_FCA_CAR_SERVICE,
                CLS_FCA_CAR_SERVICE);

        for (String name : FCA_CAR_SERVICE_MANAGERS) {
            fcaCarServiceLoader.createManager(name);
        }
        fcaCarServiceLoader.createManager("empty");
    }

    @Test
    void MRL_10607_UT_001_test_createServiceConnection() {
        FcaCarServiceLoader fcaCarServiceLoader = new FcaCarServiceLoader(FCA_CAR_SERVICE_MANAGERS, PKG_FCA_CAR_SERVICE,
                CLS_FCA_CAR_SERVICE);
        Context context = new Context();
        ILoader.ILoaderCallback iLoaderCallback = new ILoader.ILoaderCallback() {

            @Override
            public void onManagerFailure(String paramString) {
            }

            @Override
            public void onManagerReady(String paramString, Object paramObject) {
            }
        };
        fcaCarServiceLoader.getManager(FCA_CAR_SERVICE_MANAGERS[0], iLoaderCallback, context);
        ServiceConnection serviceConnection = fcaCarServiceLoader.createServiceConnection();
        serviceConnection.onServiceConnected(null, null);
        IBinder binder = new IBinder() {

            @Override
            public void create() {
            }
        };
        serviceConnection.onServiceConnected(null, binder);
        serviceConnection.onServiceDisconnected(null);
        fcaCarServiceLoader.getManager(FCA_CAR_SERVICE_MANAGERS[0], iLoaderCallback, context);
    }

}