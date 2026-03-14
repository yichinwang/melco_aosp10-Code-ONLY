/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static junit.framework.Assert.assertTrue;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;


@RunWith(AndroidJUnit4.class)
public class SoftwareTest_MediaProviderTest {

    private static final String TAG = SoftwareTest_MediaProviderTest.class.getSimpleName();
    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;

    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();

    private CountDownLatch mScanStartCountLatch;
    private CountDownLatch mScanStopCountLatch;
    private int mScanStartCount = 0;
    private int mScanStopCount = 0;

    private static final String ROOT_DIR1 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider1";
    private static final String ROOT_DIR2 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider2";
    private static final String ROOT_DIR3 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider3";
    private static final String ROOT_DIR4 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider4";
    private static final String ROOT_DIR5 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider5";
    private static final String ROOT_DIR6 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider6";
    private static final String ROOT_DIR7 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider7";
    private static final String ROOT_DIR8 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider8";
    private static final String ROOT_DIR9 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider9";
    private static final String ROOT_DIR10 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider10";
    private static final String ROOT_DIR11 = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/MediaProvider11";

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験かどうかのフラグ
    private boolean mIsSwTest = false;

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験の場合は「VolumeID」「マウントパス」「タイムスタンプ」を変更すること
    //VolumeID(PCテスト環境)
    private String mVolumeId01 = "UUID1";
    private String mVolumeId02 = "UUID2";
    private String mVolumeId03 = "UUID3";
    private String mVolumeId04 = "UUID4";
    private String mVolumeId05 = "UUID5";
    private String mVolumeId06 = "UUID6";
    private String mVolumeId07 = "UUID7";
    private String mVolumeId08 = "UUID8";
    private String mVolumeId09 = "UUID9";
    private String mVolumeId10 = "UUID10";
    private String mVolumeId11 = "UUID11";
    private String mVolumeSD = "SDUUID1";
/*
    //VolumeID(実機テスト環境)
    private String mVolumeId01 = "7261-2BAF";
    private String mVolumeId02 = "UUID2";
    private String mVolumeId03 = "UUID3";
    private String mVolumeId04 = "UUID4";
    private String mVolumeId05 = "UUID5";
    private String mVolumeId06 = "UUID6";
    private String mVolumeId07 = "UUID7";
    private String mVolumeId08 = "UUID8";
    private String mVolumeId09 = "UUID9";
    private String mVolumeId10 = "UUID10";
    private String mVolumeId11 = "UUID11";
    private String mVolumeSD = "SDUUID1";
*/

    //マウントパス(PCテスト環境)
    private String mntPathUSB1 = ROOT_DIR1;
    private String mntPathUSB2 = ROOT_DIR2;
    private String mntPathUSB3 = ROOT_DIR3;
    private String mntPathUSB4 = ROOT_DIR4;
    private String mntPathUSB5 = ROOT_DIR5;
    private String mntPathUSB6 = ROOT_DIR6;
    private String mntPathUSB7 = ROOT_DIR7;
    private String mntPathUSB8 = ROOT_DIR8;
    private String mntPathUSB9 = ROOT_DIR9;
    private String mntPathUSB10= ROOT_DIR10;
/*
    //マウントパス(実機テスト環境)
    private String mntPathUSB1 ="/storage/" + mVolumeId01;
    private String mntPathUSB2 ="/storage/" + mVolumeId02;
    private String mntPathUSB3 ="/storage/" + mVolumeId03;
    private String mntPathUSB4 ="/storage/" + mVolumeId04;
    private String mntPathUSB5 ="/storage/" + mVolumeId05;
    private String mntPathUSB6 ="/storage/" + mVolumeId06;
    private String mntPathUSB7 ="/storage/" + mVolumeId07;
    private String mntPathUSB8 ="/storage/" + mVolumeId08;
    private String mntPathUSB9 ="/storage/" + mVolumeId09;
    private String mntPathUSB10="/storage/" + mVolumeId10;
*/

    //タイムスタンプ(PCテスト環境)
    private String dataModified1  = "1970/01/01 00:00:10:00";
    private String dataModified2  = "1970/01/01 00:00:00:00";
    private String dataModified3  = "1970/01/01 00:00:00:00";
    private String dataModified4  = "1970/01/01 00:00:00:00";
    private String dataModified5  = "1970/01/01 00:00:00:00";
    private String dataModified6  = "1970/01/01 00:00:00:00";
    private String dataModified7  = "1970/01/01 00:00:00:00";
    private String dataModified8  = "1970/01/01 00:00:00:00";
    private String dataModified9  = "1970/01/01 00:00:00:00";
    private String dataModified10 = "1970/01/01 00:00:00:00";
    private String dataModified11 = "1970/01/01 00:00:00:00";
/*
    //タイムスタンプ((実機テスト環境)
    private String dataModified1  = "2018/09/10 14:32:55:00";
    private String dataModified2  = "2018/09/10 14:32:56:00";
    private String dataModified3  = "2018/09/10 14:32:56:00";
    private String dataModified4  = "2018/09/10 14:32:56:00";
    private String dataModified5  = "2018/09/10 14:32:56:00";
    private String dataModified6  = "2018/09/10 15:11:19:00";
    private String dataModified7  = "2018/09/10 14:32:56:00";
    private String dataModified8  = "2018/09/10 14:32:56:00";
    private String dataModified9  = "2018/09/10 14:32:56:00";
    private String dataModified10 = "2018/09/10 14:32:56:00";
    private String dataModified11 = "2018/09/10 14:32:56:00";
*/

