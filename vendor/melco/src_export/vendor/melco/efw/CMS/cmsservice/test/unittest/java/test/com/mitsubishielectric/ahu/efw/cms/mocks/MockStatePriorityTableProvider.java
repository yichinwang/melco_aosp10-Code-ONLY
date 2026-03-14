/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import static junit.framework.TestCase.assertNotNull;

import android.annotation.NonNull;
import android.content.Context;

import com.mitsubishielectric.ahu.efw.cms.StatePriorityTableProviderTest;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTableProvider;

import java.io.IOException;
import java.io.InputStream;

public class MockStatePriorityTableProvider extends StatePriorityTableProvider {

    private String mTablePath;

    public MockStatePriorityTableProvider(@NonNull Context ctx, @NonNull String tableName)
            throws IOException {
        super(getStream(tableName));
        mTablePath = tableName;
    }

    @android.support.annotation.NonNull
    @Override
    public InputStream getTableStream() {
        String rootRelatedResourcePath = "/" + mTablePath;
        InputStream stream = StatePriorityTableProviderTest
                .class
                .getResourceAsStream(rootRelatedResourcePath);

        assertNotNull("Resource stream is null. Resource path: " + rootRelatedResourcePath,
                stream);
        return stream;
    }
}