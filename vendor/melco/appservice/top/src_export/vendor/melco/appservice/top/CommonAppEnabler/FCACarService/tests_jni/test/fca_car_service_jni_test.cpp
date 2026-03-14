#include <cstring>
#include <gtest/gtest.h>
#include <memory>
#include <type_traits>
#include <unordered_map>

#include "ErrNo.h"
#include "Error.h"
#include "GlobalReference.h"
#include "IVehicleConfigReader.h"
#include "IVehicleInfoClient.h"
#include "IVehicleInfoListener.h"
#include "SubscriptionData.h"
#include "ThreadPool.h"
#include "fca_car_service_jni.h"
#include "fca_car_service_support.h"
#include "libFcaCar.h"
#include <jni.h>

jint JNI_OnLoad(JavaVM* jvm, void*);
void JNI_OnUnload(JavaVM* jvm, void*);

using namespace com::mitsubishielectric::ahu::fcacarservice;

namespace common = com::mitsubishielectric::ahu::common;
namespace iface = com::mitsubishielectric::ahu::fcacarserviceinterface;

std::unique_ptr<JavaVM> mVm = std::make_unique<JavaVM>();
std::unique_ptr<JNIEnv> mEnv = std::make_unique<JNIEnv>();

const static fclib::Config mConfigWithValidityBitIdx {
    fclib::VEH_MODEL_DT, fclib::CAN_ARCHI_TFX_ID::PNET2, fclib::VALIDITYBIT_ID::ATLH_DT};
const static fclib::Config mConfigNoValidityBitIdx {
    fclib::VEH_MODEL_DT, fclib::CAN_ARCHI_TFX_ID::PNET2,
    fclib::VALIDITYBIT_ID::NO_CONFIG_AVAILABLE};

const static float FLOAT_VALUE = 4.2F;
const static int32_t INT_VALUE = 42;
const static int64_t LONG_VALUE = 91'234'567'890;
const static int64_t DEFAULT_CACHE_VALUE = 0L;
const static char* const SOME_MESSAGE_NAME = "SOME_MESSAGE_NAME";
const static char* const SOME_CHANNEL_NAME = "SOME_CHANNEL_NAME";
const static char* const LID_NAME_CONSUMPTION_UNIT = "ConsumptionUnit";
const static char* const LID_NAME_DISTANCE_UNIT = "DistanceUnit";

// expose "private" variables from fca_car_service_jni.cpp to unit tests
namespace com::mitsubishielectric::ahu::fcacarservice {
extern std::unordered_map<int32_t, std::pair<fclib::StructLID*, CacheValue>> gDistanceLidsRawCache;
extern std::unordered_map<int32_t, std::pair<fclib::StructLID*, CacheValue>> gConsumptionRawCache;
}

void initializeFcaCarServiceJni(std::unique_ptr<vidlib::IVehicleInfoClient> vehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>()) {
    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getString(const std::string& key, std::string& value) const
        {
            if (key == "VEHICLE_MODEL") {
                value = fclib::VEH_MODEL_DT;
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }

        virtual int getByte(const std::string& key, uint8_t& value) const {
            if (key == "CAN_ARCHI") {
                value = fclib::CAN_ARCHI_PN;
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }
    };

    jint res = JNI_ERR;

    mVm->mEnv = mEnv.get();
    mEnv->mClass = (jclass) "class";
    mEnv->mMethod = (jmethodID) "method";
    mVm->mAttach = true;
    vidlib::IVehicleInfoClient::sIVehicleInfoClient = std::move(vehicleInfoClient);
    vclib::IVehicleConfigReader::sIVehicleConfigReader =
        std::make_unique<StubIVehicleConfigReader>();

    gDistanceLidsRawCache.clear();
    gConsumptionRawCache.clear();

    res = JNI_OnLoad(mVm.get(), nullptr);

    for (int i = 0; i < fclib::STRUCTLID_COUNT; ++i) {
        gCacheValues[i].lValue = DEFAULT_CACHE_VALUE;
        gCacheValuesValidity[i].lValue = DEFAULT_CACHE_VALUE;
        gCacheInit[i] = false;
    }

    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_EQ(static_cast<int>(fclib::CAN_ARCHI_TFX_ID::PNET2), gConfig -> getCanArchiIdxInt());
    EXPECT_TRUE(gJNIEnv);
}

jint initializeFcaCarServiceJniWithSpecificConfigs(std::string vehModel, uint8_t canArchi) {
    jint res = JNI_ERR;

    // car line empty
    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {

        StubIVehicleConfigReader(std::string vehModel, uint8_t canArchi) : _vehModel(vehModel),
                 _canArchi(canArchi) {}

        ~StubIVehicleConfigReader() {}

        virtual int getString(const std::string& key, std::string& value) const
        {
            if (key == "VEHICLE_MODEL") {
                value = _vehModel;
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }

        virtual int getByte(const std::string& key, uint8_t& value) const {
            if (key == "CAN_ARCHI") {
                value = _canArchi;
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }

        private:
            std::string _vehModel;
            uint8_t _canArchi;
    };

    mVm->mEnv = mEnv.get();
    mEnv->mClass = (jclass) "class";
    mEnv->mMethod = (jmethodID) "method";
    mVm->mAttach = true;
    gConfig = nullptr;
    vidlib::IVehicleInfoClient::sIVehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>();
    vclib::IVehicleConfigReader::sIVehicleConfigReader =
        std::make_unique<StubIVehicleConfigReader>(vehModel, canArchi);

    res = JNI_OnLoad(mVm.get(), nullptr);
    return res;
}

void verifyNoValuesCached() {
    for (int i = 0; i < fclib::STRUCTLID_COUNT; ++i) {
        EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[i].lValue);
        EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValuesValidity[i].lValue);
    }
}

struct StubVehicleInfoClientFloat : public vidlib::IVehicleInfoClient {
    virtual auto subscribeFloat(const std::string& /*channelName*/,
                            const std::string& /*frameName*/,
                            const std::string& signalName)
        -> vidlib::common::SubscriptionResponseStatus
    {
        if (signalName == "FAILED") {
            return vidlib::common::SubscriptionResponseStatus::KEY_NOT_FOUND;
        }
        return vidlib::common::SubscriptionResponseStatus::OK;
    }
};

struct StubVehicleInfoClientInt : public vidlib::IVehicleInfoClient {
    virtual auto subscribeInt(const std::string& /*channelName*/,
                            const std::string& /*frameName*/,
                            const std::string& signalName)
        -> vidlib::common::SubscriptionResponseStatus
    {
        if (signalName == "FAILED") {
            return vidlib::common::SubscriptionResponseStatus::KEY_NOT_FOUND;
        }
        return vidlib::common::SubscriptionResponseStatus::OK;
    }
};

struct StubVehicleInfoClientLong : public vidlib::IVehicleInfoClient {
    virtual auto subscribeInt64(const std::string& /*channelName*/,
                            const std::string& /*frameName*/,
                            const std::string& signalName)
        -> vidlib::common::SubscriptionResponseStatus
    {
        if (signalName == "FAILED") {
            return vidlib::common::SubscriptionResponseStatus::KEY_NOT_FOUND;
        }
        return vidlib::common::SubscriptionResponseStatus::OK;
    }
};

struct StubLid {
    const char* const name;
    const int type;
    const int debounceTimer;
};

struct UnitLid {
    const char* const name;
    const int value;
};

class GStructLidsReplacer {
public:
    explicit GStructLidsReplacer(const fclib::StructLID* customData) {
        // backup
        memcpy(&mBackup[0], &fclib::gStructLIDs[0], mBytesToReplace);
        // replace
        memcpy(&fclib::gStructLIDs[0], customData, mBytesToReplace);
    }

    ~GStructLidsReplacer() {
        // restore
        memcpy(&fclib::gStructLIDs[0], &mBackup[0], mBytesToReplace);
    }
private:
    constexpr static size_t mBytesToReplace {sizeof(fclib::gStructLIDs)};
    fclib::StructLID mBackup[fclib::STRUCTLID_COUNT] {};
};

const static std::vector<UnitLid> gUnitLids {
    {LID_NAME_CONSUMPTION_UNIT, VALUE_CONSUMPTION_UNIT_KMPL},
    {LID_NAME_CONSUMPTION_UNIT, VALUE_CONSUMPTION_UNIT_LP100KM},
    {LID_NAME_CONSUMPTION_UNIT, VALUE_CONSUMPTION_UNIT_MPG_UK},
    {LID_NAME_CONSUMPTION_UNIT, VALUE_CONSUMPTION_UNIT_MPG_US},
    {LID_NAME_DISTANCE_UNIT, VALUE_DISTANCE_UNIT_KM},
    {LID_NAME_DISTANCE_UNIT, VALUE_DISTANCE_UNIT_MI},
};

fclib::StructLID* createUnitDependantStructLid(const std::vector<StubLid>& lids,
    bool initDist = true,
    bool initCons = true) {
    constexpr static fclib::StructLID defLid {
        nullptr,            // const char* _lidName;
        true,               // bool _subscribed;
        {nullptr, nullptr}, // const char* _signal[CAR_LINE_COUNT];
        {nullptr, nullptr}, // const char* _validity[CAR_LINE_COUNT];
        {nullptr, nullptr}, // const char* _message[CAR_LINE_COUNT];
        {nullptr, nullptr}, // const char* _proxyName[CAR_LINE_COUNT];
        {nullptr, nullptr}, // const char* _proxyType[CAR_LINE_COUNT];
        {nullptr, nullptr}, // const char* _channel[CAR_LINE_COUNT];
        {0, 0},             // LidType _type;
        0,                  // int _debounceTimer;
        {nullptr, nullptr}, // const char* _unit[CAR_LINE_COUNT];
        {1.0, 1.0},         // float _unitChangeFactor[CAR_LINE_COUNT];
        {0.0, 0.0},         // float _unitChangeOffset[CAR_LINE_COUNT];
        {0, 0},             // int _bitChangeCount[CAR_LINE_COUNT];
        nullptr,            // const char* _baseArch;
        {nullptr, nullptr}, // int* _bitChangeFrom[CAR_LINE_COUNT];
        {nullptr, nullptr}, // int* _bitChangeTo[CAR_LINE_COUNT];
        1,                  // int _canSignalsCount;
        nullptr             // StructCanSignal* _canSignals;
    };

    constexpr static int canArchiIdx = static_cast<int>(fclib::CAN_ARCHI_TFX_ID::PNET2);

    // static containers, so the stub data is available outside this function
    static std::vector<fclib::StructCanSignal> sSignals {};
    static std::vector<fclib::StructLID> sLids {};

    // reset the stub data
    sSignals.clear();
    sLids.clear();
    sSignals.resize(fclib::STRUCTLID_COUNT);
    sLids.resize(fclib::STRUCTLID_COUNT);

    // setup the stub data
    for (size_t i = 0; i < lids.size(); ++i) {
        sSignals[i]._signal[canArchiIdx] = lids[i].name;
        sSignals[i]._message[canArchiIdx] = SOME_MESSAGE_NAME;
        sSignals[i]._channel[canArchiIdx] = SOME_CHANNEL_NAME;

        sLids[i] = defLid;
        sLids[i]._lidName = lids[i].name;
        sLids[i]._type._tfxType = lids[i].type;
        sLids[i]._debounceTimer = lids[i].debounceTimer;
        sLids[i]._canSignals = &sSignals[i];
    }

    if (initDist == true) {
        // add distance units lid
        size_t distLidIndex = lids.size();
        sSignals[distLidIndex]._signal[canArchiIdx] = LID_NAME_DISTANCE_UNIT;
        sSignals[distLidIndex]._message[canArchiIdx] = SOME_MESSAGE_NAME;
        sSignals[distLidIndex]._channel[canArchiIdx] = SOME_CHANNEL_NAME;
        sLids[distLidIndex] = defLid;
        sLids[distLidIndex]._lidName = LID_NAME_DISTANCE_UNIT;
        sLids[distLidIndex]._type._tfxType = fclib::VALUE_TYPE_INT;
        sLids[distLidIndex]._canSignals = &sSignals[distLidIndex];
    }

    if (initCons == true) {
        // add consumption units lid
        size_t consLidIndex = lids.size() + 1;
        sSignals[consLidIndex]._signal[canArchiIdx] = LID_NAME_CONSUMPTION_UNIT;
        sSignals[consLidIndex]._message[canArchiIdx] = SOME_MESSAGE_NAME;
        sSignals[consLidIndex]._channel[canArchiIdx] = SOME_CHANNEL_NAME;
        sLids[consLidIndex] = defLid;
        sLids[consLidIndex]._lidName = LID_NAME_CONSUMPTION_UNIT;
        sLids[consLidIndex]._type._tfxType = fclib::VALUE_TYPE_INT;
        sLids[consLidIndex]._canSignals = &sSignals[consLidIndex];
    }

    // the sLids is static, so the returned pointer is valid outside this scope
    return sLids.data();
}

void initUnitDependantCaches(const std::vector<StubLid>& lids) {
    VIDListener vidListener;

    for (const auto& lid : lids) {
        if (lid.type == fclib::VALUE_TYPE_INT) {
            vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, lid.name, INT_VALUE);
        } else if (lid.type == fclib::VALUE_TYPE_LONG) {
            vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, lid.name, LONG_VALUE);
        } else {
            vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, lid.name, FLOAT_VALUE);
        }
        if (lid.debounceTimer > 0) {
            std::this_thread::sleep_for(std::chrono::milliseconds {lid.debounceTimer + 5});
        }
    }
}

