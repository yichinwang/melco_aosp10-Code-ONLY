/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vc;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({VehicleConfigManager.class, MLog.class, VehicleDataProvider.class, VCString.class})
public class VehicleDataProviderTest extends TestCase {
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;

    @Mock private VCString mVCStringMock;

    @InjectMocks private VehicleDataProvider mVehicleDataProvider;

    @Before
    public void setUp() throws Exception {
        MemberModifier.suppress(MemberMatcher.method(MLog.class, "w"));
        MemberModifier.suppress(MemberMatcher.method(MLog.class, "i"));
        whenNew(VCString.class).withNoArguments().thenReturn(mVCStringMock);
        mVCStringMock.value = "TEST_MODEL";
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithVehicleConfigManager() {
        mVehicleDataProvider = new VehicleDataProvider(null);
    }

    @Test
    public void testGetVehicleModel() {
        when(mVehicleConfigManagerMock.getString(anyString(), any(VCString.class)))
                .thenReturn(ERR_SUCCESS);

        assertEquals("TEST_MODEL", mVehicleDataProvider.getVehicleModel());
    }

    @Test
    public void testGetVehicleModelReadError() {
        when(mVehicleConfigManagerMock.getString(anyString(), any(VCString.class)))
                .thenReturn(ERR_FAILED);

        assertEquals("", mVehicleDataProvider.getVehicleModel());
    }
}
