package com.siriusxm.emma.generated;

import com.googlecode.eyesfree.utils.AccessibilityNodeInfoUtils;

public class SatDiagnostics extends Object{
    private transient long swigCPtr;

    public SatDiagnostics(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(SatDiagnostics obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public SatDiagnostics() {
    }

    public SatDiagnostics(SatDiagnostics others) {
    }

    public String getRadioID() {
        return "";
    }

    public SatDiagnostics.Signal getSignalDetails() {
        return null;
    }

    public SATSubscriptionStatusType getSubscriptionStatus() {
        return null;
    }

    public SatDiagnostics.Radio getRadioDetails() {
        return null;
    }

    public SatDiagnostics.AuthStatus getAuthDetails() {
        return null;
    }

    public int getReasonCode() {
        return 0;
    }

    public String getSuspendDate() {
        return "";
    }

    public String dlVersion() {
        return "";
    }

    public String getSXeDLVersion() {
        return "";
    }

    public String getSXeDLDate() {
        return "";
    }

    public String getSXeSDKVersion() {
        return "";
    }

    public String getSXeSDKDate() {
        return "";
    }

    public String getModuleFirmwareVersion() {
        return"";
    }

    public boolean isNull() {
        return false;
    }

    public static class AuthStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public AuthStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.AuthStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setASID1(Int value) {
        }

        public Int getASID1() {
            return null;
        }

        public void setASID1SlotStatus(SatDiagnostics.ASIDSlotStatus value) {
        }

        public SatDiagnostics.ASIDSlotStatus getASID1SlotStatus() {
            return null;
        }

        public void setASID2(Int value) {
        }

        public Int getASID2() {
            return null;
        }

        public void setASID2SlotStatus(SatDiagnostics.ASIDSlotStatus value) {
        }

        public SatDiagnostics.ASIDSlotStatus getASID2SlotStatus() {
            return null;
        }

        public AuthStatus() {
        }
    }

    public static class ASIDSlotStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public ASIDSlotStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.ASIDSlotStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setExpired(Bool value) {
        }

        public Bool getExpired() {
            return null;
        }

        public void setMpfaPending(Bool value) {
        }

        public Bool getMpfaPending() {
            return null;
        }

        public void setPending(Bool value) {
        }

        public Bool getPending() {
            return null;
        }

        public ASIDSlotStatus() {
        }
    }

    public static class Subscription {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public Subscription(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.Subscription obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setCode(Int value) {
        }

        public Int getCode() {
            return null;
        }

        public void setDay(Int value) {
        }

        public Int getDay() {
            return null;
        }

        public void setExtendedStatus(Int value) {
        }

        public Int getExtendedStatus() {
            return null;
        }

        public void setId(StringType value) {
        }

        public StringType getId() {
            return null;
        }

        public void setIdString(StringType value) {
        }

        public StringType getIdString() {
            return null;
        }

        public void setIvsmId(StringType value) {
        }

        public StringType getIvsmId() {
            return null;
        }

        public void setMonth(Int value) {
        }

        public Int getMonth() {
            return null;
        }

        public void setPhone(StringType value) {
        }

        public StringType getPhone() {
            return null;
        }

        public void setReason(Int value) {
        }

        public Int getReason() {
            return null;
        }

        public void setStatus(Int value) {
        }

        public Int getStatus() {
            return null;
        }

        public void setText(StringType value) {
        }

        public StringType getText() {
            return null;
        }

        public void setYear(Int value) {
        }

        public Int getYear() {
            return null;
        }

        public Subscription() {
        }
    }

