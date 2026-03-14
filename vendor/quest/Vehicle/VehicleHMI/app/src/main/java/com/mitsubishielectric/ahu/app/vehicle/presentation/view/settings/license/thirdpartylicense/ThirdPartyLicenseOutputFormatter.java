/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.thirdpartylicense;

import org.json.JSONArray;
import org.json.JSONException;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class ThirdPartyLicenseOutputFormatter {
    private final StringBuilder mOutput = new StringBuilder();

    public String format(String jsonLicensesPage) throws JSONException {
        addLicenses(jsonLicensesPage);
        return mOutput.toString();
    }

    private void addLicenses(String jsonLicensesPage) throws JSONException {
        JSONArray jsonArray = new JSONArray(jsonLicensesPage);
        int licensesSize = jsonArray.length();

        for (int i = 0; i < licensesSize; i++) {
            String license = jsonArray.getString(i);
            mOutput.append(license);
            if (i < licensesSize - 1) {
                mOutput.append("\n");
            }
        }
    }
}
