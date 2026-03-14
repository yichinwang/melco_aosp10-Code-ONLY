package com.mitsubishielectric.ahu.efw.cms.representation.android;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.content.res.AssetManager;

import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class AssetManagerRepr implements IRepresentation<AssetManager> {

    private final Map<String, Supplier<InputStream>> mResources = new HashMap<>();

    public void setResources(String name, Supplier<InputStream> supplier) {
        mResources.put(name, supplier);
    }

    @Override
    public AssetManager initMock() {
        AssetManager mock = mock(AssetManager.class);

        try {
            doAnswer(i -> {
                String name = i.getArgument(0);
                Supplier<InputStream> isSupplier = mResources.get(name);
                return isSupplier == null
                        ? null
                        : isSupplier.get();
            }).when(mock).open(anyString());
        } catch (IOException e) {
            throw new IllegalStateException("Exception shall not be thrown during mock");
        }

        return mock;
    }
}