void testUnitDependantLids(const std::vector<StubLid>& lids) {
    GStructLidsReplacer replacer {createUnitDependantStructLid(lids)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;

    for (const auto& unit : gUnitLids) {
        initUnitDependantCaches(lids);
        for (size_t i = 0; i < lids.size(); ++i) {
            // apply global units to calculate the expected value
            if (unit.name == LID_NAME_CONSUMPTION_UNIT) {
                gCacheConsumptionUnit = unit.value;
            } else {
                gCacheDistanceUnit = unit.value;
            }

            const auto test = [&](auto value) {
                // after execution of GStructLidsReplacer's constructor, the order of lids
                // described in fclib::gStructLIDs[] and gCacheValues[i] is same
                // as in the stubLids vector, so the cross-indexation can be used

                static constexpr auto valueSize = sizeof(value);
                const auto expectedRecalculated = applySpecialCaseForConsumptionAndDistanceUnits(
                    &fclib::gStructLIDs[i], value);

                const auto verify = [&](const auto expected, const auto actual) {
                    #define INFO_FOR_FAILED_TEST \
                        "INFO: " \
                        << "unit.name: " << unit.name \
                        << "; unit.value: " << unit.value \
                        << "; lids[" << i << "].name: " << lids[i].name

                    if (std::is_floating_point_v<decltype(expected)>) {
                        EXPECT_FLOAT_EQ(expected, actual) << INFO_FOR_FAILED_TEST;
                    } else {
                        EXPECT_EQ(expected, actual) << INFO_FOR_FAILED_TEST;
                    }
                };

                if (lids[i].debounceTimer > 0) {
                    // check that the cached value does not change immediately after notification
                    decltype(value) expected {};
                    memcpy(&expected, &gCacheValues[i], valueSize); // gCacheValues is a union
                    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME,
                        unit.name, unit.value);
                    decltype(value) actual {};
                    memcpy(&actual, &gCacheValues[i], valueSize);
                    verify(expected, actual);

                    // check that the cached value changes after expiration of the debounce time
                    std::this_thread::sleep_for(
                        std::chrono::milliseconds {lids[i].debounceTimer + 5});
                    memcpy(&actual, &gCacheValues[i], valueSize);
                    verify(expectedRecalculated, actual);
                } else {
                    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME,
                        unit.name, unit.value);
                    decltype(value) actual {};
                    memcpy(&actual, &gCacheValues[i], valueSize);
                    verify(expectedRecalculated, actual);
                }
            };

            if (lids[i].type == fclib::VALUE_TYPE_FLOAT) {
                test(FLOAT_VALUE);
            } else if (lids[i].type == fclib::VALUE_TYPE_INT) {
                test(INT_VALUE);
            } else { // long type
                test(LONG_VALUE);
            }
        }
    }
}

