package com.mitsubishielectric.ahu.efw.cms.cmslib;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

import junit.framework.TestCase;

import org.junit.jupiter.api.Test;

public class OffModeResultTest extends TestCase {

    @Test
    public void testParcel() {
        Parcel p = Parcel.obtain();
        OffModeResult r = new OffModeResult(OffModeResult.OFF_MODE_ENABLED);
        r.setAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA, OffModeResult.ADAPTER_STATE_ENABLED);

        p.writeParcelable(r, 0);
        OffModeResult result = p.readParcelable(OffModeResult.class.getClassLoader());

        assertNotNull(result);
        assertEquals(OffModeResult.OFF_MODE_ENABLED, result.getOffModeState());
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);
    }

    @Test
    public void testAsReadableString() {
        OffModeResult r = new OffModeResult(OffModeResult.OFF_MODE_ENABLED);
        r.setAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA, OffModeResult.ADAPTER_STATE_ENABLED);
        r.setAdapterState(OffModeResult.ADAPTER_ID_BT, OffModeResult.ADAPTER_STATE_ERROR);


        assertEquals("OMR{state:OFF_MODE_ENABLE, AP: ERROR, STA: ENABLED, BT: ERROR}",
                r.asReadableString());
    }
}
