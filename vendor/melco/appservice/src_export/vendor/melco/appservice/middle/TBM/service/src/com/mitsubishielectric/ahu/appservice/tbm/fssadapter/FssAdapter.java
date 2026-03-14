/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.fssadapter;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_ADAPTER_GET_MARKET_AREA_BINDER_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_ADAPTER_GET_MARKET_AREA_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_ADAPTER_GET_MARKET_AREA_VALUE_RECEIVED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_BINDER_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IHybridButtonAvailabilityProvider;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IMarketAreaProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

public final class FssAdapter implements IMarketAreaProvider, IHybridButtonAvailabilityProvider {

    private final IFssConnector mFssConnector;

    public FssAdapter(IFssConnector fssConnector) {
        mFssConnector = fssConnector;
    }

    @Override
    public EMarketArea getMarketArea() {
        EMarketArea marketArea = EMarketArea.UNKNOWN;
        IFeatureSetService fssBinder = mFssConnector.getFeatureSetService();
        if (fssBinder != null) {
            try {
                int marketAreaValue = fssBinder.getIntFeature(
                        FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
                MLog.i(TBM_FUNCTION_ID, FSS_ADAPTER_GET_MARKET_AREA_VALUE_RECEIVED,
                        marketAreaValue);
                marketArea = EMarketArea.fromByte((byte) marketAreaValue);
            } catch (RemoteException e) {
                logException(FSS_ADAPTER_GET_MARKET_AREA_EXCEPTION, e);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, FSS_ADAPTER_GET_MARKET_AREA_BINDER_IS_NULL);
        }
        return marketArea;
    }

    @Override
    public boolean isHybridButtonAvailable() {
        boolean availability = false;
        IFeatureSetService fssBinder = mFssConnector.getFeatureSetService();
        if (fssBinder != null) {
            try {
                int availabilityValue = fssBinder.getIntFeature(
                        FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId());
                MLog.i(TBM_FUNCTION_ID, FSS_ADAPTER_GET_MARKET_AREA_VALUE_RECEIVED,
                        availabilityValue);
                availability = availabilityValue == 1;
            } catch (RemoteException e) {
                logException(FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_EXCEPTION, e);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, FSS_ADAPTER_IS_HYBRID_BUTTON_AVAILABLE_BINDER_IS_NULL);
        }
        return availability;
    }
}
