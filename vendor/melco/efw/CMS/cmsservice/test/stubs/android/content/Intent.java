package android.content;

import android.os.Bundle;
import android.os.Parcelable;

public class Intent {
    public static final String ACTION_USER_SWITCHED = "android.intent.action.USER_SWITCHED";
    private int mInteger;
    private String mAction;
    private Parcelable mParcelable;
    private final Bundle mBundle = new Bundle();

    public Intent(String action) {
        this.setAction(action);
    }

    public Intent() {}

    public Bundle getExtras() {
        return null;
    }

    public int getIntExtra(String name, int defaultValue) {
        return mInteger;
    }

    public void setClassName(String esm_package, String s) {}

    public Intent putExtra(String name, Parcelable value) {
        mParcelable = value;
        mBundle.putParcelable(name, value);
        return this;
    }

    public Intent putExtra(String name, int value) {
        mInteger = value;
        return this;
    }

    public String getAction() {
        return mAction;
    }

    public void setAction(String action) {
        mAction = action;
    }

    public <T extends Parcelable> T getParcelableExtra(String name) {
        return (T) mParcelable;
    }

    public Intent setComponent(ComponentName component) {
        return this;
    }
}
