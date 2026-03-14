/**
 * @file FeatureSetUtilsTest.java
 * @brief Test class interacts with feature set utils.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */
package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief Test class to mock and test Feature set utils.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleConfigManager.class,
        FeatureSetUtils.class,
        LogUtility.class,
        VCByte.class,
        VCString.class})
public class FeatureSetUtilsTest {

    /**
     * Instance of FeatureSetUtils
     */
    @Mock
    FeatureSetUtils featureSetUtils;

    /**
     * Instance of vehicle config manager
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;

    /**
     * Instance of VCString
     */
    @Mock
    VCString vcString;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of VCBYTE
     */
    @Mock
    VCByte vcByte;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        vcByte = mock(VCByte.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        featureSetUtils = FeatureSetUtils.getInstance(vehicleConfigManager);
    }

    /**
     * @brief Method to test the utils instance.
     */
    @Test
    public void testGetInstance() {
        FeatureSetUtils result = FeatureSetUtils.getInstance(vehicleConfigManager);
        Assert.assertEquals(featureSetUtils, result);
    }

    /**
     * @brief Method to test the vehicle line config
     */
    @Test
    public void testGetVehicleLineConfiguration() {
        String result = featureSetUtils.getVehicleLineConfiguration();
        Assert.assertEquals("Unknown", result);
    }

    /**
     * @brief Method to test the vehicle model.
     */
    @Test
    public void testGetVehicleModel() throws Exception {
        vcString.value = Constants.VehicleModel.TORO;
        vehicleConfigManager.setString("VEHICLE_MODEL", Constants.VehicleModel.TORO);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        Assert.assertEquals("Toro", featureSetUtils.getVehicleModel());

    }

