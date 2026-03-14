/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.fssadapter;

import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

public interface IFssConnector {

    IFeatureSetService getFeatureSetService();
}
