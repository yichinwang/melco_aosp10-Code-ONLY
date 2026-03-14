/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_GET_CERT_CHAIN;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_IMPORT_CERT_CHAIN;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CAN_NOT_SEND_REPORT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERT_CHAIN_DOWNLOAD_SUCCESS;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.CERT_INSTALLED_MANUALLY;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.PROCESSING_CERT_CHAIN;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.REPORT_NOT_SENT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.START_WAITING;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.STOP_WAITING;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

final class ECUOnlineServiceImpl {

    private IECUCertLoader mEcuCertLoader;
    private IECUCertManager mEcuCertManager;
    private IStatusReporter mStatusReporter;

    private IDelay mDelay;
    private ICounter mCounter;
    private ICounter mTotalRetrial;
    private IRetryStrategyParametersManager mRetryStrategyParametersManager;

    private DetailErrorCode mLastErrorCode;

    private static CertChainInstallStatus mStatus;

    ECUOnlineServiceImpl(
            IDelay delay,
            ICounter counter,
            ICounter totalRetrial,
            IECUCertLoader ecuCertLoader,
            IECUCertManager ecuCertManager,
            IStatusReporter statusReporter,
            IRetryStrategyParametersManager retryStrategyParametersManager) {
        mCounter = counter;
        mTotalRetrial = totalRetrial;
        mEcuCertLoader = ecuCertLoader;
        mEcuCertManager = ecuCertManager;
        mStatusReporter = statusReporter;
        mDelay = delay;
        mRetryStrategyParametersManager = retryStrategyParametersManager;
    }

    private CertificateChain getCertificateChain() throws InterruptedException {
        CertificateChain certificateChain = null;
        do {
            mStatus = mEcuCertManager.getEcuCertStatus();
            if (CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED == mStatus) {
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_INSTALLED_MANUALLY);
                break;
            }
            if (CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED == mStatus) {
                int daley =
                        mRetryStrategyParametersManager.getTimeout(mStatus) * mCounter.getValue();
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, START_WAITING, daley);
                mDelay.wait(daley);
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, STOP_WAITING);
                mTotalRetrial.increment();
                mCounter.increment();
            } else if (CertChainInstallStatus.CERT_2_INSTALLATION_ERROR == mStatus) {
                int daley = mRetryStrategyParametersManager.getTimeout(mStatus);
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, START_WAITING, daley);
                mDelay.wait(daley);
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, STOP_WAITING);
                mCounter.increment();
            }
            certificateChain = mEcuCertLoader.downloadEcuCert();
            if (certificateChain != null) {
                MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_CHAIN_DOWNLOAD_SUCCESS);
                break;
            }
            if (mTotalRetrial.getValue()
                    >= mRetryStrategyParametersManager.getTotalRetrialCounterMax()) {
                if (CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED == mStatus) {
                    mEcuCertManager.raiseDTC();
                } else if (CertChainInstallStatus.CERT_2_INSTALLATION_ERROR == mStatus) {
                    mCounter.set(mRetryStrategyParametersManager.getCounterMax());
                }
                break;
            }
        } while (mCounter.getValue() < mRetryStrategyParametersManager.getCounterMax());
        return certificateChain;
    }

    private boolean processCertificateChain(CertificateChain certificateChain) {
        boolean retVal = true;
        mLastErrorCode = mEcuCertManager.importEcuCert(certificateChain);
        if (mLastErrorCode != DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS) {
            MLog.w(
                    ECU_ONLINE_SERVICE_FUNCTION_ID,
                    CAN_NOT_IMPORT_CERT_CHAIN,
                    mLastErrorCode.ordinal());
            retVal = false;
        }
        return retVal;
    }

    private void sendReport() {
        if (!mStatusReporter.sendReport(mLastErrorCode)) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_SEND_REPORT);
        }
    }

    boolean sendReport(int errorId) {
        boolean res = true;
        if (!mStatusReporter.sendReport(DetailErrorCode.fromInt(errorId))) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_SEND_REPORT);
            res = false;
        }
        return res;
    }

    byte[] downloadEcuCert() {
        byte[] leafCert = new byte[0];
        CertificateChain certificateChain = mEcuCertLoader.downloadEcuCert();
        if (certificateChain != null) {
            leafCert = certificateChain.getData().get(0);
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CERT_CHAIN_DOWNLOAD_SUCCESS);
        }
        return leafCert;
    }

    boolean startDownloadingOfEcuCert() throws InterruptedException {
        boolean retVal = false;
        CertificateChain certificateChain = getCertificateChain();
        if (certificateChain != null) {
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, PROCESSING_CERT_CHAIN);
            retVal = processCertificateChain(certificateChain);
        } else {
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, CAN_NOT_GET_CERT_CHAIN);
            mLastErrorCode = DetailErrorCode.CERTIFICATE_DOWNLOAD_FAILED;
        }
        if ((mCounter.getValue() >= mRetryStrategyParametersManager.getCounterMax()
                        && mTotalRetrial.getValue()
                                < mRetryStrategyParametersManager.getTotalRetrialCounterMax())
                || CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED == mStatus) {
            MLog.d(ECU_ONLINE_SERVICE_FUNCTION_ID, REPORT_NOT_SENT);
        } else {
            sendReport();
        }
        return retVal;
    }
}
