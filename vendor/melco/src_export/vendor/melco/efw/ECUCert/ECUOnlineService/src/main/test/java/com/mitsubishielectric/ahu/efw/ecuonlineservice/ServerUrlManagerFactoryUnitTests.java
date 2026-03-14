/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.SystemProperties;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SystemProperties.class})
public class ServerUrlManagerFactoryUnitTests {
    @Mock FeatureSetServiceWrapper mFeatureSetServiceWrapper;
    @Mock IVinNumber mIVinNumber;
    ServerUrlManager mServerUrlManager;
    String prodPropertyName = "ro.vendor.build.product";

    @Before
    public void init() {
        mockStatic(SystemProperties.class);
        when(SystemProperties.getBoolean(prodPropertyName, false)).thenReturn(Boolean.TRUE);
        mServerUrlManager = new ServerUrlManager(mFeatureSetServiceWrapper);
    }

    @Test
    public void getInstance() throws Exception {
        whenNew(ServerUrlManager.class)
                .withArguments(mFeatureSetServiceWrapper)
                .thenReturn(mServerUrlManager);
        ServerUrlManagerFactory.getInstance(mFeatureSetServiceWrapper, mIVinNumber);
    }
}
