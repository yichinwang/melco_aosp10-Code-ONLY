package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import java.util.ArrayList;
import java.util.List;

/** API surface for interacting with the car's native radio. */
public abstract class Radio {

  // matches RadioType in protos.proto
  public static final int AM_RADIO_TYPE = 0;
  public static final int FM_RADIO_TYPE = 1;
  public static final int AM_HD_RADIO_TYPE = 2;
  public static final int FM_HD_RADIO_TYPE = 3;

  public static final int MAX_HD_SUBCHANNEL = 4;
  public static final int MIN_HD_SUBCHANNEL = 1;

  public static class RadioState {
    @UsedByNative public boolean radioSourceEnabled;
    @UsedByNative public boolean radioMuted;
    @UsedByNative public int activeRadioId;
    @UsedByNative public RadioStationInfo stationInfo;
    @UsedByNative public List<RadioStationInfo> programList;
    @UsedByNative public List<StationPresetList> stationPresetLists;

    public RadioState(
        boolean radioSourceEnabled,
        boolean radioMuted,
        int activeRadioId,
        RadioStationInfo stationInfo,
        List<RadioStationInfo> programList,
        List<StationPresetList> stationPresetLists) {
      this.radioSourceEnabled = radioSourceEnabled;
      this.radioMuted = radioMuted;
      this.activeRadioId = activeRadioId;
      this.stationInfo = stationInfo;
      this.programList = programList;
      this.stationPresetLists = stationPresetLists;
    }
  }

  public static class TrafficIncident {
    @UsedByNative public int eventCode;
    @UsedByNative public int expectedIncidentDuration;
    @UsedByNative public double longitude;
    @UsedByNative public double latitude;

    public TrafficIncident(
        int eventCode, int expectedIncidentDuration, double latitude, double longitude) {
      this.eventCode = eventCode;
      this.expectedIncidentDuration = expectedIncidentDuration;
      this.longitude = longitude;
      this.latitude = latitude;
    }
  }

  public static class StationPresetList {
    @UsedByNative public String name;
    @UsedByNative public List<Integer> restrictedStationTypes;
    @UsedByNative public List<StationPreset> presets;

    public StationPresetList(
        String name, List<Integer> restrictedStationTypes, List<StationPreset> presets) {
      this.name = name;
      this.restrictedStationTypes = restrictedStationTypes;
      this.presets = presets;
    }
  }

  public static class StationPreset {
    @UsedByNative public int type;
    @UsedByNative public int channel;
    @UsedByNative public int subChannel;

    public StationPreset(int type, int channel, int subChannel) {
      this.type = type;
      this.channel = channel;
      this.subChannel = subChannel;
    }
  }

  public static class RadioStationInfo {
    @UsedByNative public int radioType;
    @UsedByNative public int channel;
    @UsedByNative public int subChannel;
    @UsedByNative public MetaData metaData;

    public RadioStationInfo(int radioType, int channel, int subChannel) {
      this.radioType = radioType;
      this.channel = channel;
      this.subChannel = subChannel;
    }

    public RadioStationInfo(int radioType, int channel, int subChannel, MetaData metaData) {
      this(radioType, channel, subChannel);
      this.metaData = metaData;
    }

    public static class MetaData {
      @UsedByNative public int audioChannels;
      @UsedByNative public int signalQuality;
      @UsedByNative public RdsData rdsData;
      public HdData hdData;

      private MetaData(int audioChannels, int signalQuality, RdsData rds, HdData hd) {
        this.audioChannels = audioChannels;
        this.signalQuality = signalQuality;
        this.rdsData = rds;
        this.hdData = hd;
      }

      public static class Builder {
        private int mAudioChannels = -1;
        private int mSignalQuality = -1;
        private RdsData mRdsData;
        private HdData mHdData;

        public Builder() {}

        public Builder setAudioChannels(int audioChannels) {
          mAudioChannels = audioChannels;
          return this;
        }

        public Builder setSignalQuality(int signalQuality) {
          mSignalQuality = signalQuality;
          return this;
        }

        public Builder setRdsData(RdsData rdsData) {
          mRdsData = rdsData;
          return this;
        }

        public Builder setHdData(HdData hdData) {
          mHdData = hdData;
          return this;
        }

        public MetaData build() {
          return new MetaData(mAudioChannels, mSignalQuality, mRdsData, mHdData);
        }
      }
    }

    public static class RdsData {
      @UsedByNative public List<Integer> alternativeFrequencies;
      @UsedByNative public int programId;
      /** 0 = speech, 1 = music */
      @UsedByNative public int musicSpeechSwitch;

      @UsedByNative public String programServiceName;
      @UsedByNative public int programType;
      @UsedByNative public String programTypeName;
      @UsedByNative public String radioText;
      @UsedByNative public boolean trafficProgramFlag;
      @UsedByNative public boolean trafficAnnouncementFlag;

      private RdsData(
          List<Integer> af,
          int pi,
          int ms,
          String psn,
          int pt,
          String ptn,
          String rt,
          boolean tpf,
          boolean taf) {
        alternativeFrequencies = af;
        programId = pi;
        musicSpeechSwitch = ms;
        programServiceName = psn;
        programType = pt;
        programTypeName = ptn;
        radioText = rt;
        trafficProgramFlag = tpf;
        trafficAnnouncementFlag = taf;
      }

      public static class Builder {
        private List<Integer> mAlternativeFrequencies = new ArrayList<>();
        private int mProgramId = -1;
        /** 0 = speech, 1 = music */
        private int mMusicSpeechSwitch = -1;

