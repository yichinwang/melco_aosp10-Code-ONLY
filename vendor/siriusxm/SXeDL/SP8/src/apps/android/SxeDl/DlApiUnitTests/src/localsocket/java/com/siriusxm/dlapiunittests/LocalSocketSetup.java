package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.remote.http.HttpExecutor;
import com.sxm.sxedl.remote.localsocket.DefaultLocalSocketConnectionFamily;

public class LocalSocketSetup {
    static void setup() {
        HttpExecutor.registerFamily(new DefaultLocalSocketConnectionFamily());
        String s = System.getProperty("dlserver");
        if (s != null) {
            ExecutionFactory.DLSERVER = s;
        } else {
            ExecutionFactory.DLSERVER = "@dlserver";
        }
        android.util.Log.w("LocalSocket", "DL server is set to " + ExecutionFactory.DLSERVER);
    }
}