/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.os.Parcelable;
import android.os.Bundle;

public class Intent implements Parcelable, Cloneable {

    public static Bundle TEST_getExtras_ret = null;

    public static final String ACTION_LOCALE_CHANGED = "android.intent.action.LOCALE_CHANGED";

    public void putExtra(String a, int b) {

    }

    public int getIntExtra(String a, int b) {
      return 0;
    }

    public Bundle getExtras() {
        return TEST_getExtras_ret;
    }

    public Intent setClassName(String packageName, String className) {
        return null;
    }
}