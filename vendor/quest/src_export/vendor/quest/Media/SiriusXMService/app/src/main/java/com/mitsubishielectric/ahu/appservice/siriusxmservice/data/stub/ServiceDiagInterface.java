/*
 * @file      ServiceDiagInterface.java
 * @brief     This is the stub implementation for ISiriusxmDiagInterface. The apis in this file
 *            is used by diag.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Stub implementation class for ISiriusxmDiagInterface.aidl.
 */
class ServiceDiagInterface extends ISiriusxmDiagnosticInterface.Stub {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private final SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     *@brief This is the default constructor for ServiceDiagInterface.
     */
    public ServiceDiagInterface() {
        TraceLog.entryLog();
        mSiriusxmServiceManager = SiriusxmServiceManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  diagCallback    : Instance of ISiriusxmDiagnosticCallback.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void registerDiagnosticsCallback(ISiriusxmDiagnosticCallback diagCallback) throws RemoteException {
        mSiriusxmServiceManager.registerEngModeCallback(diagCallback);
    }

    /**
     * @brief  This method is called to unregister the callback listener.
     * @param  diagCallback    : Instance of ISiriusxmDiagnosticCallback.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void unRegisterDiagnosticsCallback(ISiriusxmDiagnosticCallback diagCallback) throws RemoteException {
        mSiriusxmServiceManager.unRegisterEngModeCallback(diagCallback);
    }

    /**
     * @brief  This method will get the antenna status.
     * @return AntennaStatusInfo  : The instance of the api call.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public AntennaStatusInfo getAntennaStatusInfo() throws RemoteException {
        return mSiriusxmServiceManager.getAntennaStatusInfo();
    }

    /**
     * @brief  This method will get the signal quality parameters.
     * @return SignalQualityInfo  : The instance of the api call.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public SignalQualityInfo getSignalQualityParams() throws RemoteException {
        return mSiriusxmServiceManager.getSignalQualityParams();
    }

    /**
     * @brief  This method will get the overlay signal quality parameters.
     * @return SignalQualityInfo  : The instance of the api call.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public SignalQualityInfo getOverlaySignalQualityParams() throws RemoteException {
        return mSiriusxmServiceManager.getOverlaySignalQualityParams();
    }

    /**
     * @brief  This method will get the module version.
     * @return ModuleVersionInfo  : The instance of the api call.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public ModuleVersionInfo getModuleVersionInfo() throws RemoteException {
        return mSiriusxmServiceManager.getModuleVersionInfo();
    }

    /**
     * @brief  This method will get the subscription info.
     * @return SubscriptionInfo  : The instance of the api call.
     * @throws RemoteException    : Thrown when Binder remote-invocation fails.
     */
    @Override
    public SubscriptionInfo getSubscriptionInfo() throws RemoteException {
        return mSiriusxmServiceManager.getSubscriptionInfo();
    }

    /**
     * @brief  This method is called to start engineering mode.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void startEngMode() throws RemoteException {
        mSiriusxmServiceManager.startEngMode();
    }

    /**
     * @brief  This method is called to stop engineering mode.
     * @return int             : The status of the api call.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public int stopEngMode() throws RemoteException {
        return mSiriusxmServiceManager.stopEngModeCallback();
    }

    /**
     * @brief  This method is called to get EMMA version for Engineering mode.
     * @return String       : Returns EMMA version.
     */
    @Override
    public String getEmmaVersion() {
        return mSiriusxmServiceManager.getEmmaVersion();
    }

    /**
     * @brief  This method is called to get Radio Id for Engineering mode.
     * @return String       : Returns Radio Id.
     */
    @Override
    public String getRadioId() {
        return mSiriusxmServiceManager.getSxmRadioId();
    }

    /**
     * @brief This method is called to reset the baseline in sxm.
     */
    @Override
    public void baselineReset() throws RemoteException {
        TraceLog.entryLog();
        mSiriusxmServiceManager.baselineReset();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to reset IVSM.
     * @return boolean : status of the API call.
     */
    @Override
    public void resetIvsm() throws RemoteException {
        TraceLog.entryLog();
        mSiriusxmServiceManager.resetIvsm();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to tune to next channel in Diag.
     * @param direction : This value determines whether to tune to prev/next
     * @return int : The status of the api call.
     */
    @Override
    public int tuneToNextChannel(int direction) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.tuneToNextChannel(direction);
    }

    /**
     * @brief This method is to get pellet information.
     */
    @Override
    public void getPelletInfo() {
        TraceLog.entryLog();
        mSiriusxmServiceManager.getPelletInfo();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get current playing channel number in Diag.
     * @return long : Current playing channel number.
     */
    @Override
    public long getSdarChannelNumber() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSiriusxmServiceManager.getSdarChannelNumber();
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagCallback.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void registerDiagCallback(ISiriusxmDiagCallback diagCallback) throws RemoteException {
        mSiriusxmServiceManager.registerDiagnosticsCallback(diagCallback);
    }

    /**
     * @brief This method is called to unregister the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagCallback.
     * @throws RemoteException : Thrown when Binder remote-invocation fails.
     */
    @Override
    public void unRegisterDiagCallback(ISiriusxmDiagCallback diagCallback) throws RemoteException {
        mSiriusxmServiceManager.unRegisterDiagnosticsCallback(diagCallback);
    }

    /**
     * @brief This method is to start select routine API for MPFA.
     * @param packageIndex Int : Package Index.
     */
    @Override
    public void selectRoutine(int packageIndex) {
        mSiriusxmServiceManager.selectRoutine(packageIndex);
    }

    /**
     * @brief This method is to start validate package API for MPFA.
     */
    @Override
    public void validatePackage() {
        mSiriusxmServiceManager.validatePackage();
    }

    /**
     * @brief This method is to get select routine indication code.
     * @param packageIndex Int : Package Index.
     */
    @Override
    public void getSelectRoutineWithResult(int packageIndex) {
        mSiriusxmServiceManager.getSelectRoutineWithResult(packageIndex);
    }

    /**
     * @brief This method is to get validate package indication code.
     */
    @Override
    public void getValidatePackageWithResult() {
        mSiriusxmServiceManager.getValidatePackageWithResult();
    }

    /**
     * @brief This method is to set package indication query.
     * @param packageIndex Int : Package Index.
     */
    @Override
    public int setPackageIndicationQuery(int packageIndex) {
        return mSiriusxmServiceManager.setPackageIndicationQuery(packageIndex);
    }

    /**
     * @brief  This method will set UART connection state to given input state.
     * @param  state : Integer state ON or OFF.
     */
    @Override
    public void setUartConnectionEnabled(boolean state) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mSiriusxmServiceManager.setUartConnectionEnabled(state);
    }

    /**
     * @brief  This method will get UART connection state to given input state.
     */
    @Override
    public void getUartConnectionEnabled() throws RemoteException {
        TraceLog.entryLog();
        mSiriusxmServiceManager.getUartConnectionEnabled();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to get package indication code.
     */
    @Override
    public void getPackageIndicationValidate() {
        mSiriusxmServiceManager.getPackageIndicationValidate();
    }

    /**
     * @brief This method is to get historical data of SiriusXm.
     * @return int : Returns Historic data counter.
     */
    @Override
    public int getSiriusXmHistoricalData() {
        return mSiriusxmServiceManager.getSiriusXmHistoricalData();
    }

    /**
     * @brief  This method is to tune to channel based on channel number.
     * @param  channelNumber : Channel number to be tuned.
     * @return int : Returns API result.
     */
    @Override
    public int tuneToChannel(long channelNumber) {
        return mSiriusxmServiceManager.tuneToChannel(channelNumber);
    }
}
