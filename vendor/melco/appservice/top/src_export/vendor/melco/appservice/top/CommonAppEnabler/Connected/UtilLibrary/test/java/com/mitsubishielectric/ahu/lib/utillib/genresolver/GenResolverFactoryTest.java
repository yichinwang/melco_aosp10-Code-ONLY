/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.genresolver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.genresolver.IGenResolver.IGenSwitchCallback;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({GenResolverFactory.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
public class GenResolverFactoryTest {

    @Mock private DynamicGenResolver mDynamicGenResolverMock;
    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;
    @Mock private IGenSwitchCallback mIGenSwitchCallbackMock;

    @Before
    public void before() throws Exception {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void REF_28977_UT_001_createDynamicResolver() throws Exception {
        whenNew(DynamicGenResolver.class)
                .withArguments(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock)
                .thenReturn(mDynamicGenResolverMock);

        IGenResolver genResolver = GenResolverFactory
                .createDynamicResolver(mVehicleConfigManagerAdapterMock, mIGenSwitchCallbackMock);

        assertEquals(mDynamicGenResolverMock, genResolver);
    }

    @Test
    public void REF_28977_UT_002_constructor() {
        assertNotNull(new GenResolverFactory());
    }
}
