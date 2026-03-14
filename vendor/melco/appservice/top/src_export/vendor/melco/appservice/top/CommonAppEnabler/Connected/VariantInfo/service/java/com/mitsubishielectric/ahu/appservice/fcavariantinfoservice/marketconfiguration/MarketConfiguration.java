/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.VehLineConstants;

public final class MarketConfiguration {

    private static int sVehLine = VehLineConstants.VEH_LINE_UNKNOWN;

    private static RegionList sRegionList;
    private static Countries sCountries;

    private String mCountryName;
    private String mRegionName;

    private MarketConfiguration(String countryName, String regionName) {
        mCountryName = countryName;
        mRegionName = regionName;
    }

    public String getCountryName() {
        return mCountryName;
    }

    public String getRegionName() {
        return mRegionName;
    }

    public static void setVehLine(int vehLine) {
        if (sVehLine == vehLine) {
            return;
        }

        if (sCountries == null) {
            sCountries = new Countries();
        }

        sVehLine = vehLine;
        initMarketRegion();
    }

    private static void initMarketRegion() {
        if (sVehLine != VehLineConstants.VEH_LINE_UNKNOWN) {
            sRegionList = new RegionList_SR22();
        } else {
            sRegionList = null;
        }
    }

    public static MarketConfiguration getByCountryCode(int countryCode) {
        if (sRegionList == null) {
            return null;
        }

        int countryIndex = sCountries.getIndexByCountryCode(countryCode);
        if (countryIndex == -1) {
            return null;
        }

        CountryList.CountryListItem countryItem = sCountries.getCountryListItem(countryIndex);
        String countryName = countryItem.getDestinationCountry();
        String regionName = sRegionList.getRegionByIndex(countryIndex);
        return new MarketConfiguration(countryName, regionName);
    }

    public static MarketConfiguration getByDestinationCode(int destinationCode) {
        if (sRegionList == null) {
            return null;
        }

        int countryIndex = sCountries.getIndexByDestinationCode(destinationCode);
        if (countryIndex == -1) {
            return null;
        }

        CountryList.CountryListItem countryItem = sCountries.getCountryListItem(countryIndex);
        String countryName = countryItem.getDestinationCountry();
        String regionName = sRegionList.getRegionByIndex(countryIndex);
        return new MarketConfiguration(countryName, regionName);
    }

}