void testUnitDependantLidsSimple(const std::vector<StubLid>& lids) {
    GStructLidsReplacer replacer {createUnitDependantStructLid(lids)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;
    initUnitDependantCaches(lids);

    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_UK;

    std::vector<float> expectedValues {};
    for (size_t i = 0; i < lids.size(); ++i) {
        expectedValues.push_back(
            applySpecialCaseForConsumptionAndDistanceUnits(&fclib::gStructLIDs[i], FLOAT_VALUE));
    }

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_MPG_UK);
    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_DISTANCE_UNIT,
        VALUE_DISTANCE_UNIT_MI);

    for (size_t i = 0; i < expectedValues.size(); ++i) {
        EXPECT_FLOAT_EQ(expectedValues[i], gCacheValues[i].fValue);
    }
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange)
{
    VIDListener vidListener;
    std::vector<uint8_t> data;
    gConfig = nullptr;

    vidListener.notifyChange("", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_EmptyChannelName)
{
    VIDListener vidListener;
    int32_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_EmptyFrameName)
{
    VIDListener vidListener;
    int32_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_EmptySignalName)
{
    VIDListener vidListener;
    int32_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_InvalidIndex)
{
    VIDListener vidListener;
    int32_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "Test", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_InvalidChannelName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("NotTest", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_InvalidFrameName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("Test", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_InvalidSignalName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("Test", "Test", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_InvalidType)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_float", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Int_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_int", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_IntValidity_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_int_V", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_NotEnum)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;

    vidListener.notifyChangeInt(3, &(fclib::gStructLIDs[3]), data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_CacheEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[3] = false;

    vidListener.notifyChangeInt(3, &(fclib::gStructLIDs[3]), data);
    EXPECT_TRUE(gCacheInit[3]);
    EXPECT_EQ(data, gCacheValues[3].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_CachNotEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[3] = true;
    gCacheValues[3].iValue = data;

    vidListener.notifyChangeInt(3, &(fclib::gStructLIDs[3]), data);
    EXPECT_TRUE(gCacheInit[3]);
    EXPECT_EQ(data, gCacheValues[3].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_FcaCarServiceObj)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[3] = true;
    gCacheValues[3].iValue = data + 1;

    gFcaCarService = GlobalReference<jobject>(
            (jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    vidListener.notifyChangeInt(3, &(fclib::gStructLIDs[3]), data);
    EXPECT_TRUE(gCacheInit[3]);
    EXPECT_EQ(data, gCacheValues[3].iValue);

    gFcaCarService = GlobalReference<jobject>();
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_EnumFailed)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 100;

    vidListener.notifyChangeInt(7, &(fclib::gStructLIDs[7]), data);
    EXPECT_TRUE(gCacheInit[7]);
    EXPECT_EQ(data, gCacheValues[7].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_EnumSuccess)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;

    vidListener.notifyChangeInt(7, &(fclib::gStructLIDs[7]), data);
    EXPECT_TRUE(gCacheInit[7]);
    EXPECT_EQ(2, gCacheValues[7].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeInt_DebounceTimer)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[21] = false;
    gCacheValues[21].iValue = data + 1;

    vidListener.notifyChangeInt(21, &(fclib::gStructLIDs[21]), data);
    sleep(1);
    EXPECT_TRUE(gCacheInit[21]);
    EXPECT_EQ(2, gCacheValues[21].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_EmptyChannelName)
{
    VIDListener vidListener;
    int64_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_EmptyFrameName)
{
    VIDListener vidListener;
    int64_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_EmptySignalName)
{
    VIDListener vidListener;
    int64_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_InvalidIndex)
{
    VIDListener vidListener;
    int64_t data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "Test", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_InvalidChannelName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("NotTest", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_InvalidFrameName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("Test", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_InvalidSignalName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("Test", "Test", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_InvalidType)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_float", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Long_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_long", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_LongValidity_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_long_V", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeLong_NotEnum)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 1;

    vidListener.notifyChangeLong(23, &(fclib::gStructLIDs[23]), data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeLong_CacheEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 1;
    gCacheInit[23] = false;

    vidListener.notifyChangeLong(23, &(fclib::gStructLIDs[23]), data);
    EXPECT_TRUE(gCacheInit[23]);
    EXPECT_EQ(data, gCacheValues[23].lValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeLong_CachNotEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 1;
    gCacheInit[23] = true;
    gCacheValues[23].iValue = data;

    vidListener.notifyChangeLong(23, &(fclib::gStructLIDs[23]), data);
    EXPECT_TRUE(gCacheInit[23]);
    EXPECT_EQ(data, gCacheValues[23].iValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeLong_FcaCarServiceObj)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 1;
    gCacheInit[23] = true;
    gCacheValues[23].lValue = data + 1;

    gFcaCarService =
            GlobalReference<jobject>((jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    vidListener.notifyChangeLong(23, &(fclib::gStructLIDs[23]), data);
    EXPECT_TRUE(gCacheInit[23]);
    EXPECT_EQ(data, gCacheValues[23].lValue);

    gFcaCarService = GlobalReference<jobject>();
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeLong_DebounceTimer)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int64_t data = 1;
    gCacheInit[24] = false;
    gCacheValues[24].lValue = data + 1;

    vidListener.notifyChangeLong(24, &(fclib::gStructLIDs[24]), data);
    sleep(1);
    EXPECT_TRUE(gCacheInit[24]);
    EXPECT_EQ(1, gCacheValues[24].lValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_EmptyChannelName)
{
    VIDListener vidListener;
    float data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_EmptyFrameName)
{
    VIDListener vidListener;
    float data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_EmptySignalName)
{
    VIDListener vidListener;
    float data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_InvalidIndex)
{
    VIDListener vidListener;
    float data = 0;
    gConfig = nullptr;

    vidListener.notifyChange("Test", "Test", "Test", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_InvalidChannelName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0;

    vidListener.notifyChange("NotTest", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_InvalidFrameName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0;

    vidListener.notifyChange("Test", "NotTest", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_InvalidSignalName)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0;

    vidListener.notifyChange("Test", "Test", "NotTest", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_InvalidType)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_int", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_Float_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0.0f;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_float", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChange_FloatValidity_Success)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 0.0f;

    vidListener.notifyChange("Test", "Test", "Test_subscribed_signal_float_V", data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeFloat_NotEnum)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 1.0f;

    vidListener.notifyChangeFloat(4, &(fclib::gStructLIDs[4]), data);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeFloat_CacheEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 1.0f;
    gCacheInit[4] = false;

    vidListener.notifyChangeFloat(4, &(fclib::gStructLIDs[4]), data);
    EXPECT_TRUE(gCacheInit[4]);
    EXPECT_FLOAT_EQ(data, gCacheValues[4].fValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeFloat_CacheNotEmpty)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    float data = 1.0;
    gCacheInit[4] = true;
    gCacheValues[4].fValue = data;

    vidListener.notifyChangeFloat(4, &(fclib::gStructLIDs[4]), data);
    EXPECT_TRUE(gCacheInit[4]);
    EXPECT_FLOAT_EQ(data, gCacheValues[4].fValue);
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeFloat_FcaCarServiceObj)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[4] = true;
    gCacheValues[4].fValue = data;

    gFcaCarService =
            GlobalReference<jobject>((jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    vidListener.notifyChangeFloat(4, &(fclib::gStructLIDs[4]), data);
    EXPECT_TRUE(gCacheInit[4]);
    EXPECT_FLOAT_EQ(data, gCacheValues[4].fValue);

    gFcaCarService = GlobalReference<jobject>();
}

TEST(FcaCarServiceJniTest, VIDListener_notifyChangeFloat_DebounceTimer)
{
    initializeFcaCarServiceJni();

    VIDListener vidListener;
    int32_t data = 1;
    gCacheInit[22] = false;
    gCacheValues[22].fValue = data + 1;

    vidListener.notifyChangeFloat(22, &(fclib::gStructLIDs[22]), data);
    sleep(1);
    EXPECT_TRUE(gCacheInit[22]);
    EXPECT_FLOAT_EQ(data, gCacheValues[22].fValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY_NULLED_SIGNAL, fclib::MSG_VALIDITY_NULLED_SIGNAL,
        fclib::SIG_VALUE_VALIDITY_NULLED_SIG, INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[27].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[27].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Float_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY_NULLED_SIGNAL, fclib::MSG_VALIDITY_NULLED_SIGNAL,
        fclib::SIG_VALUE_VALIDITY_NULLED_SIG, FLOAT_VALUE);

    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValuesValidity[28].fValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[28].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Long_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY_NULLED_SIGNAL, fclib::MSG_VALIDITY_NULLED_SIGNAL,
        fclib::SIG_VALUE_VALIDITY_NULLED_SIG, LONG_VALUE);

    EXPECT_EQ(LONG_VALUE, gCacheValuesValidity[29].lValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[29].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Value)
{
    initializeFcaCarServiceJni();
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE, fclib::MSG_VALUE, fclib::SIG_VALUE,
        INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValues[30].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValuesValidity[30].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Float_Value)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE, fclib::MSG_VALUE, fclib::SIG_VALUE,
        FLOAT_VALUE);

    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValues[31].fValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValuesValidity[31].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Long_Value)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE, fclib::MSG_VALUE, fclib::SIG_VALUE,
        LONG_VALUE);

    EXPECT_EQ(LONG_VALUE, gCacheValues[32].lValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValuesValidity[32].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Value_And_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY_NULLED_SIG,
        fclib::MSG_VALUE_VALIDITY_NULLED_SIG, fclib::SIG_VALUE_VALIDITY_NULLED_SIG, INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[33].iValue);
    EXPECT_EQ(INT_VALUE, gCacheValues[33].iValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Float_Value_And_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;

    VIDListener vidListener;
    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY_NULLED_SIG,
        fclib::MSG_VALUE_VALIDITY_NULLED_SIG, fclib::SIG_VALUE_VALIDITY_NULLED_SIG, FLOAT_VALUE);

    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValuesValidity[34].fValue);
    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValues[34].fValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Long_Value_And_Validity_Nulled_Signal)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY_NULLED_SIG,
        fclib::MSG_VALUE_VALIDITY_NULLED_SIG, fclib::SIG_VALUE_VALIDITY_NULLED_SIG, LONG_VALUE);

    EXPECT_EQ(LONG_VALUE, gCacheValuesValidity[35].lValue);
    EXPECT_EQ(LONG_VALUE, gCacheValues[35].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Nulled_Channel)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(SOME_CHANNEL_NAME, fclib::MSG_NULLED_CHANNEL,
        fclib::SIG_NULLED_CHANNEL, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Nulled_Message)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_NULLED_MESSAGE, SOME_MESSAGE_NAME, fclib::SIG_NULLED_MESSAGE,
        INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Nulled_Channel_And_Message)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME,
        fclib::SIG_NULLED_CHANNEL_MESSAGE, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Mesage_Mismatch)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE, SOME_MESSAGE_NAME, fclib::SIG_VALUE, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Channel_Mismatch)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(SOME_CHANNEL_NAME, fclib::MSG_VALUE, fclib::SIG_VALUE, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Value_And_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY, fclib::MSG_VALUE_VALIDITY,
        fclib::SIG_VALUE_VALIDITY, INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[39].iValue);
    EXPECT_EQ(INT_VALUE, gCacheValues[39].iValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Float_Value_And_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY, fclib::MSG_VALUE_VALIDITY,
        fclib::SIG_VALUE_VALIDITY, FLOAT_VALUE);

    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValuesValidity[40].fValue);
    EXPECT_FLOAT_EQ(FLOAT_VALUE, gCacheValues[40].fValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Long_Value_And_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALUE_VALIDITY, fclib::MSG_VALUE_VALIDITY,
        fclib::SIG_VALUE_VALIDITY, LONG_VALUE);

    EXPECT_EQ(LONG_VALUE, gCacheValuesValidity[41].lValue);
    EXPECT_EQ(LONG_VALUE, gCacheValues[41].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY, fclib::MSG_VALIDITY, fclib::SIG_VALUE_VALIDITY,
        INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[42].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[42].iValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Float_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY, fclib::MSG_VALIDITY, fclib::SIG_VALUE_VALIDITY,
        FLOAT_VALUE);

    EXPECT_EQ(FLOAT_VALUE, gCacheValuesValidity[43].fValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[43].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Long_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY, fclib::MSG_VALIDITY, fclib::SIG_VALUE_VALIDITY,
        LONG_VALUE);

    EXPECT_EQ(LONG_VALUE, gCacheValuesValidity[44].lValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[44].lValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Int_Validity_Invalid_Validity_Bit_Idx)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigNoValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY, fclib::MSG_VALIDITY, fclib::SIG_VALUE_VALIDITY,
        INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Nulled_Validity)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_NULLED_VALIDITY, fclib::MSG_NULLED_VALIDITY,
        fclib::SIG_VALUE_VALIDITY, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Validity_Mismatch)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_VALIDITY_MISMATCH, fclib::MSG_VALIDITY_MISMATCH,
            fclib::SIG_VALUE_VALIDITY, INT_VALUE);

    verifyNoValuesCached();
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Same_Validity_Diff_Signals)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_SAME_VALIDITY_DIFF_SIGNALS,
        fclib::MSG_SAME_VALIDITY_DIFF_SIGNALS, fclib::SIG_VALUE_VALIDITY_FOR_SEVERAL_SIGNALS,
        INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[47].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[47].iValue);
    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[48].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[48].iValue);
}

