/*
 * Copyright (C) 2007 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.app;
import android.os.RemoteException;
/**
 * Class used to stub the IProcessObserver for testing.
 */
public interface IProcessObserver {
    /**
     * Class used to stub the IProcessObserver.stub for testing..
     */
    interface Stub extends IProcessObserver {
        /**
         * Callback used to handle foreground activity change event.
         * @param pid : process id.
         * @param uid : user id.
         * @param foregroundActivities : foreground.
         */
        void onForegroundActivitiesChanged(int pid, int uid, boolean foregroundActivities);
        /**
         * Callback used to identify process died callback.
         * @param pid : pid.
         * @param uid : uid.
         * @throws RemoteException : remote exception.
         */
        void onProcessDied(int pid, int uid) throws RemoteException;
        /**
         * Callback used to handle foreground service change callback.
         * @param pid : pid.
         * @param uid : uid.
         * @param serviceTypes : service type.
         */
        void onForegroundServicesChanged(int pid, int uid, int serviceTypes);
    }
}
