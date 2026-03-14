package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.*;

import android.os.Binder;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    Binder.class,
    EikInterceptedEventLogger.class,
    IExternalInputKeyServiceListener.class
})
public class ExternalInputKeyBuilderTest {
    @Mock private ExternalInputKeyManager mExternalInputKeyManagerMock;

    private ExternalInputKeyBuilder mExternalInputKeyBuilder;

    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mExternalInputKeyBuilder = new ExternalInputKeyBuilder(mExternalInputKeyManagerMock);
    }

    @Test
    public void getExternalInputKeyControl() {
        assertThat(
                mExternalInputKeyBuilder.getExternalInputKeyControl(),
                instanceOf(ExternalInputKeyInterceptorControl.class));
    }
}
