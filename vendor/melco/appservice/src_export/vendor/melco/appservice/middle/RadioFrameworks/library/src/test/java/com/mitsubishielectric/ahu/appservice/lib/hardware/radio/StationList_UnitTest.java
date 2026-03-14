package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Parcel;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Ignore;
import org.junit.Before;
import org.mockito.*;

import java.util.*;
import java.lang.reflect.*;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;

public class StationList_UnitTest {

    @InjectMocks
    StationList mStationList = null;

    @Before
    public void setup() {

        Set<RadioManager.ProgramInfo> setInfo = new HashSet<>();
        setInfo.add(createStationInfo());
        setInfo.add(createStationInfo());
        setInfo.add(createStationInfo());

        mStationList = new StationList(setInfo);
    }

    public static RadioManager.ProgramInfo createStationInfo() {

        long logicalId = 0xD313;
        @ProgramSelector.IdentifierType int logicalIdType = ProgramSelector.IDENTIFIER_TYPE_RDS_PI;
        ProgramSelector.Identifier logicalIdentifier = new ProgramSelector.Identifier(logicalIdType, logicalId);

        long physicalId = 87500;
        @ProgramSelector.IdentifierType int physicalIdType = ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY;
        ProgramSelector.Identifier physicalIdentifier = new ProgramSelector.Identifier(physicalIdType, physicalId);

        ProgramSelector.Identifier[] secondaryIds =  new ProgramSelector.Identifier[1];
        secondaryIds[0] = logicalIdentifier;
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, physicalIdentifier, secondaryIds);

        ArrayList<ProgramSelector.Identifier> aryServiceLink = new ArrayList<>();
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD313));
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD312));
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD314));

        int broadcastInfoFlags =
            RadioManager.BROADCASTINFO_FLAG_LIVE |
            RadioManager.BROADCASTINFO_FLAG_TRAFFIC_PROGRAM |
            RadioManager.BROADCASTINFO_FLAG_TUNED;

        int signalQuality = 75;

        // TODO メタ情報はUnitTest環境では使用できない
/*
        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        builder.putInt(RadioMetadata.METADATA_KEY_RDS_PI, 0xD313);
        builder.putString(RadioMetadata.METADATA_KEY_RDS_PS, "Bayern3");
        builder.putInt(RadioMetadata.METADATA_KEY_RDS_PTY, RadioStandard.RDS_PTY_SPORT);
        builder.putString(RadioMetadata.METADATA_KEY_RDS_RT, "RadioText");
        builder.putString(RadioMetadata.METADATA_KEY_TITLE, "RT+ Title");
        RadioMetadata metadata = builder.build();
*/
        RadioMetadata metadata = null;

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        return new RadioManager.ProgramInfo(
            selector,
            logicalIdentifier,
            physicalIdentifier,
            aryServiceLink,
            broadcastInfoFlags,
            signalQuality,
            metadata,
            vendorInfos
        );
    }

    /*
     * UnitTest_StationList_1
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_StationList_1() {

        Set<RadioManager.ProgramInfo> setInfoSrc = new HashSet<>();
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());

        boolean flgEqual = false;
        Set<RadioManager.ProgramInfo> setInfoDest = null;
        try {
            Field field = mStationList.getClass().getDeclaredField("mList");
            field.setAccessible(true);
            setInfoDest = (Set<RadioManager.ProgramInfo>)field.get(mStationList);

            flgEqual = setInfoSrc.equals(setInfoDest);

        } catch (Exception ex) {

        }

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_StationList_2
     */

    @Test
    public void UnitTest_StationList_2() {

        new StationList(null);

    }

    /*
     * UnitTest_close_1
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_close_1 () {

        Set<RadioManager.ProgramInfo> setInfoSrc = new HashSet<>();
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());

        StationList stationList = new StationList(setInfoSrc);
        stationList.close();
        Set<RadioManager.ProgramInfo> setInfoDest = null;

        try {
            Field field = stationList.getClass().getDeclaredField("mList");
            field.setAccessible(true);
            setInfoDest = (Set<RadioManager.ProgramInfo>)field.get(stationList);

        } catch (Exception ex) {

        }

        assertEquals(0, setInfoDest.size());
    }

    /*
     * UnitTest_getList_1
     */

    @Test
    public void UnitTest_getList_1 () {

        StationList setInfoDest = mStationList;

        Set<RadioManager.ProgramInfo> setInfoSrc = new HashSet<>();
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());
        setInfoSrc.add(createStationInfo());

        boolean flgEqual = false;
        flgEqual = setInfoSrc.equals(setInfoDest.getList());

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_checkFilterType_1
     */

    @Test
    public void UnitTest_checkFilterType_1 () {

        boolean flgEqual = StationList.checkFilterType(StationList.FILTER_TYPE_ENSAMBLEID);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_checkFilterType_2
     */

    @Test
    public void UnitTest_checkFilterType_2 () {

        boolean flgEqual = StationList.checkFilterType(10);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_checkFilterValue_1
     */

    @Test
    public void UnitTest_checkFilterValue_1 () {

        boolean flgEqual = StationList.checkFilterValue((int) StationList.FILTER_VALUE_OFF);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_checkFilterValue_2
     */

    @Test
    public void UnitTest_checkFilterValue_2 () {

        boolean flgEqual = StationList.checkFilterValue(10);

        assertEquals(false, flgEqual);
    }

}
