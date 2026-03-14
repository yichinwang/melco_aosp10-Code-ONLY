/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests;

import static org.mockito.Mockito.mock;

// Stub for testing VehicleConfigManagerRequest
public class RequestItemTest<ProxiType> extends VehicleConfigManagerRequest<ProxiType> {

    final IProxiKeyResolver mIProxiKeyResolverMock = mock(IProxiKeyResolver.class);
    final IDataReceiver mIDataReceiverMock = mock(IDataReceiver.class);

    final private ProxiType mCachedValue;

    public RequestItemTest(EDataType type, ProxiType defVal, ProxiType cacheVal) {
        super(type, defVal);
        mCachedValue = cacheVal;
    }

    @Override
    protected ProxiType getDataFromCache() {
        return mCachedValue;
    }

    @Override
    protected void submitDataToCache(ProxiType data) {}

    @Override
    protected IProxiKeyResolver getProxiKeyResolver() {
        return mIProxiKeyResolverMock;
    }

    @Override
    protected IDataReceiver<ProxiType> getDataReceiver() {
        return mIDataReceiverMock;
    }

}
