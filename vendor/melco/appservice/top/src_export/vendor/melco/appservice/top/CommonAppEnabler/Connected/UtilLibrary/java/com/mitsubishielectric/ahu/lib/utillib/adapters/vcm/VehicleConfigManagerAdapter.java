/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.Utils;
import com.mitsubishielectric.ahu.lib.utillib.UtilLibraryLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EClusterDisplayType;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EEcuPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EGpsPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ENavPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ETbmPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ESwUpdateStatus;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EVehicleLine;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CanArchiRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.ClusterDisplayTypeRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CountryCodeRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuKeyPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuPartNumberRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.EcuSerialNumberRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.GpsPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.IRepeatRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.NavPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.PackageVersionRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.TbmPresenceRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.SwUpdateStatusRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleConfigManagerRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleLineRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.VehicleModelRequest;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.WifiPresenceRequest;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class VehicleConfigManagerAdapter implements ICaeAdapter<VehicleConfigManager> {
    private final static VehicleConfigManagerAdapter INSTANCE = new VehicleConfigManagerAdapter();

    private AtomicReference<VehicleConfigManager> mVcm = new AtomicReference<>(null);
    private final ReentrantLock mInitLock = new ReentrantLock();
    private final Condition mInitCv = mInitLock.newCondition();
    private final AtomicBoolean mIsAdapterInitialized = new AtomicBoolean(false);

    private VehicleConfigManagerAdapter() {
        UtilLibraryLog.initialize();
    }

    public static VehicleConfigManagerAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean initializeConnection(@NonNull VehicleConfigManager connInstance) {
        try {
            mInitLock.lock();
            mVcm.set(connInstance);
            mIsAdapterInitialized.set(true);
            mInitCv.signalAll();
            MLog.i(UtilLibraryLog.FUNC_ID,
                    UtilLibraryLog.LOG_ID_VCM_ADAPTER_INITIALIZED);
        } finally {
            mInitLock.unlock();
        }

        return true;
    }

    @Override
    public boolean terminateConnection() {
        if (isAdapterInitialized()) {
            mIsAdapterInitialized.set(false);
        }
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_TERMINATED);
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mIsAdapterInitialized.get() && mVcm.get() != null;
    }

    @NonNull
    public CompletableResponse<EVehicleLine> getVehicleLine() {
        VehicleLineRequest request = new VehicleLineRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), VehicleLineRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<ECanArchi> getCanArchi() {
        CanArchiRequest request = new CanArchiRequest(true);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), CanArchiRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<EWifiPresence> getWifiPresence() {
        WifiPresenceRequest request = new WifiPresenceRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), WifiPresenceRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<EEcuPresence> getEcuKeyPresence(@NonNull String proxiKey) {
        EcuKeyPresenceRequest request = new EcuKeyPresenceRequest(proxiKey);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), EcuKeyPresenceRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<EClusterDisplayType> getClusterDisplayType() {
        ClusterDisplayTypeRequest request = new ClusterDisplayTypeRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), ClusterDisplayTypeRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<ESwUpdateStatus> getSwUpdateStatus() {
        SwUpdateStatusRequest request = new SwUpdateStatusRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), SwUpdateStatusRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<Integer> getCountryCode() {
        CountryCodeRequest request = new CountryCodeRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), CountryCodeRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<String> getEcuPartNumber(@NonNull String regionName) {
        EcuPartNumberRequest request = new EcuPartNumberRequest(regionName);
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), EcuPartNumberRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<String> getEcuSerialNumber() {
        EcuSerialNumberRequest request = new EcuSerialNumberRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), EcuSerialNumberRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<byte[]> getPackageVersion() {
        PackageVersionRequest request = new PackageVersionRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), PackageVersionRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<ETbmPresence> getTbmPresence() {
        TbmPresenceRequest request = new TbmPresenceRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), TbmPresenceRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<EGpsPresence> getGpsPresence() {
        GpsPresenceRequest request = new GpsPresenceRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), GpsPresenceRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<ENavPresence> getNavPresence() {
        NavPresenceRequest request = new NavPresenceRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), NavPresenceRequest.class.getSimpleName());
        return submitRequest(request);
    }

    @NonNull
    public CompletableResponse<String> getVehicleModel() {
        VehicleModelRequest request = new VehicleModelRequest();
        MLog.i(UtilLibraryLog.FUNC_ID,
                UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_SUBMITTED,
                request.hashCode(), VehicleModelRequest.class.getSimpleName());
        return submitRequest(request);
    }

    private <ProxiType> CompletableResponse<ProxiType> submitRequest(
            @NonNull final VehicleConfigManagerRequest<ProxiType> request) {
        // perform first attempt with immediate response and if it reports failure, then create
        // a background thread to repeat requests (a user receives an uncompleted response).
        if (!(isAdapterInitialized() && request.execute(mVcm.get()))) {
            IRepeatRequest repeatingRequest = (timeoutMs) -> {
                MLog.i(UtilLibraryLog.FUNC_ID,
                        UtilLibraryLog.LOG_ID_VCM_ADAPTER_REPEAT_REQUEST_WAS_CALLED,
                        (int)timeoutMs);
                // submit the request repeatedly until it is completed successfully
                while (true) {
                    try {
                        // wait until this adapter is ready to request vcm.
                        if (!isAdapterInitialized()) {
                            mInitLock.lock();
                            if (!isAdapterInitialized()) {
                                mInitCv.await();
                            }
                            mInitLock.unlock();
                        }

                        // additional check to consider spurious wakeups
                        if (isAdapterInitialized() && request.execute(mVcm.get())) {
                            break; // exit from a thread once the request is completed successfully
                        }

                        // wait for a timeout before taking the next attempt
                        Thread.sleep(timeoutMs);
                    } catch (Exception e) { // catch all exceptions to continue repeating requests.
                        // NOTE:
                        // we should not set interrupted for the thread in case of
                        // InterruptedException because it will cause Thread.sleep()
                        // to throw InterruptedException and it will lead to the endless loop
                        // we control the entire call stack of the thread, therefore
                        // setting interrupted is not crucial
                        // Thread.currentThread().interrupt();
                        MLog.w(UtilLibraryLog.FUNC_ID,
                                UtilLibraryLog.LOG_ID_VCM_ADAPTER_EXCEPTION,
                                Utils.getStackTraceFromThrowable(e));
                    } finally {
                        // make sure that the current thread has released the lock
                        if (mInitLock.isHeldByCurrentThread()) {
                            mInitLock.unlock();
                        }
                    }
                    MLog.i(UtilLibraryLog.FUNC_ID,
                            UtilLibraryLog.LOG_ID_VCM_ADAPTER_REQUEST_REPEATED,
                            request.hashCode());
                }
            };

            request.submitDeferredRepeatingTask(repeatingRequest);
        }

        return request.getResponse();
    }
}
