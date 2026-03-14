package android.content;

import android.os.Bundle;

public class Intent {

    ComponentName mComponent;

    public Intent(String action) {}

    public Intent() {}

    public Bundle getExtras() {
        return null;
    }

    public Intent setClassName(String a, String b) {
        return this;
    }

    public Intent setComponent(ComponentName var1) {
        this.mComponent = var1;
        return this;
    }
}
