/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.engmode;

class EngModeServiceStubImpl extends IEngModeService.Stub {
    private EngModeServiceImpl mEngModeServiceImpl;
    public EngModeServiceStubImpl(EngModeServiceImpl service) {
        mEngModeServiceImpl = service;
    }

    @Override
    public void setAutoLogAfterUpdateSuccess(boolean value) {
        mEngModeServiceImpl.setAutoLogAfterUpdateSuccess(value);
    }

    @Override
    public void setPkgFormatVerCheck(boolean value) {
        mEngModeServiceImpl.setPkgFormatVerCheck(value);

    }

    @Override
    public void setConditionCheck(boolean value) {
        mEngModeServiceImpl.setConditionCheck(value);
    }

    @Override
    public void setUseDevServer(boolean value) {
        mEngModeServiceImpl.setUseDevServer(value);
    }

    @Override
    public void setVcpuUpdateCommunicationMethod(EVCPUBus value) {
        mEngModeServiceImpl.setVcpuUpdateCommunicationMethod(value);
    }

    @Override
    public void setNetworkPath(ENetPath value) {
        mEngModeServiceImpl.setNetworkPath(value);
    }

    @Override
    public void setFOTAServerConnectionStatus(boolean connected) {
        mEngModeServiceImpl.setFOTAServerConnectionStatus(connected);
    }

    @Override
    public void updateDownloadHistory(String value) {
        mEngModeServiceImpl.updateDownloadHistory(value);
    }

    @Override
    public boolean getAutoLogAfterUpdateSuccess() {
        return mEngModeServiceImpl.getAutoLogAfterUpdateSuccess();
    }

    @Override
    public boolean getPkgFormatVerCheck() {
        return mEngModeServiceImpl.getPkgFormatVerCheck();
    }

    @Override
    public boolean getConditionCheck() {
        return mEngModeServiceImpl.getConditionCheck();
    }

    @Override
    public boolean getUseDevServer() {
        return mEngModeServiceImpl.getUseDevServer();
    }

    @Override
    public EVCPUBus getVcpuUpdateCommunicationMethod() {
        return mEngModeServiceImpl.getVcpuUpdateCommunicationMethod();
    }

    @Override
    public ENetPath getNetworkPath() {
        return mEngModeServiceImpl.getNetworkPath();
    }

    @Override
    public String getFOTAClientVersion() {
        return mEngModeServiceImpl.getFOTAClientVersion();
    }

    @Override
    public boolean getFOTAServerConnectionStatus() {
        return mEngModeServiceImpl.getFOTAServerConnectionStatus();
    }

    @Override
    public String getDownloadHistory() {
        return mEngModeServiceImpl.getDownloadHistory();
    }
}