    public static class Radio {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public Radio(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.Radio obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setType(StringType value) {
        }

        public StringType getType() {
            return null;
        }

        public void setHwRev(StringType value) {
        }

        public StringType getHwRev() {
            return null;
        }

        public void setSwRev(StringType value) {
        }

        public StringType getSwRev() {
            return null;
        }

        public void setSxiRev(StringType value) {
        }

        public StringType getSxiRev() {
            return null;
        }

        public void setBbRev(StringType value) {
        }

        public StringType getBbRev() {
            return null;
        }

        public void setHdecRev(StringType value) {
        }

        public StringType getHdecRev() {
            return null;
        }

        public void setRfRev(StringType value) {
        }

        public StringType getRfRev() {
            return null;
        }

        public void setSplRev(StringType value) {
        }

        public StringType getSplRev() {
            return null ;
        }

        public void setBlen(Int value) {
        }

        public Int getBlen() {
            return null;
        }

        public void setMaxSmf(Int value) {
        }

        public Int getMaxSmf() {
            return null;
        }

        public void setMaxTmix(Int value) {
        }

        public Int getMaxTmix() {
            return null;
        }

        public void setMaxSptfl(Int value) {
        }

        public Int getMaxSptfl() {
            return null;
        }

        public void setMaxTwnow(Int value) {
        }

        public Int getMaxTwnow() {
            return null;
        }

        public void setCap(SatDiagnostics.Capabilities value) {
        }

        public SatDiagnostics.Capabilities getCap() {
            return null;
        }

        public void setRadioIdString(StringType value) {
        }

        public StringType getRadioIdString() {
            return null;
        }

        public void setIvsmId(StringType value) {
        }

        public StringType getIvsmId() {
            return null;
        }

        public void setModuleId(Int value) {
        }

        public Int getModuleId() {
            return null;
        }

        public void setTunerId(Int value) {
        }

        public Int getTunerId() {
            return null;
        }

        public void setModuleVersion(Int value) {
        }

        public Int getModuleVersion() {
            return null;
        }

        public void setTunerVersion(Int value) {
        }

        public Int getTunerVersion() {
            return null;
        }

        public void setCopfwVersionA(Int value) {
        }

        public Int getCopfwVersionA() {
            return null;
        }

        public void setCopfwVersionB(Int value) {
        }

        public Int getCopfwVersionB() {
            return null;
        }

        public void setCopfwVersionC(Int value) {
        }

        public Int getCopfwVersionC() {
            return null;
        }

        public void setCapfwVersion(Int value) {
        }

        public Int getCapfwVersion() {
            return null;
        }

        public void setSxi8VersionA(Int value) {
        }

        public Int getSxi8VersionA() {
            return null;
        }

        public void setSxi8VersionB(Int value) {
        }

        public Int getSxi8VersionB() {
            return null;
        }

        public void setCapabilities(Int value) {
        }

        public Int getCapabilities() {
            return null;
        }

        public void setProductionData(StringType value) {
        }

        public StringType getProductionData() {
            return null;
        }

        public void setTunerFWVersionA(Int value) {
        }

        public Int getTunerFWVersionA() {
            return null;
        }

        public void setTunerFWVersionB(Int value) {
        }

        public Int getTunerFWVersionB() {
            return null;
        }

        public void setTunerFWVersionC(Int value) {
        }

        public Int getTunerFWVersionC() {
            return null;
        }

        public Radio() {
        }
    }

    public static class Capabilities {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public Capabilities(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.Capabilities obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setSlave(Bool value) {
        }

        public Bool getSlave() {
            return null;
        }

        public void setExtended(Bool value) {
        }

        public Bool getExtended() {
            return null;
        }

        public void setRecording(Bool value) {
        }

        public Bool getRecording() {
            return null;
        }

        public void setIr(Bool value) {
        }

        public Bool getIr() {
            return null;
        }

        public void setAdvIr(Bool value) {
        }

        public Bool getAdvIr() {
            return null;
        }

        public void setExpSmartFavs(Bool value) {
        }

        public Bool getExpSmartFavs() {
            return null;
        }

        public void setIpAuth(Bool value) {
        }

        public Bool getIpAuth() {
            return null;
        }

        public void setRawValue(Int value) {
        }

        public Int getRawValue() {
            return null;
        }

        public Capabilities() {
        }
    }

