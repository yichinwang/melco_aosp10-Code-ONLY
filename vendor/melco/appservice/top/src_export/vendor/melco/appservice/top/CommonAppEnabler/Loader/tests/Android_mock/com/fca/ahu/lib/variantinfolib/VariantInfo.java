/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.variantinfolib;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;

import com.fca.uconnect.managers.IVariantInfo;

public final class VariantInfo implements IVariantInfo {

    private final String mVersion = "VariantInfo v0.1";

    private final IFcaVariantInfoService mService;

    public VariantInfo(IFcaVariantInfoService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

	@Override
    public int getCANArchitectureType() { return -1; }

	@Override
	public String[] getAvailableECUs() { return null; }

	@Override
	public String getDisplayVariant() { return null; }

	@Override
	public String getECallPhoneNumber() { return null; }

	@Override
	public String getHUPartNumber(int numType) { return null; }

	@Override
	public String getHUserialNumber() { return null; }

	@Override
	public String getOSVersion() { return null; }

	@Override
	public String getPlatformVariant() { return null; }

	@Override
	public String getPlatformVersion() { return null; }

	@Override
	public String getSWBranch() { return null; }

	@Override
	public int getTBMPresent() { return -1; }

	@Override
	public int getGPSPresent() { return -1; }

	@Override
	public String getVIN() { return null; }

	@Override
	public int getFOTAUpdateState() { return -1; }

	@Override
	public boolean playTone(int tone) { return false; }

	@Override
	public boolean registerFOTAStateChange(final FcaFOTAStateChange callBack) { return false; }

	@Override
	public boolean unregisterFOTAStateChange(final FcaFOTAStateChange callBack) { return false; }

	@Override
    public boolean isNavPresent() { return true; }
}
