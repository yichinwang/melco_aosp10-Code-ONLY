package com.mitsubishielectric.ahu.logdoggenerator.testsources;

public class CreatedClassExample {

    public static final int RECORDS_PER_ITEM = 2;

    public enum SourceExample {
        /*getWirelessProjectionCapabilities()*/
        GET_WIRELESS_PROJECTION_CAPABILITIES,
        /*getUsbProjectionCapabilities()*/
        GET_USB_PROJECTION_CAPABILITIES,
        /*getProjectionCapabilities()*/
        GET_PROJECTION_CAPABILITIES,
        /*setCapabilityState(String cap, int state)*/
        SET_CAPABILITY_STATE(
                new LogParameter[] {
                    new LogParameter("cap", 7, 127), new LogParameter("state", 3, 4)
                });

        private final int mShift = 1;

        private LogParameter[] mLogParameters;

        public int getShift() {
            return mShift;
        }

        SourceExample(LogParameter[] lp) {
            mLogParameters = lp;
        }

        SourceExample() {}
    }

    public enum SourceExample1 {
        /*getString()*/
        GET_STRING;

        private final int mShift = 1;

        public int getShift() {
            return mShift;
        }
    }
}
