package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.ShadowHalBroadcastRadioService;

import org.junit.runners.model.InitializationError;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.internal.bytecode.InstrumentationConfiguration;
import org.robolectric.internal.bytecode.ShadowMap;

public class BroadcastRadioServiceRunner extends RobolectricTestRunner {

    public BroadcastRadioServiceRunner(Class<?> testClass) throws InitializationError {
        super(testClass);
    }

    @Override
    protected ShadowMap createShadowMap() {
        return super.createShadowMap().newBuilder()
                .addShadowClasses(ShadowHalBroadcastRadioService.class)
                .build();
    }

    public InstrumentationConfiguration createClassLoaderConfig() {
        return InstrumentationConfiguration.newBuilder()
                .addInstrumentedClass(ShadowHalBroadcastRadioService.class.getName())
                .build();
    }
}