    public static class Signal {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public Signal(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.Signal obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setBars(Int value) {
        }

        public Int getBars() {
            return null;
        }

        public void setAntenna(Int value) {
        }

        public Int getAntenna() {
            return null;
        }

        public void setAim1(Int value) {
        }

        public Int getAim1() {
            return null;
        }

        public void setAim2(Int value) {
        }

        public Int getAim2() {
            return null;
        }

        public void setHbAim1(Int value) {
        }

        public Int getHbAim1() {
            return null;
        }

        public void setLbAim1(Int value) {
        }

        public Int getLbAim1() {
            return null;
        }

        public void setBitrate(Int value) {
        }

        public Int getBitrate() {
            return null;
        }

        public void setAudioPresence(Bool value) {
        }

        public Bool getAudioPresence() {
            return null;
        }

        public void setQuality(SatDiagnostics.Quality value) {
        }

        public SatDiagnostics.Quality getQuality() {
            return null;
        }

        public void setOverlayQuality(SatDiagnostics.OverlayQuality value) {
        }

        public SatDiagnostics.OverlayQuality getOverlayQuality() {
            return null;
        }

        public void setDecoderType(VectorInt value) {
        }

        public VectorInt getDecoderType() {
            return null;
        }

        public void setDecoderMonoStereo(VectorInt value) {
        }

        public VectorInt getDecoderMonoStereo() {
            return null;
        }

        public void setDecoderConfigBitRate(VectorInt value) {
        }

        public VectorInt getDecoderConfigBitRate() {
            return null;
        }

        public void setDecoderError(VectorInt value) {
        }

        public VectorInt getDecoderError() {
            return null;
        }

        public void setHighbandQuality(SatDiagnostics.HighbandQuality value) {
        }

        public SatDiagnostics.HighbandQuality getHighbandQuality() {
            return null;
        }

        public void setLowbandQuality(SatDiagnostics.LowbandQuality value) {
        }

        public SatDiagnostics.LowbandQuality getLowbandQuality() {
            return null;
        }

        public Signal() {
        }
    }

    public static class LowbandQuality {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public LowbandQuality(long cPtr, boolean cMemoryOwn) {

        }

