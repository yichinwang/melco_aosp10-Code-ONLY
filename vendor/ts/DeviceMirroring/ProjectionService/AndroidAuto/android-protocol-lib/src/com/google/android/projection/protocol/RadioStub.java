package com.google.android.projection.protocol;

import android.os.Handler;
import android.util.Log;
import android.util.SparseArray;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Stub class for {@link Radio}. */
public class RadioStub extends Radio {
  private static final String TAG = "RadioStub";
  // Must match MessageStatus in protos.proto
  private static final int STATUS_SUCCESS = 0;
  private static final int STATUS_INVALID_INPUT = -20;

  private final Handler mHandler;
  private ScanRunnable mScanRunnable;
  private RadioEndpoint mRadioEndpoint;
  private List<RadioProperties> mRadioProperties;
  private RadioState mRadioState;
  private SparseArray<RadioStationInfo> mCurrentStation; // key = radioId
  private final Random mRandom = new Random();
  private final SparseArray<List<RadioStationInfo>> mProgramLists =
      new SparseArray<>(); // key = radioId
  private final Object mRadioStateLock = new Object();

  private class ProgramListUpdateRunnable implements Runnable {

    @Override
    public void run() {
      // Just update meta data for existing stations.
      synchronized (mProgramLists) {
        for (int i = 0; i < mProgramLists.size(); i++) {
          int key = mProgramLists.keyAt(i);
          for (RadioStationInfo station : mProgramLists.get(key)) {
            station.metaData = generateMetaData();
          }
        }
      }
      synchronized (mRadioStateLock) {
        mRadioEndpoint.sendRadioStationInfoNotification(
            mRadioState.activeRadioId, mRadioState.stationInfo);
      }
      mHandler.postDelayed(this, 20000);
    }
  }

  private class ScanRunnable implements Runnable {
    private boolean mUp;
    private int mRadioId;

    public ScanRunnable(int radioId, boolean up) {
      mRadioId = radioId;
      mUp = up;
    }

    @Override
    public void run() {
      RadioStationInfo station = findNextStation(mRadioId, mUp, false);
      if (station != null) {
        synchronized (mRadioStateLock) {
          mRadioState.activeRadioId = mRadioId;
          mRadioState.stationInfo = station;
          mRadioEndpoint.sendRadioStationInfoNotification(mRadioId, mRadioState.stationInfo);
        }
      }
      mHandler.postDelayed(this, 2000L);
    }
  }
  ;

  private class StationPresetsRunnable implements Runnable {
    @Override
    public void run() {
      if (mRadioState.stationPresetLists != null) {
        mRadioEndpoint.sendStationPresetsResponse(mRadioState.stationPresetLists);
      }
      mHandler.postDelayed(this, 10000L);
    }
  }

  public RadioStub() {
    List<StationPresetList> presetLists = new ArrayList<>();
    presetLists.add(
        new StationPresetList(
            "FM1",
            new ArrayList<Integer>(Arrays.asList(Radio.FM_RADIO_TYPE)),
            new ArrayList<>(
                Arrays.asList(
                    new StationPreset(Radio.FM_RADIO_TYPE, 89400000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 90100000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 94200000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 96800000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 98700000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 99900000, 0)))));
    presetLists.add(
        new StationPresetList(
            "FM2",
            new ArrayList<Integer>(Arrays.asList(Radio.FM_RADIO_TYPE)),
            new ArrayList<>(
                Arrays.asList(
                    new StationPreset(Radio.FM_RADIO_TYPE, 89400000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 93100000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 104200000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 93800000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 98700000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 89200000, 0)))));
    presetLists.add(
        new StationPresetList(
            "FM3",
            new ArrayList<Integer>(Arrays.asList(Radio.FM_RADIO_TYPE)),
            new ArrayList<>(
                Arrays.asList(
                    new StationPreset(Radio.FM_RADIO_TYPE, 105400000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 90100000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 90200000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 93800000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 90700000, 0),
                    new StationPreset(Radio.FM_RADIO_TYPE, 101900000, 0)))));
    presetLists.add(
        new StationPresetList(
            "AM1",
            new ArrayList<Integer>(Arrays.asList(Radio.AM_RADIO_TYPE)),
            new ArrayList<>(
                Arrays.asList(
                    new StationPreset(Radio.AM_RADIO_TYPE, 6800000, 0),
                    new StationPreset(Radio.AM_RADIO_TYPE, 7900000, 0),
                    new StationPreset(Radio.AM_RADIO_TYPE, 8100000, 0),
                    new StationPreset(Radio.AM_RADIO_TYPE, 9800000, 0),
                    new StationPreset(Radio.AM_RADIO_TYPE, 10800000, 0),
                    new StationPreset(Radio.AM_RADIO_TYPE, 1120000, 0)))));

    mRadioState =
        new Radio.RadioState(
            true, // source enabled
            false, // not muted
            2, // fm radio active
            new Radio.RadioStationInfo(
                Radio.FM_RADIO_TYPE,
                95700000, // channel
                0, // sub channel
                generateMetaData()),
            new ArrayList<Radio.RadioStationInfo>(),
            presetLists);

    mRadioProperties =
        Arrays.asList(
            new Radio.RadioProperties(
                1, // id
                Radio.AM_RADIO_TYPE, // am radio
                Arrays.asList(new Radio.Range(580000, 1100000)),
                Arrays.asList(new Integer(10000)),
                10000, // channel spacing
                true, // background tuner
                1, // ITU 1
                0, // RBDS
                false, // af switch
                false, // ta
                0, // TMC
                false, // audio loopback
                false, // mute capability
                0 // no station presets access
                ),
            new Radio.RadioProperties(
                2, // id
                Radio.FM_RADIO_TYPE, // fm radio
                Arrays.asList(new Radio.Range(88000000, 108000000)),
                Arrays.asList(new Integer(100000), new Integer(200000)),
                100000, // channel spacing
                true, // background tuner
                1, // ITU 1
                2, // RBDS
                true, // af switch
                true, // ta
                1, // TMC
                false, // audio loopback
                false, // mute capability
                0 // no station presets access
                ));

    mCurrentStation = new SparseArray<>();
    for (RadioProperties rp : mRadioProperties) {
      mProgramLists.put(rp.radioId, generateProgramList(rp.radioId));
      if (rp.radioId == mRadioState.activeRadioId) {
        mCurrentStation.put(
            rp.radioId,
            new RadioStationInfo(
                rp.type,
                mRadioState.stationInfo.channel,
                mRadioState.stationInfo.subChannel,
                mRadioState.stationInfo.metaData));
      } else {
        mCurrentStation.put(
            rp.radioId,
            new RadioStationInfo(rp.type, rp.channelRange.get(0).min, 0, generateMetaData()));
      }
    }

    mHandler = new Handler();
    mHandler.postDelayed(new ProgramListUpdateRunnable(), 20000);
    mHandler.postDelayed(new StationPresetsRunnable(), 10000);
  }

