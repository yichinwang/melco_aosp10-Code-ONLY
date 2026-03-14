/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EMA_ESM_GET_SERVICE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESMA_ON_FW_SER_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESMA_ON_FW_SER_RESTARTED_BINDER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESMA_ON_FW_SER_RESTARTED_BINDER_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ESMA_ON_FW_SER_RESTARTED_UNKNOWN_SERVICE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SEMA_WAIT_CMS_BEGIN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SEMA_WAIT_CMS_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SEMA_WAIT_CMS_FINISH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.LOGDOG_LOG_REQUEST_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.POPUP_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_WRITER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

public class ExtendedServiceManagerAdapter
        implements IExtendedServiceManagerAdapter, IFwServiceRestartEventReceiver {

    private static final int WAIT_LOOP_DELAY = 50; // ms

    private final ExtSrvManager mExtSrvManager;

    private final CpuComManager mCpuComManager;
    private final ExternalInputKeyManager mExternalInputKeyManager;
    private final PopupManager mPopupManager;
    private final VehiclePowerServiceManager mVehiclePowerServiceManager;
    private final VehicleConfigManager mVehicleConfigManager;
    private final LogdogLogRequestManager mLogdogLogRequestManager;
    private ConnectionManagementServiceManager mConnectionManagementServiceManager;

    public ExtendedServiceManagerAdapter(ExtSrvManager extSrvManager) {
        mExtSrvManager =
                Objects.requireNonNull(
                        extSrvManager,
                        "ISM.ExtendedServiceManagerAdapter: ExtSrvManager should be not null");

        // CpuComManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "CpuComService");
        CpuComManager.setBinder(mExtSrvManager.getService(CPU_COM_SERVICE));
        mCpuComManager = CpuComManager.getInstance();

        // ExternalInputKeyManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "ExternalInputKeyService");
        ExternalInputKeyManager.setBinder(mExtSrvManager.getService(EXTERNAL_INPUT_KEY_SERVICE));
        mExternalInputKeyManager = ExternalInputKeyManager.getInstance();

        // PopupManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "PopupService");
        PopupManager.setBinder(mExtSrvManager.getService(POPUP_SERVICE));
        mPopupManager = PopupManager.getInstance();

        // VehiclePowerServiceManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "VehiclePowerService");
        VehiclePowerServiceManager.setBinder(mExtSrvManager.getService(VEHICLE_POWER_SERVICE));
        mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();

        // VehicleConfigManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "VehicleConfigServiceReader");
        VehicleConfigManager.setReaderBinder(
                mExtSrvManager.getService(VEHICLE_CONFIG_READER_SERVICE));
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "VehicleConfigServiceWriter");
        VehicleConfigManager.setWriterBinder(
                mExtSrvManager.getService(VEHICLE_CONFIG_WRITER_SERVICE));
        mVehicleConfigManager = VehicleConfigManager.getInstance();

        // LogdogLogRequestManager
        MLog.i(ISM_FUNCTION_ID, EMA_ESM_GET_SERVICE, "LogdogLogRequestService");
        LogdogLogRequestManager.setBinder(mExtSrvManager.getService(LOGDOG_LOG_REQUEST_SERVICE));
        mLogdogLogRequestManager = LogdogLogRequestManager.getInstance();
    }

    @Override
    public CpuComManager getCpuComManager() {
        return mCpuComManager;
    }

    @Override
    public ExternalInputKeyManager getExternalInputKeyManager() {
        return mExternalInputKeyManager;
    }

    @Override
    public PopupManager getPopupManager() {
        return mPopupManager;
    }

    @Override
    public ConnectionManagementServiceManager getConnectionManagementServiceManager() {
        if (mConnectionManagementServiceManager == null) {
            waitCms();
            ConnectionManagementServiceManager.setBinder(mExtSrvManager.getService(CMS_SERVICE));
            mConnectionManagementServiceManager = ConnectionManagementServiceManager.getInstance();
        }

        return mConnectionManagementServiceManager;
    }

    @Override
    public VehiclePowerServiceManager getVehiclePowerServiceManager() {
        return mVehiclePowerServiceManager;
    }

    @Override
    public VehicleConfigManager getVehicleConfigManager() {
        return mVehicleConfigManager;
    }

    @Override
    public LogdogLogRequestManager getLogdogLogRequestManager() {
        return mLogdogLogRequestManager;
    }

    private void waitCms() {
        MLog.i(ISM_FUNCTION_ID, SEMA_WAIT_CMS_BEGIN);

        while (mExtSrvManager.getService(CMS_SERVICE) == null) {
            try {
                Thread.sleep(WAIT_LOOP_DELAY);
            } catch (InterruptedException e) {
                logException(SEMA_WAIT_CMS_EXCEPTION, e);
                Thread.currentThread().interrupt();
            }
        }

        MLog.i(ISM_FUNCTION_ID, SEMA_WAIT_CMS_FINISH);
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        MLog.i(ISM_FUNCTION_ID, ESMA_ON_FW_SER_RESTARTED, serviceName);

        if (binder == null) {
            MLog.w(ISM_FUNCTION_ID, ESMA_ON_FW_SER_RESTARTED_BINDER_NULL);
            return;
        } else {
            MLog.i(ISM_FUNCTION_ID, ESMA_ON_FW_SER_RESTARTED_BINDER, "" + binder);
        }

        switch (serviceName) {
            case CPU_COM_SERVICE:
                CpuComManager.setBinder(binder);
                break;

            case EXTERNAL_INPUT_KEY_SERVICE:
                ExternalInputKeyManager.setBinder(binder);
                break;

            case POPUP_SERVICE:
                PopupManager.setBinder(binder);
                break;

            case VEHICLE_POWER_SERVICE:
                VehiclePowerServiceManager.setBinder(binder);
                break;

            case VEHICLE_CONFIG_READER_SERVICE:
                VehicleConfigManager.setReaderBinder(binder);
                break;

            case VEHICLE_CONFIG_WRITER_SERVICE:
                VehicleConfigManager.setWriterBinder(binder);
                break;

            case CMS_SERVICE:
                ConnectionManagementServiceManager.setBinder(binder);
                break;

            case LOGDOG_LOG_REQUEST_SERVICE:
                LogdogLogRequestManager.setBinder(binder);
                break;

            default:
                MLog.w(ISM_FUNCTION_ID, ESMA_ON_FW_SER_RESTARTED_UNKNOWN_SERVICE);
        }
    }
}