        public static long getCPtr(SatDiagnostics.LowbandQuality obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setMfc(Int value) {
        }

        public Int getMfc() {
            return null;
        }

        public void setSignalStrength(StringType value) {
        }

        public StringType getSignalStrength() {
            return null;
        }

        public void setTunerStatus(SatDiagnostics.TunerStatus value) {
        }

        public SatDiagnostics.TunerStatus getTunerStatus() {
            return null;
        }

        public void setRFAGCBackoff(Int value) {
        }

        public Int getRFAGCBackoff() {
            return null;
        }

        public void setIFAGCBackoff(Int value) {
        }

        public Int getIFAGCBackoff() {
            return null;
        }

        public void setLockStatus(SatDiagnostics.LockStatus value) {
        }

        public SatDiagnostics.LockStatus getLockStatus() {
            return null;
        }

        public void setOLockStatus(SatDiagnostics.OverlayLockStatus value) {
        }

        public SatDiagnostics.OverlayLockStatus getOLockStatus() {
            return null;
        }

        public void setOLockStatusLB(SatDiagnostics.LowbandOverlayLockStatus value) {
        }

        public SatDiagnostics.LowbandOverlayLockStatus getOLockStatusLB() {
            return null;
        }

        public void setBerSat1(Int value) {
        }

        public Int getBerSat1() {
            return null;
        }

        public void setBerSat2(Int value) {
        }

        public Int getBerSat2() {
            return null;
        }

        public void setBerTerr(Int value) {
        }

        public Int getBerTerr() {
            return null;
        }

        public void setOberPipe(VectorInt value) {
        }

        public VectorInt getOberPipe() {
            return null;
        }

        public void setCnSat1(Int value) {
        }

        public Int getCnSat1() {
            return null;
        }

        public void setCnSat2(Int value) {
        }

        public Int getCnSat2() {
            return null;
        }

        public void setCnTerr(Int value) {
        }

        public Int getCnTerr() {
            return null;
        }

        public void setRSWordErrorRate(Int value) {
        }

        public Int getRSWordErrorRate() {
            return null;
        }

        public void setRsCorrWordRate(Int value) {
        }

        public Int getRsCorrWordRate() {
            return null;
        }

        public void setTurboWordErrorRatePipe0(Int value) {
        }

        public Int getTurboWordErrorRatePipe0() {
            return null;
        }

        public void setTurboWordErrorRatePipe1(Int value) {
        }

        public Int getTurboWordErrorRatePipe1() {
            return null;
        }

        public void setTurboWordErrorRatePipe2(Int value) {
        }

        public Int getTurboWordErrorRatePipe2() {
            return null;
        }

        public void setTurboWordErrorRatePipe3(Int value) {
        }

        public Int getTurboWordErrorRatePipe3() {
            return null;
        }

        public void setReferenceFreqOffset(Int value) {
        }

        public Int getReferenceFreqOffset() {
            return null;
        }

        public void setRssi(Int value) {
        }

        public Int getRssi() {
            return null;
        }

        public void setDemodFreqSat1(Int value) {
        }

        public Int getDemodFreqSat1() {
            return null;
        }

        public void setDemodFreqSat2(Int value) {
        }

        public Int getDemodFreqSat2() {
            return null;
        }

        public void setDemodFreqTerr(Int value) {
        }

        public Int getDemodFreqTerr() {
            return null;
        }

        public LowbandQuality() {
        }
    }

