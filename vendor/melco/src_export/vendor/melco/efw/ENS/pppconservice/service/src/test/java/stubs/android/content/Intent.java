package android.content;

import android.os.Bundle;

public class Intent {

    ComponentName mComponent;

    public Bundle getExtras() {
        return null;
    }

    public Intent setComponent(ComponentName var1) {
        this.mComponent = var1;
        return this;
    }
}
