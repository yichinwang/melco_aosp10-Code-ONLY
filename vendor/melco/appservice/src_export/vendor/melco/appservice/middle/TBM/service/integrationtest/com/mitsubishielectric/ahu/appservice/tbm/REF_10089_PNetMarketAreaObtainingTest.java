/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import org.junit.Test;
import org.mockito.Mockito;

public class REF_10089_PNetMarketAreaObtainingTest extends TbmEnvironment {

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.PNET, EVehicleModel.R1L_HDCC23);

        Mockito.doAnswer(invocation -> EMarketArea.NAFTA.ordinal())
                .when(mFeatureSetService)
                .getIntFeature(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
    }

    @Test
    public void testMarketAreaObtainingFromFss() throws RemoteException {
        waitNotifyStartComplete();
        Mockito.verify(mFeatureSetService, Mockito.times(3)).getIntFeature(
                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
    }
}
