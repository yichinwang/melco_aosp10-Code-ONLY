/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.license.systemlicense;

import android.webkit.WebView;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.function.Consumer;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

class SystemLicenseJavaScriptInterface {

    void getLicensesPage(WebView webView, final Consumer<String> licensePageConsumer) {
        String getLicensesPageScript = "var licensesPage={title:'',licenses:[]};"
                + "licensesPage.title=document.getElementsByClassName('page-title')[0]"
                + ".innerText;var products=document.getElementsByClassName('product');"
                + "for(var i=0;i<products.length;i++){var licenseTitle=products[i]"
                + ".getElementsByClassName('title')[0].textContent;var licenseReference=products[i]"
                + ".getElementsByTagName('a')[0].href;var licenseContent=products[i]"
                + ".getElementsByClassName('licence')[0].textContent;var license={};license"
                + ".licenseTitle=licenseTitle;license.licenseReference=licenseReference;license"
                + ".licenseContent=licenseContent;licensesPage.licenses.push(license)}"
                + " return licensesPage";
        webView.evaluateJavascript("javascript:(function(){" + getLicensesPageScript + "})()", json -> {
            String licensePage = null;
            try {
                licensePage = new SystemLicenseOutputFormatter().format(json);
            } catch (JSONException e) {
                TraceLog.exceptionLog("getLicensesPage", e);
            }
            licensePageConsumer.accept(licensePage);
        });
    }
}
