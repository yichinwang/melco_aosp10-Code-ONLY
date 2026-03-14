/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.CHINA_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.DEFAULT_GEO_REGION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.NAFTA_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.PROD_PROPERTY_NAME;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.VEHICLE_LINE_CONFIGURATION;
import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.IBinder;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.net.URL;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    SystemProperties.class,
    ServerUrlManager.class,
    ExtSrvManager.class,
    VehicleConfigManager.class,
    VCByte.class
})
public class ServerUrlManagerErrorFlow {
    String PNET_PROXI_VEHICLE_LINE_CONFIGURATION = "PNET_PROXI_VEHICLE_LINE";

    @Mock IBinder mVehicleConfigServiceBinder;
    @Mock ExtSrvManager mExtSrvManager;
    @Mock VehicleConfigManager mVehicleConfigManager;
    @Mock VCByte mVCByte;
    @Mock FeatureSetServiceWrapper mFeatureSetServiceWrapper;
    private ServerUrlManager mServerUrlManager;

    @Before
    public void init() {
        mockStatic(SystemProperties.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        when(SystemProperties.getBoolean(PROD_PROPERTY_NAME, false)).thenReturn(false);
        mServerUrlManager = new ServerUrlManager(mFeatureSetServiceWrapper);
    }

    @Test
    public void initVehicleConfigServiceBinderNull() {
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(null);
        assertEquals(Boolean.FALSE, mServerUrlManager.initVehicleConfigServiceBinder());
    }

    @Test
    public void isNaftaSxmServersUsageRequestedError() throws Exception {
        String serialNumber = "test";
        URL retVal =
                new URL("https://certmanager.stage.nafta.fcagsdp.com/api/v1/certificates/test");
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByte);
        when(mVehicleConfigManager.getByte(VEHICLE_LINE_CONFIGURATION, mVCByte))
                .thenReturn(Error.ERR_FAILED);
        when(mVehicleConfigManager.getByte(PNET_PROXI_VEHICLE_LINE_CONFIGURATION, mVCByte))
                .thenReturn(Error.ERR_FAILED);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(mVehicleConfigServiceBinder);
        assertEquals(Boolean.TRUE, mServerUrlManager.initVehicleConfigServiceBinder());
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(NAFTA_MARKET_AREA);
        assertEquals(retVal, mServerUrlManager.formGetRequestUrl(serialNumber));
    }

    @Test
    public void isNaftaSxmServersUsageRequestedVehicleConfigServiceBinderNull() throws Exception {
        String serialNumber = "test";
        URL retVal =
                new URL("https://certmanager.stage.nafta.fcagsdp.com/api/v1/certificates/test");
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(null);
        assertEquals(Boolean.FALSE, mServerUrlManager.initVehicleConfigServiceBinder());
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(NAFTA_MARKET_AREA);
        assertEquals(retVal, mServerUrlManager.formGetRequestUrl(serialNumber));
    }

    @Test
    public void formGetRequestUrlChinaAreaIdWrongRegion() throws Exception {
        String serialNumber = "test";
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(CHINA_MARKET_AREA);
        when(mFeatureSetServiceWrapper.getGeographicalRegion()).thenReturn(DEFAULT_GEO_REGION);
        assertEquals(null, mServerUrlManager.formGetRequestUrl(serialNumber));
    }

    @Test
    public void formGetRequestUrlMarketUrlPart() throws Exception {
        String serialNumber = "test";
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(5);
        assertEquals(null, mServerUrlManager.formGetRequestUrl(serialNumber));
    }

    @Test
    public void formPostRequestUrlServerUrlNull() throws Exception {
        String serialNumber = "test";
        String errorId = "123";
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(-1);
        assertEquals(null, mServerUrlManager.formPostRequestUrl(serialNumber, errorId));
    }

    @Test
    public void formGetRequestUrlAlreadyConstructed() throws Exception {
        String serialNumber = "test";
        URL retVal =
                new URL("https://certmanager.stage.nafta.fcagsdp.com/api/v1/certificates/test");
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(NAFTA_MARKET_AREA);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        assertEquals(retVal, mServerUrlManager.formGetRequestUrl(serialNumber));
        assertEquals(retVal, mServerUrlManager.formGetRequestUrl(serialNumber));
    }
}