    /**
     * @brief Method to test the ReadConfig.
     */
    @Test
    public void testReadConfig() {
        int result = featureSetUtils.readConfig("PROXI_CLIMA_ZONE");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test the market area of Venezuela.
     */
    @Test
    public void test_GetMarketValue_Venezuela() {
        int getmarketValue = featureSetUtils.getMarketAreaValue(Constants.CountryCode.VENEZUELA);
        Assert.assertEquals(Constants.MarketAreaProxy.LATAM,getmarketValue );
    }

    /**
     * @brief Method to test the market area of HAITI.
     */
    @Test
    public void test_GetMarketValue_HAITI() {
        int getmarketValue = featureSetUtils.getMarketAreaValue(Constants.CountryCode.HAITI);
        Assert.assertEquals(Constants.MarketAreaProxy.NAFTA,getmarketValue );
    }
    /**
     * @brief Method to test the market area of Venezuela.
     */
    @Test
    public void test_GetMarketValue_NEW_ZEALAND() {
        int getmarketValue = featureSetUtils.getMarketAreaValue(Constants.CountryCode.NEW_ZEALAND);
        Assert.assertEquals(Constants.MarketAreaProxy.APAC,getmarketValue );
    }
    /**
     * @brief Method to test the market area of Venezuela.
     */
    @Test
    public void test_GetMarketValue_AZORES() {
        int getmarketValue = featureSetUtils.getMarketAreaValue(Constants.CountryCode.AZORES);
        Assert.assertEquals(Constants.MarketAreaProxy.EMEA,getmarketValue );
    }

    /**
     * @brief Method to test the geographicalRegion of ITALY.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_italy() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.ITALY);
        Assert.assertEquals(5,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of Africa.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_Africa() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.CONGO);
        Assert.assertEquals(6,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of FIJI.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_Fiji() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.FIJI);
        Assert.assertEquals(14,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of QATAR.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_Qatar() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.QATAR);
        Assert.assertEquals(7,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of MALDIVES.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_MALDIVES() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.MALDIVES);
        Assert.assertEquals(8,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of JAMACIA.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_JAMACIA() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.JAMACIA);
        Assert.assertEquals(4,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of PAKISTAN.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_PAKISTAN() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.PAKISTAN);
        Assert.assertEquals(9,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of CAMBODIA_KAMPUCHEA.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_CAMBODIA_KAMPUCHEA() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.CAMBODIA_KAMPUCHEA);
        Assert.assertEquals(10,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of HONG_KONG.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_HONG_KONG() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.HONG_KONG);
        Assert.assertEquals(11,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of JAPAN.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_JAPAN() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.JAPAN);
        Assert.assertEquals(12,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of SOUTH_KOREA.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_SOUTH_KOREA() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.SOUTH_KOREA);
        Assert.assertEquals(13,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of ANTARCTICA.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_ANTARCTICA() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.ANTARCTICA);
        Assert.assertEquals(15,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of WORLD.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_WORLD() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.WORLD);
        Assert.assertEquals(0,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of GUATEMALA.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_GUATEMALA() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.GUATEMALA);
        Assert.assertEquals(1,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of ST_PIERRE_MIQUELON.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_ST_PIERRE_MIQUELON() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.ST_PIERRE_MIQUELON);
        Assert.assertEquals(2,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the geographicalRegion of PARAGUAY.
     * CACAQ-11082
     */
    @Test
    public void test_GetgeographicalRegion_PARAGUAY() {
        int getGeograpgicalRegion = featureSetUtils.getGeographicalRegion(Constants.CountryCode.PARAGUAY);
        Assert.assertEquals(3,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of PUERTO_RICO.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_PUERTO_RICO() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.PUERTO_RICO);
        Assert.assertEquals(1,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of URUGUAY.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_URUGUAY() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.URUGUAY);
        Assert.assertEquals(2,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of VATICAN_CITY.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_VATICAN_CITY() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.VATICAN_CITY);
        Assert.assertEquals(0,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of AUSTRALIA.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_AUSTRALIA() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.AUSTRALIA);
        Assert.assertEquals(3,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of ZAIRE.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_ZAIRE() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.ZAIRE);
        Assert.assertEquals(4,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of JAPAN.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_JAPAN() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.JAPAN);
        Assert.assertEquals(5,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of TAIWAN.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_TAIWAN() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.TAIWAN);
        Assert.assertEquals(7,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of CHINA.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_CHINA() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.CHINA);
        Assert.assertEquals(6,getGeograpgicalRegion );
    }

    /**
     * @brief Method to test the getRadioTunerConfiguration of BRAZIL.
     * CACSS-3198
     */
    @Test
    public void test_getRadioTunerConfiguration_BRAZIL() {
        int getGeograpgicalRegion = featureSetUtils.getRadioTunerConfiguration(Constants.CountryCode.BRAZIL);
        Assert.assertEquals(8,getGeograpgicalRegion );
    }
    /**
     * @brief Method to test the GDPR countries.
     */
    @Test
    public void test_Get_GDPR_Countries() {

        featureSetUtils.populateGdprCountries();
    }

    /**
     * @brief Method to test the Destination region of ITALY.
     * CACSS-3198
     */
    @Test
    public void test_Destination_italy() {
        int destinationRegion = featureSetUtils.getDestinationRegion(Constants.CountryCode.ITALY);
        Assert.assertEquals(1,destinationRegion );
    }


    /**
     * @brief Method to test the Destination region of Panama.
     * CACSS-3198
     */
    @Test
    public void test_Destination_Panama() {
        int destinationRegion = featureSetUtils.getDestinationRegion(Constants.CountryCode.PANAMA);
        Assert.assertEquals(2,destinationRegion );
    }


    /**
     * @brief Method to test the Destination region of world.
     * CACSS-3198
     */
    @Test
    public void test_Destination_World() {
        int destinationRegion = featureSetUtils.getDestinationRegion(Constants.CountryCode.WORLD);
        Assert.assertEquals(0,destinationRegion );
    }

    /**
     * @brief Method to test the Destination region of MExico.
     * CACSS-3198
     */
    @Test
    public void test_Destination_Mexico() {
        int destinationRegion = featureSetUtils.getDestinationRegion(Constants.CountryCode.MEXICO);
        Assert.assertEquals(0,destinationRegion );
    }

    /**
     * @brief Method to test the Destination region of South korea.
     * CACSS-3198
     */
    @Test
    public void test_Destination_South_Korea() {
        int destinationRegion = featureSetUtils.getDestinationRegion(Constants.CountryCode.SOUTH_KOREA);
        Assert.assertEquals(3,destinationRegion );
    }/**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2000() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2000);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2000,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2001() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2001);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2001,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2002() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2002);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2002,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2003() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2003);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2003,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2004() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2004);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2004,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2005() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2005);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2005,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2006() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2006);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2006,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2007() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2007);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2007,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2008() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2008);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2008,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2009() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2009);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2009,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2010() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2010);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2010,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2011() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2011);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2011,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2012() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2012);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2012,intialYear );
    }
    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2013() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2013);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2013,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2014() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2014);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2014,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2015() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2015);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2015,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2016() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2016);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2016,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2017() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2017);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2017,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2018() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2018);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2018,intialYear );
    }
    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2019() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2019);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2019,intialYear );
    }


    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2020() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2020);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2020,intialYear );
    }


    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2021() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2021);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2021,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2022() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2022);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2022,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2023() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2023);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2023,intialYear );
    }
    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2024() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2024);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2024,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2025() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2025);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2025,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2026() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2026);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2026,intialYear );
    }
    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2027() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2027);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2027,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2028() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2028);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2028,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2029() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2029);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2029,intialYear );
    }

    /**
     * @brief Method to test the Destination region of Initial year
     * CACSS-3198
     */
    @Test
    public void test_getIntegerIntialYear_2030() {
        int intialYear = featureSetUtils.getIntegerIntialYear(Constants.ModelYear.YEAR_2030);
        Assert.assertEquals(Constants.IntialYear.INTIALYEAR_2030,intialYear );
    }




    /**
     * @brief Method to test the Destination region of South korea.
     * CACSS-3198
     */
    @Test
    public void test_isPNetArchitecture() throws Exception {
        vcByte.value = Constants.CanArchitecture.P_NET;
        vehicleConfigManager.setByte(Constants.PNetVehicleProxy.CAN_ARCHITECTURE, (byte) Constants.CanArchitecture.P_NET);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        boolean architecture = featureSetUtils.isPNetArchitecture();
        Assert.assertTrue(architecture);
    }



}

