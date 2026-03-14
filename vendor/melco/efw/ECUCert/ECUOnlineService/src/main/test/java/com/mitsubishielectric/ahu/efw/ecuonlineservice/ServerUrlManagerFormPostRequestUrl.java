/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.CHINA_GEO_REGION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.CHINA_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.DEFAULT_GEO_REGION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.DEVELOPMENT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.EMEA_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.GSDP;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.LATAM_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.NAFTA_MARKET_AREA;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.PRODUCT;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.PROD_PROPERTY_NAME;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ServerUrlManagerFormGetRequestUrl.SXM;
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
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Arrays;
import java.util.Collection;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(Parameterized.class)
@PrepareForTest({
    SystemProperties.class,
    ServerUrlManager.class,
    ExtSrvManager.class,
    VehicleConfigManager.class,
    VCByte.class
})
public class ServerUrlManagerFormPostRequestUrl {
    @Mock ExtSrvManager mExtSrvManager;
    @Mock VehicleConfigManager mVehicleConfigManager;
    @Mock VCByte mVCByte;
    @Mock IBinder mVehicleConfigServiceBinder;
    @Mock FeatureSetServiceWrapper mFeatureSetServiceWrapper;

    private ServerUrlManager mServerUrlManager;
    private Method mSetBuildProduct;
    private int mMarketArea;
    private int mGeoRegion;
    private byte mVcValue;
    private boolean mIsProduct;
    private String mUrl;

    public ServerUrlManagerFormPostRequestUrl(
            int marketArea, int geoRegion, byte vcValue, boolean isProduct, String url) {
        mMarketArea = marketArea;
        mGeoRegion = geoRegion;
        mVcValue = vcValue;
        mIsProduct = isProduct;
        mUrl = url;
    }

    @Before
    public void init() throws Exception {
        mockStatic(SystemProperties.class);
        mockStatic(ExtSrvManager.class);
        mockStatic(VehicleConfigManager.class);
        mServerUrlManager = new ServerUrlManager(mFeatureSetServiceWrapper);
        mSetBuildProduct = ServerUrlManager.class.getDeclaredMethod("setIsBuildProduct");
        mSetBuildProduct.setAccessible(true);
        mVCByte.value = 0x0;
    }

    @Parameterized.Parameters
    public static Collection<Object[]> formPostRequestUrlParameters() {
        return Arrays.asList(
                new Object[][] {
                    {
                        EMEA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        DEVELOPMENT,
                        "https://certmanager.stage.emea.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        EMEA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        DEVELOPMENT,
                        "https://certmanager.stage.emea.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        EMEA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        PRODUCT,
                        "https://certmanager.emea.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        EMEA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        PRODUCT,
                        "https://certmanager.emea.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        NAFTA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        DEVELOPMENT,
                        "https://certmanager.stage.nafta.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        NAFTA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        DEVELOPMENT,
                        "https://hvgw.5a54bda602.cv300-telematics.net/v1/certificate/test/error/123"
                    },
                    {
                        NAFTA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        PRODUCT,
                        "https://certmanager.nafta.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        NAFTA_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        PRODUCT,
                        "https://hvgw.5a54bda602.uconnectservice.car/v1/certificate/test/error/123"
                    },
                    {
                        LATAM_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        DEVELOPMENT,
                        "https://certmanager.stage.latam.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        LATAM_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        DEVELOPMENT,
                        "https://certmanager.stage.latam.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        LATAM_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        GSDP,
                        PRODUCT,
                        "https://certmanager.latam.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        LATAM_MARKET_AREA,
                        DEFAULT_GEO_REGION,
                        SXM,
                        PRODUCT,
                        "https://certmanager.latam.fcagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        CHINA_MARKET_AREA,
                        CHINA_GEO_REGION,
                        GSDP,
                        DEVELOPMENT,
                        "https://certmanager.stage.fcachinagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        CHINA_MARKET_AREA,
                        CHINA_GEO_REGION,
                        SXM,
                        DEVELOPMENT,
                        "https://certmanager.stage.fcachinagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        CHINA_MARKET_AREA,
                        CHINA_GEO_REGION,
                        GSDP,
                        PRODUCT,
                        "https://certmanager.fcachinagsdp.com/api/certificate/test/error/123"
                    },
                    {
                        CHINA_MARKET_AREA,
                        CHINA_GEO_REGION,
                        SXM,
                        PRODUCT,
                        "https://certmanager.fcachinagsdp.com/api/certificate/test/error/123"
                    },
                });
    }

    @Test
    public void formPostRequestUrl() throws Exception {
        when(SystemProperties.getBoolean(PROD_PROPERTY_NAME, false)).thenReturn(mIsProduct);
        mSetBuildProduct.invoke(ServerUrlManager.class);
        mVCByte.value = mVcValue;

        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
        whenNew(VCByte.class).withNoArguments().thenReturn(mVCByte);
        when(mVehicleConfigManager.getByte(VEHICLE_LINE_CONFIGURATION, mVCByte))
                .thenReturn(Error.ERR_SUCCESS);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE))
                .thenReturn(mVehicleConfigServiceBinder);
        assertEquals(Boolean.TRUE, mServerUrlManager.initVehicleConfigServiceBinder());
        when(mFeatureSetServiceWrapper.getMarketArea()).thenReturn(mMarketArea);
        if (mMarketArea == CHINA_MARKET_AREA) {
            when(mFeatureSetServiceWrapper.getGeographicalRegion()).thenReturn(mGeoRegion);
        }

        URL retVal = new URL(mUrl);
        String serialNumber = "test";
        String errorId = "123";
        assertEquals(retVal, mServerUrlManager.formPostRequestUrl(serialNumber, errorId));
    }
}