  @Override
  public void setRadioEndpoint(RadioEndpoint endpoint) {
    mRadioEndpoint = endpoint;
  }

  @Override
  public int step(int radioId, boolean up, boolean skipSubChannel) {
    Log.d(TAG, "onStepChannelRequest");
    mHandler.removeCallbacks(mScanRunnable);
    RadioProperties rp = getRadioProperties(radioId);
    if (rp == null) {
      Log.w(TAG, "Invalid radioId");
      mRadioEndpoint.sendStepResponse(STATUS_INVALID_INPUT, radioId);
      return STATUS_INVALID_INPUT;
    }
    RadioStationInfo stationInfo =
        new RadioStationInfo(
            mCurrentStation.get(radioId).radioType,
            mCurrentStation.get(radioId).channel,
            mCurrentStation.get(radioId).subChannel);
    int ret = mRadioEndpoint.sendStepResponse(0, radioId);
    if (ret != 0) {
      Log.w(TAG, "sendStepResponse() returned error");
      return ret;
    }

    // TODO: handle skipsubchannel
    if (up) {
      stationInfo.channel += rp.channelSpacing;
    } else {
      stationInfo.channel -= rp.channelSpacing;
    }
    stationInfo.channel = clipChannelToRange(stationInfo.channel, rp.channelRange, up);
    stationInfo.subChannel = 0;
    stationInfo.metaData =
        getMetaDataForStation(
            radioId, stationInfo.radioType, stationInfo.channel, stationInfo.subChannel);
    mCurrentStation.put(radioId, stationInfo);
    synchronized (mRadioStateLock) {
      mRadioState.activeRadioId = radioId;
      mRadioState.stationInfo = stationInfo;
    }
    return mRadioEndpoint.sendRadioStationInfoNotification(radioId, stationInfo);
  }

  @Override
  public int tune(int radioId, int channel, int subChannel) {
    int ret;
    Log.d(TAG, "onTuneToStationRequest");
    mHandler.removeCallbacks(mScanRunnable);
    RadioProperties rp = getRadioProperties(radioId);
    if (rp == null || !validStation(rp, channel, subChannel)) {
      Log.w(TAG, "Invalid radio_id/station");
      mRadioEndpoint.sendTuneResponse(STATUS_INVALID_INPUT, radioId);
      return STATUS_INVALID_INPUT;
    }
    ret = mRadioEndpoint.sendTuneResponse(0, radioId);
    if (ret != 0) {
      Log.w(TAG, "sendTuneResponse() returned error");
      return ret;
    }
    RadioStationInfo stationInfo =
        new RadioStationInfo(
            rp.type,
            channel,
            subChannel,
            getMetaDataForStation(radioId, rp.type, channel, subChannel));
    mCurrentStation.put(radioId, stationInfo);
    synchronized (mRadioStateLock) {
      mRadioState.stationInfo = stationInfo;
      mRadioState.activeRadioId = radioId;
    }
    return mRadioEndpoint.sendRadioStationInfoNotification(radioId, stationInfo);
  }

  @Override
  public int scan(int radioId, boolean start, boolean up, boolean skipSubChannel) {
    Log.d(TAG, "onScanStationsRequest");
    mHandler.removeCallbacks(mScanRunnable);
    RadioProperties rp = getRadioProperties(radioId);
    RadioStationInfo stationInfo = mCurrentStation.get(radioId);
    if (rp == null || stationInfo == null) {
      Log.w(TAG, "Invalid radioId");
      mRadioEndpoint.sendScanResponse(STATUS_INVALID_INPUT, radioId, start);
      return STATUS_INVALID_INPUT;
    }
    int ret = mRadioEndpoint.sendScanResponse(0, radioId, start);
    if (ret != 0) {
      Log.w(TAG, "nativeSendScanStationsResponse() returned error");
      return ret;
    }
    mRadioState.activeRadioId = radioId;
    if (start) {
      mScanRunnable = new ScanRunnable(radioId, up);
      mHandler.post(mScanRunnable);
    }
    return STATUS_SUCCESS;
  }

  @Override
  public int seek(int radioId, boolean up, boolean skipSubChannel) {
    Log.d(TAG, "onSeekStationRequest up=" + up);

    mHandler.removeCallbacks(mScanRunnable);

    RadioProperties rp = getRadioProperties(radioId);
    RadioStationInfo stationInfo = findNextStation(radioId, up, skipSubChannel);

    if (rp == null || stationInfo == null) {
      Log.w(TAG, "Invalid radioId");
      mRadioEndpoint.sendSeekResponse(STATUS_INVALID_INPUT, radioId);
      return STATUS_INVALID_INPUT;
    }

    int ret = mRadioEndpoint.sendSeekResponse(0, radioId);
    if (ret != 0) {
      Log.w(TAG, "nativeSendSeekStationResponse() returned error");
      return ret;
    }

    synchronized (mRadioStateLock) {
      mRadioState.activeRadioId = radioId;
      mRadioState.stationInfo = stationInfo;
    }
    return mRadioEndpoint.sendRadioStationInfoNotification(radioId, stationInfo);
  }

  @Override
  public int cancel(int radioId) {
    mHandler.removeCallbacks(mScanRunnable);
    return mRadioEndpoint.sendCancelResponse(STATUS_SUCCESS, radioId);
  }

  @Override
  public int mute(int radioId, boolean mute) {
    return mRadioEndpoint.sendMuteResponse(STATUS_SUCCESS, radioId, mute);
  }

  @Override
  public int enableRadioSource() {
    // TODO: kick off station info update
    return mRadioEndpoint.sendRadioSourceResponse(STATUS_SUCCESS, true);
  }

  @Override
  public int selectRadio(int radioId) {
    RadioStationInfo stationInfo = mCurrentStation.get(radioId);
    if (stationInfo == null) {
      Log.w(TAG, "Invalid radioId");
      return STATUS_INVALID_INPUT;
    }
    synchronized (mRadioStateLock) {
      mRadioState.activeRadioId = radioId;
      mRadioState.stationInfo = stationInfo;
    }
    return mRadioEndpoint.sendActiveRadioResponse(STATUS_SUCCESS, radioId, stationInfo);
  }