TEST(FcaCarServiceJniTest, findLidByCanSignalAndType_Same_Validity_Diff_Signals_One_Validity_Null)
{
    initializeFcaCarServiceJni();
    gConfig = &mConfigWithValidityBitIdx;
    VIDListener vidListener;

    vidListener.notifyChange(fclib::CH_SAME_V_DIFF_S_ONE_V_IS_NULL,
        fclib::MSG_SAME_V_DIFF_S_ONE_V_IS_NULL, fclib::SIG_VALUE_VALIDITY_FOR_SEVERAL_SIGNALS,
        INT_VALUE);

    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[49].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[49].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValuesValidity[50].iValue);
    EXPECT_EQ(INT_VALUE, gCacheValues[50].iValue);
    EXPECT_EQ(INT_VALUE, gCacheValuesValidity[51].iValue);
    EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[51].iValue);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_GetEnv_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // GetEnv failed
    vm->mEnv = nullptr;
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_ERR, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_FindClass_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // FindClass failed
    vm->mEnv = env.get();
    env->mClass = nullptr;
    env->mMethod = nullptr;
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_ERR, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_AttachCurrentThread_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // AttachCurrentThread failed
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = false;
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_ERR, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_VIDClient_Create_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // VIDClient create failed
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = true;
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_ERR, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_VehicleConfigReader_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // vclib::IVehicleConfigReader create failed
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = true;
    vidlib::IVehicleInfoClient::sIVehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>();
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_ERR, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_CarLine_Get_Failed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // get car line form VehicleConfig failed
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = true;
    vidlib::IVehicleInfoClient::sIVehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>();
    vclib::IVehicleConfigReader::sIVehicleConfigReader =
        std::make_unique<vclib::IVehicleConfigReader>();
    gConfig = nullptr; // reset to default value

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_CarLine_Get_Empty)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // car line empty
    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getString(const std::string& key, std::string& value) const
        {
            if (key == "VEHICLE_MODEL") {
                value = "";
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }
    };
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = true;
    gConfig = nullptr; // reset to default value
    vidlib::IVehicleInfoClient::sIVehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>();
    vclib::IVehicleConfigReader::sIVehicleConfigReader =
        std::make_unique<StubIVehicleConfigReader>();

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_CarLine_Info_NotFound)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint res = JNI_ERR;

    // car line empty
    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getString(const std::string& key, std::string& value) const
        {
            if (key == "VEHICLE_MODEL") {
                value = "Test";
                return common::Error::ERR_SUCCESS;
            }
            return common::Error::ERR_FAILED;
        }
    };
    vm->mEnv = env.get();
    env->mClass = (jclass) "class";
    env->mMethod = (jmethodID) "method";
    vm->mAttach = true;
    gConfig = nullptr;
    vidlib::IVehicleInfoClient::sIVehicleInfoClient =
        std::make_unique<vidlib::IVehicleInfoClient>();
    vclib::IVehicleConfigReader::sIVehicleConfigReader =
        std::make_unique<StubIVehicleConfigReader>();

    res = JNI_OnLoad(vm.get(), nullptr);
    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_CarLine_Info_DJD2_Supported)
{
    jint res = initializeFcaCarServiceJniWithSpecificConfigs(
            fclib::VEH_MODEL_DJ_D2, fclib::CAN_ARCHI_PN);

    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_TRUE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_CarLine_Index_NotFound)
{
    jint res = initializeFcaCarServiceJniWithSpecificConfigs("500BEV", fclib::CAN_ARCHI_ATL);
    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_FALSE(gConfig);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_ConsumptionAndDistanceUnitsFailed)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();

    // car line empty
    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(int32_t value)
            : mValue(value)
        {
        }

        virtual auto get(const std::string& channelName,
                         const std::string& frameName,
                         const std::string& signalName,
                         int32_t& data)
            -> vidlib::common::GetResponseStatus
        {
            data = mValue;
            return vidlib::common::GetResponseStatus::OK;
        }

        int32_t mValue;
    };

    jint res = initializeFcaCarServiceJniWithSpecificConfigs(
            fclib::VEH_MODEL_DT25, fclib::CAN_ARCHI_ATLH);

    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_TRUE(gConfig);
    EXPECT_TRUE(gJNIEnv);
}

