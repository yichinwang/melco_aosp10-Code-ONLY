/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;

import android.os.Bundle;
import android.support.annotation.NonNull;

public class Intent {
    public Bundle getExtras() {
        return null;
    }

    public String getAction() {
        return null;
    }

    public int getIntExtra(String extraBeepType, int i) {
        return 0;
    }

    public Intent() {
    }

    public Intent(String action) {

    }

    public Intent(Context packageContext, Class<?> cls) {

    }

    public Intent setClassName(@NonNull String packageName, @NonNull String className) {
        return this;
    }
}