    public static class HighbandQuality {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public HighbandQuality(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.HighbandQuality obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setMfc(Int value) {
        }

        public Int getMfc() {
            return null;
        }

        public void setSignalStrength(StringType value) {
        }

        public StringType getSignalStrength() {
            return null;
        }

        public void setTunerStatus(SatDiagnostics.TunerStatus value) {
        }

        public SatDiagnostics.TunerStatus getTunerStatus() {
            return null;
        }

        public void setRFAGCBackoff(Int value) {
        }

        public Int getRFAGCBackoff() {
            return null;
        }

        public void setIFAGCBackoff(Int value) {
        }

        public Int getIFAGCBackoff() {
            return null;
        }

        public void setLockStatusA(SatDiagnostics.LockStatus value) {
        }

        public SatDiagnostics.LockStatus getLockStatusA() {
            return null;
        }

        public void setLockStatusB(SatDiagnostics.LockStatus value) {
        }

        public SatDiagnostics.LockStatus getLockStatusB() {
            return null;
        }

        public void setOLockStatus(SatDiagnostics.OverlayLockStatus value) {
        }

        public SatDiagnostics.OverlayLockStatus getOLockStatus() {
            return null;
        }

        public void setBerSat1A(Int value) {
        }

        public Int getBerSat1A() {
            return null;
        }

        public void setBerSat2A(Int value) {
        }

        public Int getBerSat2A() {
            return null;
        }

        public void setBerTerrA(Int value) {
        }

        public Int getBerTerrA() {
            return null;
        }

        public void setBerSat1B(Int value) {
        }

        public Int getBerSat1B() {
            return null;
        }

        public void setBerSat2B(Int value) {
        }

        public Int getBerSat2B() {
            return null;
        }

        public void setBerTerrB(Int value) {
        }

        public Int getBerTerrB() {
            return null;
        }

        public void setOberSat1A(Int value) {
        }

        public Int getOberSat1A() {
            return null;
        }

        public void setOberSat2A(Int value) {
        }

        public Int getOberSat2A() {
            return null;
        }

        public void setOberTerrA(Int value) {
        }

        public Int getOberTerrA() {
            return null;
        }

        public void setOberSat1B(Int value) {
        }

        public Int getOberSat1B() {
            return null;
        }

        public void setOberSat2B(Int value) {
        }

        public Int getOberSat2B() {
            return null;
        }

        public void setOberTerrB(Int value) {
        }

        public Int getOberTerrB() {
            return null;
        }

        public void setCnSat1A(Int value) {
        }

        public Int getCnSat1A() {
            return null;
        }

        public void setCnSat2A(Int value) {
        }

        public Int getCnSat2A() {
            return null;
        }

        public void setCnTerrA(Int value) {
        }

        public Int getCnTerrA() {
            return null;
        }

        public void setCnSat1B(Int value) {
        }

        public Int getCnSat1B() {
            return null;
        }

        public void setCnSat2B(Int value) {
        }

        public Int getCnSat2B() {
            return null;
        }

        public void setCnTerrB(Int value) {
        }

        public Int getCnTerrB() {
            return null;
        }

        public void setRSWordErrorRate(Int value) {
        }

        public Int getRSWordErrorRate() {
            return null;
        }

        public void setRSWordErrorRateA(Int value) {
        }

        public Int getRSWordErrorRateA() {
            return null;
        }

        public void setRSWordErrorRateSatA(Int value) {
        }

        public Int getRSWordErrorRateSatA() {
            return null;
        }

        public void setRSWordErrorRateTerrA(Int value) {
        }

        public Int getRSWordErrorRateTerrA() {
            return null;
        }

        public void setRSCorrWordRateSatA(Int value) {
        }

        public Int getRSCorrWordRateSatA() {
            return null;
        }

        public void setRSCorrWordRateTerrA(Int value) {
        }

        public Int getRSCorrWordRateTerrA() {
            return null;
        }

        public void setRSWordErrorRateB(Int value) {
        }

        public Int getRSWordErrorRateB() {
            return null;
        }

        public void setRSWordErrorRateSatB(Int value) {
        }

        public Int getRSWordErrorRateSatB() {
            return null;
        }

        public void setRSWordErrorRateTerrB(Int value) {
        }

        public Int getRSWordErrorRateTerrB() {
            return null;
        }

        public void setRSCorrWordRateSatB(Int value) {
        }

        public Int getRSCorrWordRateSatB() {
            return null;
        }

        public void setRSCorrWordRateTerrB(Int value) {
        }

        public Int getRSCorrWordRateTerrB() {
            return null;
        }

        public void setTurboWordErrorRatePipe0A(Int value) {
        }

        public Int getTurboWordErrorRatePipe0A() {
            return null;
        }

        public void setTurboWordErrorRatePipe1A(Int value) {
        }

        public Int getTurboWordErrorRatePipe1A() {
            return null;
        }

        public void setTurboWordErrorRatePipe2A(Int value) {
        }

        public Int getTurboWordErrorRatePipe2A() {
            return null;
        }

        public void setTurboWordErrorRatePipe3A(Int value) {
        }

        public Int getTurboWordErrorRatePipe3A() {
            return null;
        }

        public void setTurboWordErrorRatePipe0B(Int value) {
        }

        public Int getTurboWordErrorRatePipe0B() {
            return null;
        }

        public void setTurboWordErrorRatePipe1B(Int value) {
        }

        public Int getTurboWordErrorRatePipe1B() {
            return null;
        }

        public void setTurboWordErrorRatePipe2B(Int value) {
        }

        public Int getTurboWordErrorRatePipe2B() {
            return null;
        }

        public void setTurboWordErrorRatePipe3B(Int value) {
        }

        public Int getTurboWordErrorRatePipe3B() {
            return null;
        }

        public void setReferenceFreqOffset(Int value) {
        }

        public Int getReferenceFreqOffset() {
            return null;
        }

        public void setRssi(Int value) {
        }

        public Int getRssi() {
            return null;
        }

        public void setDemodFreqSat1A(Int value) {
        }

        public Int getDemodFreqSat1A() {
            return null;
        }

        public void setDemodFreqSat2A(Int value) {
        }

        public Int getDemodFreqSat2A() {
            return null;
        }

        public void setDemodFreqTerrA(Int value) {
        }

        public Int getDemodFreqTerrA() {
            return null;
        }

        public void setDemodFreqSat1B(Int value) {
        }

        public Int getDemodFreqSat1B() {
            return null;
        }

        public void setDemodFreqSat2B(Int value) {
        }

        public Int getDemodFreqSat2B() {
            return null;
        }

        public void setDemodFreqTerrB(Int value) {
        }

        public Int getDemodFreqTerrB() {
            return null;
        }

        public HighbandQuality() {
        }
    }

