/**
 * @file        PhoneHmiApplication.java
 * @brief       Base class for maintaining global application state.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone;

import android.app.Application;
import android.content.Context;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Base class for maintaining global application state.
 */
public class PhoneHmiApplication extends Application {
    /**
     * variable to store the context
     */
    private static  Context sContext = null;

    /**
     * @brief Called when the application is starting, before any activity, service,
     *        or receiver objects (excluding content providers) have been created.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        sContext = this.getApplicationContext();
        PhoneShortcutManager.getInstance().initialize(sContext);
        //Phone application running in two process
        //1.Part of launcher 2.Normal phone
        //For managing shortcuts we need normal phone application process only ,
        //ShortcutProvider initialize only through normal process so we are
        //storing this process id for code execution of corresponding  process only
        PhoneShortcutManager.getInstance().initialiseProcessId();
        WidgetCallShowManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief method will return the global application instance
     * @return Context : Application instance.
     */
    public static synchronized Context getInstance() {
        return sContext;
    }

}
