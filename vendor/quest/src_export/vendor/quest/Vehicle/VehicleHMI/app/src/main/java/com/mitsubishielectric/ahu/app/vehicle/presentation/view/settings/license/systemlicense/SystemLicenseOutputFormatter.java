package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.systemlicense;

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class SystemLicenseOutputFormatter {
    private final StringBuilder mOutput = new StringBuilder();

    public String format(String jsonLicensesPage) throws JSONException {
        JSONObject jsonObject = new JSONObject(jsonLicensesPage);
        addTitle(jsonObject);
        addLicenses(jsonObject);

        return mOutput.toString();
    }

    private void addTitle(JSONObject jsonObject) throws JSONException {
        String title = jsonObject.getString("title");
        mOutput.append(title);
        appendLineBreak(3);
    }

    private void appendLineBreak(int count) {
        for (int i = 0; i < count; i++) {
            mOutput.append("\n");
        }
    }

    private void addLicenses(JSONObject jsonObject) throws JSONException {
        JSONArray licenses = jsonObject.getJSONArray("licenses");

        int licensesSize = licenses.length();

        for (int i = 0; i < licensesSize; i++) {
            JSONObject licenseJsonObject = licenses.getJSONObject(i);
            addLicenseTitle(licenseJsonObject);
            addLicenseReference(licenseJsonObject);
            addLicenseContent(licenseJsonObject);
            if (i < licensesSize - 1) {
                appendLineBreak(3);
            }
        }
    }

    private void addLicenseTitle(JSONObject licenseJsonObject) throws JSONException {
        String licenseTitle = licenseJsonObject.getString("licenseTitle");
        mOutput.append(licenseTitle);
        appendLineBreak(1);
    }

    private void addLicenseReference(JSONObject licenseJsonObject) throws JSONException {
        String licenseReference = licenseJsonObject.getString("licenseReference");
        mOutput.append(licenseReference);
        appendLineBreak(1);
    }

    private void addLicenseContent(JSONObject licenseJsonObject) throws JSONException {
        String licenseContent = licenseJsonObject.getString("licenseContent");
        mOutput.append(licenseContent);
    }
}
