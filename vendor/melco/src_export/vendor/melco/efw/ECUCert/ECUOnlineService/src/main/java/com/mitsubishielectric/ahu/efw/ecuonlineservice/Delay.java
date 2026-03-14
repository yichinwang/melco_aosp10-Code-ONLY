/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import java.util.concurrent.TimeUnit;

class Delay implements IDelay {
    @Override
    public void wait(int delay) throws InterruptedException {
        TimeUnit.SECONDS.sleep(delay);
    }
}