    private List<MediaProviderTestData> mediaProviderTestDataList = new ArrayList<MediaProviderTestData>(){
        {
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());
        }
    };

    private final List<MediaProviderTestData> mediaProviderTestDataList2 = new ArrayList<MediaProviderTestData>(){
        {
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());
        }
    };

    private final List<MediaProviderTestData> mediaProviderTestDataList10 = new ArrayList<MediaProviderTestData>(){
        {
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB1+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB2+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB3+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB4+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB5+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB6+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB7+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB8+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File001.mp3")                 .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File002.mp3")                 .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File003.mp3")                 .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File004.mp3")                 .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File005.mp3")                 .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/File006.mp3")                 .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/alarms/File007.mp3")          .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/music/File008.mp3")           .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/notifications/File009.mp3")   .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/podcasts/File010.mp3")        .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB9+"/ringtones/File011.mp3")       .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());

            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File001.mp3")                .DataModified(dataModified1) .Size("727690").Title("Title001").MimeType("audio/mpeg").IsDrm("0").Artist("Artist001").AlbumArtist("AlbumArtist001").Album("Album001") .Composer("Composer001").Year("2010").Track("1").Duration("30234") .Compilation("1").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File002.mp3")                .DataModified(dataModified2) .Size("735213").Title("Title002").MimeType("audio/mpeg").IsDrm("0").Artist("Artist002").AlbumArtist("AlbumArtist002").Album("Album002") .Composer("Composer002").Year("2011").Track("2").Duration("30548") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File003.mp3")                .DataModified(dataModified3) .Size("740856").Title("Title003").MimeType("audio/mpeg").IsDrm("0").Artist("Artist003").AlbumArtist("AlbumArtist003").Album("Album003") .Composer("Composer003").Year("2012").Track("3").Duration("30783") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File004.mp3")                .DataModified(dataModified4) .Size("734586").Title("Title004").MimeType("audio/mpeg").IsDrm("0").Artist("Artist004").AlbumArtist("AlbumArtist004").Album("Album004") .Composer("Composer004").Year("2013").Track("4").Duration("30522") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File005.mp3")                .DataModified(dataModified5) .Size("730198").Title("Title005").MimeType("audio/mpeg").IsDrm("0").Artist("Artist005").AlbumArtist("AlbumArtist005").Album("Album005") .Composer("Composer005").Year("2014").Track("5").Duration("30339") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/File006.mp3")                .DataModified(dataModified6) .Size("10585") .Title("File006") .MimeType("audio/mpeg").IsDrm("0").Artist("<unknown>").AlbumArtist("")              .Album("<unknown>").Composer("")         /*.Year("")*/  .Track("") .Duration("1061")  .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/alarms/File007.mp3")         .DataModified(dataModified7) .Size("724555").Title("Title007").MimeType("audio/mpeg").IsDrm("0").Artist("Artist007").AlbumArtist("AlbumArtist007").Album("Album007") .Composer("Composer007").Year("2016").Track("7").Duration("30104") .Compilation("0").IsAlarm("1").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/music/File008.mp3")          .DataModified(dataModified8) .Size("11002") .Title("Title008").MimeType("audio/mpeg").IsDrm("0").Artist("Artist008").AlbumArtist("AlbumArtist008").Album("Album008") .Composer("Composer008").Year("2017").Track("8").Duration("1113")  .Compilation("0").IsAlarm("0").IsMusic("1").IsNotification("0").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/notifications/File009.mp3")  .DataModified(dataModified9) .Size("8280")  .Title("Title009").MimeType("audio/mpeg").IsDrm("0").Artist("Artist009").AlbumArtist("AlbumArtist009").Album("Album009") .Composer("Composer009").Year("2018").Track("9").Duration("774")   .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("1").IsPodcast("0").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/podcasts/File010.mp3")       .DataModified(dataModified10).Size("735213").Title("Title010").MimeType("audio/mpeg").IsDrm("0").Artist("Artist010").AlbumArtist("AlbumArtist010").Album("Album010") .Composer("Composer010").Year("2019").Track("10").Duration("30548").Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("1").IsRingtone("0").build());
            add(new MediaProviderTestData.Builder().Data(mntPathUSB10+"/ringtones/File011.mp3")      .DataModified(dataModified11).Size("14559") .Title("Title011").MimeType("audio/mpeg").IsDrm("0").Artist("Artist011").AlbumArtist("AlbumArtist011").Album("Album011") .Composer("Composer011").Year("2020").Track("11").Duration("1557") .Compilation("0").IsAlarm("0").IsMusic("0").IsNotification("0").IsPodcast("0").IsRingtone("1").build());
        }
    };

    private final List<String> metaDataGenre = new ArrayList<String>(){
        {
            add("Genre001");
            add("Genre002");
            add("Genre003");
            add("Genre004");
            add("Genre005");
            add("");
            add("Genre007");
            add("Genre008");
            add("Genre009");
            add("Genre010");
            add("Genre011");
        }
    };

    /**
     * Intent受信レシーバ.
     */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        /**
         * Intent受信処理.
         *
         * @param context Intent受信コンテキスト
         * @param intent  Intent(ACTION_MEDIA_MOUNTED/ACTION_MEDIA_UNMOUNTED) ※ registerIntentFilterで登録
         */
        @Override
        public void onReceive(final Context context, final Intent intent) {
            if (intent.getAction().equals(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)) {

                boolean isDoScan = intent.getBooleanExtra("DoScan", false);
                boolean isCancelScan = intent.getBooleanExtra("CancelScan", false);

                if (isDoScan) {
                    if (null != mScanStartCountLatch) {
                        mScanStartCountLatch.countDown();
                        mScanStartCount++;
                    }
                }
                if (isCancelScan) {
                    if (null != mScanStopCountLatch) {
                        mScanStopCountLatch.countDown();
                        mScanStopCount++;
                    }
                }
            }
        }
    };

    // 要メンテ @Before
    public void setUp() {
        //MediaProvider情報削除
        ContentResolver resolver = InstrumentationRegistry.getTargetContext().getContentResolver();
        resolver.delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,null,null);
        resolver.delete(MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI,null,null);

        //DB削除
        deleteDatabaseFiles();

        mScanStartCount = 0;
        mScanStopCount = 0;

        ContentManagerImpl contentManager = new ContentManagerImpl();
        StorageDeviceReceiverImpl storageDeviceReceiver = new StorageDeviceReceiverImpl();
        StorageScannerImpl storageScanner = new StorageScannerImpl(contentManager, storageDeviceReceiver);

        MddbModule.setContentManager(contentManager);
        MddbModule.setStorageReceiver(storageDeviceReceiver);
        MddbModule.setStorageScanner(storageScanner);

        try {
            // 初期化
            mReceiver = (StorageDeviceReceiverImpl) MddbModule.getStorageReceiver();
        }catch (ExceptionInInitializerError e) {
            e.getCause().printStackTrace();
        }
        mContentManager = (ContentManagerImpl) MddbModule.getContentManager();

        // PC試験環境でUSBデバイス名取得できるようにする("usb1"固定)
        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
        mReceiver.setStorageManagerWrapper(storageManager);

        if(!mIsSwTest) {
            // USBマウントパスを試験用に書き換える
            StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);

            // インメモリDBに変更する
            ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
            ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, mContext, mLocale);
        }

        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        //Intent受信登録
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        mContext.registerReceiver(mBroadcastReceiver, filter);

    }

    @After
    public void tearDown() {
        TestFileManager.clearUpdateFileList();
    }

    @Test
    public void dummy() {

    }

    class Subscriber {
        private List<CountDownLatch> mMountCounters;
        private List<CountDownLatch> mUnmountCounters;
        private List<CountDownLatch> mInitContentCounter;
        private List<CountDownLatch> mFolderFileScanWait;
        private List<CountDownLatch> mFolderFileContentAvailableWaits;
        private List<CountDownLatch> mFolderFileContentGetWaits;
        private List<CountDownLatch> mFolderFileContentWait;
        private List<CountDownLatch> mMetaDataScanWait;
        private List<CountDownLatch> mMetaDataContentAvailableWait;
        private List<CountDownLatch> mMetaDataContentWait;
        private List<CountDownLatch> mCoverArtScanWait;
        private List<CountDownLatch> mCoverArtContentAvailableWait;
        private List<CountDownLatch> mCoverArtContentWait;
        private List<CountDownLatch> mScanCompleteWaits;

        Subscriber mountWait(CountDownLatch countDownLatch) {
            if (null == mMountCounters) {
                mMountCounters = new ArrayList<>();
            }
            mMountCounters.add(countDownLatch);
            return this;
        }
        Subscriber unmountWait(CountDownLatch countDownLatch) {
            if (null == mUnmountCounters) {
                mUnmountCounters = new ArrayList<>();
            }
            mUnmountCounters.add(countDownLatch);
            return this;
        }
        Subscriber initContentWait(CountDownLatch countDownLatch) {
            if (null == mInitContentCounter) {
                mInitContentCounter = new ArrayList<>();
            }
            mInitContentCounter.add(countDownLatch);
            return this;
        }
        Subscriber folderFileScanWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileScanWait) {
                mFolderFileScanWait = new ArrayList<>();
            }
            mFolderFileScanWait.add(countDownLatch);
            return this;
        }
        Subscriber folderFileContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileContentAvailableWaits) {
                mFolderFileContentAvailableWaits = new ArrayList<>();
            }
            mFolderFileContentAvailableWaits.add(countDownLatch);
            return this;
        }
        Subscriber folderFileContentAvailableWaits(List<CountDownLatch> countDownLatchs) {
            mFolderFileContentAvailableWaits = countDownLatchs;
            return this;
        }
        Subscriber folderFileContentAllWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileContentWait) {
                mFolderFileContentWait = new ArrayList<>();
            }
            mFolderFileContentWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataScanWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataScanWait) {
                mMetaDataScanWait = new ArrayList<>();
            }
            mMetaDataScanWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataContentAvailableWait) {
                mMetaDataContentAvailableWait = new ArrayList<>();
            }
            mMetaDataContentAvailableWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataContentWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataContentWait) {
                mMetaDataContentWait = new ArrayList<>();
            }
            mMetaDataContentWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtScanWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtScanWait) {
                mCoverArtScanWait = new ArrayList<>();
            }
            mCoverArtScanWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtContentAvailableWait) {
                mCoverArtContentAvailableWait = new ArrayList<>();
            }
            mCoverArtContentAvailableWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtContentWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtContentWait) {
                mCoverArtContentWait = new ArrayList<>();
            }
            mCoverArtContentWait.add(countDownLatch);
            return this;
        }
        Subscriber scanCompleteWait(CountDownLatch countDownLatch) {
            if (null == mScanCompleteWaits) {
                mScanCompleteWaits = new ArrayList<>();
            }
            mScanCompleteWaits.add(countDownLatch);
            return this;
        }
        void subscribe() {
            mContentManager.subscribeMountListener(new ContentManager.MountListener() {
                @Override
                public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                    if (null == mMountCounters) {
                        fail("FOLDERFILE mMountCounters is called when can not called");
                    }
                    if (mMountCounters.isEmpty()) {
                        return;
                    }
                    // FolderFileContent取得可能
                    mMountCounters.get(0).countDown();
                    if (0 == mMountCounters.get(0).getCount()) {
                        mMountCounters.remove(0);
                    }
                }

                @Override
                public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
                    if (null == mUnmountCounters) {
                        fail("FOLDERFILE mMountCounters is called when can not called");
                    }
                    if (mUnmountCounters.isEmpty()) {
                        return;
                    }
                    // FolderFileContent取得可能
                    mUnmountCounters.get(0).countDown();
                    if (0 == mUnmountCounters.get(0).getCount()) {
                        mUnmountCounters.remove(0);
                    }
                }
            });
            mContentManager.subscribeScanListener(new ContentManager.ScanListener() {
                @Override
                public void onScanInfoUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo) {
                    switch (scanInfo.getScanStatus()) {
                        case ScanStatus.UNEXECUTE: {
                            break;
                        }
                        case ScanStatus.FOLDEFFILE: {
                            if (null == mFolderFileScanWait) {
                                fail("FOLDERFILE mFolderFileScanWait is called when can not called");
                            }
                            // FolderFileScan開始
                            if (mFolderFileScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mFolderFileScanWait.get(0).countDown();
                            if (0 == mFolderFileScanWait.get(0).getCount()) {
                                mFolderFileScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.METADATA: {
                            if (null == mMetaDataScanWait) {
                                fail("METADATA mMetaDataScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            if (mMetaDataScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mMetaDataScanWait.get(0).countDown();
                            if (0 == mMetaDataScanWait.get(0).getCount()) {
                                mMetaDataScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.COVERART: {
                            if (null == mCoverArtScanWait) {
                                fail("COVERART mCoverArtScanWait is called when can not called");
                            }
                            // CoverArtScan開始
                            if (mCoverArtScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mCoverArtScanWait.get(0).countDown();
                            if (0 == mCoverArtScanWait.get(0).getCount()) {
                                mCoverArtScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.COMPLETE: {
                            // Scan完了
                            if (null == mScanCompleteWaits) {
                                fail("FOLDERFILE mScanCompleteWaits is called when can not called");
                            }
                            if (mScanCompleteWaits.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mScanCompleteWaits.get(0).countDown();
                            if (0 == mScanCompleteWaits.get(0).getCount()) {
                                mScanCompleteWaits.remove(0);
                            }
                            break;
                        }
                        default: {
                            break;
                        }
                    }
                }
            });
            mContentManager.subscribeContentListener(new ContentManager.ContentListener() {
                int folderFileContentAvailableCount = 0;
                @Override
                public void onContentUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ContentInfo contentInfo) {
                    switch (contentInfo.getContentKind()) {
                        case ContentKind.FOLDERFILE: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("FOLDERFILE mInitContentCounter is called when can not called");
                                }
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mFolderFileContentAvailableWaits) {
                                    fail("FOLDERFILE mFolderFileContentAvailableWait is called when can not called");
                                }
                                if (mFolderFileContentAvailableWaits.isEmpty()) {
                                    return;
                                }
                                // FolderFileContent取得可能
                                mFolderFileContentAvailableWaits.get(0).countDown();
                                if (0 == mFolderFileContentAvailableWaits.get(0).getCount()) {
                                    mFolderFileContentAvailableWaits.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mFolderFileContentWait) {
                                    fail("FOLDERFILE mFolderFileContentWait is called when can not called");
                                }
                                // FolderFileScanがコンテンツ有りで完了
                                if (mFolderFileContentWait.isEmpty()) {
                                    return;
                                }
                                mFolderFileContentWait.get(0).countDown();
                                if (0 == mFolderFileContentWait.get(0).getCount()) {
                                    mFolderFileContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        case ContentKind.METADATA: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("METADATA mInitContentCounter is called when can not called");
                                }
                                // MetaDataScan未実施
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentAvailableWait) {
                                    fail("METADATA mMetaDataContentAvailableWait is called when can not called");
                                }
                                // MetaDataContent取得可能
                                if (mMetaDataContentAvailableWait.isEmpty()) {
                                    return;
                                }
                                mMetaDataContentAvailableWait.get(0).countDown();
                                if (0 == mMetaDataContentAvailableWait.get(0).getCount()) {
                                    mMetaDataContentAvailableWait.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentWait) {
                                    fail("METADATA mMetaDataContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                if (mMetaDataContentWait.isEmpty()) {
                                    return;
                                }
                                mMetaDataContentWait.get(0).countDown();
                                if (0 == mMetaDataContentWait.get(0).getCount()) {
                                    mMetaDataContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        case ContentKind.COVERART: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("COVERART mInitContentCounter is called when can not called");
                                }
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentAvailableWait) {
                                    fail("COVERART mCoverArtContentAvailableWait is called when can not called");
                                }
                                // CoverArtContent取得可能
                                if (mCoverArtContentAvailableWait.isEmpty()) {
                                    return;
                                }
                                mCoverArtContentAvailableWait.get(0).countDown();
                                if (0 == mCoverArtContentAvailableWait.get(0).getCount()) {
                                    mCoverArtContentAvailableWait.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentWait) {
                                    fail("COVERART mCoverArtContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                if (mCoverArtContentWait.isEmpty()) {
                                    return;
                                }
                                mCoverArtContentWait.get(0).countDown();
                                if (0 == mCoverArtContentWait.get(0).getCount()) {
                                    mCoverArtContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        default: {
                            break;
                        }
                    }
                }
            });
        }
    }

    private void mountUsb(String mountPath, String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath, uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }

    private void unmountUsb(String mountPath, String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath, uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }

    private void mountSdCard(String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, "/SdCard", uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }

    private void unmountSdCard(String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, "/SdCard", uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }

    /**
     * MediaScanner/MediaProvider試験1.
     * ・USB未挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_0() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(1);

        //5秒間放置
        scanCompleteWait.await(5000, TimeUnit.MILLISECONDS);

        assertThat(mScanStartCount, is(0));
        assertThat(mScanStopCount, is(0));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());
        assertThat(ret.size(), is(0));

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        assertThat(genreList.size(), is(0));

    }

    /**
     * MediaScanner/MediaProvider試験2.
     * ・USB1本挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_1() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(1);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //スキャン完了待機2
        scanCompleteWait.await();

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(1));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);
        assertThat(genreList.size(), is(metaDataGenre.size()));
        assertThat(metaDataGenre, is(equalTo(genreList)));

    }

    /**
     * MediaScanner/MediaProvider試験3.
     * ・USB2本挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_2() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);
        loadTestFile("MediaProvider", ROOT_DIR2);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(2);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(2);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);
        mountUsb(ROOT_DIR2, mVolumeId02);

        //スキャン完了待機
        scanCompleteWait.await();

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(2));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList2;

        assertThat(ret.size(), is(expectedList.size()));

        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));

    }

    /**
     * MediaScanner/MediaProvider試験3.
     * ・USB2本挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_2_Fail() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);
        loadTestFile("MediaProvider", ROOT_DIR2);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)

            .scanCompleteWait(scanCompleteWait2)

            .subscribe();

        //MediaProvivder登録時にデバッガにて強制的にエラー
        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(2);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //スキャン完了待機
        scanCompleteWait.await();

        //mScanStartCountLatch.await();


        mountUsb(ROOT_DIR2, mVolumeId02);

        scanCompleteWait2.await();

        mScanStartCountLatch.await();



    }


    /**
     * MediaScanner/MediaProvider試験4.
     * ・USB10本挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_10() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);
        loadTestFile("MediaProvider", ROOT_DIR2);
        loadTestFile("MediaProvider", ROOT_DIR3);
        loadTestFile("MediaProvider", ROOT_DIR4);
        loadTestFile("MediaProvider", ROOT_DIR5);
        loadTestFile("MediaProvider", ROOT_DIR6);
        loadTestFile("MediaProvider", ROOT_DIR7);
        loadTestFile("MediaProvider", ROOT_DIR8);
        loadTestFile("MediaProvider", ROOT_DIR9);
        loadTestFile("MediaProvider", ROOT_DIR10);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(10);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(10);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);
        mountUsb(ROOT_DIR2, mVolumeId02);
        mountUsb(ROOT_DIR3, mVolumeId03);
        mountUsb(ROOT_DIR4, mVolumeId04);
        mountUsb(ROOT_DIR5, mVolumeId05);
        mountUsb(ROOT_DIR6, mVolumeId06);
        mountUsb(ROOT_DIR7, mVolumeId07);
        mountUsb(ROOT_DIR8, mVolumeId08);
        mountUsb(ROOT_DIR9, mVolumeId09);
        mountUsb(ROOT_DIR10, mVolumeId10);

        //スキャン完了待機
        scanCompleteWait.await();

        //mScanStopCountLatch.await();


        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(10));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList10;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));

    }

    /**
     * MediaScanner/MediaProvider試験5.
     * ・USB11本挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_11() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(10);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(10);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);
        mountUsb(ROOT_DIR2, mVolumeId02);
        mountUsb(ROOT_DIR3, mVolumeId03);
        mountUsb(ROOT_DIR4, mVolumeId04);
        mountUsb(ROOT_DIR5, mVolumeId05);
        mountUsb(ROOT_DIR6, mVolumeId06);
        mountUsb(ROOT_DIR7, mVolumeId07);
        mountUsb(ROOT_DIR8, mVolumeId08);
        mountUsb(ROOT_DIR9, mVolumeId09);
        mountUsb(ROOT_DIR10, mVolumeId10);
        mountUsb(ROOT_DIR11, mVolumeId11);

        //スキャン完了待機
        scanCompleteWait.await();

        //mScanStopCountLatch.await();


        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(10));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList10;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));


    }

    /**
     * MediaScanner/MediaProvider試験6.
     * ・SD挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_SD_Insert_1() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(2);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(0);

        //SDをマウント
        mountSdCard(mVolumeSD);

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(0));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        assertThat(ret.size(), is(0));
        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        assertThat(genreList.size(), is(0));

    }


    /**
     * MediaScanner/MediaProvider試験7.
     * ・USB挿入後のSD挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTestSD_Insert_after_USB() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(1);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //SDをマウント
        mountSdCard(mVolumeSD);

        //スキャン完了待機
        scanCompleteWait.await();

        //mScanStopCountLatch.await();

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(1));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));

    }


    /**
     * MediaScanner/MediaProvider試験8.
     * ・SD挿入後のUSB挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTestSD_Insert_before_USB() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(1);

        //SDをマウント
        mountSdCard(mVolumeSD);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //スキャン完了待機
        scanCompleteWait.await();

        //mScanStopCountLatch.await();

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(1));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }
        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));

    }


    /**
     * MediaScanner/MediaProvider試験9.
     * ・MediaProvier登録中の挿入
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_Register() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);
        loadTestFile("MediaProvider", ROOT_DIR2);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)

            .scanCompleteWait(scanCompleteWait2)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(2);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //スキャン完了待機
        scanCompleteWait.await();

        //Scan完了直後にUSB挿入を行うことでMediaProvider登録のタイミングでキャンセル発生させる
        //USB2をマウント
        mountUsb(ROOT_DIR2, mVolumeId02);

        //スキャン完了待機
        scanCompleteWait2.await();

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(2));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());

        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList2;

        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        Collections.sort(genreList);
        Collections.sort(metaDataGenre);

        assertThat(metaDataGenre, is(equalTo(genreList)));

    }


    /**
     * MediaScanner/MediaProvider試験10.
     * ・MediaProvier登録中の抜去
     *
     * @throws Exception
     */
    // @Test
    public void mediaScannerTest_USB_Insert_Unmount() throws Exception {
        //更新時間を変更するファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File001.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        TestFileManager.setUpdateTime(10000);

        //テストデータをコピー
        loadTestFile("MediaProvider", ROOT_DIR1);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .coverArtScanWait(coverArtScanWait)
            .coverArtContentAvailableWait(coverArtContentAvailableWait)
            .coverArtContentWait(coverArtContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mScanStartCountLatch = new CountDownLatch(1);
        mScanStopCountLatch = new CountDownLatch(1);

        CountDownLatch sleepWait = new CountDownLatch(1);

        //USB1をマウント
        mountUsb(ROOT_DIR1, mVolumeId01);

        //スキャン完了待機
        scanCompleteWait.await();

        loadTestFile("", ROOT_DIR1);    //テスト環境では抜去してもデータは残っているので物理的に削除しておく
        sleepWait.await(1000,TimeUnit.MILLISECONDS);

        //USB1をアンマウント
        unmountUsb(ROOT_DIR1, mVolumeId01);

        mScanStartCountLatch.await();

        assertThat(mScanStartCount, is(1));
        assertThat(mScanStopCount, is(1));

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());
        assertThat(ret.size(), is(0));

        List<String> genreList = readMediaProviderGenreData(InstrumentationRegistry.getTargetContext());
        assertThat(genreList.size(), is(0));

    }

    private List<MediaProviderTestData> readMediaProviderTestData(Context context) {

        List<MediaProviderTestData> returnData = new ArrayList<>();

        try {
            ContentResolver resolver = context.getContentResolver();

            // Music
            Cursor cursor = resolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    null,
                    null,
                    null,
                    null
            );

            //項目名の一覧を出力
            if(cursor.getCount() == 0) {
                return returnData;
            }

            while (cursor.moveToNext()) {
                Date dataModified = new Date(Long.parseLong(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED))));
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss:SS");
                String strDataModified = fmt.format(dataModified);

                MediaProviderTestData data = new MediaProviderTestData.Builder()
                        .Data(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.DATA)))
                        //.DataModified(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)))
                        .DataModified(strDataModified)
                        //.Size(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.SIZE)))
                        .Title(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.TITLE)))
                        .MimeType(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)))
                        //.IsDrm(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.IS_DRM)))
                        .IsDrm(cursor.getString(cursor.getColumnIndex("is_drm")))
                        .Artist(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)))
                        //.AlbumArtist(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)))
                        .AlbumArtist(cursor.getString(cursor.getColumnIndex("album_artist")))
                        .Album(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)))
                        .Composer(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.COMPOSER)))
                        //.Genre(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)))
                        //.Genre(cursor.getString(cursor.getColumnIndex("genre")))
                        .Year(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)))
                        .Track(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)))
                        .Duration(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)))
                        //.Compilation(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.COMPILATION)))
                        //.Compilation(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.)))
                        //.Compilation(cursor.getString(cursor.getColumnIndex("compilation")))
                        .IsAlarm(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.IS_ALARM)))
                        .IsMusic(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.IS_MUSIC)))
                        .IsNotification(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.IS_NOTIFICATION)))
                        .IsPodcast(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.IS_PODCAST)))
                        .IsRingtone(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.IS_RINGTONE)))
                        .build();

                returnData.add(data);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return returnData;
    }

    private List<String> readMediaProviderGenreData(Context context) {

        List<String> returnData = new ArrayList<>();

        try {
            ContentResolver resolver = context.getContentResolver();

            Cursor cursor = resolver.query(
                MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI,
                null,
                null,
                null,
                null
            );

            //項目名の一覧を出力
            if(cursor.getCount() == 0) {
                return returnData;
            }

            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Genres.NAME));
                returnData.add(name);
            }
        } catch (ClassCastException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return returnData;
    }



    static class MediaProviderTestData {
        String mData;
        String mDataModified;
        String mSize;
        String mTitle;
        String mMimeType;
        String mIsDrm;
        String mArtist;
        String mAlbumArtist;
        String mAlbum;
        String mComposer;
        String mGenre;
        String mYear;
        String mTrack;
        String mDuration;
        String mCompilation;
        String mIsAlarm;
        String mIsMusic;
        String mIsNotification;
        String mIsPodcast;
        String mIsRingtone;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MediaProviderTestData)) return false;
            MediaProviderTestData f = (MediaProviderTestData) o;
            return  Objects.equals(mData, f.mData) &&
                Objects.equals(mDataModified, f.mDataModified) &&
                Objects.equals(mSize, f.mSize) &&
                Objects.equals(mTitle, f.mTitle) &&
                Objects.equals(mMimeType, f.mMimeType) &&
                Objects.equals(mIsDrm, f.mIsDrm) &&
                Objects.equals(mArtist, f.mArtist) &&
                Objects.equals(mAlbumArtist, f.mAlbumArtist) &&
                Objects.equals(mAlbum, f.mAlbum) &&
                Objects.equals(mComposer, f.mComposer) &&
                Objects.equals(mGenre, f.mGenre) &&
                Objects.equals(mYear, f.mYear) &&
                Objects.equals(mTrack, f.mTrack) &&
                Objects.equals(mDuration, f.mDuration) &&
                Objects.equals(mCompilation, f.mCompilation) &&
                Objects.equals(mIsAlarm, f.mIsAlarm) &&
                Objects.equals(mIsMusic, f.mIsMusic) &&
                Objects.equals(mIsNotification, f.mIsNotification) &&
                Objects.equals(mIsPodcast, f.mIsPodcast) &&
                Objects.equals(mIsRingtone, f.mIsRingtone)
                ;
        }



        public static class Builder {
            private String mData;
            private String mDataModified;
            private String mSize;
            private String mTitle;
            private String mMimeType;
            private String mIsDrm;
            private String mArtist;
            private String mAlbumArtist;
            private String mAlbum;
            private String mComposer;
            private String mGenre;
            private String mYear;
            private String mTrack;
            private String mDuration;
            private String mCompilation;
            private String mIsAlarm;
            private String mIsMusic;
            private String mIsNotification;
            private String mIsPodcast;
            private String mIsRingtone;


            public MediaProviderTestData.Builder Data(String data) {
                this.mData = data;
                return this;
            }

            public MediaProviderTestData.Builder DataModified(String dataModified) {
                this.mDataModified = dataModified;
                return this;
            }

            public MediaProviderTestData.Builder Size(String size) {
                this.mSize = size;
                return this;
            }

            public MediaProviderTestData.Builder Title(String title) {
                this.mTitle = title;
                return this;
            }

            public MediaProviderTestData.Builder MimeType(String mimeType) {
                this.mMimeType = mimeType;
                return this;
            }

            public MediaProviderTestData.Builder IsDrm(String isDrm) {
                this.mIsDrm = isDrm;
                return this;
            }

            public MediaProviderTestData.Builder Artist(String artist) {
                this.mArtist = artist;
                return this;
            }

            public MediaProviderTestData.Builder AlbumArtist(String albumArtist) {
                this.mAlbumArtist = albumArtist;
                return this;
            }

            public MediaProviderTestData.Builder Album(String album) {
                this.mAlbum = album;
                return this;
            }

            public MediaProviderTestData.Builder Composer(String composer) {
                this.mComposer = composer;
                return this;
            }

            public MediaProviderTestData.Builder Genre(String genre) {
                this.mGenre = genre;
                return this;
            }

            public MediaProviderTestData.Builder Year(String year) {
                this.mYear = year;
                return this;
            }

            public MediaProviderTestData.Builder Track(String track) {
                this.mTrack = track;
                return this;
            }

            public MediaProviderTestData.Builder Duration(String duration) {
                this.mDuration = duration;
                return this;
            }

            public MediaProviderTestData.Builder Compilation(String compilation) {
                //MediaProviderから取得不可
                //this.mCompilation = compilation;
                return this;
            }

            public MediaProviderTestData.Builder IsAlarm(String isAlarm) {
                this.mIsAlarm = isAlarm;
                return this;
            }

            public MediaProviderTestData.Builder IsMusic(String isMusic) {
                this.mIsMusic = isMusic;
                return this;
            }

            public MediaProviderTestData.Builder IsNotification(String isNotification) {
                this.mIsNotification = isNotification;
                return this;
            }

            public MediaProviderTestData.Builder IsPodcast(String isPodcast) {
                this.mIsPodcast = isPodcast;
                return this;
            }

            public MediaProviderTestData.Builder IsRingtone(String isRingtone) {
                this.mIsRingtone = isRingtone;
                return this;
            }

            public MediaProviderTestData build() {
                return new MediaProviderTestData(this);
            }
        }

        public MediaProviderTestData(MediaProviderTestData.Builder builder) {
            this.mData = builder.mData;
            this.mDataModified = builder.mDataModified;
            this.mSize = builder.mSize;
            this.mTitle = builder.mTitle;
            this.mMimeType = builder.mMimeType;
            this.mIsDrm = builder.mIsDrm;
            this.mArtist = builder.mArtist;
            this.mAlbumArtist = builder.mAlbumArtist;
            this.mAlbum = builder.mAlbum;
            this.mComposer = builder.mComposer;
            this.mGenre = builder.mGenre;
            this.mYear = builder.mYear;
            this.mTrack = builder.mTrack;
            this.mDuration = builder.mDuration;
            this.mCompilation = builder.mCompilation;
            this.mIsAlarm = builder.mIsAlarm;
            this.mIsMusic = builder.mIsMusic;
            this.mIsNotification = builder.mIsNotification;
            this.mIsPodcast = builder.mIsPodcast;
            this.mIsRingtone = builder.mIsRingtone;
        }


        String getData(){return mData;}
        String getDataModified(){return mDataModified;}
        String getSize(){return mSize;}
        String getTitle(){return mTitle;}
        String getMimeType(){return mMimeType;}
        String getIsDrm(){return mIsDrm;}
        String getArtist(){return mArtist;}
        String getAlbumArtist(){return mAlbumArtist;}
        String getAlbum(){return mAlbum;}
        String getComposer(){return mComposer;}
        String getGenre(){return mGenre;}
        String getYear(){return mYear;}
        String getTrack(){return mTrack;}
        String getDuration(){return mDuration;}
        String getCompilation(){return mCompilation;}
        String getIsAlarm(){return mIsAlarm;}
        String getIsMusic(){return mIsMusic;}
        String getIsNotification(){return mIsNotification;}
        String getIsPodcast(){return mIsPodcast;}
        String getIsRingtone(){return mIsRingtone;}
    }

    public class MediaProviderTestDataComparator implements Comparator<MediaProviderTestData> {
        public int compare(MediaProviderTestData a, MediaProviderTestData b) {
            //ファイルパスで並び替え
            String no1 = a.getData();
            String no2 = b.getData();
            return no1.compareTo(no2);
        }
    }

    private void deleteDatabaseFiles() {
        Path path = Paths.get(InstrumentationRegistry.getTargetContext().getDataDir().getPath(),"databases");
        String[] children = path.toFile().list();
        for (String child : children) {
            Path filePath = Paths.get(path.toString(), child);
            try {
                Files.delete(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    private void loadTestFile(String assetPath, String to) {
        if(!mIsSwTest) {
            TestFileManager.loadTestFile(assetPath, to);
        }
    }
}
