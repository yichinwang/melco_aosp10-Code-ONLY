/**
 * @file FeatureSetUtils.java
 * @brief This class is for handling common utilities for feature set service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.PNetVehicleProxy;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * The type Feature set utils.
 *
 * @brief This class is for handling common utilites. 
 */
public class FeatureSetUtils {
    /**
     * Instance of FeatureSetUtils
     */
    private static FeatureSetUtils sInstance;
    /**
     * Vehicle Config Manager object
     */
    private VehicleConfigManager mVehicleConfigManager;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instantiates a new Feature set utils.
     *
     * @param mVehicleConfigManager the m vehicle config manager
     */
    private FeatureSetUtils(VehicleConfigManager mVehicleConfigManager) {
        this.mVehicleConfigManager = mVehicleConfigManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
    }

    /**
     * Gets instance.
     *
     * @param vehicleConfigManager the vehicle config manager
     * @return the instance
     */
    public static FeatureSetUtils getInstance(VehicleConfigManager vehicleConfigManager) {
        if (sInstance == null) {
            sInstance = new FeatureSetUtils(vehicleConfigManager);
        }
        return sInstance;
    }

    /**
     * Gets vehicle line configuration. (FOR TORO/STRADA Vehicles)
     *
     * @return the vehicle line configuration
     */
    public String getVehicleLineConfiguration() {
        entryLog();
        String vehicleLine = "";
        int vehicleModel = Constants.INVALID_VEHICLE_CONFIGURATION;
        if (mVehicleConfigManager != null) {
            vehicleModel = readConfig(Constants.VehicleProxy.VEHICLE_LINE_CONFIGURATION);
            if (vehicleModel == Constants.VehicleLineConfiguration.TORO) {
                vehicleLine = Constants.VehicleModel.TORO;
            } else if (vehicleModel == Constants.VehicleLineConfiguration.STRADA) {
                vehicleLine = Constants.VehicleModel.STRADA;
            } else if (vehicleModel == Constants.VehicleLineConfiguration.WL) {
                vehicleLine = Constants.VehicleModel.WL;
            } else if (vehicleModel == Constants.VehicleLineConfiguration.F500BEV) {
                vehicleLine = Constants.VehicleModel.F500BEV;
            } else {
                vehicleLine = Constants.VehicleModel.UNKNOWN;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager instance is null");
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_LINE, vehicleLine);
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        exitLog();
        return vehicleLine;
    }

    /**
     * Gets vehicle model. (FOR NON-TORO Vehicles)
     *
     * @return the vehicle model
     */
    public String getVehicleModel() {
        entryLog();
        String vehicleModel = Constants.INVALID_VEHICLE_MODEL;
        VCString vcString = new VCString();
        if (mVehicleConfigManager != null) {
            TraceLog.log(Log.INFO, TAG, "VCS String value (before) : " + vcString.value);
            mVehicleConfigManager.getString(Constants.VehicleProxy.VEHICLE_MODEL, vcString);
            TraceLog.log(Log.INFO, TAG, "VCS String value (after): " + vcString.value);
            vehicleModel = vcString.value;
        } else {
            TraceLog.log(Log.INFO, TAG, "vehicleConfigManager instance is null");
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_VEHICLE_MODEL, vehicleModel);
        exitLog();
        return vehicleModel;
    }




    /**
     * Read vehicle config.
     *
     * @param proxi the proxi
     * @return the int
     */
    public int readConfig(String proxi) {
        int value = -1;
        if (mVehicleConfigManager != null) {
            VCByte vcByte = new VCByte();
            TraceLog.log(Log.INFO, TAG, "Value (before) " + proxi + " : " + vcByte.value);
            mVehicleConfigManager.getByte(proxi, vcByte);
            TraceLog.log(Log.INFO, TAG, "Value (after) " + proxi + " : " + vcByte.value);
            value = ((vcByte.value) & 0xFF);
        }
        return value;
    }

    /**
     * get market area code of corresponing country code
     *
     * @param countryCode the country code of corresponding countries
     * @return the int
     */
    public int getMarketAreaValue(int countryCode) {
        int marketAreaValue;
        switch (countryCode) {
            case Constants.CountryCode.ARGENTINA:
            case Constants.CountryCode.BOLIVIA:
            case Constants.CountryCode.BRAZIL:
            case Constants.CountryCode.CHILE:
            case Constants.CountryCode.COLOMBIA:
            case Constants.CountryCode.COSTA_RICA:
            case Constants.CountryCode.CUBA:
            case Constants.CountryCode.ECUADOR:
            case Constants.CountryCode.EL_SALVADOR:
            case Constants.CountryCode.GUATEMALA:
            case Constants.CountryCode.GUYANA:
            case Constants.CountryCode.HONDURAS:
            case Constants.CountryCode.NICARAGUA:
            case Constants.CountryCode.PANAMA:
            case Constants.CountryCode.PARAGUAY:
            case Constants.CountryCode.PERU:
            case Constants.CountryCode.SURINAME:
            case Constants.CountryCode.URUGUAY:
            case Constants.CountryCode.VENEZUELA:
                marketAreaValue = Constants.MarketAreaProxy.LATAM;
                break;
            case Constants.CountryCode.AMERICAN_SAMOA:
            case Constants.CountryCode.BAHAMAS:
            case Constants.CountryCode.BARBADOS_ISLANDS:
            case Constants.CountryCode.BELIZE:
            case Constants.CountryCode.CANADA:
            case Constants.CountryCode.DOMINICA:
            case Constants.CountryCode.DOMINICAN_REPUBLIC:
            case Constants.CountryCode.GRENADA:
            case Constants.CountryCode.GUAM:
            case Constants.CountryCode.HAITI:
            case Constants.CountryCode.JAMACIA:
            case Constants.CountryCode.MEXICO:
            case Constants.CountryCode.PUERTO_RICO:
            case Constants.CountryCode.ST_KITTS_AND_NEVIS:
            case Constants.CountryCode.ST_LUCIA:
            case Constants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case Constants.CountryCode.ST_VINCENT:
            case Constants.CountryCode.TRINIDAD_TOBAGO:
            case Constants.CountryCode.UNITED_STATES_OF_AMERICA:
                marketAreaValue = Constants.MarketAreaProxy.NAFTA;
                break;
            case Constants.CountryCode.AUSTRALIA:
            case Constants.CountryCode.BHUTAN:
            case Constants.CountryCode.BRUNEI:
            case Constants.CountryCode.BURMA:
            case Constants.CountryCode.CAMBODIA_KAMPUCHEA:
            case Constants.CountryCode.CHINA:
            case Constants.CountryCode.FIJI:
            case Constants.CountryCode.HONG_KONG:
            case Constants.CountryCode.INDIA:
            case Constants.CountryCode.INDONESIA:
            case Constants.CountryCode.JAPAN:
            case Constants.CountryCode.KIRIBATI_GILBERT:
            case Constants.CountryCode.LAOS:
            case Constants.CountryCode.MACAO:
            case Constants.CountryCode.MALAYSIA:
            case Constants.CountryCode.MALDIVES:
            case Constants.CountryCode.MARSHALL_ISLANDS:
            case Constants.CountryCode.MICRONESIA:
            case Constants.CountryCode.MONGOLIA:
            case Constants.CountryCode.NAURU:
            case Constants.CountryCode.NEPAL:
            case Constants.CountryCode.NEW_ZEALAND:
            case Constants.CountryCode.NORTH_KOREA:
            case Constants.CountryCode.PAPUA_NEW_GUINEA:
            case Constants.CountryCode.PHILIPPINES:
            case Constants.CountryCode.SINGAPORE:
            case Constants.CountryCode.SOLOMAN_ISLANDS:
            case Constants.CountryCode.SOUTH_KOREA:
            case Constants.CountryCode.SRI_LANKA:
            case Constants.CountryCode.TAIWAN:
            case Constants.CountryCode.THAILAND:
            case Constants.CountryCode.TONGA:
            case Constants.CountryCode.TUVALU:
            case Constants.CountryCode.VANUATU:
            case Constants.CountryCode.VIETNAM:
            case Constants.CountryCode.WESTERN_SAMOA:
                marketAreaValue = Constants.MarketAreaProxy.APAC;
                break;
            case Constants.CountryCode.AFGAHANISTAN:
            case Constants.CountryCode.ALBANIA:
            case Constants.CountryCode.ALGERIA:
            case Constants.CountryCode.ANGOLA:
            case Constants.CountryCode.ARUBA:
            case Constants.CountryCode.SPAIN:
            case Constants.CountryCode.IVORY_COAST:
            case Constants.CountryCode.ANGUILLA:
            case Constants.CountryCode.ANTARCTICA:
            case Constants.CountryCode.ANTIGUA:
            case Constants.CountryCode.ARMENIA:
            case Constants.CountryCode.AUSTRIA:
            case Constants.CountryCode.AZERBAIJAN:
            case Constants.CountryCode.AZORES:
            case Constants.CountryCode.PORTUGAL:
            case Constants.CountryCode.BAHRAIN:
            case Constants.CountryCode.UKRAINE:
            case Constants.CountryCode.BENIN:
            case Constants.CountryCode.BERMUDA:
            case Constants.CountryCode.BELARUS:
            case Constants.CountryCode.BELGIUM:
            case Constants.CountryCode.BOTSWANA:
            case Constants.CountryCode.SERBIA:
            case Constants.CountryCode.BRITISH_INDIA_OCEAN:
            case Constants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case Constants.CountryCode.BULGARIA:
            case Constants.CountryCode.BURKINA_FASO:
            case Constants.CountryCode.BURUNDI:
            case Constants.CountryCode.CAMEROON:
            case Constants.CountryCode.CANARY_ISLANDS:
            case Constants.CountryCode.CAPE_VERDE:
            case Constants.CountryCode.CAYMAN_ISLANDS:
            case Constants.CountryCode.CENTRAL_AFRICAN_REPUBLIC:
            case Constants.CountryCode.CUETA:
            case Constants.CountryCode.CHAD:
            case Constants.CountryCode.COMOROS:
            case Constants.CountryCode.CONGO:
            case Constants.CountryCode.CROATIA:
            case Constants.CountryCode.CYPRUS:
            case Constants.CountryCode.CZECH_REPUBLIC:
            case Constants.CountryCode.DENMARK:
            case Constants.CountryCode.EGYPT:
            case Constants.CountryCode.EQUATORIAL_GUINEA:
            case Constants.CountryCode.ERITREA:
            case Constants.CountryCode.ESTONIA:
            case Constants.CountryCode.ETHOPIA:
            case Constants.CountryCode.FAEROE_ISLANDS:
            case Constants.CountryCode.FAUKLAND_ISLANDS:
            case Constants.CountryCode.FINLAND:
            case Constants.CountryCode.FRANCE:
            case Constants.CountryCode.FRENCH_GUIANA:
            case Constants.CountryCode.FRENCH_POLYNESIA_TAHITI:
            case Constants.CountryCode.GABON:
            case Constants.CountryCode.GAMBIA:
            case Constants.CountryCode.GEORGIA:
            case Constants.CountryCode.GERMANY:
            case Constants.CountryCode.GHANA:
            case Constants.CountryCode.GIBRALTAR:
            case Constants.CountryCode.GREECE:
            case Constants.CountryCode.GREENLAND:
            case Constants.CountryCode.GUADELOUPE:
            case Constants.CountryCode.GUINEA:
            case Constants.CountryCode.GUINEA_BISSAU:
            case Constants.CountryCode.HUNGARY:
            case Constants.CountryCode.ICELAND:
            case Constants.CountryCode.IRAN:
            case Constants.CountryCode.IRAQ:
            case Constants.CountryCode.IRELAND:
            case Constants.CountryCode.ISRAEL:
            case Constants.CountryCode.ITALY:
            case Constants.CountryCode.JORDAN:
            case Constants.CountryCode.KAZAKSTAN:
            case Constants.CountryCode.KENYA:
            case Constants.CountryCode.KUWAIT:
            case Constants.CountryCode.KYRGHYSTAN:
            case Constants.CountryCode.LATVIA:
            case Constants.CountryCode.LEBANON:
            case Constants.CountryCode.LESOTHO:
            case Constants.CountryCode.SENEGAL:
            case Constants.CountryCode.LIBERIA:
            case Constants.CountryCode.LIBYA:
            case Constants.CountryCode.LIECHTENSTEIN:
            case Constants.CountryCode.LITHUANIA:
            case Constants.CountryCode.LUXEMBOURG:
            case Constants.CountryCode.MACEDONIA:
            case Constants.CountryCode.MALAGASY_MADASGAR:
            case Constants.CountryCode.MALAWI:
            case Constants.CountryCode.MALI:
            case Constants.CountryCode.MALTA_GOZO:
            case Constants.CountryCode.MARTINIQUE:
            case Constants.CountryCode.MAURITANIA:
            case Constants.CountryCode.MAURITIUS:
            case Constants.CountryCode.MAYOTTE:
            case Constants.CountryCode.MOLDOVA:
            case Constants.CountryCode.MONACO:
            case Constants.CountryCode.MONTENEGRO:
            case Constants.CountryCode.MOROCCO:
            case Constants.CountryCode.MOZAMBIQUE:
            case Constants.CountryCode.NAMBIA:
            case Constants.CountryCode.NETHERLANDS:
            case Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA:
            case Constants.CountryCode.NEW_CALEDONIA:
            case Constants.CountryCode.NIGER:
            case Constants.CountryCode.NIGERIA:
            case Constants.CountryCode.NORWAY:
            case Constants.CountryCode.OMAN:
            case Constants.CountryCode.PAKISTAN:
            case Constants.CountryCode.PITCAIRN_ISLANDS:
            case Constants.CountryCode.POLAND:
            case Constants.CountryCode.QATAR:
            case Constants.CountryCode.REPUBLIC_SOUTH_SUDAN:
            case Constants.CountryCode.REUNION:
            case Constants.CountryCode.ROMANIA:
            case Constants.CountryCode.RUSSIA:
            case Constants.CountryCode.RWANDA:
            case Constants.CountryCode.SAO_TOME:
            case Constants.CountryCode.SAUDI_ARABIA:
            case Constants.CountryCode.SEYCHELLES:
            case Constants.CountryCode.SIERRA_LEONE:
            case Constants.CountryCode.SLOVAKIA:
            case Constants.CountryCode.SLOVENIA:
            case Constants.CountryCode.SOMALIA:
            case Constants.CountryCode.SOUTH_AFRICA:
            case Constants.CountryCode.ST_PIERRE_MIQUELON:
            case Constants.CountryCode.SUDAN:
            case Constants.CountryCode.SWAZILAND:
            case Constants.CountryCode.SWEDEN:
            case Constants.CountryCode.SWITZERLAND:
            case Constants.CountryCode.SYRIA:
            case Constants.CountryCode.TAJIKISTAN:
            case Constants.CountryCode.TANZANIA:
            case Constants.CountryCode.TOGO:
            case Constants.CountryCode.TUNISIA:
            case Constants.CountryCode.TURKEY:
            case Constants.CountryCode.TURKMENISTAN:
            case Constants.CountryCode.TURKS_CAICAO_ISLAND:
            case Constants.CountryCode.UGANDA:
            case Constants.CountryCode.UNITED_ARAB_EMIRATES:
            case Constants.CountryCode.UNITED_KINGDOM:
            case Constants.CountryCode.UZBEKISTAN:
            case Constants.CountryCode.VATICAN_CITY:
            case Constants.CountryCode.WALLIS_FUTUNA:
            case Constants.CountryCode.YEMEN:
            case Constants.CountryCode.ZAIRE:
            case Constants.CountryCode.ZAMBIA:
            case Constants.CountryCode.ZIMBABWE:
                marketAreaValue = Constants.MarketAreaProxy.EMEA;
                break;
            default:
                marketAreaValue = Constants.DEFAULT_VALUE_FOUR;
                break;
        }
        return marketAreaValue;
    }

    /**
     * get geographical region of corresponing country code
     *
     * @param countryCode the country code of corresponding countries
     * @return the int
     */
    public int getGeographicalRegion(int countryCode) {
        int geographicaRegionValue = DEFAULT_VALUE;
        switch (countryCode) {
            case Constants.CountryCode.BELIZE:
            case Constants.CountryCode.COSTA_RICA:
            case Constants.CountryCode.EL_SALVADOR:
            case Constants.CountryCode.GUATEMALA:
            case Constants.CountryCode.HONDURAS:
            case Constants.CountryCode.NICARAGUA:
            case Constants.CountryCode.PANAMA:
                geographicaRegionValue = Constants.GeographicalRegion.C_AMERICA;
                break;
            case Constants.CountryCode.CANADA:
            case Constants.CountryCode.MEXICO:
            case Constants.CountryCode.ST_PIERRE_MIQUELON:
            case Constants.CountryCode.UNITED_STATES_OF_AMERICA:
                geographicaRegionValue = Constants.GeographicalRegion.N_AMERICA;
                break;
            case Constants.CountryCode.ARGENTINA:
            case Constants.CountryCode.BOLIVIA:
            case Constants.CountryCode.BRAZIL:
            case Constants.CountryCode.CHILE:
            case Constants.CountryCode.COLOMBIA:
            case Constants.CountryCode.ECUADOR:
            case Constants.CountryCode.FAUKLAND_ISLANDS:
            case Constants.CountryCode.FRENCH_GUIANA:
            case Constants.CountryCode.GUYANA:
            case Constants.CountryCode.PARAGUAY:
            case Constants.CountryCode.PERU:
            case Constants.CountryCode.SURINAME:
            case Constants.CountryCode.URUGUAY:
            case Constants.CountryCode.VENEZUELA:
                geographicaRegionValue = Constants.GeographicalRegion.S_AMERICA;
                break;
            case Constants.CountryCode.ANGUILLA:
            case Constants.CountryCode.ANTIGUA:
            case Constants.CountryCode.ARUBA:
            case Constants.CountryCode.BAHAMAS:
            case Constants.CountryCode.BARBADOS_ISLANDS:
            case Constants.CountryCode.BERMUDA:
            case Constants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case Constants.CountryCode.CAYMAN_ISLANDS:
            case Constants.CountryCode.CUBA:
            case Constants.CountryCode.DOMINICA:
            case Constants.CountryCode.DOMINICAN_REPUBLIC:
            case Constants.CountryCode.GRENADA:
            case Constants.CountryCode.GUADELOUPE:
            case Constants.CountryCode.HAITI:
            case Constants.CountryCode.JAMACIA:
            case Constants.CountryCode.MARTINIQUE:
            case Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA:
            case Constants.CountryCode.PUERTO_RICO:
            case Constants.CountryCode.ST_KITTS_AND_NEVIS:
            case Constants.CountryCode.ST_LUCIA:
            case Constants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case Constants.CountryCode.ST_VINCENT:
            case Constants.CountryCode.TRINIDAD_TOBAGO:
            case Constants.CountryCode.TURKS_CAICAO_ISLAND:
                geographicaRegionValue = Constants.GeographicalRegion.CARIBBEAN;
                break;
            case Constants.CountryCode.ALBANIA:
            case Constants.CountryCode.ANDORRA:
            case Constants.CountryCode.ARMENIA:
            case Constants.CountryCode.AUSTRIA:
            case Constants.CountryCode.AZERBAIJAN:
            case Constants.CountryCode.AZORES:
            case Constants.CountryCode.BELARUS:
            case Constants.CountryCode.BELGIUM:
            case Constants.CountryCode.BOSNIA_HERZEGOVINA:
            case Constants.CountryCode.BULGARIA:
            case Constants.CountryCode.CROATIA:
            case Constants.CountryCode.CYPRUS:
            case Constants.CountryCode.CZECH_REPUBLIC:
            case Constants.CountryCode.DENMARK:
            case Constants.CountryCode.ESTONIA:
            case Constants.CountryCode.FAEROE_ISLANDS:
            case Constants.CountryCode.FINLAND:
            case Constants.CountryCode.FRANCE:
            case Constants.CountryCode.GEORGIA:
            case Constants.CountryCode.GERMANY:
            case Constants.CountryCode.GIBRALTAR:
            case Constants.CountryCode.GREECE:
            case Constants.CountryCode.GREENLAND:
            case Constants.CountryCode.HUNGARY:
            case Constants.CountryCode.ICELAND:
            case Constants.CountryCode.IRELAND:
            case Constants.CountryCode.ITALY:
            case Constants.CountryCode.LATVIA:
            case Constants.CountryCode.LIECHTENSTEIN:
            case Constants.CountryCode.LITHUANIA:
            case Constants.CountryCode.LUXEMBOURG:
            case Constants.CountryCode.MACEDONIA:
            case Constants.CountryCode.MALTA_GOZO:
            case Constants.CountryCode.MOLDOVA:
            case Constants.CountryCode.MONACO:
            case Constants.CountryCode.MONTENEGRO:
            case Constants.CountryCode.NETHERLANDS:
            case Constants.CountryCode.NORWAY:
            case Constants.CountryCode.POLAND:
            case Constants.CountryCode.PORTUGAL:
            case Constants.CountryCode.ROMANIA:
            case Constants.CountryCode.RUSSIA:
            case Constants.CountryCode.SERBIA:
            case Constants.CountryCode.SLOVAKIA:
            case Constants.CountryCode.SLOVENIA:
            case Constants.CountryCode.SPAIN:
            case Constants.CountryCode.SWEDEN:
            case Constants.CountryCode.SWITZERLAND:
            case Constants.CountryCode.TURKEY:
            case Constants.CountryCode.UKRAINE:
            case Constants.CountryCode.UNITED_KINGDOM:
            case Constants.CountryCode.VATICAN_CITY:
                geographicaRegionValue = Constants.GeographicalRegion.EUROPE;
                break;
            case Constants.CountryCode.ALGERIA:
            case Constants.CountryCode.ANGOLA:
            case Constants.CountryCode.BENIN:
            case Constants.CountryCode.BOTSWANA:
            case Constants.CountryCode.BURKINA_FASO:
            case Constants.CountryCode.BURUNDI:
            case Constants.CountryCode.CAMEROON:
            case Constants.CountryCode.CANARY_ISLANDS:
            case Constants.CountryCode.CAPE_VERDE:
            case Constants.CountryCode.CENTRAL_AFRICAN_REPUBLIC:
            case Constants.CountryCode.CUETA:
            case Constants.CountryCode.CHAD:
            case Constants.CountryCode.COMOROS:
            case Constants.CountryCode.CONGO:
            case Constants.CountryCode.EGYPT:
            case Constants.CountryCode.EQUATORIAL_GUINEA:
            case Constants.CountryCode.ERITREA:
            case Constants.CountryCode.ETHOPIA:
            case Constants.CountryCode.GABON:
            case Constants.CountryCode.GAMBIA:
            case Constants.CountryCode.GHANA:
            case Constants.CountryCode.GUINEA:
            case Constants.CountryCode.GUINEA_BISSAU:
            case Constants.CountryCode.IVORY_COAST:
            case Constants.CountryCode.KENYA:
            case Constants.CountryCode.LESOTHO:
            case Constants.CountryCode.LIBERIA:
            case Constants.CountryCode.LIBYA:
            case Constants.CountryCode.MALAGASY_MADASGAR:
            case Constants.CountryCode.MALAWI:
            case Constants.CountryCode.MALI:
            case Constants.CountryCode.MAURITANIA:
            case Constants.CountryCode.MAURITIUS:
            case Constants.CountryCode.MAYOTTE:
            case Constants.CountryCode.MOROCCO:
            case Constants.CountryCode.MOZAMBIQUE:
            case Constants.CountryCode.NAMBIA:
            case Constants.CountryCode.NIGER:
            case Constants.CountryCode.NIGERIA:
            case Constants.CountryCode.REPUBLIC_SOUTH_SUDAN:
            case Constants.CountryCode.REUNION:
            case Constants.CountryCode.RWANDA:
            case Constants.CountryCode.SAO_TOME:
            case Constants.CountryCode.SENEGAL:
            case Constants.CountryCode.SEYCHELLES:
            case Constants.CountryCode.SIERRA_LEONE:
            case Constants.CountryCode.SOMALIA:
            case Constants.CountryCode.SOUTH_AFRICA:
            case Constants.CountryCode.SUDAN:
            case Constants.CountryCode.SWAZILAND:
            case Constants.CountryCode.TANZANIA:
            case Constants.CountryCode.TOGO:
            case Constants.CountryCode.TUNISIA:
            case Constants.CountryCode.UGANDA:
            case Constants.CountryCode.ZAIRE:
            case Constants.CountryCode.ZAMBIA:
            case Constants.CountryCode.ZIMBABWE:
                geographicaRegionValue = Constants.GeographicalRegion.AFRICA;
                break;
            case Constants.CountryCode.BAHRAIN:
            case Constants.CountryCode.IRAN:
            case Constants.CountryCode.IRAQ:
            case Constants.CountryCode.ISRAEL:
            case Constants.CountryCode.JORDAN:
            case Constants.CountryCode.KUWAIT:
            case Constants.CountryCode.LEBANON:
            case Constants.CountryCode.OMAN:
            case Constants.CountryCode.QATAR:
            case Constants.CountryCode.SAUDI_ARABIA:
            case Constants.CountryCode.SYRIA:
            case Constants.CountryCode.UNITED_ARAB_EMIRATES:
            case Constants.CountryCode.YEMEN:
                geographicaRegionValue = Constants.GeographicalRegion.MIDDLE_EAST;
                break;
            case Constants.CountryCode.BHUTAN:
            case Constants.CountryCode.BRITISH_INDIA_OCEAN:
            case Constants.CountryCode.INDIA:
            case Constants.CountryCode.MALDIVES:
            case Constants.CountryCode.NEPAL:
            case Constants.CountryCode.SRI_LANKA:
            case Constants.CountryCode.BANGLADESH:
                geographicaRegionValue = Constants.GeographicalRegion.INDIA;
                break;
            case Constants.CountryCode.AFGAHANISTAN:
            case Constants.CountryCode.KAZAKSTAN:
            case Constants.CountryCode.MONGOLIA:
            case Constants.CountryCode.PAKISTAN:
            case Constants.CountryCode.TAJIKISTAN:
            case Constants.CountryCode.TURKMENISTAN:
            case Constants.CountryCode.UZBEKISTAN:
                geographicaRegionValue = Constants.GeographicalRegion.C_ASIA;
                break;
            case Constants.CountryCode.BRUNEI:
            case Constants.CountryCode.BURMA:
            case Constants.CountryCode.CAMBODIA_KAMPUCHEA:
            case Constants.CountryCode.INDONESIA:
            case Constants.CountryCode.LAOS:
            case Constants.CountryCode.MALAYSIA:
            case Constants.CountryCode.PHILIPPINES:
            case Constants.CountryCode.SINGAPORE:
            case Constants.CountryCode.TAIWAN:
            case Constants.CountryCode.THAILAND:
            case Constants.CountryCode.VIETNAM:
                geographicaRegionValue = Constants.GeographicalRegion.SE_ASIA;
                break;
            case Constants.CountryCode.CHINA:
            case Constants.CountryCode.HONG_KONG:
            case Constants.CountryCode.MACAO:
                geographicaRegionValue = Constants.GeographicalRegion.CHINA;
                break;
            case Constants.CountryCode.JAPAN:
                geographicaRegionValue = Constants.GeographicalRegion.JAPAN;
                break;
            case Constants.CountryCode.NORTH_KOREA:
            case Constants.CountryCode.SOUTH_KOREA:
                geographicaRegionValue = Constants.GeographicalRegion.KOREA;
                break;
            case Constants.CountryCode.AMERICAN_SAMOA:
            case Constants.CountryCode.AUSTRALIA:
            case Constants.CountryCode.FIJI:
            case Constants.CountryCode.FRENCH_POLYNESIA_TAHITI:
            case Constants.CountryCode.GUAM:
            case Constants.CountryCode.KIRIBATI_GILBERT:
            case Constants.CountryCode.MARSHALL_ISLANDS:
            case Constants.CountryCode.MICRONESIA:
            case Constants.CountryCode.NAURU:
            case Constants.CountryCode.NEW_CALEDONIA:
            case Constants.CountryCode.NEW_ZEALAND:
            case Constants.CountryCode.PAPUA_NEW_GUINEA:
            case Constants.CountryCode.PITCAIRN_ISLANDS:
            case Constants.CountryCode.SOLOMAN_ISLANDS:
            case Constants.CountryCode.TONGA:
            case Constants.CountryCode.TUVALU:
            case Constants.CountryCode.VANUATU:
            case Constants.CountryCode.WALLIS_FUTUNA:
            case Constants.CountryCode.WESTERN_SAMOA:
                geographicaRegionValue = Constants.GeographicalRegion.OCEANIA;
                break;
            case Constants.CountryCode.ANTARCTICA:
                geographicaRegionValue = Constants.GeographicalRegion.ANTARTICA;
                break;
            case Constants.CountryCode.WORLD:
                geographicaRegionValue = Constants.GeographicalRegion.NA;
                break;
            default:
                break;
        }
        return geographicaRegionValue;
    }


    /**
     * populate GDPR country list
     *
     * @return the List
     */
    public List<Integer> populateGdprCountries() {

        List<Integer> gdprCountries = new ArrayList<>();
        gdprCountries.add(Constants.GdprCountries.UNITED_KINGDOM);
        gdprCountries.add(Constants.GdprCountries.GERMANY);
        gdprCountries.add(Constants.GdprCountries.SWITZERLAND);
        gdprCountries.add(Constants.GdprCountries.BELGIUM);
        gdprCountries.add(Constants.GdprCountries.BULGARIA);
        gdprCountries.add(Constants.GdprCountries.CANARY_ISLANDS);
        gdprCountries.add(Constants.GdprCountries.CROATIA);
        gdprCountries.add(Constants.GdprCountries.CYPRUS);
        gdprCountries.add(Constants.GdprCountries.CZECH_REPUBLIC);
        gdprCountries.add(Constants.GdprCountries.DENMARK);
        gdprCountries.add(Constants.GdprCountries.ESTONIA);
        gdprCountries.add(Constants.GdprCountries.FINLAND);
        gdprCountries.add(Constants.GdprCountries.FRANCE);
        gdprCountries.add(Constants.GdprCountries.FRENCH_GUIANA);
        gdprCountries.add(Constants.GdprCountries.GREECE);
        gdprCountries.add(Constants.GdprCountries.GUADELOUPE);
        gdprCountries.add(Constants.GdprCountries.HUNGARY);
        gdprCountries.add(Constants.GdprCountries.ICELAND);
        gdprCountries.add(Constants.GdprCountries.IRELAND);
        gdprCountries.add(Constants.GdprCountries.ITALY);
        gdprCountries.add(Constants.GdprCountries.LATVIA);
        gdprCountries.add(Constants.GdprCountries.LITHUANIA);
        gdprCountries.add(Constants.GdprCountries.MALTA_GOZO);
        gdprCountries.add(Constants.GdprCountries.MARTINIQUE);
        gdprCountries.add(Constants.GdprCountries.MAYOTTE);
        gdprCountries.add(Constants.GdprCountries.AUSTRIA);
        gdprCountries.add(Constants.GdprCountries.NETHERLANDS);
        gdprCountries.add(Constants.GdprCountries.NORWAY);
        gdprCountries.add(Constants.GdprCountries.POLAND);
        gdprCountries.add(Constants.GdprCountries.PORTUGAL);
        gdprCountries.add(Constants.GdprCountries.ROMANIA);
        gdprCountries.add(Constants.GdprCountries.SLOVAKIA);
        gdprCountries.add(Constants.GdprCountries.SLOVENIA);
        gdprCountries.add(Constants.GdprCountries.SPAIN);
        gdprCountries.add(Constants.GdprCountries.SWEDEN);
        gdprCountries.add(Constants.GdprCountries.LUXEMBOURG);
        gdprCountries.add(Constants.GdprCountries.REUNION);
        gdprCountries.add(Constants.GdprCountries.LIECHTENSTEIN);
        gdprCountries.add(Constants.GdprCountries.AZORES);
        gdprCountries.add(Constants.GdprCountries.BRAZIL);
        return gdprCountries;
    }

    /**
     * get geographical region of corresponing country code
     *
     * @param countryCode the country code of corresponding countries
     * @return the int
     */
    public int getRadioTunerConfiguration(int countryCode) {
        int radioTunerValue = DEFAULT_VALUE;
        switch (countryCode) {
            case Constants.CountryCode.ANGUILLA:
            case Constants.CountryCode.ANTARCTICA:
            case Constants.CountryCode.ANTIGUA:
            case Constants.CountryCode.ARUBA:
            case Constants.CountryCode.BAHAMAS:
            case Constants.CountryCode.BARBADOS_ISLANDS:
            case Constants.CountryCode.BELIZE:
            case Constants.CountryCode.BERMUDA:
            case Constants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case Constants.CountryCode.CANADA:
            case Constants.CountryCode.CAYMAN_ISLANDS:
            case Constants.CountryCode.CUBA:
            case Constants.CountryCode.DOMINICA:
            case Constants.CountryCode.GRENADA:
            case Constants.CountryCode.GUAM:
            case Constants.CountryCode.HAITI:
            case Constants.CountryCode.JAMACIA:
            case Constants.CountryCode.MEXICO:
            case Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA:
            case Constants.CountryCode.PUERTO_RICO:
            case Constants.CountryCode.ST_KITTS_AND_NEVIS:
            case Constants.CountryCode.ST_LUCIA:
            case Constants.CountryCode.ST_PIERRE_MIQUELON:
            case Constants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case Constants.CountryCode.ST_VINCENT:
            case Constants.CountryCode.TRINIDAD_TOBAGO:
            case Constants.CountryCode.TURKS_CAICAO_ISLAND:
            case Constants.CountryCode.UNITED_STATES_OF_AMERICA:
                radioTunerValue = Constants.RadioTunerConfiguration.N_AMERICA;
                break;

            case Constants.CountryCode.ARGENTINA:
            case Constants.CountryCode.CHILE:
            case Constants.CountryCode.COLOMBIA:
            case Constants.CountryCode.COSTA_RICA:
            case Constants.CountryCode.DOMINICAN_REPUBLIC:
            case Constants.CountryCode.ECUADOR:
            case Constants.CountryCode.EL_SALVADOR:
            case Constants.CountryCode.GUATEMALA:
            case Constants.CountryCode.GUYANA:
            case Constants.CountryCode.HONDURAS:
            case Constants.CountryCode.NICARAGUA:
            case Constants.CountryCode.PANAMA:
            case Constants.CountryCode.PARAGUAY:
            case Constants.CountryCode.PERU:
            case Constants.CountryCode.URUGUAY:
            case Constants.CountryCode.VENEZUELA:
                radioTunerValue = Constants.RadioTunerConfiguration.S_AMERICA;
                break;
            case Constants.CountryCode.ALBANIA:
            case Constants.CountryCode.ANDORRA:
            case Constants.CountryCode.AUSTRIA:
            case Constants.CountryCode.AZORES:
            case Constants.CountryCode.BELARUS:
            case Constants.CountryCode.BELGIUM:
            case Constants.CountryCode.BOSNIA_HERZEGOVINA:
            case Constants.CountryCode.BULGARIA:
            case Constants.CountryCode.CROATIA:
            case Constants.CountryCode.CYPRUS:
            case Constants.CountryCode.CZECH_REPUBLIC:
            case Constants.CountryCode.DENMARK:
            case Constants.CountryCode.ESTONIA:
            case Constants.CountryCode.FIJI:
            case Constants.CountryCode.FINLAND:
            case Constants.CountryCode.FRANCE:
            case Constants.CountryCode.GEORGIA:
            case Constants.CountryCode.GERMANY:
            case Constants.CountryCode.GIBRALTAR:
            case Constants.CountryCode.GREECE:
            case Constants.CountryCode.GREENLAND:
            case Constants.CountryCode.HUNGARY:
            case Constants.CountryCode.ICELAND:
            case Constants.CountryCode.IRELAND:
            case Constants.CountryCode.ITALY:
            case Constants.CountryCode.KAZAKSTAN:
            case Constants.CountryCode.KYRGHYSTAN:
            case Constants.CountryCode.LATVIA:
            case Constants.CountryCode.LIECHTENSTEIN:
            case Constants.CountryCode.LITHUANIA:
            case Constants.CountryCode.LUXEMBOURG:
            case Constants.CountryCode.MACEDONIA:
            case Constants.CountryCode.MALTA_GOZO:
            case Constants.CountryCode.MAURITANIA:
            case Constants.CountryCode.MOLDOVA:
            case Constants.CountryCode.MONACO:
            case Constants.CountryCode.MONTENEGRO:
            case Constants.CountryCode.NETHERLANDS:
            case Constants.CountryCode.NORWAY:
            case Constants.CountryCode.POLAND:
            case Constants.CountryCode.PORTUGAL:
            case Constants.CountryCode.REUNION:
            case Constants.CountryCode.ROMANIA:
            case Constants.CountryCode.RUSSIA:
            case Constants.CountryCode.SERBIA:
            case Constants.CountryCode.SLOVAKIA:
            case Constants.CountryCode.SLOVENIA:
            case Constants.CountryCode.SPAIN:
            case Constants.CountryCode.SWEDEN:
            case Constants.CountryCode.SWITZERLAND:
            case Constants.CountryCode.TAJIKISTAN:
            case Constants.CountryCode.TURKEY:
            case Constants.CountryCode.TURKMENISTAN:
            case Constants.CountryCode.UKRAINE:
            case Constants.CountryCode.UNITED_KINGDOM:
            case Constants.CountryCode.UZBEKISTAN:
            case Constants.CountryCode.VATICAN_CITY:
                radioTunerValue = Constants.RadioTunerConfiguration.EUROPE;
                break;
            case Constants.CountryCode.AUSTRALIA:
                radioTunerValue = Constants.RadioTunerConfiguration.AUSTRALIA;
                break;
            case Constants.CountryCode.AFGAHANISTAN:
            case Constants.CountryCode.ALGERIA:
            case Constants.CountryCode.AMERICAN_SAMOA:
            case Constants.CountryCode.ANGOLA:
            case Constants.CountryCode.ARMENIA:
            case Constants.CountryCode.AZERBAIJAN:
            case Constants.CountryCode.BAHRAIN:
            case Constants.CountryCode.BENIN:
            case Constants.CountryCode.BHUTAN:
            case Constants.CountryCode.BOTSWANA:
            case Constants.CountryCode.BRITISH_INDIA_OCEAN:
            case Constants.CountryCode.BRUNEI:
            case Constants.CountryCode.BURKINA_FASO:
            case Constants.CountryCode.BURMA:
            case Constants.CountryCode.BURUNDI:
            case Constants.CountryCode.CAMBODIA_KAMPUCHEA:
            case Constants.CountryCode.CAMEROON:
            case Constants.CountryCode.CANARY_ISLANDS:
            case Constants.CountryCode.CAPE_VERDE:
            case Constants.CountryCode.CENTRAL_AFRICAN_REPUBLIC:
            case Constants.CountryCode.CUETA:
            case Constants.CountryCode.CHAD:
            case Constants.CountryCode.COMOROS:
            case Constants.CountryCode.CONGO:
            case Constants.CountryCode.EGYPT:
            case Constants.CountryCode.EQUATORIAL_GUINEA:
            case Constants.CountryCode.ERITREA:
            case Constants.CountryCode.ETHOPIA:
            case Constants.CountryCode.FAEROE_ISLANDS:
            case Constants.CountryCode.FAUKLAND_ISLANDS:
            case Constants.CountryCode.FRENCH_GUIANA:
            case Constants.CountryCode.FRENCH_POLYNESIA_TAHITI:
            case Constants.CountryCode.GABON:
            case Constants.CountryCode.GAMBIA:
            case Constants.CountryCode.GHANA:
            case Constants.CountryCode.GUADELOUPE:
            case Constants.CountryCode.GUINEA:
            case Constants.CountryCode.GUINEA_BISSAU:
            case Constants.CountryCode.HONG_KONG:
            case Constants.CountryCode.INDIA:
            case Constants.CountryCode.INDONESIA:
            case Constants.CountryCode.IRAN:
            case Constants.CountryCode.IRAQ:
            case Constants.CountryCode.ISRAEL:
            case Constants.CountryCode.IVORY_COAST:
            case Constants.CountryCode.JORDAN:
            case Constants.CountryCode.KENYA:
            case Constants.CountryCode.KIRIBATI_GILBERT:
            case Constants.CountryCode.KUWAIT:
            case Constants.CountryCode.LAOS:
            case Constants.CountryCode.LEBANON:
            case Constants.CountryCode.LESOTHO:
            case Constants.CountryCode.LIBERIA:
            case Constants.CountryCode.LIBYA:
            case Constants.CountryCode.MACAO:
            case Constants.CountryCode.MALAGASY_MADASGAR:
            case Constants.CountryCode.MALAWI:
            case Constants.CountryCode.MALAYSIA:
            case Constants.CountryCode.MALDIVES:
            case Constants.CountryCode.MALI:
            case Constants.CountryCode.MARSHALL_ISLANDS:
            case Constants.CountryCode.MARTINIQUE:
            case Constants.CountryCode.MAURITIUS:
            case Constants.CountryCode.MAYOTTE:
            case Constants.CountryCode.MICRONESIA:
            case Constants.CountryCode.MONGOLIA:
            case Constants.CountryCode.MOROCCO:
            case Constants.CountryCode.MOZAMBIQUE:
            case Constants.CountryCode.NAMBIA:
            case Constants.CountryCode.NAURU:
            case Constants.CountryCode.NEPAL:
            case Constants.CountryCode.NEW_CALEDONIA:
            case Constants.CountryCode.NEW_ZEALAND:
            case Constants.CountryCode.NIGER:
            case Constants.CountryCode.NIGERIA:
            case Constants.CountryCode.NORTH_KOREA:
            case Constants.CountryCode.OMAN:
            case Constants.CountryCode.PAKISTAN:
            case Constants.CountryCode.PAPUA_NEW_GUINEA:
            case Constants.CountryCode.PHILIPPINES:
            case Constants.CountryCode.PITCAIRN_ISLANDS:
            case Constants.CountryCode.QATAR:
            case Constants.CountryCode.REPUBLIC_SOUTH_SUDAN:
            case Constants.CountryCode.RWANDA:
            case Constants.CountryCode.SAO_TOME:
            case Constants.CountryCode.SAUDI_ARABIA:
            case Constants.CountryCode.SENEGAL:
            case Constants.CountryCode.SEYCHELLES:
            case Constants.CountryCode.SIERRA_LEONE:
            case Constants.CountryCode.SINGAPORE:
            case Constants.CountryCode.SOLOMAN_ISLANDS:
            case Constants.CountryCode.SOMALIA:
            case Constants.CountryCode.SOUTH_AFRICA:
            case Constants.CountryCode.SRI_LANKA:
            case Constants.CountryCode.SUDAN:
            case Constants.CountryCode.SURINAME:
            case Constants.CountryCode.SWAZILAND:
            case Constants.CountryCode.SYRIA:
            case Constants.CountryCode.TANZANIA:
            case Constants.CountryCode.THAILAND:
            case Constants.CountryCode.TOGO:
            case Constants.CountryCode.TONGA:
            case Constants.CountryCode.TUNISIA:
            case Constants.CountryCode.TUVALU:
            case Constants.CountryCode.UGANDA:
            case Constants.CountryCode.UNITED_ARAB_EMIRATES:
            case Constants.CountryCode.VANUATU:
            case Constants.CountryCode.VIETNAM:
            case Constants.CountryCode.WALLIS_FUTUNA:
            case Constants.CountryCode.WESTERN_SAMOA:
            case Constants.CountryCode.WORLD:
            case Constants.CountryCode.YEMEN:
            case Constants.CountryCode.ZAIRE:
            case Constants.CountryCode.ZAMBIA:
            case Constants.CountryCode.ZIMBABWE:
            case Constants.CountryCode.BANGLADESH:
                radioTunerValue = Constants.RadioTunerConfiguration.ROW;
                break;
            case Constants.CountryCode.JAPAN:
                radioTunerValue = Constants.RadioTunerConfiguration.JAPAN;
                break;
            case Constants.CountryCode.SOUTH_KOREA:
            case Constants.CountryCode.TAIWAN:
                radioTunerValue = Constants.RadioTunerConfiguration.SOUTH_KOREA;
                break;
            case Constants.CountryCode.CHINA:
                radioTunerValue = Constants.RadioTunerConfiguration.CHINA;
                break;
            case Constants.CountryCode.BRAZIL:
                radioTunerValue = Constants.RadioTunerConfiguration.BRAZIL;
                break;
            default:
                break;
        }
        return radioTunerValue;
    }

    /**
     * get destination region of corresponing country code
     *
     * @param countryCode the country code of corresponding countries
     * @return the integer market area
     */
    public int getDestinationRegion(int countryCode) {
        int returnValue = DEFAULT_VALUE;
        switch (countryCode) {

            case Constants.CountryCode.AFGAHANISTAN:
            case Constants.CountryCode.ALBANIA:
            case Constants.CountryCode.ALGERIA:
            case Constants.CountryCode.ANDORRA:
            case Constants.CountryCode.ANGOLA:
            case Constants.CountryCode.ANGUILLA:
            case Constants.CountryCode.ANTARCTICA:
            case Constants.CountryCode.ANTIGUA:
            case Constants.CountryCode.ARMENIA:
            case Constants.CountryCode.ARUBA:
            case Constants.CountryCode.AUSTRIA:
            case Constants.CountryCode.AZERBAIJAN:
            case Constants.CountryCode.AZORES:
            case Constants.CountryCode.BAHRAIN:
            case Constants.CountryCode.BELARUS:
            case Constants.CountryCode.BELGIUM:
            case Constants.CountryCode.BENIN:
            case Constants.CountryCode.BERMUDA:
            case Constants.CountryCode.BOSNIA_HERZEGOVINA:
            case Constants.CountryCode.BOTSWANA:
            case Constants.CountryCode.BRITISH_INDIA_OCEAN:
            case Constants.CountryCode.BRITISH_VIRGIN_ISLANDS:
            case Constants.CountryCode.BULGARIA:
            case Constants.CountryCode.BURKINA_FASO:
            case Constants.CountryCode.BURUNDI:
            case Constants.CountryCode.CAMEROON:
            case Constants.CountryCode.CANARY_ISLANDS:
            case Constants.CountryCode.CAPE_VERDE:
            case Constants.CountryCode.CAYMAN_ISLANDS:
            case Constants.CountryCode.CENTRAL_AFRICAN_REPUBLIC:
            case Constants.CountryCode.CUETA:
            case Constants.CountryCode.CHAD:
            case Constants.CountryCode.COMOROS:
            case Constants.CountryCode.CONGO:
            case Constants.CountryCode.CROATIA:
            case Constants.CountryCode.CYPRUS:
            case Constants.CountryCode.CZECH_REPUBLIC:
            case Constants.CountryCode.DENMARK:
            case Constants.CountryCode.EGYPT:
            case Constants.CountryCode.EQUATORIAL_GUINEA:
            case Constants.CountryCode.ERITREA:
            case Constants.CountryCode.ESTONIA:
            case Constants.CountryCode.ETHOPIA:
            case Constants.CountryCode.FAEROE_ISLANDS:
            case Constants.CountryCode.FAUKLAND_ISLANDS:
            case Constants.CountryCode.FINLAND:
            case Constants.CountryCode.FRANCE:
            case Constants.CountryCode.FRENCH_GUIANA:
            case Constants.CountryCode.FRENCH_POLYNESIA_TAHITI:
            case Constants.CountryCode.GABON:
            case Constants.CountryCode.GAMBIA:
            case Constants.CountryCode.GEORGIA:
            case Constants.CountryCode.GERMANY:
            case Constants.CountryCode.GHANA:
            case Constants.CountryCode.GIBRALTAR:
            case Constants.CountryCode.GREECE:
            case Constants.CountryCode.GREENLAND:
            case Constants.CountryCode.GUADELOUPE:
            case Constants.CountryCode.GUINEA:
            case Constants.CountryCode.GUINEA_BISSAU:
            case Constants.CountryCode.HUNGARY:
            case Constants.CountryCode.ICELAND:
            case Constants.CountryCode.IRAN:
            case Constants.CountryCode.IRAQ:
            case Constants.CountryCode.IRELAND:
            case Constants.CountryCode.ISRAEL:
            case Constants.CountryCode.ITALY:
            case Constants.CountryCode.IVORY_COAST:
            case Constants.CountryCode.JORDAN:
            case Constants.CountryCode.KAZAKSTAN:
            case Constants.CountryCode.KENYA:
            case Constants.CountryCode.KUWAIT:
            case Constants.CountryCode.KYRGHYSTAN:
            case Constants.CountryCode.LATVIA:
            case Constants.CountryCode.LEBANON:
            case Constants.CountryCode.LESOTHO:
            case Constants.CountryCode.LIBERIA:
            case Constants.CountryCode.LIBYA:
            case Constants.CountryCode.LIECHTENSTEIN:
            case Constants.CountryCode.LITHUANIA:
            case Constants.CountryCode.LUXEMBOURG:
            case Constants.CountryCode.MACEDONIA:
            case Constants.CountryCode.MADAGASCAR:
            case Constants.CountryCode.MALAWI:
            case Constants.CountryCode.MALI:
            case Constants.CountryCode.MALTA_GOZO:
            case Constants.CountryCode.MARTINIQUE:
            case Constants.CountryCode.MAURITANIA:
            case Constants.CountryCode.MAURITIUS:
            case Constants.CountryCode.MAYOTTE:
            case Constants.CountryCode.MOLDOVA:
            case Constants.CountryCode.MONACO:
            case Constants.CountryCode.MONTENEGRO:
            case Constants.CountryCode.MOROCCO:
            case Constants.CountryCode.MOZAMBIQUE:
            case Constants.CountryCode.NAMBIA:
            case Constants.CountryCode.NETHERLANDS:
            case Constants.CountryCode.NETHERLANDS_ANTILLES_CURACOA:
            case Constants.CountryCode.NEW_CALEDONIA:
            case Constants.CountryCode.NIGER:
            case Constants.CountryCode.NIGERIA:
            case Constants.CountryCode.NORWAY:
            case Constants.CountryCode.OMAN:
            case Constants.CountryCode.PAKISTAN:
            case Constants.CountryCode.PITCAIRN_ISLANDS:
            case Constants.CountryCode.POLAND:
            case Constants.CountryCode.PORTUGAL:
            case Constants.CountryCode.QATAR:
            case Constants.CountryCode.REPUBLIC_SOUTH_SUDAN:
            case Constants.CountryCode.REUNION:
            case Constants.CountryCode.ROMANIA:
            case Constants.CountryCode.RUSSIA:
            case Constants.CountryCode.RWANDA:
            case Constants.CountryCode.SAO_TOME:
            case Constants.CountryCode.SAUDI_ARABIA:
            case Constants.CountryCode.SENEGAL:
            case Constants.CountryCode.SERBIA:
            case Constants.CountryCode.SEYCHELLES:
            case Constants.CountryCode.SIERRA_LEONE:
            case Constants.CountryCode.SLOVAKIA:
            case Constants.CountryCode.SLOVENIA:
            case Constants.CountryCode.SOMALIA:
            case Constants.CountryCode.SOUTH_AFRICA:
            case Constants.CountryCode.SPAIN:
            case Constants.CountryCode.ST_PIERRE_MIQUELON:
            case Constants.CountryCode.SUDAN:
            case Constants.CountryCode.SWAZILAND:
            case Constants.CountryCode.SWEDEN:
            case Constants.CountryCode.SWITZERLAND:
            case Constants.CountryCode.SYRIA:
            case Constants.CountryCode.TAJIKISTAN:
            case Constants.CountryCode.TANZANIA:
            case Constants.CountryCode.TOGO:
            case Constants.CountryCode.TUNISIA:
            case Constants.CountryCode.TURKEY:
            case Constants.CountryCode.TURKMENISTAN:
            case Constants.CountryCode.TURKS_CAICAO_ISLAND:
            case Constants.CountryCode.UGANDA:
            case Constants.CountryCode.UKRAINE:
            case Constants.CountryCode.UNITED_ARAB_EMIRATES:
            case Constants.CountryCode.UNITED_KINGDOM:
            case Constants.CountryCode.UZBEKISTAN:
            case Constants.CountryCode.VATICAN_CITY:
            case Constants.CountryCode.WALLIS_FUTUNA:
            case Constants.CountryCode.YEMEN:
            case Constants.CountryCode.ZAIRE:
            case Constants.CountryCode.ZAMBIA:
            case Constants.CountryCode.ZIMBABWE:
                returnValue = Constants.MarketAreaProxy.EMEA;
                break;
            case Constants.CountryCode.ARGENTINA:
            case Constants.CountryCode.BOLIVIA:
            case Constants.CountryCode.BRAZIL:
            case Constants.CountryCode.CHILE:
            case Constants.CountryCode.COLOMBIA:
            case Constants.CountryCode.COSTA_RICA:
            case Constants.CountryCode.CUBA:
            case Constants.CountryCode.ECUADOR:
            case Constants.CountryCode.EL_SALVADOR:
            case Constants.CountryCode.GUATEMALA:
            case Constants.CountryCode.GUYANA:
            case Constants.CountryCode.HONDURAS:
            case Constants.CountryCode.NICARAGUA:
            case Constants.CountryCode.PANAMA:
            case Constants.CountryCode.PARAGUAY:
            case Constants.CountryCode.PERU:
            case Constants.CountryCode.SURINAME:
            case Constants.CountryCode.URUGUAY:
            case Constants.CountryCode.VENEZUELA:
                returnValue = Constants.MarketAreaProxy.LATAM;
                break;
            case Constants.CountryCode.AMERICAN_SAMOA:
            case Constants.CountryCode.BAHAMAS:
            case Constants.CountryCode.BARBADOS_ISLANDS:
            case Constants.CountryCode.BELIZE:
            case Constants.CountryCode.CANADA:
            case Constants.CountryCode.DOMINICA:
            case Constants.CountryCode.DOMINICAN_REPUBLIC:
            case Constants.CountryCode.GRENADA:
            case Constants.CountryCode.GUAM:
            case Constants.CountryCode.HAITI:
            case Constants.CountryCode.JAMACIA:
            case Constants.CountryCode.MEXICO:
            case Constants.CountryCode.PUERTO_RICO:
            case Constants.CountryCode.ST_KITTS_AND_NEVIS:
            case Constants.CountryCode.ST_LUCIA:
            case Constants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case Constants.CountryCode.ST_VINCENT:
            case Constants.CountryCode.TRINIDAD_TOBAGO:
            case Constants.CountryCode.UNITED_STATES_OF_AMERICA:
                returnValue = Constants.MarketAreaProxy.NAFTA;
                break;

            case Constants.CountryCode.AUSTRALIA:
            case Constants.CountryCode.BHUTAN:
            case Constants.CountryCode.BRUNEI:
            case Constants.CountryCode.BURMA:
            case Constants.CountryCode.CAMBODIA_KAMPUCHEA:
            case Constants.CountryCode.CHINA:
            case Constants.CountryCode.FIJI:
            case Constants.CountryCode.HONG_KONG:
            case Constants.CountryCode.INDIA:
            case Constants.CountryCode.INDONESIA:
            case Constants.CountryCode.JAPAN:
            case Constants.CountryCode.KIRIBATI_GILBERT:
            case Constants.CountryCode.LAOS:
            case Constants.CountryCode.MACAO:
            case Constants.CountryCode.MALAYSIA:
            case Constants.CountryCode.MALDIVES:
            case Constants.CountryCode.MARSHALL_ISLANDS:
            case Constants.CountryCode.MICRONESIA:
            case Constants.CountryCode.MONGOLIA:
            case Constants.CountryCode.NAURU:
            case Constants.CountryCode.NEPAL:
            case Constants.CountryCode.NEW_ZEALAND:
            case Constants.CountryCode.NORTH_KOREA:
            case Constants.CountryCode.PAPUA_NEW_GUINEA:
            case Constants.CountryCode.PHILIPPINES:
            case Constants.CountryCode.SINGAPORE:
            case Constants.CountryCode.SOLOMAN_ISLANDS:
            case Constants.CountryCode.SOUTH_KOREA:
            case Constants.CountryCode.SRI_LANKA:
            case Constants.CountryCode.TAIWAN:
            case Constants.CountryCode.THAILAND:
            case Constants.CountryCode.TONGA:
            case Constants.CountryCode.TUVALU:
            case Constants.CountryCode.VANUATU:
            case Constants.CountryCode.VIETNAM:
            case Constants.CountryCode.WESTERN_SAMOA:
            case Constants.CountryCode.BANGLADESH:
                returnValue = Constants.MarketAreaProxy.APAC;
                break;

            default:
                break;

        }
        return returnValue;
    }

    /**
     * @return True -PNet , false otherwise
     * @brief Method to check architecture is P_Net or not
     */
    public boolean isPNetArchitecture() {
        return ((getCanArchitecture() == Constants.CanArchitecture.P_NET)
                ? true : false);
    }

    /**
     * @brief Method to get Can Architecture
     */
    private int getCanArchitecture() {
        entryLog();
        VCByte canArchitecture = new VCByte();
        VehicleConfigManager.getInstance().getByte(PNetVehicleProxy.CAN_ARCHITECTURE, canArchitecture);
        exitLog();
        return canArchitecture.value;
    }

    /**
     * get intial year value of corresponing models
     *
     * @param value the model year value of corresponding models
     * @return the int
     */

    public int getIntegerIntialYear(int value) {
        int intialYearValue = Constants.IntialYear.INTIALYEAR_2000;
        switch (value) {
            case Constants.ModelYear.YEAR_2000:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2000;
                break;

            case Constants.ModelYear.YEAR_2001:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2001;
                break;

            case Constants.ModelYear.YEAR_2002:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2002;
                break;

            case Constants.ModelYear.YEAR_2003:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2003;
                break;

            case Constants.ModelYear.YEAR_2004:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2004;
                break;

            case Constants.ModelYear.YEAR_2005:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2005;
                break;

            case Constants.ModelYear.YEAR_2006:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2006;
                break;

            case Constants.ModelYear.YEAR_2007:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2007;
                break;

            case Constants.ModelYear.YEAR_2008:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2008;
                break;
            case Constants.ModelYear.YEAR_2009:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2009;
                break;

            case Constants.ModelYear.YEAR_2010:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2010;
                break;
            case Constants.ModelYear.YEAR_2011:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2011;
                break;
            case Constants.ModelYear.YEAR_2012:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2012;
                break;
            case Constants.ModelYear.YEAR_2013:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2013;
                break;
            case Constants.ModelYear.YEAR_2014:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2014;
                break;
            case Constants.ModelYear.YEAR_2015:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2015;
                break;
            case Constants.ModelYear.YEAR_2016:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2016;
                break;
            case Constants.ModelYear.YEAR_2017:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2017;
                break;
            case Constants.ModelYear.YEAR_2018:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2018;
                break;
            case Constants.ModelYear.YEAR_2019:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2019;
                break;
            case Constants.ModelYear.YEAR_2020:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2020;
                break;
            case Constants.ModelYear.YEAR_2021:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2021;
                break;
            case Constants.ModelYear.YEAR_2022:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2022;
                break;
            case Constants.ModelYear.YEAR_2023:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2023;
                break;
            case Constants.ModelYear.YEAR_2024:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2024;
                break;
            case Constants.ModelYear.YEAR_2025:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2025;
                break;
            case Constants.ModelYear.YEAR_2026:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2026;
                break;
            case Constants.ModelYear.YEAR_2027:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2027;
                break;
            case Constants.ModelYear.YEAR_2028:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2028;
                break;
            case Constants.ModelYear.YEAR_2029:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2029;
                break;
            case Constants.ModelYear.YEAR_2030:
                intialYearValue = Constants.IntialYear.INTIALYEAR_2030;
                break;

            default:
                mLogUtility.info(FeatureSetServiceLogIds.INVALID_CONDITION_FOR_FEATURE, "" + value);
                break;
        }
        mLogUtility.info(FeatureSetServiceLogIds.FSS_CONFIG_MANAGER_GET_STATUS, intialYearValue);
        return intialYearValue;

    }
}