  @Override
  public int getProgramList(int radioId) {
    if (mProgramLists.indexOfKey(radioId) < 0) {
      return mRadioEndpoint.sendProgramListResponse(
          STATUS_INVALID_INPUT, radioId, true, new ArrayList<RadioStationInfo>());
    }
    List<RadioStationInfo> programList = mProgramLists.get(radioId);
    return mRadioEndpoint.sendProgramListResponse(STATUS_SUCCESS, radioId, true, programList);
  }

  @Override
  public int getTrafficUpdate(int radioId) {
    return mRadioEndpoint.sendTrafficUpdateResponse(
        STATUS_SUCCESS,
        radioId,
        new ArrayList<>(
            Arrays.asList(
                new TrafficIncident(777, 1000, 37.420822, -122.083715),
                new TrafficIncident(778, 500, 37.423736, -122.090002))));
  }

  @Override
  public int configureChannelSpacing(int radioId, int channelSpacing) {
    RadioProperties rp = getRadioProperties(radioId);
    if (rp == null) {
      Log.w(TAG, "Invalid radioId");
      return mRadioEndpoint.sendChannelSpacingResponse(
          STATUS_INVALID_INPUT, radioId, channelSpacing);
    }
    rp.channelSpacing = channelSpacing;
    return mRadioEndpoint.sendChannelSpacingResponse(STATUS_SUCCESS, radioId, channelSpacing);
  }

  @Override
  public RadioState getCurrentRadioState() {
    return mRadioState;
  }

  @Override
  public List<RadioProperties> getRadioProperties() {
    return mRadioProperties;
  }

  @Nullable
  private RadioProperties getRadioProperties(RadioStub this, int radioId) {
    for (RadioProperties rp : mRadioProperties) {
      if (rp.radioId == radioId) {
        return rp;
      }
    }
    return null;
  }

  private RadioStationInfo.MetaData generateMetaData(RadioStub this) {
    return new RadioStationInfo.MetaData.Builder()
        .setAudioChannels(2)
        .setSignalQuality(100)
        .setRdsData(
            new RadioStationInfo.RdsData.Builder()
                .setRadioText(
                    mRadioTextTable[
                        (int) Math.abs(mRandom.nextDouble() * (mRadioTextTable.length - 1))])
                .build())
        .build();
  }

  private List<RadioStationInfo> generateProgramList(
      RadioStub this, int radioId) {
    List<RadioStationInfo> programList = new ArrayList<>();
    RadioProperties rp = getRadioProperties(radioId);
    if (rp != null) {
      int start = rp.channelRange.get(0).min;
      int end = rp.channelRange.get(rp.channelRange.size() - 1).max;
      int channel = start;
      int subChannel = 0;
      while (channel < end) {
        channel = clipChannelToRange(channel, rp.channelRange, true);
        programList.add(new RadioStationInfo(rp.type, channel, subChannel, generateMetaData()));
        channel += rp.channelSpacing * (1 + (int) Math.abs(20 * mRandom.nextGaussian()));
      }
    }
    return programList;
  }

  @Nullable
  private RadioStationInfo findNextStation(int radioId, boolean up, boolean skipSubChannel) {
    RadioStationInfo stationInfo = mCurrentStation.get(radioId);
    RadioProperties rp = getRadioProperties(radioId);
    if (stationInfo == null || rp == null) {
      return null;
    }

    int currChannel = stationInfo.channel;
    List<RadioStationInfo> programList = mProgramLists.get(radioId);
    if (programList == null) {
      Log.w(TAG, "no program list for radio id " + radioId);
      return null;
    }

    RadioStationInfo nextStation = stationInfo;
    if (programList.size() > 0) {
      if (up) {
        // lists are sorted in ascending order
        nextStation = programList.get(0);
        for (int i = 1; i < programList.size(); i++) {
          RadioStationInfo lower = programList.get(i - 1);
          RadioStationInfo upper = programList.get(i);
          if (currChannel >= lower.channel && currChannel < upper.channel) {
            nextStation = upper;
            break;
          }
        }
      } else {
        nextStation = programList.get(programList.size() - 1);
        for (int i = programList.size() - 2; i > 0; i--) {
          RadioStationInfo lower = programList.get(i);
          RadioStationInfo upper = programList.get(i + 1);
          if (currChannel > lower.channel && currChannel <= upper.channel) {
            nextStation = lower;
            break;
          }
        }
      }
    }
    mCurrentStation.put(radioId, nextStation);
    return nextStation;
  }

  private static int clipChannelToRange(int channel, List<Range> ranges, boolean incremented) {
    int max = ranges.get(ranges.size() - 1).max;
    int min = ranges.get(0).min;
    if (channel > max) {
      channel = min;
    } else if (channel < min) {
      channel = max;
    } else {
      for (int i = 0; i < ranges.size() - 1; i++) {
        int gapStart = ranges.get(i).max;
        int gapEnd = ranges.get(i + 1).min;
        if (channel > gapStart && channel < gapEnd) {
          if (incremented) {
            channel = gapEnd;
          } else {
            channel = gapStart;
          }
        }
      }
    }
    return channel;
  }

  private RadioStationInfo.MetaData getMetaDataForStation(
      int radioId, int radioType, int channel, int subChannel) {
    RadioStationInfo.MetaData meta = null;
    for (RadioStationInfo rsi : mProgramLists.get(radioId)) {
      if (radioType == rsi.radioType && channel == rsi.channel && subChannel == rsi.subChannel) {
        meta = rsi.metaData;
        break;
      }
    }
    if (meta == null) {
      meta =
          new RadioStationInfo.MetaData.Builder().setAudioChannels(0).setSignalQuality(0).build();
    }
    return meta;
  }

  private boolean validStation(RadioProperties radioProperties, int channel, int subChannel) {
    // check for HD Radio
    if (radioProperties.type == Radio.AM_HD_RADIO_TYPE
        || radioProperties.type == Radio.FM_HD_RADIO_TYPE) {
      if (subChannel < 0 || subChannel > 8) {
        return false;
      }
    }
    boolean dontCare = true; // doesn't matter what this is
    return channel == clipChannelToRange(channel, radioProperties.channelRange, dontCare);
  }

