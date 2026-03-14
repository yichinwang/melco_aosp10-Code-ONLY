/**
 * @file        ActivityManager.java
 * Class used to stub the ActivityManager for testing.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package android.app;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Class used to stub the ActivityManager for testing.
 */
public class ActivityManager {

    /**
     * Method to get the service stub for testing.
     * @return activity manager.
     */
    public static IActivityManager getService() {
        return null;
    }

    /**
     * Method to get the stack info object.
     */
    public static class StackInfo implements Parcelable {

        /**
         * Variable to store the activity info.
         */
        public ComponentName topActivity;

        @Override
          public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
        }

        public void readFromParcel(Parcel source) {

        }

        public static final Creator<StackInfo> CREATOR = new Creator<StackInfo>() {
            @Override
            public StackInfo createFromParcel(Parcel source) {
                return new StackInfo(source);
            }
            @Override
            public StackInfo[] newArray(int size) {
                return new StackInfo[size];
            }
        };

        public StackInfo() {
        }

        private StackInfo(Parcel source) {
            readFromParcel(source);
        }
    }
}
