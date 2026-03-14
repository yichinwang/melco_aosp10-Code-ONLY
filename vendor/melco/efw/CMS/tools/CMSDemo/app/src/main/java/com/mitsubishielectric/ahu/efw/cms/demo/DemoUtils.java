package com.mitsubishielectric.ahu.efw.cms.demo;

import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

public class DemoUtils {

    public static boolean checkObjectLink(Object object, String classObject, String source, LogCMS logCMS) {
        boolean check = false;
        if (object == null) {
            logCMS.e(source + ":" + classObject + " is Null");
        }
        else {
            check = true;
        }
        return check;
    }

    private DemoUtils(){}
}
