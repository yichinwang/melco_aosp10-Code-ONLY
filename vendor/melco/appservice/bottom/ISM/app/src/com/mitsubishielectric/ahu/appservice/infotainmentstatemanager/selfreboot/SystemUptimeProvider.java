/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import static android.os.SystemClock.uptimeMillis;

/**
 * The only purpose of this class is to provide an adapter to Android uptimeMillis() method because
 * this method is a native call and it's impossible to mock it in unit test.
 */
public final class SystemUptimeProvider {
    /**
     * Return time last after boot in milliseconds.
     *
     * @return uptime in milliseconds
     */
    public long getSystemUptimeMillis() {
        return uptimeMillis();
    }
}
