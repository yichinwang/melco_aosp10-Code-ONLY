package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Parcel;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.*;
import java.lang.reflect.*;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class StationList_Chunk_UnitTest {

    StationList.Chunk mChunk = null;

    @Before
    public void setup() {
        Set<RadioManager.ProgramInfo> added = new HashSet<>();
        Set<RadioManager.ProgramInfo> updated = new HashSet<>();
        Set<ProgramSelector.Identifier> deleted = new HashSet<>();

        added.add(createStationInfo());
        updated.add(createStationInfo());
        deleted.add(createFrequencyIdentifier());

        mChunk = new StationList.Chunk(true, true, added, updated, deleted);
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

    public static ProgramSelector.Identifier createFrequencyIdentifier() {
        return new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
    }

    /*
     * UnitTest_Chunk_1
     */

    @Test
    public void UnitTest_Chunk_1 () throws Exception {

        boolean cleared = false;
        Field field = mChunk.getClass().getDeclaredField("mCleared");
        field.setAccessible(true);
        cleared = (boolean)field.get(mChunk);

        assertEquals(true, cleared);
    }

    /*
     * UnitTest_Chunk_2
     */

    @Test
    public void UnitTest_Chunk_2 () throws Exception {

        boolean completed = false;
        Field field = mChunk.getClass().getDeclaredField("mCompleted");
        field.setAccessible(true);
        completed = (boolean)field.get(mChunk);

        assertEquals(true, completed);
    }

    /*
     * UnitTest_Chunk_3
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_Chunk_3 () throws Exception {

        Set<RadioManager.ProgramInfo> list = null;
        int listSize = 0;
        Field field = mChunk.getClass().getDeclaredField("mAdded");
        field.setAccessible(true);
        list = (Set<RadioManager.ProgramInfo>)field.get(mChunk);
        listSize = list.size();

        assertNotEquals(0, listSize);
    }

    /*
     * UnitTest_Chunk_4
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_Chunk_4 () throws Exception {

        Set<RadioManager.ProgramInfo> list = null;
        int listSize = 0;
        Field field = mChunk.getClass().getDeclaredField("mUpdated");
        field.setAccessible(true);
        list = (Set<RadioManager.ProgramInfo>)field.get(mChunk);
        listSize = list.size();

        assertNotEquals(0, listSize);
    }

    /*
     * UnitTest_Chunk_5
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_Chunk_5 () throws Exception {

        Set<ProgramSelector.Identifier> list = null;
        int listSize = 0;
        Field field = mChunk.getClass().getDeclaredField("mDeleted");
        field.setAccessible(true);
        list = (Set<ProgramSelector.Identifier>)field.get(mChunk);
        listSize = list.size();

        assertNotEquals(0, listSize);
    }

    /*
     * UnitTest_isCleared_1
     */

    @Test
    public void UnitTest_isCleared_1 () {

        boolean cleared = mChunk.isCleared();
        assertEquals(true, cleared);
    }

    /*
     * UnitTest_isCompleted_1
     */

    @Test
    public void UnitTest_isCompleted_1 () {

        boolean completed = mChunk.isCompleted();
        assertEquals(true, completed);

    }

    /*
     * UnitTest_Chunk_6
     */

    @Test
    public void UnitTest_Chunk_6 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Chunk.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Chunk parcelChunk = (StationList.Chunk)cnst.newInstance(parcel);

        assertEquals(mChunk.isCleared(), parcelChunk.isCleared());
    }

    /*
     * UnitTest_Chunk_7
     */

    @Test
    public void UnitTest_Chunk_7 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Chunk.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Chunk parcelChunk = (StationList.Chunk)cnst.newInstance(parcel);

        assertEquals(mChunk.isCompleted(), parcelChunk.isCompleted());
    }

    /*
     * UnitTest_Chunk_8
     */

    @Test
    public void UnitTest_Chunk_8 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Chunk.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Chunk parcelChunk = (StationList.Chunk)cnst.newInstance(parcel);

        assertEquals(mChunk.getAdded(), parcelChunk.getAdded());
    }

    /*
     * UnitTest_Chunk_9
     */

    @Test
    public void UnitTest_Chunk_9 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Chunk.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Chunk parcelChunk = (StationList.Chunk)cnst.newInstance(parcel);

        assertEquals(mChunk.getUpdated(), parcelChunk.getUpdated());
    }

    /*
     * UnitTest_Chunk_10
     */

    @Test
    public void UnitTest_Chunk_10 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Chunk.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Chunk parcelChunk = (StationList.Chunk)cnst.newInstance(parcel);

        assertEquals(mChunk.getDeleted(), parcelChunk.getDeleted());
    }

    /*
     * UnitTest_writeToParcel_3
     */

    @Test
    public void UnitTest_writeToParcel_3 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(mChunk.isCleared(), chunk.isCleared());
    }

    /*
     * UnitTest_writeToParcel_4
     */

    @Test
    public void UnitTest_writeToParcel_4 () {

        Set<RadioManager.ProgramInfo> added = new HashSet<>();
        Set<RadioManager.ProgramInfo> updated = new HashSet<>();
        Set<ProgramSelector.Identifier> deleted = new HashSet<>();

        added.add(createStationInfo());
        updated.add(createStationInfo());
        deleted.add(createFrequencyIdentifier());

        StationList.Chunk chunkTest = new StationList.Chunk(false, true, added, updated, deleted);

        Parcel parcel = Parcel.obtain();
        chunkTest.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);

        assertEquals(false, chunk.isCleared());
    }

    /*
     * UnitTest_writeToParcel_5
     */

    @Test
    public void UnitTest_writeToParcel_5 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);

        assertEquals(mChunk.isCompleted(), chunk.isCompleted());
    }

    /*
     * UnitTest_writeToParcel_6
     */

    @Test
    public void UnitTest_writeToParcel_6 () {

        Set<RadioManager.ProgramInfo> added = new HashSet<>();
        Set<RadioManager.ProgramInfo> updated = new HashSet<>();
        Set<ProgramSelector.Identifier> deleted = new HashSet<>();

        added.add(createStationInfo());
        updated.add(createStationInfo());
        deleted.add(createFrequencyIdentifier());

        StationList.Chunk chunkTest =
                new StationList.Chunk(true, false, added, updated, deleted);

        Parcel parcel = Parcel.obtain();
        chunkTest.writeToParcel(parcel, 0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(false, chunk.isCompleted());
    }

    /*
     * UnitTest_writeToParcel_7
     */

    @Test
    public void UnitTest_writeToParcel_7 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(mChunk.getAdded(), chunk.getAdded());
    }

    /*
     * UnitTest_writeToParcel_8
     */

    @Test
    public void UnitTest_writeToParcel_8 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(mChunk.getUpdated(), chunk.getUpdated());
    }

    /*
     * UnitTest_writeToParcel_9
     */

    @Test
    public void UnitTest_writeToParcel_9 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(mChunk.getDeleted(), chunk.getDeleted());
    }

    /*
     * UnitTest_describeContents_2
     */

    @Test
    public void UnitTest_describeContents_2 () {

        int contents = mChunk.describeContents();
        assertEquals(0, contents);
    }

    /*
     * UnitTest_createFromParcel_2
     */

    @Test
    public void UnitTest_createFromParcel_2 () {

        Parcel parcel = Parcel.obtain();
        mChunk.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Chunk chunk = StationList.Chunk.CREATOR.createFromParcel(parcel);

        assertEquals(true, chunk instanceof StationList.Chunk);
    }


    /*
     * UnitTest_newArray_2
     */

    @Test
    public void UnitTest_newArray_2 () {

        int size = 1;
        StationList.Chunk[] chunks = StationList.Chunk.CREATOR.newArray(size);
        StationList.Chunk[] testchunks = new StationList.Chunk[size];

        assertArrayEquals(chunks, testchunks);
    }

    /*
     * UnitTest_isChangedListSize_1
     */

    @Test
    public void UnitTest_isChangedListSize_1 () {

        Set<RadioManager.ProgramInfo> added = new HashSet<>();
        added.add(createStationInfo());
        StationList.Chunk chunk = new StationList.Chunk(true, true, added, null, null);

        boolean flg = chunk.isChangedListSize();
        assertEquals(true, flg);
    }

    /*
     * UnitTest_isChangedListSize_2
     */

    @Test
    public void UnitTest_isChangedListSize_2 () {

        Set<ProgramSelector.Identifier> deleted = new HashSet<>();
        deleted.add(createFrequencyIdentifier());
        StationList.Chunk chunk = new StationList.Chunk(true, true, null, null, deleted);

        boolean flg = chunk.isChangedListSize();
        assertEquals(true, flg);
    }

    /*
     * UnitTest_isChangedListSize_3
     */

    @Test
    public void UnitTest_isChangedListSize_3 () {

        Set<RadioManager.ProgramInfo> updated = new HashSet<>();
        updated.add(createStationInfo());
        StationList.Chunk chunk = new StationList.Chunk(true, true, null, updated, null);

        boolean flg = chunk.isChangedListSize();
        assertEquals(false, flg);
    }

    /*
     * UnitTest_isChangedListItem_1
     */

    @Test
    public void UnitTest_isChangedListItem_1 () {

        Set<RadioManager.ProgramInfo> updated = new HashSet<>();
        updated.add(createStationInfo());
        StationList.Chunk chunk = new StationList.Chunk(true, true, null, updated, null);

        boolean flg = chunk.isChangedListItem();
        assertEquals(true, flg);

    }

    /*
     * UnitTest_isChangedListItem_2
     */

    @Test
    public void UnitTest_isChangedListItem_2 () {

        Set<RadioManager.ProgramInfo> added = new HashSet<>();
        added.add(createStationInfo());
        StationList.Chunk chunk = new StationList.Chunk(true, true, added, null, null);

        boolean flg = chunk.isChangedListItem();
        assertEquals(false, flg);

    }

    /*
     * UnitTest_getAdded_1
     */

    @Test
    public void UnitTest_getAdded_1 () {

        Set<RadioManager.ProgramInfo> list = mChunk.getAdded();
        int listSize = list.size();

        assertNotEquals(0, listSize);

    }

    /*
     * UnitTest_getUpdated_1
     */

    @Test
    public void UnitTest_getUpdated_1 () {

        Set<RadioManager.ProgramInfo> list = mChunk.getUpdated();
        int listSize = list.size();

        assertNotEquals(0, listSize);

    }

    /*
     * UnitTest_getDeleted_1
     */

    @Test
    public void UnitTest_getDeleted_1 () {

        Set<ProgramSelector.Identifier> list = mChunk.getDeleted();
        int listSize = list.size();

        assertNotEquals(0, listSize);

    }
}