  private static final String[] mRadioTextTable = {
    "Pablo Honey - Radiohead",
    "Kind Of Blue (Legacy Edition) - Miles Davis",
    "Audioslave - Audioslave",
    "Disney's Greatest Volume 1 - Various",
    "The Essential Billy Joel - Billy Joel",
    "All Eyez On Me - 2Pac",
    "Lest We Forget - The Best Of - Marilyn Manson",
    "Sublime - Sublime",
    "Backstreet Boys - Backstreet Boys",
    "The Essential Bruce Springsteen - Bruce Springsteen",
    "Moondance - VAN MORRISON",
    "Tracy Chapman - Tracy Chapman",
    "The Essential Clash - The Clash",
    "Toxicity - System Of A Down",
    "Anthology: Through The Years - Tom Petty And The Heartbreakers",
    "Spice - Spice Girls",
    "Life After Death - The Notorious B.I.G.",
    "Time Well Wasted - Brad Paisley",
    "Continuum - John Mayer",
    "Come Away With Me - Norah Jones",
    "Three Cheers For Sweet Revenge - My Chemical Romance",
    "FutureSex_LoveSounds - Justin Timberlake",
    "Ocean Avenue - Yellowcard",
    "City Of Evil - Avenged Sevenfold",
    "Your Man - Josh Turner",
    "RENT - Original Motion Picture Soundtrack - RENT Soundtrack",
    "Begin To Hope - regina spektor",
    "The Poison (Deluxe Version) - Bullet For My Valentine",
    "Robbers & Cowards - Cold War Kids",
    "In the Aeroplane Over the Sea - Neutral Milk Hotel",
    "Tragic Kingdom - No Doubt",
    "Because Of The Times - Kings Of Leon",
    "Bangarang EP - Skrillex",
    "Parachutes - Coldplay",
    "The Essential Daryl Hall & John Oates - Daryl Hall & John Oates",
    "RIOT! - Paramore",
    "Wicked - Various Artists",
    "Viva La Vida Or Death And All His Friends - Coldplay",
    "The Essential Paul Simon - Paul Simon",
    "Boxer - The National",
    "Sound Of Silver - LCD Soundsystem",
    "Little Voice - Sara Bareilles",
    "The Reminder - Feist",
    "Taylor Swift - Taylor Swift",
    "The Temper Trap - The Temper Trap",
    "Coco - Colbie Caillat",
    "19 - Adele",
    "Exile On Mainstream - Matchbox Twenty",
    "So Wrong, It's Right - All Time Low",
    "Saturdays = Youth - M83",
    "Lady Antebellum - Lady Antebellum",
    "Crystal Castles - Crystal Castles",
    "It's Not Me, It's You - Lily Allen",
    "Now You're Gone - Basshunter",
    "Heavier Things - John Mayer",
    "Peaceful, The World Lays Me Down - Noah And The Whale",
    "Breakaway - Kelly Clarkson",
    "Dark Horse - Nickelback",
    "Songs For You, Truths For Me - James Morrison",
    "Be OK - Ingrid Michaelson",
    "Homesick - A Day To Remember",
    "R.O.O.T.S. - Flo Rida",
    "Californication - Red Hot Chili Peppers",
    "21st Century Breakdown - Green Day",
    "City Of Black & White - Mat Kearney",
    "Aim and Ignite [Deluxe Version] - fun.",
    "Raymond v Raymond - Usher",
    "Breakthrough - Colbie Caillat",
    "Dear Agony - Breaking Benjamin",
    "The Very Best Of Enya - Enya",
    "Michael Jackson's This Is It - Michael Jackson",
    "My World - Justin Bieber",
    "Immersion - Pendulum",
    "B.o.B Presents: The Adventures of Bobby Ray - B.o.B",
    "Jason Derulo - Jason Derulo",
    "Tourist History - Two Door Cinema Club",
    "Love Like Crazy - Lee Brice",
    "Brothers - The Black Keys",
    "High Violet (Expanded Edition) - The National",
    "The Shepherd's Dog - Iron and Wine",
    "Black Sands - Bonobo",
    "Meet The Orphans - Don Omar",
    "To The Sea - Jack Johnson",
    "Nightmare - Avenged Sevenfold",
    "Euphoria - Enrique Iglesias",
    "Mylo Xyloto - Coldplay",
    "Speak Now - Taylor Swift",
    "All About Tonight - Blake Shelton",
    "You Get What You Give - Zac Brown Band",
    "The Essential Dixie Chicks - Dixie Chicks",
    "Sidewalks - Matt & Kim",
    "The Band Perry - The Band Perry",
    "Leave A Whisper - Shinedown",
    "Enema Of The State - blink-182",
    "The King Is Dead - The Decemberists",
    "Scary Monsters and Nice Sprites EP - Skrillex",
    "34 Number Ones - Alan Jackson",
    "Fleet Foxes - Fleet Foxes",
    "Pink Friday - Nicki Minaj",
    "Sale El Sol - Shakira",
    "Get Closer (Deluxe Version) - Keith Urban",
    "Timestretch - Bassnectar",
    "Man On The Moon II: The Legend Of Mr. Rager - Kid Cudi",
    "Holding Onto Strings Better Left to Fray (Deluxe Version) - Seether",
    "Raw - Hopsin",
    "Prince Royce - Prince Royce",
    "Enjoy Yourself - Billy Currington",
    "American Tragedy - Hollywood Undead",
    "Victorious: Music From The Hit TV Show feat. Victoria Justice - Victorious Cast",
    "Vices & Virtues - Panic! At The Disco",
    "Wasting Light - Foo Fighters",
    "Goblin (Deluxe Edition) - Tyler, The Creator",
    "Young the Giant - Young the Giant",
    "Grouplove - Grouplove",
    "We The Best Forever - DJ Khaled",
    "Ritual Union - Little Dragon",
    "Circuital - My Morning Jacket",
    "When The Sun Goes Down - Selena Gomez & The Scene",
    "Planet Pit (Deluxe Version) - Pitbull",
    "In Light - Givers",
    "Section.80 - Kendrick Lamar",
    "Divergent Spectrum - Bassnectar",
    "Neighborhoods - blink-182",
    "Mayday Parade - Mayday Parade",
    "Neon - Chris Young",
    "Within and Without - Washed Out",
    "Never Trust A Happy Song - Grouplove",
    "Unbroken - Demi Lovato",
    "Vows - Kimbra",
    "Audio, Video, Disco. - Justice",
    "Take A Back Road - Rodney Atkins",
    "Life Is Good - Nas",
    "Halfway To Heaven - Brantley Gilbert",
    "Fire & Ice - Kaskade",
    "Strange Clouds - B.o.B",
    "What We Saw From The Cheap Seats - Regina Spektor",
    "Glee: The Music, Volume 7 - Glee Cast",
    "Pink Friday ... Roman Reloaded - Nicki Minaj",
    "Born To Die - Lana Del Rey",
    "Reign of Terror - Sleigh Bells",
    "My Head Is An Animal - Of Monsters and Men",
    "channel ORANGE - Frank Ocean",
    "Love Is A Four Letter Word - Jason Mraz",
    "The Hunger Games: Songs From District 12 And Beyond - Various Artists",
    "Visions - Grimes",
    "Handwritten - The Gaslight Anthem",
    "The Idler Wheel Is Wiser Than the Driver of the Screw and Whipping Cords Will Serve You More"
        + " Than Ropes Will Ever Do - Fiona Apple",
    "Neck Of The Woods - Silversun Pickups",
    "Changed - Rascal Flatts",
    "Blown Away - Carrie Underwood",
    "The Lateness Of The Hour - Alex Clare",
    "Welcome To The Fishbowl - Kenny Chesney",
    "Dance Again...The Hits - Jennifer Lopez",
    "Part Of Me - Katy Perry",
    "We Found Love - Rihanna",
    "Tha Carter IV - Lil Wayne",
    "Pink Friday (Deluxe Edition) - Nicki Minaj",
    "Parachutes - Coldplay",
    "The Marshall Mathers LP - Eminem",
    "The Way - Benedict Francis",
    "Hot Rocks (1964-1971) (Remastered) - The Rolling Stones",
    "Stammtischzeit 2 - Diverse",
    "Give Me Everything (Feat. Afrojack, Nayer & Ne-Yo) - Pitbull",
    "Vapour - Tom Garrad-Cole",
    "Yeezus - Kanye West",
    "Femme Fatale (Deluxe Version) - Britney Spears",
    "Rendezvous - Walter Beasley",
    "Primetime - Baby Oliver",
    "Sasakyan Kita - K And The Boxers",
    "Power Trip (feat. Miguel) - J. Cole",
    "The Very Best Of Enya (Deluxe) - Enya",
    "Frozen (Original Motion Picture Soundtrack) - Various Artists",
    "Distant Lights - Burial",
    "Mastermind (Deluxe) - Rick Ross",
    "Swimming Pools (Drank) - Kendrick Lamar",
    "Dear Agony - Breaking Benjamin",
    "Greatest Hits - Fleetwood Mac",
    "Gian Francesco Malipiero: Endecatode - Maria Chiara Pavone",
    "Motivation and Watertower Grammer - Work Of Saws",
    "Need You Now - Lady Antebellum",
    "My Head Is An Animal - Of Monsters And Men",
    "Tembang Sunda: Classical Music from West Java, Indonesia - Ida Widawati",
    "Empire State Of Mind (Pt. II) - W.C.D.A.",
    "Tulpentussi E.P. - Krischmann & Klingenberg",
    "An Awesome Wave - alt-J",
    "Tha Carter III - Lil Wayne",
    "California 37 - Train",
    "Saxo de Oro - Sax Gold",
    "Doggystyle - Snoop Dogg",
    "The Hits - Brian Poole",
    "Rearviewmirror: Greatest Hits, 1991-2003 - Pearl Jam",
    "Inside - James Collins",
    "Never Be Yourself - Count Zero",
    "Best Sexy Songs Vol.2 - The Romantic Band",
    "Classical Poems - Various Artists",
    "I Like Girls In Russia - Thou",
    "4 - Beyonce",
    "Native (Deluxe) - OneRepublic",
    "La Historia - Carlos Ponce",
    "Spirtual Moves 3 - Acid Germs - Various Artists",
    "Contra - Vampire Weekend",
    "I Am Not A Human Being - Lil Wayne",
    "Sorry For Party Rocking - LMFAO",
    "Warrior (Deluxe Version) - Ke$ha",
    "Lil’ Troy Presents Parking Lot Pimpin’ - SK",
    "Radioactive (Explicit Version) - YelaWolf",
    "Soul of Istanbul - Soul of Istanbul",
    "Naked Emperor - Naked Emperor",
    "Asana: Music - Various",
    "Pink Friday ... Roman Reloaded - Nicki Minaj",
    "The Disparrows - The Disparrows",
    "Voices of the Cathedral - A Celebration Of A Cappella Chamber Music - Voices Of The Cathedral",
    "Some Girls (Deluxe Version) - The Rolling Stones",
    "Stronger (Deluxe Version) - Kelly Clarkson",
    "Vedette - Babasonicos",
    "The Come Ons - The Come Ons",
    "Collide With The Sky - Pierce The Veil",
    "The Foundation - Zac Brown Band",
    "How To Love - Lil Wayne",
    "T-Bone & Ty-Rat - T-Bone & Ty-Rat",
    "The Lumineers - The Lumineers",
    "Son of Sulphur - Crowpath",
    "Brushfire Fairytales (Bonus Version) - Jack Johnson",
    "The Networks, The Circuits, The Streams, The Harmonies - Burnside Project",
    "Redeverything - Don Diego The Blood",
    "She Wants EP - Lee Picton",
    "M-Guixx - Jumping Self",
    "Muthana Muthukumara - Pushpavanam Kuppusamy",
    "Da Master's Plan - M Ownly",
    "Reggae Mentalists (Caribbean Reggae Flavors) - Various Artists",
    "Parifornie - 3010",
    "Do Or Die - Ant Banks",
    "New Traditions - Southern Illinois University Edwardsville Wind Symphony",
    "Stand Beside Me in the Sun - Mark Nevin",
    "The Blueprint 3 - JAY Z",
    "Swingin' Lena Horne - Lena Horne",
    "Evanescence (Deluxe Version) - Evanescence",
    "Section.80 - Kendrick Lamar",
    "Punkrock´s Dead - South City Locos",
    "Lost Highway Saloon - Johnny Bush",
    "OK Computer - Radiohead",
    "De Dragul Tau (For Your Sake) - Marcel Pavel",
    "Khodah Negadar - Parsa",
    "Can't Get Enough - Tellex",
    "Missing You EP - Thomas Braxe",
    "Finally Famous - Big Sean",
    "Speakerboxxx/The Love Below - OutKast",
    "15 Hits - Ricky Naranjo Y Los Gamblers",
    "Live From The Greenhouse - Susan Unger",
    "Singendes Bayernland - Various Artists",
    "Unutulmaz Malatya Ezgileri - Nusret Gümüşboğa",
    "So Far Gone - Drake",
    "Detour Allure - Charlemagne",
    "Born This Way - Lady Gaga",
    "Frutta Latina Best Latin America, Vol. 1 - Gruppo Latino",
    "Looking 4 Myself (Deluxe Version) - Usher",
    "Arrolos de Salitre - Xabier Díaz e Guillerme Fernández",
    "American Capitalist (Deluxe) - Five Finger Death Punch",
    "The Wall (2011 - Remaster) - Pink Floyd",
    "Greatest Hits - Guns N' Roses",
    "Late Night Lounge - Hillton FM",
    "Billie Holiday - Live (Digitally Remastered) - Billie Holiday",
    "Bon Iver - Bon Iver",
    "Love Me (Feat. Future, Drake) - Lil Wayne",
    "The Call - Gotthard",
    "Vampire Weekend - Vampire Weekend",
    "Firefly - Denga, Manus",
    "Karat 1 - Karat",
    "Stranger Than Fiction - Kevin Gates",
    "Viva La Vida - Prospekt's March Edition - Coldplay",
    "Pavement Tune - The Frames",
    "Because Of You - Ne-Yo",
    "Oracular Spectacular - MGMT",
    "Incarcerated (Explicit) - Lil' Boosie",
    "Talk That Talk - Rihanna",
    "Scary Monsters And Nice Sprites - Skrillex",
    "Miami Swipe - PJ Pooterhoots",
    "B'Day (Deluxe Edition) - Beyonce",
    "Demian + Bonus Track - L'Aura",
    "Have You Ever Been Mellow - Party Animals",
    "Love, God & Radio - Opus",
    "Barefoot Blue Jean Night - Jake Owen",
    "Made4You - Funk & Soda",
    "Gavin Glass & The Holy Shakers - Gavin Glass",
    "Lego House (In The Style Of Ed Sheeran) - Ameritz Audio Karaoke",
    "Spotlight (Originally Performed by Gucci Mane Feat. Usher) - DJ Cover This",
    "The Eminem Show - Eminem",
    "13 Mejores Exitos - Chalino Sanchez",
    "Jazz Monster - Shazz Man",
    "Fortune (Deluxe Version) - Chris Brown",
    "Flockaveli - Waka Flocka Flame",
    "Neddi Omri La Holande - Amine Titi",
    "The Very Best Of The Doors (Bonus Tracks) - The Doors",
    "By Dingo - Peter's Farm",
    "Drive By - Train",
    "Random Access Memories - Daft Punk",
    "Tu Cárcel - K-3",
    "Riot! (With Bonus Track) - Paramore",
    "TM:103 Hustlerz Ambition (Deluxe) - Jeezy",
    "Port Of Miami - Rick Ross",
    "En Joan i els dofins - Carme Solé Vendrell",
    "Can't stop - Alain Bax",
    "Strauss: Complete Chamber Music, Vol. 1 - Music For Piano Quartet - Wolfgang Sawallisch",
    "The Adventures Of Dura Hale - Dura Hale",
    "Swan Songs (Parental Advisory) - Hollywood Undead",
    "Imagine Me - Personalized Music For Kids: Nayeli - The Personalized Kid Music Band",
    "Late Registration - Kanye West",
    "Pure Heroine - Lorde",
    "Dubois: Piano Trios Nos. 1-2 / Promenade Sentimentale / Cantilene - Trio Hochelaga",
    "The K.I.S.S.THEORY - Will Tell",
    "Kids Collection - Tributo Infantil a Estopa - The Harmony Group y Alfred Tapscott",
    "Trunk Muzik 0-60 (Parental Advisory) - YelaWolf",
    "In Love - Toosmooth~l.O.E",
    "Bryan Edington - Bryan Edington",
    "Finally Rich (Deluxe Edition) - Chief Keef",
    "The Idiot - Iggy Pop",
    "The Slim Shady LP - Eminem",
    "We Are Young Money - Young Money",
    "Viva La Vida Or Death And All His Friends - Coldplay",
    "The Neutrals - The Neutrals",
    "King Of The Blues Guitar - Albert King",
    "The Black Album - JAY Z",
    "Breakaway - Kelly Clarkson",
    "All The Right Reasons (Bonus Tracks) - Nickelback",
    "If This Was A Movie - Taylor Swift",
    "What Separates Me From You - A Day To Remember",
    "Who Wants Spaghetti? - Pierce Fulton",
    "Glee: The Music, The Christmas Album Volume 2 - Glee Cast",
    "Saboreando Pasodobles - Pasodobles",
    "Port Of Morrow - The Shins",
    "Drank In My Cup - Kirko Bangz",
    "40oz To Freedom (Parental Advisory) - Sublime",
    "Blunderbuss - Jack White",
    "Next Level - Bruno Renno",
    "Armando Hernandez Rey De La Musica Tropical - Armando Hernandez",
    "Up All Night - Kip Moore",
    "I'm Back - Glaze Cabana",
    "Deep Nrg 2010 - Remaster",
    "Scream & Shout (feat. Britney Spears) - will.i.am",
    "Cuba: Contradanzas & Danzones - Rotterdam Conservatory Orquesta Típica",
    "Pink Friday: Roman Reloaded - The Re-Up - Nicki Minaj",
    "The Hits of Selena - Studio Musicians",
    "Music - ILS",
    "Jak tam jest - Seweryn Krajewski",
    "Lullabye Mood - Lullabye Mood",
    "Solid State Recital - Puressence",
    "Mystery Love - Kevin Bazinet",
    "Prism (Deluxe Edition) - Katy Perry",
    "Kanashiki Kuchibue - Single - Hibari Misora",
    "Relapse: Refill - Eminem",
    "Red River Blue (Deluxe) - Blake Shelton",
    "The Truth About Love (Edited) - Pink",
    "Metanoia - Porcupine Tree",
    "Covered In Love EP - The Duke Spirit",
    "The R.E.D. Album - The Game",
    "Here I Stand - Usher",
    "More Monsters And Sprites - Skrillex",
    "F.A.M.E. - Chris Brown",
    "Beat Down - Downstait",
    "F.A.M.E. (Deluxe Version) - Chris Brown",
    "Hands All Over (Deluxe) - Maroon 5",
    "Strauss, R.: Salome - Reiner Goldberg",
    "Best of Zoroofchi - Yaghob Zoroofchi",
    "Paganini: 24 Capricci - Salvatore Accardo",
    "Scream - Usher",
    "Night Train - Jason Aldean",
    "Tourist History - Two Door Cinema Club",
    "Whistle - Flo Rida",
    "It Will Rain - Bruno Mars",
    "Cantando Por La Paz - Sin Kontrol",
    "Born To Die (Bonus Track Version) - Lana Del Rey",
    "Classical Ringtones - The Ringtones",
    "The Heist - Macklemore & Ryan Lewis",
    "Smoke & Mirrors - Lifehouse",
    "Apiti, vol. 3 - Nicholas",
    "Actuar Para Vivir - Juan Carlos Baglietto",
    "Tonights The Night (Moombahton Remixes) - Tommie Sunshine",
    "Power To The People - Protest Songs - Various Artists",
    "The Christmas Song - The O'Neill Brothers",
    "Undun (Explicit Version) - The Roots",
    "Brotid - Runi Brattaberg",
    "34 Number Ones - Alan Jackson",
    "Wide Open - Jason Aldean",
    "Just Like You - Keyshia Cole",
    "Ruth Etting, Vol. 1 - Ruth Etting",
    "Based on a T.R.U. Story (Deluxe Version) - 2 Chainz",
    "Exclusive: The Forever Edition - Chris Brown",
    "Bangerz (Deluxe Version) - Miley Cyrus",
    "Elephant - The White Stripes",
    "The 20/20 Experience - Justin Timberlake",
    "Trap Lord - A$AP Ferg",
    "The Complete John Peel Sessions (BBC Version) - The House Of Love",
    "Let's Dance Band Stand - Don Downs",
    "Smooth Jazz Tropical Paradise - The Wave Runners",
    "Little Broken Hearts - Norah Jones",
    "The Melody Stuart Project - Amy Profaci",
    "No Lie (feat. Drake) - 2 Chainz",
    "Hell: The Sequel (Deluxe Version) - Bad Meets Evil",
    "18 Months - Calvin Harris",
    "Sigh No More - Mumford & Sons",
    "The Head And The Heart - The Head and the Heart",
    "Ciara - Ciara",
    "The Blueprint (Deluxe Edition) - JAY Z",
    "A Different Kind Of Truth - Van Halen",
    "Beethoven, L. van: Piano Sonatas Vol. 1 - Timothy Ehlen",
    "Tha Carter II - Lil Wayne",
    "Tunnels & Pathways - Chad Hatcher",
    "Modern Vampires Of The City - Vampire Weekend",
    "Clarity - Zedd",
    "En İyileriyle Ayla Algan - Ayla Algan",
    "Blue Slide Park - Mac Miller",
    "Su Vida Artistica Vol. 1 - Olga Guillot",
    "Tell Me How - Faarsheed",
    "F.A.M.E. (Deluxe) - Chris Brown",
    "Some Hearts - Carrie Underwood",
    "Changed (Deluxe Edition) - Rascal Flatts",
    "El Primero - Jamon del Mar",
    "Melodías del Ayer - Imelda Cadavid",
    "En La Orilla - Pamela Rodriguez",
    "Stankonia - OutKast",
    "Fortune (Deluxe Version) - Chris Brown",
    "5 O'clock - T-Pain",
    "Gangnam Style (    ⬓__  ۓ _) - PSY",
    "The Hunger Games: Songs From District 12 And Beyond - Various Artists",
    "Back In Time - Corona",
    "For Emma, Forever Ago - Bon Iver",
    "Body Bombshell - Citizen Kain",
    "Night Visions - Imagine Dragons",
    "Suite Collection Vol.18 - Giuseppe Renne",
    "Autobiography - The Hit Parade",
    "Canzonissima, vol. 2 - High School Music Band",
    "Tegami - the free style",
    "Best Of (Deluxe Edition) - George Strait",
    "The Greatest Hits 1970-2002 (Double US CD) - Elton John",
    "Chopsocky - Small",
    "Project X: Original Motion Picture Soundtrack (Deluxe Edition) - Various Artists",
    "Hi Power 2005 - Hi Power Soldiers",
    "Lord Arthur - Lord Arthur & Marko Matematiko",
    "Quiero Amar A Otra - Indio",
    "Karaoke (with Competition Edits) - I Must Be a Star - Musical Creations Studio Musicians"
        + " (Karaoke)",
    "80's Star - Laera",
    "Seine Grossten Erfolge, Vol. 9 - Peter Alexander",
    "Do it 2 nite - Rockefeller",
    "Nostalfi - NarkoSky",
    "DINOZAURÖW SWIAT WITA CIE - Dinozaury",
    "Save Rock And Roll - Fall Out Boy",
    "Nosferatu (O.S.T.) - Popol Vuh",
    "Sólo Azúcar - Azucar Moreno",
    "Platinum & Gold Collection - Tito Puente",
    "#1 Girl - Mindless Behavior",
    "Soft and Easy, Vol. 1 - The Syd Dale Combo",
    "Taylor Swift - Taylor Swift",
    "The Marshall Mathers LP 2 (Deluxe) - Eminem",
    "King - T.I.",
    "I Owe You Nothing - EP - S.O.S.",
    "Ready To Die (Remastered) - The Notorious B.I.G.",
    "All The Little Lights - Passenger",
    "9 West, Incl Markus Lange Remix - 9 West",
    "Mercy - Kanye West",
    "Year Of The Monkey - Tommy Guerrero",
    "rEVOLVEr (Deluxe Version) (Parental Advisory) - T-Pain",
    "Südlich von mir - Roland Kaiser",
    "Lights - Ellie Goulding",
    "Doggin' It - [The Dave Cash Collection] - Earl King",
    "Glad You Came - The Wanted",
    "8701 - Usher",
    "Automatic EP - AIRBUS MODULAR",
    "Amplificarse - Valerio Rinaldi",
    "Aitara - Värttinä",
    "Dancing In The Street (Performed live on The Ed Sullivan Show/1965) - Martha & The Vandellas",
    "Da Capo - Ace of Base",
    "Present The Rooftop - Jim Jones & Webstar",
    "Itself - Fishtank [No. 9]",
    "Blown Away - Carrie Underwood",
    "Aim And Ignite [Deluxe Version] - fun.",
    "Wanderers Forever - American Werewolves",
    "Man On The Moon II: The Legend Of Mr. Rager - Kid Cudi",
    "Heartbeat - Single (Lounge Version) - Fly 2 Project",
    "The MF Life (Deluxe Version) - Melanie Fiona",
    "Kyss The Girl - Kyss Major",
    "Foerster: Violin Concertos - Ivan Zenaty",
    "Dangerously In Love - Beyonce",
    "Bible Songs For Kids - Volume 2 - St. John Children's Choir",
    "Sardaxou 6 - Cobla Contemporània",
    "Potion - Down Low",
    "Si Me Estas Escuchando - Nocivo",
    "Good Feeling - Flo Rida",
    "Countach: The Remixes - The Cassettes",
    "Hurry Up We're Dreaming - M83",
    "G-Spot - Gerald Levert",
    "My Kinda Party - Jason Aldean",
    "The Massacre (Deluxe Edition) - 50 Cent",
    "Houari Manar - Houari Manar",
    "Nature’s Songs (Nature Sounds) - Nature Sound Collection",
    "Fearless: Platinum Edition - Taylor Swift",
    "Ceremonials (Deluxe Edition) - Florence & The Machine",
    "Denuwan - Iraj",
    "Bad (Feat. Tiara Thomas) - Wale",
    "Real Emotional - Curtis Stigers",
    "Urban Legend - T.I.",
    "Sahara (Music from and Inspired by the Motion Picture) - Various Artists",
    "Tribute to the Blues - Mietek Blues Band",
    "Traditional Folk Ballads From Ireland - Tara",
    "19 - Adele",
    "Stars Dance - Selena Gomez",
    "Camp Rock 2: The Final Jam - Cast of Camp Rock 2",
    "Haciendo Historia - Banda El Recodo De Cruz Liz rraga",
    "The Promise - Bruce Springsteen",
    "Magna Carta... Holy Grail - JAY Z",
    "Derivatives - William Fitzsimmons",
    "September EP - St. Lucia",
    "Who The F*** Are Arctic Monkeys? - Arctic Monkeys",
    "Oblivion Hymns - Hammock",
    "Write Your Story - Francesca Battistelli",
    "Breathe - Faith Hill",
    "I See It Now - Tracy Lawrence",
    "Frick Park Market - Single - Mac Miller",
    "Me And My Uke - Never Shout Never",
    "My Nigga - YG",
    "Sex You - Bando Jonez",
    "Peter Rosenberg x Ecko Present: The New York Renaissance - Various Artists",
    "All You Can Eat - Steel Panther",
    "Greatest Hits - Sixpence None The Richer",
    "Violator [digital version] - Depeche Mode",
    "Clubhouse Vol. 2 - Various Artists",
    "Fantasy EP (Remix) - MS MR",
    "Enamorada de Ti - Selena",
    "The Road To Here - Little Big Town",
    "Love Songs - Destiny's Child",
    "Diamond Rio - Diamond Rio",
    "The Well Pennies [EP] - The Well Pennies",
    "Selfish Machines (Reissue) - Pierce The Veil",
    "Meet The Orphans - Don Omar",
    "The Blue Print - JAY-Z",
    "Flume - Flume",
    "Classical Chillout - Various Artists",
    "Live In London - Birdy",
    "Looking Glass - Looking Glass",
    "Double Take - Shawn McDonald - Shawn McDonald",
    "Home - Phillip Phillips",
    "B'Day Deluxe Edition - Beyonce",
    "Brother Bear - Phil Collins",
    "Almeria - Lifehouse",
    "The Complete Box - The Replacements",
    "Nation Of Heat Ep - Joe Pug",
    "The Essential Bill Withers - Bill Withers",
    "Drop That #NaeNae - Single - We Are Toonz",
    "A State Of Trance Episode 656 (A State Of Trance 2014 Special) - Armin van Buuren",
    "In My Veins - Andrew Belle",
    "The Foundation - Zac Brown Band",
    "Hippie Flipp - Hippie Flipp",
    "Light Up Gold - Parquet Courts",
    "Silent Treatment - Highasakite",
    "Don't Wanna Dance - M",
    "Anchor - Mindy Gledhill",
    "Realmente Lo Mejor - Julieta Venegas",
    "Greatest Hits - Nas",
    "The Fray - The Fray",
    "Monstercat - Best of 2012 - Various Artists",
    "Get Up (Rattle) - Bingo Players",
    "Indigoism - The Underachievers",
    "SoundWaves EP - Tribal Seeds",
    "All Bad - Justin Bieber",
    "The Best of Rascal Flatts LIVE - Rascal Flatts",
    "Ed Sheeran - Spotify Session - Ed Sheeran",
    "Lanterns - Son Lux",
    "La Roux - La Roux",
    "Call of Duty: Modern Warfare 2 - Hans Zimmer",
    "Grandes  xitos Remezclados Y Remasterizados - Los Angeles Azules",
    "B.o.B Presents: The Adventures of Bobby Ray - B.o.B",
    "Clumsy - Our Lady Peace",
    "Rhino Hi-Five: Metal - Various Artists",
    "Beacon - Two Door Cinema Club",
    "Awake - Skillet",
    "Young & Sick - Young & Sick",
    "Little Games - The Colourist",
    "A Real Hero EP - College",
    "Cavalier Youth - You Me At Six",
    "Slow Me Down - Sara Evans",
    "Rude - Magic!",
    "Introducing The City Harmonic - The City Harmonic",
    "Soy Mexicano - Los Huracanes Del Norte",
    "MDNA - Madonna",
    "Comeback Cadillac - The Weeks",
    "Glow - Royal Teeth",
    "Seven's Travels - Atmosphere",
    "Ai Se Eu Te Pego - Michel Tel",
    "Walk The Line - Original Motion Picture Soundtrack - Original Soundtrack",
    "Covered N Money - Future",
    "Unplugged - Alicia Keys",
    "Song Review: A Greatest Hits Collection - Stevie Wonder",
    "Jars Of Clay - Jars Of Clay",
    "Chill Music, Romantic Dinner Party, Cool Instrumental Songs, Chill Songs, Dinner Guitar,"
        + " Acoustic Background Guitar, Cool Music - Relaxing Instrumental Jazz Ensemble",
    "Dear Miss Lonelyhearts - Cold War Kids",
    "Hands All Over - Maroon 5",
    "Rome - Danger Mouse",
    "Wonders Of The World - Long Beach Dub Allstars",
    "Duran Duran [The Wedding Album] - Duran Duran",
    "I Wish You Would - DJ Khaled",
    "So Jealous - Tegan And Sara",
    "Day & Age - The Killers",
    "Reloaded 1 - Jawga Boyz",
    "Causers Of This - Toro Y Moi",
    "Uprising - Bob Marley & The Wailers",
    "Lotus (Deluxe Version) - Christina Aguilera"
  };
}
