/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.melcocertprovider;

import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.CERT_PROVIDER_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.EXEC_REGISTER_SERVICE;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_RESTART_ERROR;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_RESUME_ERROR;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_START_ERROR;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_APP_STOP_ERROR;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_BIND;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_CREATE;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.melcocertprovider.CertProviderLogMsg.ALREADY_CONNECTED;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ICertProviderService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/*
 * CertProviderService
 *
 * Handles requests: addCertToChain / setSubjectName / verifyCertificate
 * Clients have to ESM to get binder of this service
 */
public class CertProviderService extends Service {

    private final CertProviderServiceImpl mService = new CertProviderServiceImpl();
    private ServiceConnection mExtServiceConnection;

    private final BroadcastReceiver mEsmBroadcastReceiver =
            new BroadcastReceiver() {

                private void registerToExtendedServiceManager(Intent intent) {
                    IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                    ExtSrvManager.setBinder(esmBinder);
                    ExtSrvManager.getInstance().addService(Const.CERTPROVIDER_SERVICE, mService);
                }

                @Override
                public void onReceive(Context context, Intent intent) {
                    registerToExtendedServiceManager(intent);
                }
            };

    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_APP_START);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .startComplete(CertProviderService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_APP_START_ERROR, e.toString());
                    }
                }

                @Override
                public void onAppRestart() {
                    MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_APP_RESTART);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .restartCompleteEfw(CertProviderService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                CERT_PROVIDER_SERVICE_FUNCTION_ID,
                                ON_APP_RESTART_ERROR,
                                e.toString());
                    }
                }

                @Override
                public void onAppStop() {
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .stopCompleteEfw(CertProviderService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_APP_STOP_ERROR, e.toString());
                    }
                }

                @Override
                public void onAppResume() {
                    MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_APP_RESUME);
                    try {
                        VehiclePowerServiceManager.getInstance()
                                .resumeCompleteEfw(CertProviderService.class.getCanonicalName());
                    } catch (RemoteException e) {
                        MLog.w(
                                CERT_PROVIDER_SERVICE_FUNCTION_ID,
                                ON_APP_RESUME_ERROR,
                                e.toString());
                    }
                }
            };

    /*
     * Always returns <code>null</code> to be sure no one can connect to this service.
     *
     * @see {@link Service#onBind(Intent)}
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_BIND);
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        MLog.initialize(CERT_PROVIDER_SERVICE_FUNCTION_ID, MESSAGES);
        MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_CREATE);
    }

    private void registerService(IBinder esmBinder) {
        try {
            ExtSrvManager.setBinder(esmBinder);
            ExtSrvManager.getInstance().addService(Const.CERTPROVIDER_SERVICE, mService);

            IBinder vpsBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
            VehiclePowerServiceManager.setBinder(vpsBinder);
            VehiclePowerServiceManager.getInstance()
                    .subscribeFWService(
                            mVehiclePowerServiceListener,
                            CertProviderService.class.getCanonicalName());
        } catch (RemoteException rex) {
            MLog.w(CERT_PROVIDER_SERVICE_FUNCTION_ID, EXEC_REGISTER_SERVICE);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_START_COMMAND);
        if (intent != null && intent.getExtras() != null) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            registerService(esmBinder);
        } else {
            mExtServiceConnection =
                    new ServiceConnection() {
                        private boolean mRegistered = false;
                        @Override
                        public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                            if (mRegistered) {
                                MLog.w(CERT_PROVIDER_SERVICE_FUNCTION_ID, ALREADY_CONNECTED);
                                return;
                            }
                            registerService(esmBinder);
                            mRegistered = true;
                        }

                        public void onServiceDisconnected(ComponentName name) {
                            // Stub only
                        }
                    };
            Intent esmIntent = new Intent();
            esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            bindService(esmIntent, mExtServiceConnection, BIND_AUTO_CREATE);
        }
        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        unregisterReceiver(mEsmBroadcastReceiver);
        if (mExtServiceConnection != null) {
            unbindService(mExtServiceConnection);
        }
        MLog.i(CERT_PROVIDER_SERVICE_FUNCTION_ID, ON_DESTROY);
        MLog.terminate(CERT_PROVIDER_SERVICE_FUNCTION_ID);
        super.onDestroy();
    }

    public long initImpl(ConfigType configType) {
        return MelcoCertProvider.init(configType);
    }

    public void finalizeImpl(long handle) {
        MelcoCertProvider.finish(handle);
    }

    public boolean addCertToChainImpl(long handle, byte[] cert) {
        return MelcoCertProvider.addCertToChain(handle, cert);
    }

    public boolean setSubjectNameImpl(long handle, String subjectName) {
        return MelcoCertProvider.setSubjectName(handle, subjectName);
    }

    public CertificateVerificationStatus verifyCertificateImpl(long handle, byte[] cert) {
        return MelcoCertProvider.verifyCertificate(handle, cert);
    }

    /*
     * ICertProviderService implementation
     */
    private final class CertProviderServiceImpl extends ICertProviderService.Stub {
        @Override
        public long init(ConfigType configType) {
            return initImpl(configType);
        }

        @Override
        public boolean finish(long handle) {
            finalizeImpl(handle);

            // Return parameter of AIDL finalize method guaranteed that client code which
            // trigger this method will be blocked until that moment
            // when receive the result from this operation.
            return true;
        }

        @Override
        public boolean addCertToChain(long handle, byte[] cert) {
            return addCertToChainImpl(handle, cert);
        }

        @Override
        public boolean setSubjectName(long handle, String subjectName) {
            return setSubjectNameImpl(handle, subjectName);
        }

        @Override
        public CertificateVerificationStatus verifyCertificate(long handle, byte[] cert) {
            return verifyCertificateImpl(handle, cert);
        }
    }
}
