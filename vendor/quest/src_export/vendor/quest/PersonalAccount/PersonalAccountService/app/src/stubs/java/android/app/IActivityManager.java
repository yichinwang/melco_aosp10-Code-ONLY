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
import java.util.List;

public interface IActivityManager {
    /**
     * Callback used to register task stack listener.
     * @param taskStackListener : stack listener.
     * @throws RemoteException : remote exception.
     */
    void registerTaskStackListener(TaskStackListener taskStackListener) throws RemoteException;
    /**
     * Callback used to register process observer listener.
     * @param processObserver : process observer.
     * @throws RemoteException : remote exception.
     */
    void registerProcessObserver(IProcessObserver processObserver) throws RemoteException;
    /**
     * returns a list of stack info.
     * @return : list of stack info.
     * @throws RemoteException : exception.
     */
    List<ActivityManager.StackInfo> getAllStackInfos() throws RemoteException;
}