    public static class LowbandOverlayLockStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public LowbandOverlayLockStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.LowbandOverlayLockStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setTtdm(Bool value) {
        }

        public Bool getTtdm() {
            return null;
        }

        public void setS2tdm(Bool value) {
        }

        public Bool getS2tdm() {
            return null;
        }

        public void setS1tdm(Bool value) {
        }

        public Bool getS1tdm() {
            return null;
        }

        public void setPipe(Bool value) {
        }

        public Bool getPipe() {
            return null;
        }

        public void setRawValue(Int value) {
        }

        public Int getRawValue() {
            return null;
        }

        public LowbandOverlayLockStatus() {
        }
    }

    public static class OverlayLockStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public OverlayLockStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.OverlayLockStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {

        }

        public void setTBtdm(Bool value) {
        }

        public Bool getTBtdm() {
            return null;
        }

        public void setS2Btdm(Bool value) {
        }

        public Bool getS2Btdm() {
            return null;
        }

        public void setS1Btdm(Bool value) {
        }

        public Bool getS1Btdm() {
            return null;
        }

        public void setPipeB(Bool value) {
        }

        public Bool getPipeB() {
            return null;
        }

        public void setTAtdm(Bool value) {
        }

        public Bool getTAtdm() {
            return null;
        }

        public void setS2Atdm(Bool value) {
        }

        public Bool getS2Atdm() {
            return null;
        }

        public void setS1Atdm(Bool value) {
        }

        public Bool getS1Atdm() {
            return null;
        }

        public void setPipeA(Bool value) {
        }

        public Bool getPipeA() {
            return null;
        }

        public void setRawValue(Int value) {
        }

        public Int getRawValue() {
            return null;
        }

        public OverlayLockStatus() {
        }
    }

    public static class LockStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public LockStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.LockStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setTerrMcm(Bool value) {
        }

        public Bool getTerrMcm() {
            return null;
        }

        public void setTerrTdm(Bool value) {
        }

        public Bool getTerrTdm() {
            return null;
        }

        public void setS2Qpsk(Bool value) {
        }

        public Bool getS2Qpsk() {
            return null;
        }

        public void setS2Tdm(Bool value) {
        }

        public Bool getS2Tdm() {
            return null;
        }

        public void setS1Qpsk(Bool value) {
        }

        public Bool getS1Qpsk() {
            return null;
        }

        public void setS1Tdm(Bool value) {
        }

        public Bool getS1Tdm() {
            return null;
        }

        public void setRawValue(Int value) {
        }

        public Int getRawValue() {
            return null;
        }

        public LockStatus() {
        }
    }

    public static class TunerStatus {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public TunerStatus(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.TunerStatus obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setPllLock(Bool value) {
        }

        public Bool getPllLock() {
            return null;
        }

        public void setAntDetect(Bool value) {
        }

        public Bool getAntDetect() {
            return null;
        }

        public void setAntUnder(Bool value) {
        }

        public Bool getAntUnder() {
            return null;
        }

        public void setAntOver(Bool value) {
        }

        public Bool getAntOver() {
            return null;
        }

        public void setRfAgc(Bool value) {
        }

        public Bool getRfAgc() {
            return null;
        }

        public void setIfAgc(Bool value) {
        }

        public Bool getIfAgc() {
            return null;
        }

        public void setPulseBlocker(Bool value) {
        }

        public Bool getPulseBlocker() {
            return null;
        }

        public void setRawValue(Int value) {
        }

        public Int getRawValue() {
            return null;
        }

        public TunerStatus() {
        }
    }

