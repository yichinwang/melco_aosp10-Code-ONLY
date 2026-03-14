/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.thirdpartylicense;

import android.webkit.WebView;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.function.Consumer;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class ThirdPartyLicenseJavaScriptInterface {

    void getLicensesPage(WebView webView, final Consumer<String> licensePageConsumer) {
        String getLicensesPageScript = "var licenses=[];var licensesElements=document.body"
                + ".getElementsByTagName('p');for(var i=0;i<licensesElements.length;i++)"
                + "{var license=licensesElements[i]"
                + ".textContent;licenses.push(license)} return licenses";
        webView.evaluateJavascript("javascript:(function(){" + getLicensesPageScript + "})()",
            json -> {
                String licensePage = null;
                try {
                    licensePage = new ThirdPartyLicenseOutputFormatter().format(json);
                } catch (JSONException e) {
                    TraceLog.exceptionLog("getLicensesPage", e);
                }
                licensePageConsumer.accept(licensePage);
            });
    }
}
