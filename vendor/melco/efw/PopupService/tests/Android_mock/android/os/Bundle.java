/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

public final class Bundle extends BaseBundle implements Cloneable, Parcelable {

    public static IBinder TEST_getBinder_ret = null;
    public static Parcelable TEST_getParcelable_ret = new Bundle();

    public <T extends Parcelable> T getParcelable(String key) {
        return (T)TEST_getParcelable_ret;
    }

    public void remove(String key) {

    }

    public void putAll(Bundle bundle) {

    }

    public IBinder getBinder(String key) {
        return TEST_getBinder_ret;
    }
}