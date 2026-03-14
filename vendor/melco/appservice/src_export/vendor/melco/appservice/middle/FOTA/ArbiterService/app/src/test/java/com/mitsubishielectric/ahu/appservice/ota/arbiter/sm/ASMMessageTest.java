package com.mitsubishielectric.ahu.appservice.ota.arbiter.sm;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.mockito.PowerMockito.mockStatic;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "android.hardware.boot.V1_0.IBootControl",
        "android.os.Binder"
})
@PrepareForTest({
        ASMMessage.class
})
public class ASMMessageTest {

    @Test
    public void from(){
        mockStatic(ASMMessage.class);
        ASMMessage.from(1);

    }
}