        private String mProgramServiceName = "";
        private int mProgramType = -1;
        private String mProgramTypeName = "";
        private String mRadioText = "";
        private boolean mTrafficProgramFlag;
        private boolean mTrafficAnnouncmentFlag;

        public Builder() {}

        public Builder setAlternativeFrequencies(List<Integer> af) {
          mAlternativeFrequencies.clear();
          mAlternativeFrequencies.addAll(af);
          return this;
        }

        public Builder setProgramId(int programId) {
          mProgramId = programId;
          return this;
        }

        public Builder setMusicSpeechSwitch(int musicSpeechSwitch) {
          mMusicSpeechSwitch = musicSpeechSwitch;
          return this;
        }

        public Builder setProgramServiceName(String programServiceName) {
          mProgramServiceName = programServiceName;
          return this;
        }

        public Builder setProgramType(int programType) {
          mProgramType = programType;
          return this;
        }

        public Builder setProgramTypeName(String programTypeName) {
          mProgramTypeName = programTypeName;
          return this;
        }

        public Builder setRadioText(String radioText) {
          mRadioText = radioText;
          return this;
        }

        public Builder setTrafficProgramFlag(boolean trafficProgramFlag) {
          mTrafficProgramFlag = trafficProgramFlag;
          return this;
        }

        public Builder setTrafficAnnoucementFlag(boolean trafficAnnouncmentFlag) {
          mTrafficAnnouncmentFlag = trafficAnnouncmentFlag;
          return this;
        }

        public RdsData build() {
          return new RdsData(
              mAlternativeFrequencies,
              mProgramId,
              mMusicSpeechSwitch,
              mProgramServiceName,
              mProgramType,
              mProgramTypeName,
              mRadioText,
              mTrafficProgramFlag,
              mTrafficAnnouncmentFlag);
        }
      }
    }

    public static class HdData {}
  }

  public static class Range {
    @UsedByNative public int min;
    @UsedByNative public int max;

    public Range(int min, int max) {
      this.min = min;
      this.max = max;
    }
  }

  public static class RadioProperties {
    @UsedByNative public int radioId;
    @UsedByNative public int type;
    @UsedByNative public List<Range> channelRange;
    @UsedByNative public List<Integer> channelSpacings;
    @UsedByNative public int channelSpacing;
    @UsedByNative public boolean backgroundTuner;
    @UsedByNative public int region;
    @UsedByNative public int rds;
    @UsedByNative public boolean afSwitch;
    @UsedByNative public boolean ta;
    @UsedByNative public int trafficService;
    @UsedByNative public boolean audioLoopback;
    @UsedByNative public boolean muteCapability;
    @UsedByNative public int stationPresetsAccess;

    public RadioProperties(
        int id,
        int type,
        List<Range> channelRange,
        List<Integer> channelSpacings,
        int channelSpacing,
        boolean backgroundTuner,
        int region,
        int rds,
        boolean afSwitch,
        boolean ta,
        int trafficService,
        boolean audioLoopback,
        boolean muteCapability,
        int stationPresetsAccess) {
      this.radioId = id;
      this.type = type;
      this.channelRange = channelRange;
      this.channelSpacings = channelSpacings;
      this.channelSpacing = channelSpacing;
      this.backgroundTuner = backgroundTuner;
      this.region = region;
      this.rds = rds;
      this.afSwitch = afSwitch;
      this.ta = ta;
      this.trafficService = trafficService;
      this.audioLoopback = audioLoopback;
      this.muteCapability = muteCapability;
      this.stationPresetsAccess = stationPresetsAccess;
    }

    public List<Range> getChannelRange() {
      return channelRange;
    }
  }

  /** Represents the radio endpoint surfaced from a HU. */
  public interface RadioEndpoint {
    int sendStepResponse(int status, int radioId);

    int sendTuneResponse(int status, int radioId);

    int sendSeekResponse(int status, int radioId);

    int sendScanResponse(int status, int radioId, boolean started);

    int sendRadioStationInfoNotification(int radioId, RadioStationInfo stationInfo);

    int sendCancelResponse(int status, int radioId);

    int sendMuteResponse(int status, int radioId, boolean muted);

    int sendRadioSourceResponse(int status, boolean radioSourceEnabled);

    int sendActiveRadioResponse(int status, int radioId, RadioStationInfo stationInfo);

    int sendProgramListResponse(
        int status, int radioId, boolean done, List<RadioStationInfo> programList);

    int sendTrafficUpdateResponse(int status, int radioId, List<TrafficIncident> trafficUpdate);

    int sendChannelSpacingResponse(int status, int radioId, int channelSpacing);

    int sendStationPresetsResponse(List<StationPresetList> stationPresetLists);
  }

  // Must be called before other functions are called.
  public abstract void setRadioEndpoint(RadioEndpoint endpoint);

  public abstract int step(int radioId, boolean up, boolean skipSubChannel);

  public abstract int tune(int radioId, int channel, int subChannel);

  public abstract int scan(int radioId, boolean start, boolean up, boolean skipSubChannel);

  public abstract int seek(int radioId, boolean up, boolean skipSubChannel);

  public abstract int cancel(int radioId);

  public abstract int mute(int radioId, boolean mute);

  public abstract int enableRadioSource();

  public abstract int selectRadio(int radioId);

  public abstract int getProgramList(int radioId);

  public abstract int getTrafficUpdate(int radioId);

  public abstract int configureChannelSpacing(int radioId, int channelSpacing);

  public abstract RadioState getCurrentRadioState();

  public abstract List<RadioProperties> getRadioProperties();
}
