package com.mitsubishielectric.ahu.efw.externalinputkeystabilitytestservice;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;

public class PressSubscribeTest1 extends PressSubscribeTest {
    public PressSubscribeTest1() {
        super(new KeyPriorityPair(EKey.BROWSE_ENTER, EKeyPriority.PRIORITY_FOREGROUND));
    }
}
