/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_ECU_CERT_STATUS_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.GET_SERIAL_NUMBER_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.IMPORT_ECU_CERT_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.TOTAL_RETRIAL_MAX_EXCEPTION;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.ecucertonlinemgr.ECUCertOnlineServiceManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

class ECUCertManager implements IECUCertManager {
    private ECUCertOnlineServiceManager mOnlineManager;

    @Override
    public DetailErrorCode importEcuCert(CertificateChain certChain) {
        DetailErrorCode retVal;
        try {
            retVal = mOnlineManager.importCertChain(certChain);
        } catch (RemoteException e) {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, IMPORT_ECU_CERT_EXCEPTION, e.toString());
            return null;
        }
        return retVal;
    }

    @Override
    public String getSerialNumber() {
        String retVal = null;
        try {
            retVal = mOnlineManager.getECUIdentityNumber();
        } catch (RemoteException e) {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_SERIAL_NUMBER_EXCEPTION, e.toString());
        }
        return retVal;
    }

    @Override
    public CertChainInstallStatus getEcuCertStatus() {
        CertChainInstallStatus retVal = null;
        try {
            retVal = mOnlineManager.getInstallationStatus();
        } catch (RemoteException e) {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, GET_ECU_CERT_STATUS_EXCEPTION, e.toString());
        }
        return retVal;
    }

    @Override
    public boolean raiseDTC() {
        boolean retVal = false;
        try {
            retVal = mOnlineManager.raiseDTC();
        } catch (RemoteException e) {
            MLog.e(ECU_ONLINE_SERVICE_FUNCTION_ID, TOTAL_RETRIAL_MAX_EXCEPTION, e.toString());
        }
        return retVal;
    }

    void setECUCertOnlineServiceManagerBinder(IBinder binder) {
        ECUCertOnlineServiceManager.setBinder(binder);
        mOnlineManager = ECUCertOnlineServiceManager.getInstance();
    }
}