TEST(FcaCarServiceJniTest, JNI_OnLoad_Success)
{
    std::unique_ptr<JavaVM> vm = std::make_unique<JavaVM>();
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();

    // car line empty
    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        virtual auto subscribeInt(const std::string& /*channelName*/,
                                const std::string& /*frameName*/,
                                const std::string& signalName)
            -> vidlib::common::SubscriptionResponseStatus
        {
            if (signalName == "FAILED") {
                return vidlib::common::SubscriptionResponseStatus::KEY_NOT_FOUND;
            }
            return vidlib::common::SubscriptionResponseStatus::OK;
        }

        virtual auto subscribeFloat(const std::string& /*channelName*/,
                                    const std::string& /*frameName*/,
                                    const std::string& signalName)
            -> vidlib::common::SubscriptionResponseStatus
        {
            if (signalName == "FAILED") {
                return vidlib::common::SubscriptionResponseStatus::KEY_NOT_FOUND;
            }
            return vidlib::common::SubscriptionResponseStatus::OK;
        }
    };

    jint res = initializeFcaCarServiceJniWithSpecificConfigs(
            fclib::VEH_MODEL_DT25, fclib::CAN_ARCHI_ATLH);

    EXPECT_EQ(JNI_VERSION_1_6, res);
    EXPECT_TRUE(gConfig);
    EXPECT_TRUE(gJNIEnv);
}

TEST(FcaCarServiceJniTest, JNI_JNI_OnUnload_Success)
{
    initializeFcaCarServiceJni();

    JNI_OnUnload(mVm.get(), nullptr);
    EXPECT_FALSE(gVCRreader);
    EXPECT_FALSE(gVIDClient);
    EXPECT_FALSE(gJavaThread);
    EXPECT_FALSE(gJavaVM);
}

TEST(FcaCarServiceJniTest, JNI_create_Success)
{
    initializeFcaCarServiceJni();

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_create(
            mEnv.get(), (jobject) "FcaCarService");
    EXPECT_TRUE(gFcaCarService);

    JNI_OnUnload(mVm.get(), nullptr);
    EXPECT_FALSE(gVCRreader);
    EXPECT_FALSE(gVIDClient);
    EXPECT_FALSE(gJavaThread);
    EXPECT_FALSE(gJavaVM);
}

TEST(FcaCarServiceJniTest, JNI_destroy_Success)
{
    initializeFcaCarServiceJni();

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_destroy(
            mEnv.get(), (jobject) "FcaCarService");
    EXPECT_FALSE(gFcaCarService);

    JNI_OnUnload(mVm.get(), nullptr);
    EXPECT_FALSE(gVCRreader);
    EXPECT_FALSE(gJavaThread);
    EXPECT_FALSE(gJavaVM);
}

