package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.os.BatteryStats;
import android.os.Parcel;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_EpgInfo_UnitTest {

    RadioManager.EpgInfo mEpgInfo = Prepare_EpgInfo();
    RadioManager.EpgCalendar mStartTime =     // 開始時刻<BR>Start Time
            new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

    RadioManager.EpgCalendar mEndTime =       // 終了時刻<BR>End Time
            new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
    String mShortName = "shortName";                       // 簡易番組名<BR>Program Short Name
    String mMediumName = "mediumName";                      // 番組名<BR>Program Name
    String mLongName = "longName";                        // 番組名詳細<BR>Program Long Name
    String mDetail = "detail";                          // 番組詳細<BR>Program Detail
    long mGenre = 100;                            // ジャンルコード<BR>Genre Code

    /*
     * UnitTest_EpgInfo_1
     */

    @Test
    public void UnitTest_EpgInfo_1() throws Exception {

        Parcel in = Parcel.obtain();
        in.writeInt(1);

        Class<?>[] param = new Class[]{Parcel.class};
        Constructor<?> constructor = RadioManager.EpgInfo.class.getDeclaredConstructor(param);
        constructor.setAccessible(true);
        constructor.newInstance(in);

    }

    /*
     * UnitTest_EpgInfo_2
     */

    @Test
    public void UnitTest_EpgInfo_2() {
        Prepare_EpgInfo();
    }

    /*
     * UnitTest_getLtoOffset_1
     */

    @Test
    public void UnitTest_getStartTime_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mStartTime, epgInfo.getStartTime() );
    }

    /*
     * UnitTest_getLtoOffset_1
     */

    @Test
    public void UnitTest_getEndTime_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mEndTime, epgInfo.getEndTime() );
    }

    /*
     * UnitTest_getProgramShortName_1
     */

    @Test
    public void UnitTest_getProgramShortName_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mShortName, epgInfo.getProgramShortName() );
    }

    /*
     * UnitTest_getProgramMediumName_1
     */

    @Test
    public void UnitTest_getProgramMediumName_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mMediumName, epgInfo.getProgramMediumName() );
    }

    /*
     * UnitTest_getProgramLongName_1
     */

    @Test
    public void UnitTest_getProgramLongName_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mLongName, epgInfo.getProgramLongName() );
    }

    /*
     * UnitTest_getProgramDetail_1
     */

    @Test
    public void UnitTest_getProgramDetail_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mDetail, epgInfo.getProgramDetail() );
    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_getGenre_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(mGenre, epgInfo.getGenre() );
    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_describeContents_1() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(0, epgInfo.describeContents() );
    }

    /*
     * UnitTest_equals_139
     */

    @Test
    public void UnitTest_equals_139() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(true, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_140
     */

    @Test
    public void UnitTest_equals_140() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(true, epgInfo.equals(epgInfo) );
    }

    /*
     * UnitTest_equals_141
     */

    @Test
    public void UnitTest_equals_141() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        assertEquals(false, epgInfo.equals(null) );
    }

    /*
     * UnitTest_equals_142
     */

    @Test
    public void UnitTest_equals_142() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();
        RadioManager.EpgCalendar epgCalendar =
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);
        assertEquals(false, epgInfo.equals(epgCalendar) );
    }

    /*
     * UnitTest_equals_143
     */

    @Test
    public void UnitTest_equals_143() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(2, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_144
     */

    @Test
    public void UnitTest_equals_144() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(3, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_145
     */

    @Test
    public void UnitTest_equals_145() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName_";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_146
     */

    @Test
    public void UnitTest_equals_146() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName_";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_147
     */

    @Test
    public void UnitTest_equals_147() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName_";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_148
     */

    @Test
    public void UnitTest_equals_148() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail_";                          // 番組詳細<BR>Program Detail
        long genre = 100;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_equals_149
     */

    @Test
    public void UnitTest_equals_149() {
        RadioManager.EpgInfo epgInfo = Prepare_EpgInfo();

        RadioManager.EpgCalendar startTime =     // 開始時刻<BR>Start Time
                new RadioManager.EpgCalendar(1, 2, 3, 4, 5, 6, 7, 8);

        RadioManager.EpgCalendar endTime =       // 終了時刻<BR>End Time
                new RadioManager.EpgCalendar(2, 3, 4, 5, 6, 7, 8, 9);
        String shortName = "shortName";                       // 簡易番組名<BR>Program Short Name
        String mediumName = "mediumName";                      // 番組名<BR>Program Name
        String longName = "longName";                        // 番組名詳細<BR>Program Long Name
        String detail = "detail";                          // 番組詳細<BR>Program Detail
        long genre = 101;                            // ジャンルコード<BR>Genre Code

        RadioManager.EpgInfo epgInfo_arg = new RadioManager.EpgInfo(startTime, endTime, shortName, mediumName, longName, detail, genre);

        assertEquals(false, epgInfo.equals(epgInfo_arg) );
    }

    /*
     * UnitTest_epgInfo_createFromParcel_1
     */

    @Test
    public void UnitTest_epgInfo_createFromParcel_1() {                 // ジャンルコード<BR>Genre Code

        Parcel parcel = Parcel.obtain();
        RadioManager.EpgInfo epgInfo = RadioManager.EpgInfo.CREATOR.createFromParcel(parcel);

        assertEquals(true, epgInfo instanceof RadioManager.EpgInfo);
    }

    /*
     * UnitTest_epgInfo_createFromParcel_1
     */

    @Test
    public void UnitTest_epgInfo_newArray_1() {

        RadioManager.EpgInfo[] epgInfo = RadioManager.EpgInfo.CREATOR.newArray(5);

        assertEquals(5, epgInfo.length);
    }

    public RadioManager.EpgInfo Prepare_EpgInfo() {

        RadioManager.EpgCalendar startTime = mStartTime;
        RadioManager.EpgCalendar endTime = mEndTime;

        return new RadioManager.EpgInfo(startTime, endTime, mShortName, mMediumName, mLongName, mDetail, mGenre);

    }
}
