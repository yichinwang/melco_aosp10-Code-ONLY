package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen;

import java.util.List;
import java.util.Objects;

/** This class implements internal subscription mechanism for blackscreen update event */
public class BlackScreenReceiver implements IBlackScreenReceiver {
    private final List<IBlackScreenProcessor> mListeners;

    public BlackScreenReceiver(List<IBlackScreenProcessor> listeners) {
        mListeners =
                Objects.requireNonNull(
                        listeners, "ISM. BlackScreenReceiver listeners" + " parameter is null");
        if (mListeners.contains(null)) {
            throw new IllegalArgumentException(
                    "ISM. BlackScreenReceiver listeners list contains" + " null");
        }
    }

    @Override
    public void onBlackScreenStateChanged(boolean state) {
        for (IBlackScreenProcessor listener : mListeners) {
            listener.onBlackScreenStateChanged(state);
        }
    }
}
