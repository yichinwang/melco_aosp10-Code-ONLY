package com.mitsubishielectric.ahu.efw.cms.mocks;

import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CountryCodeTableProviderMock extends CountryCodeTableProvider {

    private final List<CountryCodeRecord> mRecords = new ArrayList<>();

    public CountryCodeTableProviderMock(List<CountryCodeRecord> list) throws IOException {
        super(null);
        mRecords.addAll(list);
    }

    @Override
    public CountryCodeRecord readRecord(byte id) throws TableValidationException, IOException {
        return mRecords.stream()
                .filter(r -> r.getId() == Byte.toUnsignedInt(id))
                .findFirst()
                .orElse(null);
    }
}
