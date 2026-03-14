/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

/**
 * Mock of ComponentName class from android.content SDK
 */
public class ComponentName {

    String packageName = "";
    String serviceName = "";

    public ComponentName() {
    }

    public ComponentName(String packageName, String serviceName) {
        this.packageName = packageName;
        this.serviceName = serviceName;
    }

    public String toString() {
        String result = packageName + "#" + serviceName;
        return result;
    }
}
