/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Process;
import android.os.UserHandle;
import android.preference.PreferenceManager;

import com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentApplication;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.ddpopup.DDPopupHMI;
import com.mitsubishielectric.ahu.hmi.ime.ImeHMI;
import com.mitsubishielectric.ahu.hmi.overlay.OverlaysHMI;
import com.mitsubishielectric.ahu.hmi.platformservicesprovider.PlatformServicesProviderHMI;
import com.mitsubishielectric.ahu.hmi.theme.ThemeHMI;
import com.mitsubishielectric.ahu.hmi.uimode.UiMode;

import java.util.HashMap;
import java.util.Map;

/**
 * Application class for MeaaHMI.
 */
public class MeaaHMIApplication extends MeaaFragmentApplication {

    private static final String TAG = "MeaaHMIService";
    private static final boolean DEBUG = false;

    private final Class<?>[] SERVICES = new Class[] {
            OverlaysHMI.class,
            PlatformServicesProviderHMI.class,
            ThemeHMI.class,
            ImeHMI.class,
            UiMode.class,
            DDPopupHMI.class
    };

    /**
     * The classes of the stuff to start for each user.  This is a subset of the services listed
     * above.
     */
    private final Class<?>[] SERVICES_PER_USER = new Class[] {
            PlatformServicesProviderHMI.class,
            OverlaysHMI.class
    };

    /**
     * Hold a reference on the stuff we start.
     */
    private final MeaaHMI[] mServices = new MeaaHMI[SERVICES.length];

    private boolean mServicesStarted;
    private boolean mBootCompleted;
    private final Map<Class<?>, Object> mComponents = new HashMap<>();

    @Override
    public void onCreate() {
        super.onCreate();
        GLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        // Set the application theme that is inherited by all services. Note that setting the
        // application theme in the manifest does only work for activities. Keep this in sync with
        // the theme set there.
        setTheme(R.style.meaahmi_theme);
        GLog.v(TAG, "MeaaHMIApplication New INSTALLED! ");

        MeaaHMIFactory.createFromConfig(this);

        IntentFilter filter = new IntentFilter(Intent.ACTION_BOOT_COMPLETED);
        filter.setPriority(IntentFilter.SYSTEM_HIGH_PRIORITY);
        filter.addAction(Intent.ACTION_USER_SWITCHED);
        filter.addAction(SystemUIConstants.ACTION_USER_UNLOCKED);
        registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                switch (action) {
                    case Intent.ACTION_BOOT_COMPLETED:
                    case SystemUIConstants.ACTION_USER_UNLOCKED:
                        if (mBootCompleted) return;
                        if (DEBUG) GLog.v(TAG, "BOOT_COMPLETED received");
                        mBootCompleted = true;
                        if (!mServicesStarted) {
                            if (Process.myUserHandle().equals(UserHandle.SYSTEM)) {
                                startServicesIfNeeded();
                            } else {
                                startSecondaryUserServicesIfNeeded();
                            }
                        }
                        if (mServicesStarted) {
                            for (MeaaHMI service : mServices) {
                                service.onBootCompleted();
                            }
                        }
                        break;
                    case Intent.ACTION_USER_SWITCHED:
                        final int currentUserId = intent.getIntExtra(Intent.EXTRA_USER_HANDLE, -1);
                        onUserChanged(currentUserId);
                        break;
                }
            }
        }, filter);

    }

    /**
     * Makes sure that all the MeaaHMI services are running. If they are already running, this is a
     * no-op. This is needed to conditinally start all the services, as we only need to have it in
     * the main process.
     *
     * <p>This method must only be called from the main thread.</p>
     */
    public void startServicesIfNeeded() {
        startServicesIfNeeded(SERVICES);
    }

    /**
     * Ensures that all the Secondary user MeaaHMI services are running. If they are already
     * running, this is a no-op. This is needed to conditinally start all the services, as we only
     * need to have it in the main process.
     *
     * <p>This method must only be called from the main thread.</p>
     */
    void startSecondaryUserServicesIfNeeded() {
        startServicesIfNeeded(SERVICES_PER_USER);
    }

    private void startServicesIfNeeded(Class<?>[] services) {
        if (mServicesStarted) {
            return;
        }

        if (!mBootCompleted) {
            // check to see if maybe it was already completed long before we began
            // see ActivityManagerService.finishBooting()
            if ("1".equals(SystemProperties.get("sys.boot_completed"))) {
                mBootCompleted = true;
                if (DEBUG) GLog.v(TAG, "BOOT_COMPLETED was already sent");
            }
        }

        GLog.v(TAG, "Starting MeaaHMI services for user ");
        final int N = services.length;
        for (int i=0; i<N; i++) {
            Class<?> cl = services[i];
            if (DEBUG) GLog.d(TAG, "loading: " + cl);
            try {
                Object newService = MeaaHMIFactory.getInstance().createInstance(cl);
                mServices[i] = (MeaaHMI) ((newService == null) ? cl.newInstance() : newService);
            } catch (IllegalAccessException ex) {
                throw new RuntimeException(ex);
            } catch (InstantiationException ex) {
                throw new RuntimeException(ex);
            }

            mServices[i].mContext = this;
            mServices[i].mComponents = mComponents;
            if (DEBUG) GLog.d(TAG, "running: " + mServices[i]);
            mServices[i].start();

            if (mBootCompleted) {
                mServices[i].onBootCompleted();
            }
        }
        mServicesStarted = true;
    }


    private void onUserChanged(int newUserId) {
        if (mServicesStarted) {
            int len = mServices.length;
            for (int i = 0; i < len; i++) {
                if (mServices[i] != null) {
                    mServices[i].onUserChanged(newUserId);
                }
            }
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        if (mServicesStarted) {
            int len = mServices.length;
            for (int i = 0; i < len; i++) {
                if (mServices[i] != null) {
                    mServices[i].onConfigurationChanged(newConfig);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T getComponent(Class<T> interfaceType) {
        return (T) mComponents.get(interfaceType);
    }

    public MeaaHMI[] getServices() {
        return mServices;
    }

    @SuppressLint("ApplySharedPref")
    @Override
    protected void onFatalException() {
        super.onFatalException();
        final SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        int dirtyExitCount = preferences.getInt(SystemUIConstants.PREF_DIRTY_EXITS_COUNT, 0);

        preferences.edit()
                .putBoolean(SystemUIConstants.PREF_EXITED_CLEANLY, false)
                .putInt(SystemUIConstants.PREF_DIRTY_EXITS_COUNT, ++dirtyExitCount)
                .commit();
    }
}
