/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.marketconfiguration;

public class CountryList {

    private CountryListItem[] mItems;

    public static final class CountryListItem {
        private String mDestinationCountry;
        private int mCountryCode;
        private int mDestinationCode;

        public CountryListItem(String destinationCountry, int countryCode, int destinationCode) {
            mDestinationCountry = destinationCountry;
            mCountryCode = countryCode;
            mDestinationCode = destinationCode;
        }

        public String getDestinationCountry() {
            return mDestinationCountry;
        }

        public int getCountryCode() {
            return mCountryCode;
        }

        public int getDestinationCode() {
            return mDestinationCode;
        }
    }

    protected CountryList(CountryListItem[] items) {
        mItems = items;
    }

    public int getCount() {
        return mItems.length;
    }

    public CountryListItem getCountryListItem(int i) {
        return mItems[i];
    }

    public int getIndexByCountryCode(int countryCode) {
        CountryListItem item;
        for (int i = 0; i < mItems.length; i++) {
            item = mItems[i];
            if (item.getCountryCode() == countryCode) {
                return i;
            }
        }

        return -1;
    }

    public int getIndexByDestinationCode(int destinationCode) {
        CountryListItem item;
        for (int i = 0; i < mItems.length; i++) {
            item = mItems[i];
            if (item.getDestinationCode() == destinationCode) {
                return i;
            }
        }

        return -1;
    }

}
