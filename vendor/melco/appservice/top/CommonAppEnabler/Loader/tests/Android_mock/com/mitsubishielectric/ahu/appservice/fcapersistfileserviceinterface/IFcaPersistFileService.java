/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaPersistFileService.aidl
package  com.mitsubishielectric.ahu.appservice.fcapersistfileserviceinterface;

import android.os.IBinder;

public interface IFcaPersistFileService {

    boolean registerPersistFile();

    /**
     * Mock class for init AIDL interface
     */
    public static class Stub implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         */

        @Override
        public void create() {
        };

        public static Object asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            } else {
                return new IFcaPersistFileService() {
                    @Override
                    public boolean registerPersistFile() {
                        return true;
                    }
                };
            }
        }
    }
}
