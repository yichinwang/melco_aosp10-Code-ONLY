package com.siriusxm.dlapiunittests;

public class LocalSocketInstrumentationTestRunner extends android.test.InstrumentationTestRunner {
    static {
        android.util.Log.w("LocalSocket", "Setting up local sockets");
        LocalSocketSetup.setup();
    }
}