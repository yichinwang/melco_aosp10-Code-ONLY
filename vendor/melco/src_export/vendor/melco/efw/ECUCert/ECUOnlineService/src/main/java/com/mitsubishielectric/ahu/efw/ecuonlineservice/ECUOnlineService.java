/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.AWAIT_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_CREATE_ONLINE_SERVICE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_SET_BINDERS;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERT_DOWNLOAD_FINISH_WAITING;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERT_DOWNLOAD_START;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CONNECTED_TO;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.DISCONNECTED_FROM;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.DOWNLOAD_CERTIFICATE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.DOWNLOAD_CERT_AWAIT_FAILED;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.DOWNLOAD_ECU_CERT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.EMPTY_BINDER;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.INIT_VEHICLE_CONFIG_SERVICE_BINDER_FAILED;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.INIT_VEHICLE_CONFIG_SERVICE_BINDER_SUCCESS;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.MESSAGES;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ON_BIND;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ON_CREATE;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ON_DESTROY;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ON_START_COMMAND;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ON_UNBIND;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.REBIND;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SEND_REPORT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.SUCCESS_SET_BINDERS;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.WAIT_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FEATURE_SET_SERVICE_PACKAGE;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.onlineservicemgr.IECUOnlineService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ECUOnlineService extends Service {
    private static final int waitServiceConnectionSec = 15;
    private static final int serviceUsedNum = 3;
    private static final String totalRetrialCounterFileName = "retrial_counter";
    private static final String counterFileName = "counter";

    private ECUCertManager mEcuCertManager;
    private VinNumber mVinNumber;
    private ECUOnlineServiceImpl mOnlineService;
    private FeatureSetServiceWrapper mFeatureSetServiceWrapper;
    private IServerUrlManager mServerUrlManager;

    private ServiceConnection mExtServiceConnection;
    private ServiceConnection mFeatureSetServiceConnection;

    Thread mThread;

    private CountDownLatch mCountDownLatch;

    private final IECUOnlineService.Stub mBinder =
            new IECUOnlineService.Stub() {
                @Override
                public byte[] downloadCertificate() {
                    MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, DOWNLOAD_CERTIFICATE);
                    return downloadEcuCert();
                }

                @Override
                public boolean sendReport(int errorId) {
                    MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, SEND_REPORT);
                    return sendReportToServer(errorId);
                }
            };

    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ON_BIND);
        return mBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ON_UNBIND);
        return true;
    }

    @Override
    public void onRebind(Intent intent) {
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, REBIND);
        super.onRebind(intent);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MLog.initialize(ECU_ONLINE_SERVICE_FUNCTION_ID, MESSAGES);
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ON_CREATE);
        mCountDownLatch = new CountDownLatch(serviceUsedNum);
        mEcuCertManager = new ECUCertManager();
        mVinNumber = new VinNumber();
        mFeatureSetServiceWrapper = new FeatureSetServiceWrapper();
        mServerUrlManager =
                ServerUrlManagerFactory.getInstance(mFeatureSetServiceWrapper, mVinNumber);
        connectToExtServiceManager();
        connectToFeatureSetService();
        createImplementation();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ON_START_COMMAND);
        boolean isNetworkReconnect;
        if (intent != null) {
            isNetworkReconnect = intent.getBooleanExtra("isNetworkReconnect", false);
        } else {
            isNetworkReconnect = true;
        }
        if (false == isNetworkReconnect) {
            IFileOperationWrapper counterFileWrapper =
                    new FileOperationWrapper(this.getFilesDir().toString() + "/" + counterFileName);
            ICounter counter = new Counter(counterFileWrapper);
            counter.clear();
        }

        mThread = new Thread(this::startDownloading);
        mThread.start();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, ON_DESTROY);
        MLog.terminate(ECU_ONLINE_SERVICE_FUNCTION_ID);
        if (mExtServiceConnection != null) {
            unbindService(mExtServiceConnection);
        }
        if (mFeatureSetServiceConnection != null) {
            unbindService(mFeatureSetServiceConnection);
        }
        mOnlineService = null;
        if (mThread != null) mThread.interrupt();
    }

    private void connectToExtServiceManager() {
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);

        mExtServiceConnection =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        if (binder == null) {
                            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, EMPTY_BINDER, "Ext Service");
                            return;
                        }
                        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, CONNECTED_TO, "Ext Service");
                        ExtSrvManager.setBinder(binder);
                        if (mVinNumber.initCpuComServiceConnection()) {
                            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, SUCCESS_SET_BINDERS);
                        } else {
                            // Currently VIN is needed for the report stage, certificate chain
                            // can be downloaded and saved without VIN, so proceeding even if the
                            // connection is not established
                            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_SET_BINDERS);
                        }
                        if (mServerUrlManager.initVehicleConfigServiceBinder()) {
                            MLog.i(
                                    ECU_ONLINE_SERVICE_FUNCTION_ID,
                                    INIT_VEHICLE_CONFIG_SERVICE_BINDER_SUCCESS);
                        } else {
                            MLog.w(
                                    ECU_ONLINE_SERVICE_FUNCTION_ID,
                                    INIT_VEHICLE_CONFIG_SERVICE_BINDER_FAILED);
                        }
                        connectToEcuCertServiceManager();

                        mCountDownLatch.countDown();
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, DISCONNECTED_FROM, "Ext Service");
                    }
                };
        bindService(intent, mExtServiceConnection, BIND_AUTO_CREATE);
    }

    private void connectToEcuCertServiceManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            mEcuCertManager.setECUCertOnlineServiceManagerBinder(binder);
            mCountDownLatch.countDown();
            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, CONNECTED_TO, "ECUCertService");
        } else {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, EMPTY_BINDER, "ECUCertService");
        }
    }

    private void connectToFeatureSetService() {
        Intent intent = new Intent();
        intent.setClassName(FEATURE_SET_SERVICE_PACKAGE, FEATURE_SET_SERVICE_CLASS_NAME);

        mFeatureSetServiceConnection =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        if (binder == null) {
                            MLog.w(
                                    ECU_ONLINE_SERVICE_FUNCTION_ID,
                                    EMPTY_BINDER,
                                    "FeatureSetService");
                            return;
                        }
                        MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, CONNECTED_TO, "FeatureSetService");
                        mFeatureSetServiceWrapper.setFeatureSetServiceBinder(binder);
                        mCountDownLatch.countDown();
                    }

                    public void onServiceDisconnected(ComponentName name) {
                        MLog.i(
                                ECU_ONLINE_SERVICE_FUNCTION_ID,
                                DISCONNECTED_FROM,
                                "FeatureSetService");
                    }
                };
        bindService(intent, mFeatureSetServiceConnection, BIND_AUTO_CREATE);
    }

    private void createImplementation() {
        IDelay delay = new Delay();

        IFileOperationWrapper counterFileWrapper =
                new FileOperationWrapper(this.getFilesDir().toString() + "/" + counterFileName);
        ICounter counter = new Counter(counterFileWrapper);
        IRetryStrategyParametersManager retryStrategyParametersManager =
                new RetryStrategyParametersManager();

        IFileOperationWrapper totalRetrialFileWrapper =
                new FileOperationWrapper(
                        this.getFilesDir().toString() + "/" + totalRetrialCounterFileName);
        ICounter totalRetrial = new Counter(totalRetrialFileWrapper);

        IHTTPWrapper httpWrapper = new HTTPWrapper(mServerUrlManager, getApplicationContext());
        ICertLoader certLoader = new CertLoader(httpWrapper);

        IECUCertLoader ecuCertLoader = new ECUCertLoader(mEcuCertManager, certLoader);
        IStatusReporter statusReporter =
                new StatusReporter(mEcuCertManager, httpWrapper, mVinNumber);

        mOnlineService =
                new ECUOnlineServiceImpl(
                        delay,
                        counter,
                        totalRetrial,
                        ecuCertLoader,
                        mEcuCertManager,
                        statusReporter,
                        retryStrategyParametersManager);
    }

    private byte[] downloadEcuCert() {
        byte[] leafCert = new byte[0];
        waitConnectionsWithMelcoServices();
        if (mOnlineService != null) {
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_DOWNLOAD_START);
            leafCert = mOnlineService.downloadEcuCert();
            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, DOWNLOAD_ECU_CERT, leafCert.length == 0 ? 0 : 1);
        } else {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_CREATE_ONLINE_SERVICE);
        }
        return leafCert;
    }

    private boolean sendReportToServer(int errorId) {
        boolean res = false;
        waitConnectionsWithMelcoServices();
        if (mOnlineService != null) {
            res = mOnlineService.sendReport(errorId);
        } else {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_CREATE_ONLINE_SERVICE);
        }
        return res;
    }

    private void waitConnectionsWithMelcoServices() {
        do {
            try {
                if (mCountDownLatch.await(waitServiceConnectionSec, TimeUnit.SECONDS)) {
                    MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_DOWNLOAD_FINISH_WAITING);
                } else {
                    MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, DOWNLOAD_CERT_AWAIT_FAILED);
                }
                break;
            } catch (InterruptedException e) {
                MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, AWAIT_EXCEPTION, e.toString());
                /* Restore interrupted state... */
                Thread.currentThread().interrupt();
            }
        } while (mOnlineService == null);
    }

    private void startDownloading() {
        waitConnectionsWithMelcoServices();
        if (mOnlineService != null) {
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_DOWNLOAD_START);
            try {
                boolean res = mOnlineService.startDownloadingOfEcuCert();
                MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, DOWNLOAD_ECU_CERT, res ? 0 : 1);
            } catch (InterruptedException e) {
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, WAIT_EXCEPTION, e.toString());
                Thread.currentThread().interrupt();
            }
        } else {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_CREATE_ONLINE_SERVICE);
        }
        stopSelf();
    }
}