TEST(FcaCarServiceJniTest, JNI_setInt_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    gConfig = nullptr;

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(
        env.get(), (jobject) "FcaCarService", 0, 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setInt_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(
            mEnv.get(), (jobject) "FcaCarService", 9999, 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setInt_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;
    int32_t value = 0;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(int32_t& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const int32_t /*data*/)
            -> vidlib::common::SetResponseStatus
        {
            return vidlib::common::SetResponseStatus::KEY_NOT_FOUND;
        }

        int32_t& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 3 - valid LID with signal name
    gFcaCarService = GlobalReference<jobject>(
            (jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(
            mEnv.get(), (jobject) "FcaCarService", 3, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(0, value);

    gFcaCarService = GlobalReference<jobject>();

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(
            mEnv.get(), (jobject) "FcaCarService", 3, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(0, value);
}

TEST(FcaCarServiceJniTest, JNI_setInt_Successs)
{
    jint errNo = iface::ErrNo::ERR_OK;
    int32_t value = 0;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(int32_t& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const int32_t data)
            -> vidlib::common::SetResponseStatus
        {
            mValue = data;
            return vidlib::common::SetResponseStatus::OK;
        }

        int32_t& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 3 - valid LID with signal name
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(
            mEnv.get(), (jobject) "FcaCarService", 3, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_setLong_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    gConfig = nullptr;

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(
        env.get(), (jobject) "FcaCarService", 0, 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setLong_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(
            mEnv.get(), (jobject) "FcaCarService", 9999, 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setLong_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;
    int64_t value = 0;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(int64_t& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const int64_t /*data*/)
            -> vidlib::common::SetResponseStatus
        {
            return vidlib::common::SetResponseStatus::KEY_NOT_FOUND;
        }

        int64_t& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 23 - valid LID with signal name
    gFcaCarService = GlobalReference<jobject>(
            (jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(
            mEnv.get(), (jobject) "FcaCarService", 23, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(0, value);

    gFcaCarService = GlobalReference<jobject>();

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(
            mEnv.get(), (jobject) "FcaCarService", 23, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(0, value);
}

TEST(FcaCarServiceJniTest, JNI_setLong_Successs)
{
    jint errNo = iface::ErrNo::ERR_OK;
    int64_t value = 0;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(int64_t& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const int64_t data)
            -> vidlib::common::SetResponseStatus
        {
            mValue = data;
            return vidlib::common::SetResponseStatus::OK;
        }

        int64_t& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 23 - valid LID with signal name
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(
            mEnv.get(), (jobject) "FcaCarService", 23, 100, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_setFloat_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    gConfig = nullptr;
    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(
        env.get(), (jobject) "FcaCarService", 0, 0.0f, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setFloat_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(
            mEnv.get(), (jobject) "FcaCarService", 9999, 0.0f, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_setFloat_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;
    float value = 0.0f;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(float& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const float /*data*/)
            -> vidlib::common::SetResponseStatus
        {
            return vidlib::common::SetResponseStatus::KEY_NOT_FOUND;
        }

        float& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 4 - valid LID with signal name
    gFcaCarService = GlobalReference<jobject>(
            (jobject)0x55AA, mVm.get(), [](JavaVM*, jobject obj) {});

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(
            mEnv.get(), (jobject) "FcaCarService", 4, 100.0f, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(0.0f, value);

    gFcaCarService = GlobalReference<jobject>();

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(
            mEnv.get(), (jobject) "FcaCarService", 4, 100.0f, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(0.0f, value);
}

TEST(FcaCarServiceJniTest, JNI_setFloat_Successs)
{
    jint errNo = iface::ErrNo::ERR_OK;
    float value = 0.0f;

    struct StubVehicleInfoClient : public vidlib::IVehicleInfoClient {
        StubVehicleInfoClient(float& value)
            : mValue(value)
        {
        }

        virtual auto set(const std::string& /*channelName*/,
                         const std::string& /*frameName*/,
                         const std::string& /*signalName*/,
                         const float data)
            -> vidlib::common::SetResponseStatus
        {
            mValue = data;
            return vidlib::common::SetResponseStatus::OK;
        }

        float& mValue;
    };

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClient>(value));

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 4 - valid LID with signal name
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(
            mEnv.get(), (jobject) "FcaCarService", 4, 100.0f, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(100.0f, value);
}

TEST(FcaCarServiceJniTest, JNI_getInt_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    gConfig = nullptr;

    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
        env.get(), (jobject) "FcaCarService", 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getInt_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", 9999, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getInt_Proxy_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& /*value*/) const
        {
            return common::Error::ERR_FAILED;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 5;

    // 5 - valid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getInt_ProxyByte_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();
    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 5;

    // 5 - valid LID for Byte
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_getInt_ProxyInt_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 9;

    // 9 - valid LID for Int
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_getInt_Type_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientFloat>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 4;
    gCacheInit[LID] = false;

    // 4 - valid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getInt_Cache_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientInt>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 3;
    gCacheInit[LID] = false;

    // 3 - valid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getInt_Cache_Invalid)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 3;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].iValue = VALUE;
    gCacheValuesValidity[LID].iValue = 1;

    // 3 - valid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_INVALID, errNo);
    //EXPECT_EQ(VALUE, value);
}

TEST(FcaCarServiceJniTest, JNI_getInt_Cache_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 3;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].iValue = VALUE;
    gCacheValuesValidity[LID].iValue = 0;

    // 3 - valid LID
    jint value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(VALUE, value);
}

TEST(FcaCarServiceJniTest, JNI_getLong_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    gConfig = nullptr;

    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
        env.get(), (jobject) "FcaCarService", 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", 9999, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_Proxy_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getLong(const std::string& /*key*/, int64_t& /*value*/) const
        {
            return common::Error::ERR_FAILED;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 25;

    // 25 - valid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_ProxyByte_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 25;

    // 25 - valid LID for Byte
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_getLong_ProxyInt_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 26;

    // 26 - valid LID for Int
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(100, value);
}

TEST(FcaCarServiceJniTest, JNI_getLong_Type_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientFloat>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 4;
    gCacheInit[LID] = false;

    // 4 - valid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_Cache_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientLong>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 23;
    gCacheInit[LID] = false;

    // 23 - valid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_Cache_Invalid)
{
    jint errNo = iface::ErrNo::ERR_OK;

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 23;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].lValue = VALUE;
    gCacheValuesValidity[LID].lValue = 1;

    // 23 - valid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_INVALID, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getLong_Cache_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 23;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].lValue = VALUE;
    gCacheValuesValidity[LID].lValue = 0;

    // 23 - valid LID
    jlong value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_EQ(VALUE, value);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;
    gConfig = nullptr;

    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
        env.get(), (jobject) "FcaCarService", 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_InvalidLID)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", 9999, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_Proxy_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& /*value*/) const
        {
            return common::Error::ERR_FAILED;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 6;

    // 6 - valid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_ProxyByte_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 6;

    // 6 - valid LID for Byte
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(100.0f, value);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_ProxyInt_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();
    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 10;

    // 10 - valid LID for Int
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(100.0f, value);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_Type_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientInt>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 3;
    gCacheInit[LID] = false;

    // 3 - valid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_Cache_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni(std::make_unique<StubVehicleInfoClientFloat>());

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 4;
    gCacheInit[LID] = false;

    // 4 - valid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_GENERIC, errNo);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_Cache_Invalid)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 4;
    const float VALUE = 100.0f;
    gCacheInit[LID] = true;
    gCacheValues[LID].fValue = VALUE;
    gCacheValuesValidity[LID].fValue = 1.0f;

    // 4 - valid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_INVALID, errNo);
    //EXPECT_FLOAT_EQ(VALUE, value);
}

TEST(FcaCarServiceJniTest, JNI_getFloat_Cache_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };
    const int LID = 4;
    const float VALUE = 100.0f;
    gCacheInit[LID] = true;
    gCacheValues[LID].fValue = VALUE;
    gCacheValuesValidity[LID].fValue = 0.0f;

    // 4 - valid LID
    jfloat value = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(
            mEnv.get(), (jobject) "FcaCarService", LID, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
    EXPECT_FLOAT_EQ(VALUE, value);
}

TEST(FcaCarServiceJniTest, JNI_checkLid_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jint errNo = iface::ErrNo::ERR_OK;

    gConfig = nullptr;
    env->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_checkLid(
        env.get(), (jobject) "FcaCarService", 0, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_checkLid_Failed)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 9999 - invalid LID
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_checkLid(
            mEnv.get(), (jobject) "FcaCarService", 9999, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_NOSUPPORT, errNo);
}

TEST(FcaCarServiceJniTest, JNI_checkLid_Success)
{
    jint errNo = iface::ErrNo::ERR_OK;

    initializeFcaCarServiceJni();

    mEnv->mSetIntFieldFunc = [&errNo](jobject, jfieldID, jint value) -> void { errNo = value; };

    // 1 - valid LID with signal name
    Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_checkLid(
            mEnv.get(), (jobject) "FcaCarService", 3, (jobject) "ErrNo");
    EXPECT_EQ(iface::ErrNo::ERR_OK, errNo);
}

TEST(FcaCarServiceJniTest, JNI_toMPG_US)
{
    // int
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    EXPECT_EQ(0, toMPG_US(0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_EQ((int)(12 * 2.35215), toMPG_US(12));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_EQ((int)(235.215 / 12), toMPG_US(12));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_UK;
    EXPECT_EQ((int)(12 / 1.20095), toMPG_US(12));
    // float
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    EXPECT_FLOAT_EQ(0.0, toMPG_US(0.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_FLOAT_EQ(12.0 * 2.35215, toMPG_US(12.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_FLOAT_EQ(235.215 / 12.0, toMPG_US(12.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_UK;
    EXPECT_FLOAT_EQ(12.0 / 1.20095, toMPG_US(12.0));
}

TEST(FcaCarServiceJniTest, JNI_toKMPL)
{
    // int
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    EXPECT_EQ(0, toKMPL(0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_EQ((int)(100.0 / 12), toKMPL(12));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_UK;
    EXPECT_EQ((int)(12 / 2.82481), toKMPL(12));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_US;
    EXPECT_EQ((int)(12 / 2.35215), toKMPL(12));
    // float
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    EXPECT_FLOAT_EQ(0.0, toKMPL(0.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_FLOAT_EQ(100.0 / 12.0, toKMPL(12.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_UK;
    EXPECT_FLOAT_EQ(12.0 / 2.82481, toKMPL(12.0));
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_MPG_US;
    EXPECT_FLOAT_EQ(12.0 / 2.35215, toKMPL(12.0));
}

TEST(FcaCarServiceJniTest, JNI_toMI)
{
    // int
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    EXPECT_EQ(0, toMI(0));
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_EQ((int)(12 / 1.60934449789), toMI(12));
    // float
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    EXPECT_FLOAT_EQ(0.0, toMI(0.0));
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_FLOAT_EQ(12.0 / 1.60934449789, toMI(12.0));
}

TEST(FcaCarServiceJniTest, JNI_toKM)
{
    // int
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    EXPECT_EQ(0, toKM(0));
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_EQ((int)(12 * 1.60934449789), toKM(12));
    // float
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    EXPECT_FLOAT_EQ(0.0, toKM(0.0));
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_FLOAT_EQ(12.0 * 1.60934449789, toKM(12.0));
}

TEST(FcaCarServiceJniTest, JNI_applySpecialCaseForConsumptionAndDistanceUnits)
{
    fclib::StructLID _s = {"null",    true,      {nullptr}, {nullptr}, {nullptr},
                           {nullptr}, {nullptr}, {nullptr},
                           {fclib::VALUE_TYPE_INT, fclib::VALUE_TYPE_INT}, 0,
                           {nullptr}, {1.0},     {0.0},     {0},
                           "",        {nullptr}, {nullptr}};

    // int
    _s._lidName = "A_MPG";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_EQ((int)(12 * 2.35215), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "B_MPG";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_EQ((int)(12 * 2.35215), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "A_KMpL";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_EQ((int)(100.0 / 12), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "B_KMpL";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_EQ((int)(100.0 / 12), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "A_Total_Dist_Miles";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_EQ((int)(12 / 1.60934449789), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "B_Total_Dist_Miles";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_EQ((int)(12 / 1.60934449789), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "A_Total_Dist_Kilometers";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_EQ((int)(12 * 1.60934449789), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "B_Total_Dist_Kilometers";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_EQ((int)(12 * 1.60934449789), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));
    _s._lidName = "Gas_Range";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_EQ((int)(12 * 1.60934449789), applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12));

    // float
    _s._lidName = "A_MPG";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_FLOAT_EQ(12.0 * 2.35215, applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "B_MPG";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    EXPECT_FLOAT_EQ(12 * 2.35215, applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "A_KMpL";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_FLOAT_EQ(100.0 / 12.0, applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "B_KMpL";
    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_LP100KM;
    EXPECT_FLOAT_EQ(100.0 / 12.0, applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "A_Total_Dist_Miles";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_FLOAT_EQ(12.0 / 1.60934449789,
                    applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "B_Total_Dist_Miles";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_KM;
    EXPECT_FLOAT_EQ(12.0 / 1.60934449789,
                    applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "A_Total_Dist_Kilometers";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_FLOAT_EQ(12.0 * 1.60934449789,
                    applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "B_Total_Dist_Kilometers";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_FLOAT_EQ(12.0 * 1.60934449789,
                    applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
    _s._lidName = "Gas_Range";
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;
    EXPECT_FLOAT_EQ(12.0 * 1.60934449789,
                    applySpecialCaseForConsumptionAndDistanceUnits(&_s, 12.0));
}

TEST(FcaCarServiceJniTest, JNI_isSupportedConsumptionUnit)
{
    EXPECT_FALSE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_SNA));
    EXPECT_TRUE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED));
    EXPECT_TRUE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_KMPL));
    EXPECT_TRUE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_LP100KM));
    EXPECT_TRUE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_MPG_UK));
    EXPECT_TRUE(isSupportedConsumptionUnit(VALUE_CONSUMPTION_UNIT_MPG_US));
    EXPECT_FALSE(isSupportedConsumptionUnit(9999));
}

TEST(FcaCarServiceJniTest, JNI_isSupportedDistanceUnit)
{
    EXPECT_TRUE(isSupportedDistanceUnit(VALUE_DISTANCE_UNIT_NOT_SUPPORTED));
    EXPECT_TRUE(isSupportedDistanceUnit(VALUE_DISTANCE_UNIT_KM));
    EXPECT_TRUE(isSupportedDistanceUnit(VALUE_DISTANCE_UNIT_MI));
    EXPECT_FALSE(isSupportedDistanceUnit(9999));
}

TEST(FcaCarServiceJniTest, JNI_applyUnits)
{
    fclib::StructLID _null = {"null",    true,      {nullptr}, {nullptr}, {nullptr},
                              {nullptr}, {nullptr}, {nullptr},
                              {fclib::VALUE_TYPE_INT, fclib::VALUE_TYPE_INT}, 0,
                              {nullptr}, {1.0},     {0.0},     {0},
                              "",        {nullptr}, {nullptr}};
    fclib::StructLID _consumption = {"ConsumptionUnit",
                                     true,
                                     {nullptr},
                                     {nullptr},
                                     {nullptr},
                                     {nullptr},
                                     {nullptr},
                                     {nullptr},
                                     {fclib::VALUE_TYPE_INT, fclib::VALUE_TYPE_INT},
                                     0,
                                     {nullptr},
                                     {1.0},
                                     {0.0},
                                     {0},
                                     "",
                                     {nullptr},
                                     {nullptr}};
    fclib::StructLID _distance = {"DistanceUnit",
                                  true,
                                  {nullptr},
                                  {nullptr},
                                  {nullptr},
                                  {nullptr},
                                  {nullptr},
                                  {nullptr},
                                  {fclib::VALUE_TYPE_INT, fclib::VALUE_TYPE_INT},
                                  0,
                                  {nullptr},
                                  {1.0},
                                  {0.0},
                                  {0},
                                  "",
                                  {nullptr},
                                  {nullptr}};

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    applyUnits(&_null, 0);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED, gCacheConsumptionUnit);
    EXPECT_EQ(VALUE_DISTANCE_UNIT_NOT_SUPPORTED, gCacheDistanceUnit);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    applyUnits(&_consumption, VALUE_CONSUMPTION_UNIT_KMPL);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_KMPL, gCacheConsumptionUnit);
    EXPECT_EQ(VALUE_DISTANCE_UNIT_NOT_SUPPORTED, gCacheDistanceUnit);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    applyUnits(&_consumption, 9999);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED, gCacheConsumptionUnit);
    EXPECT_EQ(VALUE_DISTANCE_UNIT_NOT_SUPPORTED, gCacheDistanceUnit);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    applyUnits(&_distance, VALUE_DISTANCE_UNIT_KM);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED, gCacheConsumptionUnit);
    EXPECT_EQ(VALUE_DISTANCE_UNIT_KM, gCacheDistanceUnit);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
    applyUnits(&_distance, 9999);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED, gCacheConsumptionUnit);
    EXPECT_EQ(VALUE_DISTANCE_UNIT_NOT_SUPPORTED, gCacheDistanceUnit);
}

TEST(FcaCarServiceJniTest, JNI_isValidCarLineIdx)
{
    gConfig = nullptr;
    EXPECT_FALSE(isValidConfig());
    initializeFcaCarServiceJni();
    EXPECT_TRUE(isValidConfig());
    gConfig = nullptr;
    EXPECT_FALSE(isValidConfig());
}

TEST(FcaCarServiceJniTest, JNI_getLidByEnum)
{
    initializeFcaCarServiceJni();
    EXPECT_FALSE(getLidByEnum(-1));
    EXPECT_FALSE(getLidByEnum(fclib::STRUCTLID_COUNT));
    EXPECT_TRUE(getLidByEnum(13));
    EXPECT_TRUE(getLidByEnum(14));
    EXPECT_TRUE(getLidByEnum(15));
    EXPECT_TRUE(getLidByEnum(16));
}

TEST(FcaCarServiceJniTest, JNI_get_BadArg)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jobject idx_lid = (jobject)0x55AA;

    env->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };
    env->mClass = (jclass) "class";
    gConfig = nullptr;

    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
        env.get(), (jobject) "LidDataProviderService", (jstring) nullptr);
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CarLine_Unknown)
{
    std::unique_ptr<JNIEnv> env = std::make_unique<JNIEnv>();
    jobject idx_lid = (jobject)0x55AA;

    env->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };
    env->mClass = (jclass) "class";
    gConfig = nullptr;

    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
        env.get(), (jobject) "LidDataProviderService", (jstring) "");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_LID_Unknown)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "XXXX");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyInt_Failed)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& /*value*/) const
        {
            return common::Error::ERR_FAILED;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    // "subscribed_signal_proxy_byte_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_byte_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyByteInt_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_byte_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_byte_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyIntInt_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_int_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_int_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheInt_Failed)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 3;
    gCacheInit[LID] = false;

    // "subscribed_signal_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheInt_Invalid)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 3;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].iValue = VALUE;
    gCacheValuesValidity[LID].iValue = 1;

    // "subscribed_signal_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheInt_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    const int LID = 3;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].iValue = VALUE;
    gCacheValuesValidity[LID].iValue = 0;

    // "subscribed_signal_int" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_int");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyByteLong_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_byte_long" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_byte_long");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyIntLong_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_int_long" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_int_long");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheLong_Failed)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 23;
    gCacheInit[LID] = false;

    // "subscribed_signal_long" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_long");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheLong_Invalid)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 23;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].lValue = VALUE;
    gCacheValuesValidity[LID].lValue = 1;

    // "subscribed_signal_long" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_long");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheLong_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    const int LID = 23;
    const int VALUE = 100;
    gCacheInit[LID] = true;
    gCacheValues[LID].lValue = VALUE;
    gCacheValuesValidity[LID].lValue = 0;

    // "subscribed_signal_long" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_long");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyFloat_Failed)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& /*value*/) const
        {
            return common::Error::ERR_FAILED;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    // "subscribed_signal_proxy_byte_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_byte_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyByteFloat_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getByte(const std::string& /*key*/, uint8_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_byte_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_byte_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_ProxyIntFloat_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    struct StubIVehicleConfigReader : public vclib::IVehicleConfigReader {
        virtual int getInt(const std::string& /*key*/, int32_t& value) const
        {
            value = 100;
            return common::Error::ERR_SUCCESS;
        }
    };
    gVCRreader = std::make_unique<StubIVehicleConfigReader>();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    // "subscribed_signal_proxy_int_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService",
            (jstring) "subscribed_signal_proxy_int_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheFloat_Failed)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 4;
    gCacheInit[LID] = false;

    // "subscribed_signal_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheFloat_Invalid)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        return idx_lid;
    };

    const int LID = 4;
    const float VALUE = 100.0;
    gCacheInit[LID] = true;
    gCacheValues[LID].fValue = VALUE;
    gCacheValuesValidity[LID].fValue = 1.0f;

    // "subscribed_signal_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_get_CacheFloat_Success)
{
    jobject idx_lid = (jobject)0x55AA;

    initializeFcaCarServiceJni();

    mEnv->mNewObjectFunc = [&idx_lid](jclass clazz, jmethodID method) -> jobject {
        if (clazz && std::string("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue") == (const char *)clazz
            && method && std::string("<init>") == (const char *)method) {
            return idx_lid;
        }
        return nullptr;
    };

    const int LID = 4;
    const float VALUE = 100.0;
    gCacheInit[LID] = true;
    gCacheValues[LID].fValue = VALUE;
    gCacheValuesValidity[LID].fValue = 0.0f;

    // "subscribed_signal_float" - valid LID
    jobject lid = Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(
            mEnv.get(), (jobject) "LidDataProviderService", (jstring) "subscribed_signal_float");
    EXPECT_EQ(idx_lid, lid);
}

TEST(FcaCarServiceJniTest, JNI_DebounceTimer_Add)
{
    int last = 0;
    gDebounceTimer.add(1, std::chrono::milliseconds(1), [&last]() -> void { last = 1; });
    gDebounceTimer.add(1, std::chrono::milliseconds(100), [&last]() -> void { last = 2; });
    gDebounceTimer.add(1, std::chrono::milliseconds(0), [&last]() -> void { last = 3; });
    sleep(1);
    gDebounceTimer.add(1, std::chrono::milliseconds(2000), [&last]() -> void { last = 4; });
    sleep(1);
    gDebounceTimer.add(1, std::chrono::milliseconds(100), [&last]() -> void { last = 5; });
    sleep(1);
}

TEST(FcaCarServiceJniTest, JNI_SubscriptionData)
{
    initializeFcaCarServiceJni();
    SubscriptionData data;

    ASSERT_EQ(static_cast<size_t>(fclib::STRUCTLID_COUNT), data.size());
    for (size_t i = 0; i < data.size(); ++i) {
        ASSERT_EQ(data.getStatus(i), getUnspecifiedStatus());
    }

    uint8_t enumSize =
        static_cast<uint8_t>(vidcommon::SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT) + 1;
    for (size_t i = 0; i < data.size(); ++i) {
        vidcommon::SubscriptionResponseStatus status =
            static_cast<vidcommon::SubscriptionResponseStatus>(i % enumSize);
        data.storeStatus(i, status);
        ASSERT_EQ(data.getStatus(i), static_cast<SubscriptionResponseStatusExt>(status));
    }

    ASSERT_EQ(data.getStatus(-1), getUnspecifiedStatus());
    ASSERT_EQ(data.getStatus(data.size()), getUnspecifiedStatus());
    ASSERT_EQ(data.getStatus(data.size() + 1), getUnspecifiedStatus());

    enumSize =
            static_cast<uint8_t>(vidcommon::SubscriptionResponseStatus::SUBSCRIBE_TIMEOUT) + 1;
    data.storeStatus(-1, vidcommon::SubscriptionResponseStatus::CUSTOM_UNSPECIFIED);
    for (size_t i = 0; i < data.size(); ++i) {
        vidcommon::SubscriptionResponseStatus status =
            static_cast<vidcommon::SubscriptionResponseStatus>(i % enumSize);
        ASSERT_EQ(data.getStatus(i), static_cast<SubscriptionResponseStatusExt>(status));
    }
    data.storeStatus(data.size(), vidcommon::SubscriptionResponseStatus::CUSTOM_UNSPECIFIED);
    data.storeStatus(data.size() + 1,
        vidcommon::SubscriptionResponseStatus::CUSTOM_UNSPECIFIED);
    for (size_t i = 0; i < data.size(); ++i) {
        vidcommon::SubscriptionResponseStatus status =
            static_cast<vidcommon::SubscriptionResponseStatus>(i % enumSize);
        ASSERT_EQ(data.getStatus(i), static_cast<SubscriptionResponseStatusExt>(status));
    }

    // Just coverage
    SubscriptionData* pData = new SubscriptionData();
    delete pData;
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_Basic_Case)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_A_KMPL, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_KMPL, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_A_TOTAL_DIST_MILES, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_A_TOTAL_DIST_KILOMETERS, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_TOTAL_DIST_MILES, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_TOTAL_DIST_KILOMETERS, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_GAS_RANGE, fclib::VALUE_TYPE_INT, 0},
    };

    testUnitDependantLids(stubLids);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_Long_Type)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_LONG, 0}, // consumption
        {LID_NAME_GAS_RANGE, fclib::VALUE_TYPE_LONG, 0}, // distance
    };

    testUnitDependantLids(stubLids);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_Debounce_Timer)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 333},
    };

    testUnitDependantLids(stubLids);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Prior_Notification)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
    };

    GStructLidsReplacer replacer {createUnitDependantStructLid(stubLids)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;

    const float expected = gCacheValues[0].fValue;

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_KMPL);

    EXPECT_FLOAT_EQ(expected, gCacheValues[0].fValue);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Distance_Unit_Lid)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_GAS_RANGE, fclib::VALUE_TYPE_INT, 0},
    };

    GStructLidsReplacer replacer {createUnitDependantStructLid(stubLids, false, true)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;
    initUnitDependantCaches(stubLids);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;

    const float expectedConsumption = applySpecialCaseForConsumptionAndDistanceUnits(
        &fclib::gStructLIDs[0], FLOAT_VALUE);
    const int expectedDistance = gCacheValues[1].iValue;

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_KMPL);
    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_DISTANCE_UNIT,
        VALUE_DISTANCE_UNIT_MI);

    EXPECT_FLOAT_EQ(expectedConsumption, gCacheValues[0].fValue);
    EXPECT_EQ(expectedDistance, gCacheValues[1].iValue);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Consumption_Unit_Lid)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_GAS_RANGE, fclib::VALUE_TYPE_INT, 0},
    };

    GStructLidsReplacer replacer {createUnitDependantStructLid(stubLids, true, false)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;
    initUnitDependantCaches(stubLids);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;

    const float expectedConsumption = gCacheValues[0].fValue;
    const int expectedDistance = applySpecialCaseForConsumptionAndDistanceUnits(
        &fclib::gStructLIDs[1], INT_VALUE);

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_KMPL);
    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_DISTANCE_UNIT,
        VALUE_DISTANCE_UNIT_MI);

    EXPECT_FLOAT_EQ(expectedConsumption, gCacheValues[0].fValue);
    EXPECT_EQ(expectedDistance, gCacheValues[1].iValue);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Unit_Lids)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_GAS_RANGE, fclib::VALUE_TYPE_INT, 0},
    };

    GStructLidsReplacer replacer {createUnitDependantStructLid(stubLids, false, false)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;
    initUnitDependantCaches(stubLids);

    gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_KMPL;
    gCacheDistanceUnit = VALUE_DISTANCE_UNIT_MI;

    const float expectedConsumption = gCacheValues[0].fValue;
    const int expectedDistance = gCacheValues[1].iValue;

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_KMPL);
    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_DISTANCE_UNIT,
        VALUE_DISTANCE_UNIT_MI);

    EXPECT_FLOAT_EQ(expectedConsumption, gCacheValues[0].fValue);
    EXPECT_EQ(expectedDistance, gCacheValues[1].iValue);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Unit_Dependant_Lids)
{
    const static std::vector<StubLid> stubLids {};

    GStructLidsReplacer replacer {createUnitDependantStructLid(stubLids)};
    initializeFcaCarServiceJni();
    VIDListener vidListener;

    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_CONSUMPTION_UNIT,
        VALUE_CONSUMPTION_UNIT_MPG_UK);
    vidListener.notifyChange(SOME_CHANNEL_NAME, SOME_MESSAGE_NAME, LID_NAME_DISTANCE_UNIT,
        VALUE_DISTANCE_UNIT_MI);

    EXPECT_EQ(VALUE_DISTANCE_UNIT_MI, gCacheValues[0].iValue);
    EXPECT_EQ(VALUE_CONSUMPTION_UNIT_MPG_UK, gCacheValues[1].iValue);

    for (size_t i = 2; i < fclib::STRUCTLID_COUNT; ++i) {
        EXPECT_EQ(DEFAULT_CACHE_VALUE, gCacheValues[i].lValue);
    }
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Distance_Lids)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_A_KMPL, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_MPG, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_KMPL, fclib::VALUE_TYPE_FLOAT, 0},
    };

    testUnitDependantLidsSimple(stubLids);
}

TEST(FcaCarServiceJniTest, renotifyUnitDependantLids_No_Consumption_Lids)
{
    const static std::vector<StubLid> stubLids {
        {LID_NAME_A_TOTAL_DIST_MILES, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_A_TOTAL_DIST_KILOMETERS, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_TOTAL_DIST_MILES, fclib::VALUE_TYPE_FLOAT, 0},
        {LID_NAME_B_TOTAL_DIST_KILOMETERS, fclib::VALUE_TYPE_FLOAT, 0},
    };

    testUnitDependantLidsSimple(stubLids);
}