    public static class OverlayQuality {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public OverlayQuality(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.OverlayQuality obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setReceiverState(Int value) {
        }

        public Int getReceiverState() {
            return new Int(0, false);
        }

        public void setOberS1A(Double value) {
        }

        public Double getOberS1A() {
            return new Double(0, false);
        }

        public void setOberS2A(Double value) {
        }

        public Double getOberS2A() {
            return null;
        }

        public void setOberTA(Double value) {
        }

        public Double getOberTA() {
            return null;
        }

        public void setOberS1B(Double value) {
        }

        public Double getOberS1B() {
            return null;
        }

        public void setOberS2B(Double value) {
        }

        public Double getOberS2B() {
            return null;
        }

        public void setOberTB(Double value) {
        }

        public Double getOberTB() {
            return null;
        }

        public void setTurboWordErrorRate0A(Double value) {
        }

        public Double getTurboWordErrorRate0A() {
            return null;
        }

        public void setTurboWordErrorRate1A(Double value) {
        }

        public Double getTurboWordErrorRate1A() {
            return null;
        }

        public void setTurboWordErrorRate2A(Double value) {
        }

        public Double getTurboWordErrorRate2A() {
            return null;
        }

        public void setTurboWordErrorRate0B(Double value) {
        }

        public Double getTurboWordErrorRate0B() {
            return null;
        }

        public void setTurboWordErrorRate1B(Double value) {
        }

        public Double getTurboWordErrorRate1B() {
            return null;
        }

        public void setTurboWordErrorRate2B(Double value) {
        }

        public Double getTurboWordErrorRate2B() {
            return null;
        }

        public OverlayQuality() {
        }
    }

    public static class Quality {
        private transient long swigCPtr;
        protected transient boolean swigCMemOwn;

        public Quality(long cPtr, boolean cMemoryOwn) {
        }

        public static long getCPtr(SatDiagnostics.Quality obj) {
            return 0L;
        }

        protected void finalize() {
            this.delete();
        }

        public synchronized void delete() {
        }

        public void setSignalStrengths(Int value) {
        }

        public Int getSignalStrengths() {
            return null;
        }

        public void setTunerStatus(Int value) {
        }

        public Int getTunerStatus() {
            return null;
        }

        public void setEnsaLockStatus(Int value) {
        }

        public Int getEnsaLockStatus() {
            return null;
        }

        public void setEnsbLockStatus(Int value) {
        }

        public Int getEnsbLockStatus() {
            return null;
        }

        public void setBerS1(Double value) {
        }

        public void setBerS2(Double value) {
        }

        public Double getBerS2() {
            return null;
        }

        public void setBerT(Double value) {
        }

        public Double getBerT() {
            return null;
        }

        public void setCn1a(Double value) {
        }

        public Double getCn1a() {
            return null;
        }

        public void setCn1b(Double value) {
        }

        public Double getCn1b() {
            return null;
        }

        public void setCn2a(Double value) {
        }

        public Double getCn2a() {
            return null;
        }

        public void setCn2b(Double value) {
        }

        public Double getCn2b() {
            return null;
        }

        public void setRsw(Double value) {
        }

        public Double getRsw() {
            return null;
        }

        public void setRss(Double value) {
        }

        public Double getRss() {
            return null;
        }

        public void setRst(Double value) {
        }

        public Double getRst() {
            return null;
        }

        public void setTf(Int value) {
        }

        public Int getTf() {
            return null;
        }

        public void setRssi(Int value) {
        }

        public Int getRssi() {
            return null;
        }

        public void Quality() {
        }
    }

}


