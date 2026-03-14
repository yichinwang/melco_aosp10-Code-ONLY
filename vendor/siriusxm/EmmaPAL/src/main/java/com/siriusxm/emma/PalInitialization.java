package com.siriusxm.emma;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;

import com.siriusxm.emma.platform.antennastatus.AntennaStatus;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IClientInformation.SmartFavoritesSource;
import com.siriusxm.emma.generated.IClientInformation.VehicleProfileType;
import com.siriusxm.emma.platform.audio.AudioPlayerFactory;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;
import com.siriusxm.emma.platform.clientstatus.ClientStatus;
import com.siriusxm.emma.platform.clock.ClockService;
import com.siriusxm.emma.platform.clock.NullClockServiceImpl;
import com.siriusxm.emma.platform.connectionstatus.ConnectionStatus;
import com.siriusxm.emma.platform.dbfault.DbRestoreStatus;
import com.siriusxm.emma.platform.dlstatus.DLStatus;
import com.siriusxm.emma.platform.fault.FaultCoordinator;
import com.siriusxm.emma.platform.http.CookieUtil;
import com.siriusxm.emma.platform.http.JniNetworkRequestFactory;
import com.siriusxm.emma.platform.http.cookie.DefaultCookieUtil;
import com.siriusxm.emma.platform.http.proxy.ProxyTool;
import com.siriusxm.emma.platform.log.CclLogger;
import com.siriusxm.emma.platform.micaudiocapture.MicAudioCaptureUtilFactory;
import com.siriusxm.emma.platform.storage.StorageInitializer;
import com.siriusxm.emma.platform.thread.ThreadInitializer;
import com.siriusxm.emma.platform.vehicleinfo.VehicleInfo;
import com.siriusxm.emma.platform.antennastatus.AntennaStatus;
import com.siriusxm.emma.platform.antennastatus.AndroidAntennaStatus;
import com.siriusxm.emma.platform.dbfault.DbRestoreStatus;
import com.siriusxm.emma.platform.dbfault.DemoDbRestoreStatusImpl;
import com.siriusxm.emmapal.BuildConfig;

import java.util.concurrent.atomic.AtomicBoolean;

public enum PalInitialization {
    INSTANCE;



    public interface PalInitializationCallback {
        void loadSuccessful();
        void loadFailed();
    }

    private static final String TAG = PalInitialization.class.getSimpleName();
    private final AtomicBoolean isInitialized = new AtomicBoolean(false);
    private final AtomicBoolean areLibsLoaded = new AtomicBoolean(false);

    public void load() {
        if(areLibsLoaded.compareAndSet(false, true)) {
            System.loadLibrary("android_emma_pal_audio");
            System.loadLibrary("android_emma_pal_clientinfo");
            System.loadLibrary("android_emma_pal_clientstatus");
            System.loadLibrary("android_emma_pal_clock");
            System.loadLibrary("android_emma_pal_connectionstatus");
            System.loadLibrary("android_emma_pal_fault");
            System.loadLibrary("android_emma_pal_http");
            System.loadLibrary("android_emma_pal_log");
            System.loadLibrary("android_emma_pal_micaudiocapture");
            System.loadLibrary("android_emma_pal_storage");
            System.loadLibrary("android_emma_pal_thread");
            System.loadLibrary("android_emma_pal_vehicleinfo");
            System.loadLibrary("android_emma_pal_antennastatus");
            System.loadLibrary("android_emma_pal_dbfault");
            System.loadLibrary("android_emma_pal_dlstatus");
            System.loadLibrary("android_emma_pal_wrapper");

            Log.i(TAG, "EMMA PAL libs loaded");
        }
    }

    public void initialize(@NonNull Context context, @Nullable PalInitializationCallback runnable) {
        if(isInitialized.compareAndSet(false, true)) {
            try {
                initPAL(context);
            }
            catch (Throwable throwable) {
                Log.e(TAG, "EMMA PAL failed to load!", throwable);
                uninitialize();
                if(runnable != null) {
                    runnable.loadFailed();
                }
                return;
            }

            if(runnable != null) {
                runnable.loadSuccessful();
            }
            Log.i(TAG, "EMMA PAL Initialized");
        }
    }

    public void uninitialize() {
        if(isInitialized.compareAndSet(true, false)) {
            teardownPAL();
            Log.i(TAG, "EMMA PAL Uninitialized");
        }
    }

    private void initPAL(@NonNull Context context) {
        CclLogger.INSTANCE.printImpl("PalInitialization");
        ConnectionStatus.INSTANCE.printImpl("PalInitialization");
        ClientStatus.INSTANCE.printImpl("PalInitialization");
        ClientInfo.INSTANCE.printImpl("PalInitialization");
        VehicleInfo.INSTANCE.printImpl("PalInitialization");
        FaultCoordinator.INSTANCE.printImpl("PalInitialization");
        AntennaStatus.INSTANCE.printImpl("PalInitialization");
        ClockService.INSTANCE.printImpl("PalInitialization");
        DbRestoreStatus.INSTANCE.printImpl("PalInitialization");
        DLStatus.INSTANCE.printImpl("PalInitialization");

        if(ClientInfo.INSTANCE.useAntennaStatusPal()) {
            AntennaStatus.INSTANCE.init();
        }


        // Init our PAL classes afterwards
        CclLogger.INSTANCE.setContext(context);
        CclLogger.INSTANCE.init();  // Just use the default logger callback for now
        ThreadInitializer.INSTANCE.init();
        StorageInitializer.INSTANCE.initWithContext(context);
        ConnectionStatus.INSTANCE.init();
        ClientStatus.INSTANCE.init();
        ClientInfo.INSTANCE.init();
        VehicleInfo.INSTANCE.init();
        FaultCoordinator.INSTANCE.init();

        // HTTP
        CookieUtil cookieUtil = new DefaultCookieUtil(context, ClientInfo.INSTANCE.apiDomainOverride());
        cookieUtil.init();
        ProxyTool proxyTool = ProxyTool.INSTANCE;
        JniNetworkRequestFactory.INSTANCE.init(cookieUtil, proxyTool);

        // Audio
        AudioPlayerFactory.INSTANCE.init();

        // Mic
        MicAudioCaptureUtilFactory.INSTANCE.setContext(context);
        MicAudioCaptureUtilFactory.INSTANCE.init();

        // Clock
        ClockService.INSTANCE.setClockServiceImpl(new NullClockServiceImpl());
        ClockService.INSTANCE.init();

        // DbFault
        DbRestoreStatus.INSTANCE.init();

        // DLStatus
        DLStatus.INSTANCE.init();
    }

    private void teardownPAL() {
        ConnectionStatus.INSTANCE.teardown();
        ClientStatus.INSTANCE.teardown();
        ClientInfo.INSTANCE.teardown();
        VehicleInfo.INSTANCE.teardown();
        FaultCoordinator.INSTANCE.teardown();
        StorageInitializer.INSTANCE.teardown();
        ThreadInitializer.INSTANCE.teardown();
        JniNetworkRequestFactory.INSTANCE.teardown();
        AudioPlayerFactory.INSTANCE.teardown();
        MicAudioCaptureUtilFactory.INSTANCE.teardown();
        CclLogger.INSTANCE.teardown();
        DbRestoreStatus.INSTANCE.teardown();
        DLStatus.INSTANCE.teardown();

        if(ClientInfo.INSTANCE.useAntennaStatusPal()) {
            AntennaStatus.INSTANCE.teardown();
        }
    }
}
