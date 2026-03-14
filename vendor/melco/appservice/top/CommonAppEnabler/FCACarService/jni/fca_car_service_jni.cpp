/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

/*
 * Created by Pavlo Samko on 25-JUL-2019
 */

#include "fca_car_service_jni.h"
#include "ErrNo.h"
#include "GlobalReference.h"
#include "fca_car_service_init_log.h"
#include "fca_car_service_log.h"
#include "fca_car_service_log_constants.h"
#include "fca_car_service_support.h"
#include <jni.h>

#include "Error.h"
#include "IVehicleConfigReader.h"
#include "IVehicleInfoClient.h"
#include "IVehicleInfoListener.h"
#include "Log.h"
#include "SubscriptionData.h"
#include "ThreadPool.h"
#include "libFcaCar.h"
#include "libVehicleConfig.h"
#include "libVehicleInfoLog.h"
#include "libMelcoCommon.h"
#include <algorithm>
#include <array>
#include <cstdint>
#include <cstring>
#include <memory>
#include <mutex>
#include <optional>
#include <condition_variable>
#include <chrono>
#include <string>
#include <thread>
#include <vector>
#include <map>
#include <unordered_map>
#include <utility>

using com::mitsubishielectric::ahu::common::ThreadPool;

using namespace com::mitsubishielectric::ahu::common;
using namespace com::mitsubishielectric::ahu::fcacarservice;

namespace ErrNo = com::mitsubishielectric::ahu::fcacarserviceinterface::ErrNo;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace fcacarservice {

void InitializeFcaCarServiceLogMessages()
{
    // clang-format off
    const LogMessageFormats logMessages = {
        {FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG,         "Lid struct not found or signal name not present: LID = %d\n", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_PROXY_LID_I,                        "Return proxy value (from VehicleConfigDaemon): lid %d val %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt32("value")}},
        {FCSLog::LOG_ID_PROXY_LID_F,                        "Return proxy value (from VehicleConfigDaemon): lid %d val %f\n", {DisplayTypeDecInt32("LID"), DisplayTypeFloat("value")}},
        {FCSLog::LOG_ID_GET_PROXY_VALUE_FAILED,             "Get value from proxy failed: lid %d\n", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_CACHE_LID_I,                        "Return cache value: lid %d val %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt32("value")}},
        {FCSLog::LOG_ID_CACHE_LID_F,                        "Return cache value: lid %d val %f\n", {DisplayTypeDecInt32("LID"), DisplayTypeFloat("value")}},
        {FCSLog::LOG_ID_GET_CACHE_VALUE_FAILED,             "Get value from cache failed: lid %d\n", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_TSET_I,                             "_setInt(): lid %d value %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt32("value")}},
        {FCSLog::LOG_ID_TSET_F,                             "_setFloat(): lid %d value %f\n", {DisplayTypeDecInt32("LID"), DisplayTypeFloat("value")}},
        {FCSLog::LOG_ID_CREATE,                             "_create()\n"},
        {FCSLog::LOG_ID_DESTROY,                            "_destroy()\n"},
        {FCSLog::LOG_ID_CHECK,                              "_checkLid(): lid %d\n", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_NOTIFY_CHANGE_BAD_ARGS,             "notifyChange() Bad argument(s)\n"},
        {FCSLog::LOG_ID_NOTIFY_TCHANGED_I,                  "int value changed: lid %d value %d, valid %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt32("value"), DisplayTypeDecInt32("valid")}},
        {FCSLog::LOG_ID_NOTIFY_TCHANGED_F,                  "float value changed: lid %d value %f, valid %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeFloat("value"), DisplayTypeDecInt32("valid")}},
        {FCSLog::LOG_ID_TSET_L,                             "_setLong(): lid %d value %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt64("value")}},
        {FCSLog::LOG_ID_NOTIFY_TCHANGED_L,                  "long value changed: lid %d value %d, valid %d\n", {DisplayTypeDecInt32("LID"), DisplayTypeDecInt64("value"), DisplayTypeDecInt32("valid")}},
        {FCSLog::LOG_ID_INVALID_CONFIG,                     "The configuration is invalid (check CAN archi/Veh model)"},
        {FCSLog::LOG_ID_GET_LID_TYPE,                       "_getLidType(): lid %d\n", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_INVALID_LID_INDEX,                  "SubscriptionData: invalid lid %d", {DisplayTypeDecInt32("LID")}},
        {FCSLog::LOG_ID_SUBSCRIPTION_STORE_STATUS,          "SubscriptionData: store: signal %s(idx: %d), status: %d",
            {DisplayTypeString(16, "signal name"), DisplayTypeDecInt32("LID idx"), DisplayType(4, "0x4000", DisplayType::Type::enum_type, 1)}},
        {FCSLog::LOG_ID_SUBSCRIPTION_GET_STATUS,            "SubscriptionData: get: signal %s(idx: %d), status: %d",
            {DisplayTypeString(16, "signal name"), DisplayTypeDecInt32("LID idx"), DisplayType(4, "0x4000", DisplayType::Type::enum_type, 1)}},
        {FCSLog::LOG_ID_SUBSCRIPTION_UNSPECIFIED_STATUS,    "SubscriptionData: unspecified status signal %s(idx: %d)",
            {DisplayTypeString(16, "signal name"), DisplayTypeDecInt32("LID idx")}},
        {FCSLog::LOG_ID_SUBSCRIPTION_INVALID_STATUS,        "SubscriptionData: signal %s(idx: %d), invalid status: %d",
            {DisplayTypeString(16, "signal name"), DisplayTypeDecInt32("LID idx"), DisplayType(4, "0x4000", DisplayType::Type::enum_type, 1)}},
        {FCSLog::LOG_ID_GET_CAN_CONFIG,                    "_getCanConfig()\n"},
        {FCSLog::LOG_ID_CHOSEN_VEH_LINE,                    "Determined VEHICLE_LINE: %d\n", {DisplayTypeDecUInt8("VEHICLE_LINE")}},
        {FCSLog::LOG_ID_GET_VEH_LINE_FAILED,                "Failed to determine VEHICLE_LINE\n",},
        {FCSLog::LOG_ID_NOTIFY_VALIDITY_I, "notifyChangeValidityInt: lid %d, data %d",
                {DisplayTypeDecInt32("lid"), DisplayTypeDecInt32("data")}},
        {FCSLog::LOG_ID_NOTIFY_VALIDITY_L, "notifyChangeValidityLong: lid %d, data %d",
                {DisplayTypeDecInt32("lid"), DisplayTypeDecInt64("data")}},
        {FCSLog::LOG_ID_NOTIFY_VALIDITY_F, "notifyChangeValidityFloat: lid %d, data %f",
                {DisplayTypeDecInt32("lid"), DisplayTypeFloat("data")}},
        {FCSLog::LOG_ID_GET_LID_VALUE_NAME_NOT_FOUND, "getLidValue: not found: %s",
            {DisplayTypeString(FCSLogConst::TAG_SIZE_32_CHARS, "lidName")}}
    };
    // clang-format on

    InitializeFunctionID(FunctionID::fca_car_service_jni, logMessages);
}

void TerminateFcaCarServiceLogMessages() { TerminateFunctionID(FunctionID::fca_car_service_jni); }

// Java VM used to get an JNI interface
// NOTE: we do not create Java VM, we only attach our worker thread to the VM from the main thread,
// therefore, we call neither CreateJavaVM nor DestroyJavaVM.
JavaVM* gJavaVM = nullptr;

// JNI interface that is used to call Java methods from native code.
// Initialized at JNI_OnLoad along with a worker thread.
// NOTE: it should not be used directly, all Java calls should be done from the Java thread.
JNIEnv* gJNIEnv = nullptr;

// Pointers to the FcaCarService callback
// methods that are used to forward C++ calls to the java side. We cache these pointers in
// JNI_OnLoad call since calling FindClass from a native thread will use the "system" class loader
// and therefore will fail to find app-specific classes.
// FindClass calls made from JNI_OnLoad will use the class loader associated with the function that
// called System.loadLibrary and therefore it can find FcaCarService class.
jmethodID gOnSetFailedMethod = nullptr;
jmethodID gOnIntChangeMethod = nullptr;
jmethodID gOnLongChangeMethod = nullptr;
jmethodID gOnFloatChangeMethod = nullptr;

// Worker thread attached to Java VM used to call java methods.
std::shared_ptr<ThreadPool> gJavaThread;

// Pointer to the FcaCarService
GlobalReference<jobject> gFcaCarService;
std::mutex gFcaCarServiceMutex;

const fclib::Config* gConfig = nullptr;

std::vector<bool> gCacheInit(fclib::STRUCTLID_COUNT, false);
std::array<CacheValue, fclib::STRUCTLID_COUNT> gCacheValues;
std::array<CacheValue, fclib::STRUCTLID_COUNT> gCacheValuesValidity; // 0 - OK, other - invalid
int32_t gCacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
int32_t gCacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
std::mutex gCacheMutex;
SubscriptionData gSubscriptionData;

const uint8_t CAN_CONFIG_BYTE_INVALID = 0xFF;
uint8_t gCachedCanArchiByte = CAN_CONFIG_BYTE_INVALID;

using LidCacheMap = std::unordered_map<int32_t, std::pair<fclib::StructLID*, CacheValue>>;
LidCacheMap gDistanceLidsRawCache;
LidCacheMap gConsumptionRawCache;

// utils
const int LID_INVALID = -1;

int getStructLidIdx(fclib::StructLID* lid)
{
     return lid != nullptr ? lid - fclib::gStructLIDs : LID_INVALID;
}

bool checkSubscription(fclib::StructLID* lid, JNIEnv* env, jobject& errNo, jfieldID& errNoCodeField)
{
    int lidIdx = getStructLidIdx(lid);
    if (LID_INVALID == lidIdx || env == nullptr) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_LID_INDEX, lidIdx);
        return false;
    }
    const SubscriptionResponseStatusExt status = gSubscriptionData.getStatus(lidIdx);

    if (status != SubscriptionResponseStatusExt::OK) {
        if (status == SubscriptionResponseStatusExt::KEY_NOT_FOUND) {
            env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
            return false;
        } else if (status == getUnspecifiedStatus()) {
            std::string signalName;
            signalName = getSignalName(lidIdx, signalName);
            MLOGW(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_SUBSCRIPTION_UNSPECIFIED_STATUS,
                signalName.c_str(), lidIdx);
        } else {
            std::string signalName;
            signalName = getSignalName(lidIdx, signalName);
            MLOGW(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_SUBSCRIPTION_INVALID_STATUS,
                signalName.c_str(), lidIdx, static_cast<uint8_t>(status));
        }
    }
    return true;
}

bool is_Connected_Services_Presence_supported(const fclib::StructLID* const structLID)
{
    // NOTE: the function doesn't take into account the source of signal (PROXI or CAN)
    bool result = true;
    if (!strcmp(structLID->_lidName, "Connected_Services_Presence") &&
            gConfig->vehModel != fclib::VEH_MODEL_RU) {
        result = false;
    }
    return result;
}

// DebounceTimer

void DebounceTimer::Worker::operator()() {
    std::unique_lock<std::mutex> lock(m_timer->m_mutex);

    while(true) {
        int lid = -1;
        std::chrono::steady_clock::time_point timeOut;
        {
            auto now = std::chrono::steady_clock::now();
            timeOut = now + std::chrono::milliseconds(1000);
            // search nearest debounce data
            auto i = m_timer->m_data.begin();
            while (i != m_timer->m_data.end()) {
                if (i->second.timeOut <= now) {
                    i->second.callBack();
                    m_timer->m_data.erase(i++);
                    continue;
                }
                if (i->second.timeOut <= timeOut) {
                    timeOut = i->second.timeOut;
                    lid = i->first;
                }
                ++i;
            }
            // mark in progress
            if (lid != -1) {
                m_timer->m_data.at(lid).inProgress = true;
            }
        }

        bool doit = (m_timer->m_event.wait_until(lock, timeOut) == std::cv_status::timeout);
        if (m_timer->m_stopFlag) {
            break;
        }

        if (lid != -1) {
            auto i = m_timer->m_data.find(lid);
            if (i != m_timer->m_data.end() && i->second.inProgress) {
                i->second.inProgress = false;
                if (doit) {
                    i->second.callBack();
                    m_timer->m_data.erase(i);
                }
            }
        }
    }
}

void DebounceTimer::add(int lid, std::chrono::milliseconds t, std::function<void ()> cb)
{
    std::unique_lock<std::mutex> lock(m_mutex);

    auto now = std::chrono::steady_clock::now();
    auto i = m_data.find(lid);
    if (i != m_data.end()) {
        m_data.at(lid) = DebounceTimer::Data(now + t, cb);
    }
    else {
        m_data.emplace(lid, DebounceTimer::Data(now + t, cb));
    }

    m_event.notify_all();
}

// Debounce timer global object
DebounceTimer gDebounceTimer;

bool isSupportedConsumptionUnit(int32_t value)
{
    switch (value) {
    case VALUE_CONSUMPTION_UNIT_SNA:
        return false;
    case VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED: // internal
    case VALUE_CONSUMPTION_UNIT_KMPL:
    case VALUE_CONSUMPTION_UNIT_LP100KM:
    case VALUE_CONSUMPTION_UNIT_MPG_UK:
    case VALUE_CONSUMPTION_UNIT_MPG_US:
        return true;
    }
    return false;
}

bool isSupportedDistanceUnit(int32_t value)
{
    switch (value) {
    case VALUE_DISTANCE_UNIT_NOT_SUPPORTED: // internal
    case VALUE_DISTANCE_UNIT_KM:
    case VALUE_DISTANCE_UNIT_MI:
        return true;
    }
    return false;
}

ChangedUnits applyUnits(fclib::StructLID* structLID, const int32_t value)
{
    ChangedUnits ret = ChangedUnits::NONE;

    if (!strcmp("ConsumptionUnit", structLID->_lidName)) {
        if (isSupportedConsumptionUnit(value)) {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            gCacheConsumptionUnit = value;
            ret = ChangedUnits::CONSUMPTION;
        }
    }
    else if (!strcmp("DistanceUnit", structLID->_lidName)) {
        if (isSupportedDistanceUnit(value)) {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            gCacheDistanceUnit = value;
            ret = ChangedUnits::DISTANCE;
        }
    }

    return ret;
}

bool isValidConfig()
{
    /**
     * This first check for nullptr should be enough for runtime since the Parser guarantees it
     * (its static configuration output) that all the indexes are valid if the existing config
     * entry is detected (!= nullptr). But to avoid Coverity issues, the rest of checks are added.
     */
    return (gConfig != nullptr) &&
            ((gConfig->getCanArchiIdxInt() >= 0) &&
                    (gConfig->getCanArchiIdxInt() < fclib::CAN_ARCHI_COUNT)) &&
            ((gConfig->getValidityBitIdxInt() >= 0) &&
                    (gConfig->getValidityBitIdxInt() < fclib::VALIDITYBIT_CONFIGS_COUNT));
}

// check whether LID has any CAN signal available for the given CAN ARCHI
bool isCanSignalAvailable(fclib::StructLID* lid)
{
    if (!isValidConfig()) {
        return false;
    }

    for (int i = 0; i < lid->_canSignalsCount; ++i) {
        if (lid->_canSignals[i]._signal[gConfig->getCanArchiIdxInt()] &&
            lid->_canSignals[i]._message[gConfig->getCanArchiIdxInt()] &&
            lid->_canSignals[i]._channel[gConfig->getCanArchiIdxInt()]) {
            return true;
        }
    }

    return false;
}

fclib::StructLID* getLidByEnum(int lid)
{
    if (lid >= 0 && lid < fclib::STRUCTLID_COUNT) {
        fclib::StructLID* result = fclib::gStructLIDs + lid;
        if (isCanSignalAvailable(result)) {
            return result;
        }
    }
    return nullptr;
}

const char* getSignalNameByEnum(int lid, int signalIdx)
{
    fclib::StructLID* structLid = getLidByEnum(lid);
    if (structLid == nullptr
        || signalIdx < 0 || signalIdx >= structLid->_canSignalsCount
        || !isValidConfig())
        return nullptr;

    return structLid->_canSignals[signalIdx]._signal[gConfig->getCanArchiIdxInt()];
}

fclib::StructLID* getLidByName(const std::string& name)
{
    for (fclib::StructLID *it = fclib::gStructLIDs,
                          *end = fclib::gStructLIDs + fclib::STRUCTLID_COUNT;
                          it != end; ++it) {
        if (it->_lidName
                && name == it->_lidName
                && isCanSignalAvailable(it)) {
            return it;
        }
    }
    return nullptr;
}

// This structure is used to store the determined information regarding the LID
// (CAN signal, validity bit status) that has been notified about value update.
struct StructUpdatedLID {
    fclib::StructLID* lid;
    int lidIndex;
    bool isValidityBitSignal;

    StructUpdatedLID(fclib::StructLID* lid, int lidIndex) {
        this->lid = lid;
        this->lidIndex = lidIndex;
        this->isValidityBitSignal = false;
    }
};

// This function performs a lookup for LID considering multiple CAN signals and validity bit signal.
// The StructUpdatedLID::_lid = nullptr is returned if there is no CAN signal or validity bit is found.
std::vector<StructUpdatedLID> findLidByCanSignalAndType(const std::string& channelName,
                                           const std::string& frameName,
                                           const std::string& signalName,
                                           const int type) {
    std::vector<StructUpdatedLID> res;

    if (!isValidConfig()) {
        return res;
    }

    for (fclib::StructLID *it = fclib::gStructLIDs,
                          *end = fclib::gStructLIDs + fclib::STRUCTLID_COUNT;
                          it != end; ++it) {
        if (!it->_subscribed) {
            continue;
        }

        for (int i = 0; i < it->_canSignalsCount; ++i) {
            if (it->_type._tfxType == type &&
                it->_canSignals[i]._channel[gConfig->getCanArchiIdxInt()] &&
                it->_canSignals[i]._channel[gConfig->getCanArchiIdxInt()] == channelName &&
                it->_canSignals[i]._message[gConfig->getCanArchiIdxInt()] &&
                it->_canSignals[i]._message[gConfig->getCanArchiIdxInt()] == frameName) {

                StructUpdatedLID lidData(it, (int)(it - fclib::gStructLIDs));

                if (it->_canSignals[i]._signal[gConfig->getCanArchiIdxInt()]
                        && signalName == it->_canSignals[i]._signal[gConfig->getCanArchiIdxInt()]) {
                    lidData.isValidityBitSignal = false;
                    res.push_back(lidData);
                } else if (gConfig->validityBitIdx != fclib::VALIDITYBIT_ID::NO_CONFIG_AVAILABLE
                        && it->_validity[gConfig->getValidityBitIdxInt()]
                        && signalName == it->_validity[gConfig->getValidityBitIdxInt()]) {
                    lidData.isValidityBitSignal = true;
                    res.push_back(lidData);
                }
            }
        }
    }

    return res;
}

void VIDListener::notifyChange(const std::string& /*channelName*/,
                               const std::string& /*frameName*/,
                               const std::string& /*signalName*/,
                               const std::vector<uint8_t> /*data*/) {}

void VIDListener::notifyChange(const std::string& channelName,
                               const std::string& frameName,
                               const std::string& signalName,
                               const int32_t data)
{
    if (channelName.empty() || frameName.empty() || signalName.empty()) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_CHANGE_BAD_ARGS);
        return;
    }

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return;
    }

    std::vector<StructUpdatedLID> updatedLids = findLidByCanSignalAndType(channelName, frameName,
        signalName, fclib::VALUE_TYPE_INT);

    for (auto& lid : updatedLids) {
        if (lid.lid != nullptr) {
            if (!lid.isValidityBitSignal) {
                notifyChangeInt(lid.lidIndex, lid.lid, data);
            } else {
                notifyChangeValidityInt(lid.lidIndex, lid.lid, data);
            }
        }
    }
}

void VIDListener::notifyChange(const std::string& channelName,
                               const std::string& frameName,
                               const std::string& signalName,
                               const int64_t data)
{
    if (channelName.empty() || frameName.empty() || signalName.empty()) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_CHANGE_BAD_ARGS);
        return;
    }

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return;
    }

    std::vector<StructUpdatedLID> updatedLids = findLidByCanSignalAndType(channelName, frameName,
        signalName, fclib::VALUE_TYPE_LONG);

    for (auto& lid : updatedLids) {
        if (lid.lid != nullptr) {
            if (!lid.isValidityBitSignal) {
                notifyChangeLong(lid.lidIndex, lid.lid, data);
            } else {
                notifyChangeValidityLong(lid.lidIndex, lid.lid, data);
            }
        }
    }
}

bool lidIndexIsInRange(int32_t idx) {
    return idx >= 0 && idx < fclib::STRUCTLID_COUNT;
}

class NotifyChangeIntCallback {
public:
    NotifyChangeIntCallback(int32_t lid, int32_t value) : mLid(lid), mValue(value) {}

    NotifyChangeIntCallback() = delete;
    NotifyChangeIntCallback(const NotifyChangeIntCallback&) = default;
    NotifyChangeIntCallback(NotifyChangeIntCallback&&) = default;
    NotifyChangeIntCallback& operator=(const NotifyChangeIntCallback&) = default;
    NotifyChangeIntCallback& operator=(NotifyChangeIntCallback&&) = default;

    void operator() () const {
        if (lidIndexIsInRange(mLid) == false) {
            // Do nothing - this case is (almost) impossible. This is here for Coverity.
            return;
        }

        bool valid = true;
        {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            if (!gCacheInit[mLid]) {
                gCacheInit[mLid] = true;
            }
            gCacheValues[mLid].iValue = mValue;
            valid = (gCacheValuesValidity[mLid].iValue == fclib::VALID_DATA_INDICATOR_INT32);
        }
        auto l = [](int lid, int value, bool valid) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_TCHANGED_I, lid, value,
                valid ? 1 : 0);
            GlobalReference<jobject> obj;
            {
                std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
                obj = gFcaCarService;
            }
            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnIntChangeMethod, lid, value, (jboolean)valid);
            }
        };
        gJavaThread->push(l, mLid, mValue, valid);
    }

private:
    const int32_t mLid;
    const int32_t mValue;
};

class NotifyChangeLongCallback {
public:
    NotifyChangeLongCallback(int32_t lid, int64_t value) : mLid(lid), mValue(value) {}

    NotifyChangeLongCallback() = delete;
    NotifyChangeLongCallback(const NotifyChangeLongCallback&) = default;
    NotifyChangeLongCallback(NotifyChangeLongCallback&&) = default;
    NotifyChangeLongCallback& operator=(const NotifyChangeLongCallback&) = default;
    NotifyChangeLongCallback& operator=(NotifyChangeLongCallback&&) = default;

    void operator() () const {
        if (lidIndexIsInRange(mLid) == false) {
            // Do nothing - this case is (almost) impossible. This is here for Coverity.
            return;
        }

        bool valid = true;
        {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            if (!gCacheInit[mLid]) {
                gCacheInit[mLid] = true;
            }
            gCacheValues[mLid].lValue = mValue;
            valid = (gCacheValuesValidity[mLid].lValue == fclib::VALID_DATA_INDICATOR_INT64);
        }
        auto l = [](int lid, int64_t value, bool valid) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_TCHANGED_L, lid, value,
                    valid ? 1 : 0);
            GlobalReference<jobject> obj;
            {
                std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
                obj = gFcaCarService;
            }
            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnLongChangeMethod, lid, value, (jboolean)valid);
            }
        };
        gJavaThread->push(l, mLid, mValue, valid);
    }

private:
    const int32_t mLid;
    const int64_t mValue;
};

class NotifyChangeFloatCallback {
public:
    NotifyChangeFloatCallback(int32_t lid, float value) : mLid(lid), mValue(value) {}

    NotifyChangeFloatCallback() = delete;
    NotifyChangeFloatCallback(const NotifyChangeFloatCallback&) = default;
    NotifyChangeFloatCallback(NotifyChangeFloatCallback&&) = default;
    NotifyChangeFloatCallback& operator=(const NotifyChangeFloatCallback&) = default;
    NotifyChangeFloatCallback& operator=(NotifyChangeFloatCallback&&) = default;

    void operator() () const {
        if (lidIndexIsInRange(mLid) == false) {
            // Do nothing - this case is (almost) impossible. This is here for Coverity.
            return;
        }

        bool valid = true;
        {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            if (!gCacheInit[mLid]) {
                gCacheInit[mLid] = true;
            }
            gCacheValues[mLid].fValue = mValue;
            valid = gCacheValuesValidity[mLid].fValue == fclib::VALID_DATA_INDICATOR_FLOAT;
        }
        auto l = [](int lid, float value, bool valid) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_TCHANGED_F, lid, value,
                valid ? 1 : 0);
            GlobalReference<jobject> obj;
            {
                std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
                obj = gFcaCarService;
            }
            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnFloatChangeMethod, lid, value, (jboolean)valid);
            }
        };
        gJavaThread->push(l, mLid, mValue, valid);
    }

private:
    const int32_t mLid;
    const float mValue;
};

template<typename T>
void updateUnitDependantCache(const int32_t lid, const T data) {
    auto found = gDistanceLidsRawCache.find(lid);
    if (found == gDistanceLidsRawCache.end()) {
        found = gConsumptionRawCache.find(lid);
    }

    // found is always not equal to gDistanceLidsRawCache.end() due to the above condition
    // so the only check needed is one against gConsumptionRawCache.end()
    if (found != gConsumptionRawCache.end()) {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        found->second.second.lValue = 0;
        memcpy(&found->second.second.lValue, &data, sizeof(T));
    }
}

void renotifyUnitDependantLids(const LidCacheMap& lids) {
    for (const auto& lid : lids) {
        if (lidIndexIsInRange(lid.first) == false) {
            // Skip the not-in-range LID. This case is (almost) impossible. It is here for Coverity.
            continue;
        }

        bool isCached = false;
        CacheValue cache {};

        {
            // NotifyChange...Callback classes lock same mutex, so, to avoid deadlock
            // the gCacheMutex shall be released before calling a callback
            std::unique_lock<std::mutex> lock(gCacheMutex);
            isCached = gCacheInit[lid.first];
            cache = lid.second.second;
        }

        if (isCached) {
            const int32_t lidIdx = lid.first;
            const fclib::StructLID* const structLid = lid.second.first;
            std::function<void()> callback;

            switch (structLid->_type._tfxType) {
                case fclib::VALUE_TYPE_INT:
                    callback = NotifyChangeIntCallback {lidIdx,
                        applySpecialCaseForConsumptionAndDistanceUnits(structLid, cache.iValue)};
                    break;
                case fclib::VALUE_TYPE_LONG:
                    callback = NotifyChangeLongCallback {lidIdx,
                        applySpecialCaseForConsumptionAndDistanceUnits(structLid, cache.lValue)};
                    break;
                case fclib::VALUE_TYPE_FLOAT:
                    callback = NotifyChangeFloatCallback {lidIdx,
                        applySpecialCaseForConsumptionAndDistanceUnits(structLid, cache.fValue)};
                    break;
                default:
                    continue;
            }

            if (structLid->_debounceTimer > 0) {
                gDebounceTimer.add(lidIdx, std::chrono::milliseconds(structLid->_debounceTimer),
                    callback);
            } else {
                callback();
            }
        }
    }
}

void VIDListener::notifyChange(const std::string& channelName,
                               const std::string& frameName,
                               const std::string& signalName,
                               const float data)
{
    if (channelName.empty() || frameName.empty() || signalName.empty()) {
        MLOGE(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_CHANGE_BAD_ARGS);
        return;
    }

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return;
    }

    std::vector<StructUpdatedLID> updatedLids = findLidByCanSignalAndType(channelName, frameName,
        signalName, fclib::VALUE_TYPE_FLOAT);

    for (auto& lid : updatedLids) {
        if (lid.lid != nullptr) {
            if (!lid.isValidityBitSignal) {
                notifyChangeFloat(lid.lidIndex, lid.lid, data);
            } else {
                notifyChangeValidityFloat(lid.lidIndex, lid.lid, data);
            }
        }
    }
}

void VIDListener::notifyChangeInt(int lid, fclib::StructLID* structLID, const int32_t data)
{
    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return;
    }

    int32_t value = data;

    /// INFO: apply "convert enum"
    const int bitChangeCount = structLID->_bitChangeCount[gConfig->getCanArchiIdxInt()];
    if (bitChangeCount > 0) {
        for (int i = 0; i < bitChangeCount; ++i) {
            if (structLID->_bitChangeFrom[gConfig->getCanArchiIdxInt()][i] == value) {
                value = structLID->_bitChangeTo[gConfig->getCanArchiIdxInt()][i];
                break;
            }
        }
    }

    /// INFO: 2 line signal name feature
    applySpecialCaseForConnectedServicesPresence(structLID, value);

    /// INFO: cache unit-dependant lids before recalculation
    updateUnitDependantCache(lid, value);

    /// INFO: apply "special case"
    value = applySpecialCaseForConsumptionAndDistanceUnits(structLID, value);

    /// INFO: Update "ConsumptionUnit" and "DistanceUnit"
    ChangedUnits changedUnits = applyUnits(structLID, value);

    const NotifyChangeIntCallback cb {lid, value};

    if (structLID->_debounceTimer > 0) {
        gDebounceTimer.add(lid, std::chrono::milliseconds(structLID->_debounceTimer), cb);
    } else {
        cb();
    }

    if (changedUnits != ChangedUnits::NONE) {
        if (changedUnits == ChangedUnits::CONSUMPTION) {
            renotifyUnitDependantLids(gConsumptionRawCache);
        } else {
            renotifyUnitDependantLids(gDistanceLidsRawCache);
        }
    }
}

void VIDListener::notifyChangeValidityInt(int lid, fclib::StructLID* /*structLID*/, const int32_t data)
{
    {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        gCacheValuesValidity[lid].iValue = data;
    }
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_VALIDITY_I, lid, data);
}

void VIDListener::notifyChangeLong(int lid, fclib::StructLID* structLID, const int64_t data)
{
    int64_t value = data;

    /// INFO: cache unit-dependant lids before recalculation
    updateUnitDependantCache(lid, value);

    /// INFO: apply "special case"
    value = applySpecialCaseForConsumptionAndDistanceUnits(structLID, value);

    /// INFO: Update "ConsumptionUnit" and "DistanceUnit"
    ChangedUnits changedUnits = applyUnits(structLID, value);

    const NotifyChangeLongCallback cb {lid, value};

    if (structLID->_debounceTimer > 0) {
        gDebounceTimer.add(lid, std::chrono::milliseconds(structLID->_debounceTimer), cb);
    } else {
        cb();
    }

    if (changedUnits != ChangedUnits::NONE) {
        if (changedUnits == ChangedUnits::CONSUMPTION) {
            renotifyUnitDependantLids(gConsumptionRawCache);
        } else {
            renotifyUnitDependantLids(gDistanceLidsRawCache);
        }
    }
}

void VIDListener::notifyChangeValidityLong(int lid, fclib::StructLID* /*structLID*/, const int64_t data)
{
    {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        gCacheValuesValidity[lid].lValue = data;
    }
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_VALIDITY_L, lid, data);
}

void VIDListener::notifyChangeFloat(int lid, fclib::StructLID* structLID, const float data)
{
    float value = data;

    if (!isValidConfig()) {
        return;
    }

    /// INFO: apply "change offset"
    value += structLID->_unitChangeOffset[gConfig->getCanArchiIdxInt()];
    /// INFO: apply "change factor"
    value *= structLID->_unitChangeFactor[gConfig->getCanArchiIdxInt()];

    /// INFO: cache unit-dependant lids before recalculation
    updateUnitDependantCache(lid, value);

    /// INFO: apply "special case"
    value = applySpecialCaseForConsumptionAndDistanceUnits(structLID, value);

    const NotifyChangeFloatCallback cb {lid, value};

    if (structLID->_debounceTimer > 0) {
        gDebounceTimer.add(lid, std::chrono::milliseconds(structLID->_debounceTimer), cb);
        return;
    }

    cb();
}

void VIDListener::notifyChangeValidityFloat(int lid, fclib::StructLID* /*structLID*/, const float data)
{
    {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        gCacheValuesValidity[lid].fValue = data;
    }
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_NOTIFY_VALIDITY_F, lid, data);
}

std::unique_ptr<VIDClient> VIDClient::create()
{
    std::unique_ptr<VIDClient> result(new VIDClient());
    if (result) {
        if (!result->init()) {
            result.reset();
        }
    }
    return result;
}

VIDClient::~VIDClient() noexcept(false) { vidlib::TerminateLibVehicleInfoLogMessages(); }

vidcommon::SubscriptionResponseStatus VIDClient::subscribe(const std::string& channelName,
                                                           const std::string& frameName,
                                                           const std::string& signalName,
                                                           int type)
{
    if (type == fclib::VALUE_TYPE_FLOAT) {
        return mVehicleInfoClient->subscribeFloat(channelName, frameName, signalName);
    } else if (type == fclib::VALUE_TYPE_LONG) {
        return mVehicleInfoClient->subscribeInt64(channelName, frameName, signalName);
    }

    return mVehicleInfoClient->subscribeInt(channelName, frameName, signalName);
}

vidcommon::SubscriptionResponseStatus VIDClient::subscribe(fclib::StructLID* lid,  int& outCanSignalIdx)
{
    if (!isValidConfig()) {
        return vidcommon::SubscriptionResponseStatus::KEY_NOT_FOUND;
    }

    bool isSuccessfulSubscription = false;
    auto firstFailStatus = vidcommon::SubscriptionResponseStatus::OK;
    auto lidIdx = getStructLidIdx(lid);
    // Try to subscribe to every available CAN signal,
    // but stop after first successfull subscription
    for (int i = 0; i < lid->_canSignalsCount; ++i) {

        // If LID contains only CAN signals that have channel, message or signal assigned to nullptr,
        // then SubscriptionResponseStatus::OK will be returned.
        if (lid->_canSignals[i]._channel[gConfig->getCanArchiIdxInt()] &&
            lid->_canSignals[i]._message[gConfig->getCanArchiIdxInt()] &&
            lid->_canSignals[i]._signal[gConfig->getCanArchiIdxInt()]) {

            auto tmp = this->subscribe(
                lid->_canSignals[i]._channel[gConfig->getCanArchiIdxInt()],
                lid->_canSignals[i]._message[gConfig->getCanArchiIdxInt()],
                lid->_canSignals[i]._signal[gConfig->getCanArchiIdxInt()],
                lid->_type._tfxType
            );
            gSubscriptionData.storeStatus(lidIdx, tmp);
            if (tmp != vidcommon::SubscriptionResponseStatus::OK) {
                // save only the first failure status (subscribtion with higher priority)
                if (firstFailStatus == vidcommon::SubscriptionResponseStatus::OK) {
                    firstFailStatus = tmp;
                }
            } else {
                isSuccessfulSubscription = true;
                outCanSignalIdx = i;
                break;
            }
        }
    }

    if (isSuccessfulSubscription) {
        return vidcommon::SubscriptionResponseStatus::OK;
    } else {
        return firstFailStatus;
    }
}

// vidcommon::SubscriptionResponseStatus VIDClient::unsubscribe(const std::string& channelName,
//                                                              const std::string& frameName,
//                                                              const std::string& signalName,
//                                                              int type)
// {
//     if (type == fclib::VALUE_TYPE_FLOAT) {
//         return mVehicleInfoClient->unsubscribeFloat(channelName, frameName, signalName);
//     }

//     return mVehicleInfoClient->unsubscribeInt(channelName, frameName, signalName);
// }

VIDClient::VIDClient() { vidlib::InitializeLibVehicleInfoLogMessages(); }

bool VIDClient::init()
{
    mVehicleInfoListener = std::make_shared<VIDListener>();
    mVehicleInfoClient = vidlib::IVehicleInfoClient::create();
    if (mVehicleInfoListener && mVehicleInfoClient) {
        mVehicleInfoClient->registerNotificationListener(mVehicleInfoListener);
    }
    return bool(mVehicleInfoListener) && bool(mVehicleInfoClient);
}

// Vehicle Info Client
std::unique_ptr<VIDClient> gVIDClient;

// Vehicle Config
std::unique_ptr<vclib::IVehicleConfigReader> gVCRreader;

}  // namespace fcacarservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// This method checks whether the given LID represents Proxy value.
// The operation is performed on all CAN signals (by priority)
bool isLIDProxy(fclib::StructLID* lid) {
    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return false;
    }

    for (int i = 0; i < lid->_canSignalsCount; ++i) {
        if (lid->_canSignals[i]._message[gConfig->getCanArchiIdxInt()] &&
            !std::strcmp("Proxy", lid->_canSignals[i]._message[gConfig->getCanArchiIdxInt()]) &&
            lid->_proxyName[gConfig->getCanArchiIdxInt()] && lid->_proxyType[gConfig->getCanArchiIdxInt()]) {
                return true;
        }
    }

    return false;
}

std::string getVehModelFromVcm()
{
    std::string vehicleModel;

    if (gVCRreader->getString("VEHICLE_MODEL", vehicleModel) != ERR_SUCCESS || vehicleModel.empty()) {
        MLOGW(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_GET_VEHICLE_MODEL_FAILED);
        vehicleModel = fclib::VEH_MODEL_DEF;
    }
    else {
        bool vehModelInfoFound = false;

        for (int i = 0; i < fclib::CONFIGS_COUNT; ++i) {
            if (vehicleModel == fclib::gConfigs[i].vehModel) {
                vehModelInfoFound = true;
                break;
            }
        }

        std::string log_vehModel(vehicleModel);
        log_vehModel.resize(16, ' ');

        if (!vehModelInfoFound) {
            MLOGW(FunctionID::fca_car_service_jni_init,
                FCSInitLog::LOG_ID_UNSUPPORTED_VEHICLE_MODEL, log_vehModel.c_str());
            vehicleModel = fclib::VEH_MODEL_DEF;
        } else {
            MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_CHOSEN_VEHICLE_MODEL,
                  log_vehModel.c_str());
        }
    }

    return vehicleModel;
}

fclib::CAN_ARCHI_TFX_ID getCanArchiFromVcm(std::string vehicleModel)
{
    fclib::CAN_ARCHI_TFX_ID canArhiTfxIdx = fclib::CAN_ARCHI_TFX_ID::INVALID;
    uint8_t canArchiByte;

    if (gVCRreader->getByte("CAN_ARCHI", canArchiByte) != ERR_SUCCESS) {
        MLOGW(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_GET_CAN_ARCHI_FAILED);
    } else {
        gCachedCanArchiByte = canArchiByte;

        switch (canArchiByte) {
            case fclib::CAN_ARCHI_PN:
                if (vehicleModel != "DT") {
                    canArhiTfxIdx = fclib::CAN_ARCHI_TFX_ID::PNET;
                } else {
                    canArhiTfxIdx = fclib::CAN_ARCHI_TFX_ID::PNET2;
                }
                break;
            case fclib::CAN_ARCHI_ATL:
                canArhiTfxIdx = fclib::CAN_ARCHI_TFX_ID::ATLM;
                break;
            case fclib::CAN_ARCHI_ATLH:
                canArhiTfxIdx = fclib::CAN_ARCHI_TFX_ID::ATLH;
                break;
            default:
                break;
        }

        if (canArhiTfxIdx != fclib::CAN_ARCHI_TFX_ID::INVALID) {
            MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_CHOSEN_CAN_ARCHI,
                static_cast<int8_t>(canArhiTfxIdx));
        } else {
            MLOGW(FunctionID::fca_car_service_jni_init,
                FCSInitLog::LOG_ID_UNSUPPORTED_CAN_ARCHI_BYTE, canArchiByte);
        }
    }

    return canArhiTfxIdx;
}

const char* resolveVehLineProxiKeyName(uint8_t canArchi) {
    if (canArchi == fclib::CAN_ARCHI_PN) {
        return "PNET_PROXI_VEHICLE_LINE";
    } else {
        return "PROXI_VEHICLE_LINE_CONFIGURATION";
    }
}

uint8_t getVehicleLineFromVcm() {
    if (gCachedCanArchiByte == CAN_CONFIG_BYTE_INVALID) {
        return CAN_CONFIG_BYTE_INVALID;
    }

    uint8_t vehLineByte;
    const char* proxiKey = resolveVehLineProxiKeyName(gCachedCanArchiByte);

    if (gVCRreader->getByte(proxiKey, vehLineByte) != ERR_SUCCESS) {
        MLOGW(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_VEH_LINE_FAILED);
        return CAN_CONFIG_BYTE_INVALID;
    } else {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CHOSEN_VEH_LINE, vehLineByte);
        return vehLineByte;
    }
}

using LidIdxAndStruct = std::pair<int32_t, fclib::StructLID*>;

std::optional<LidIdxAndStruct> getLidIdxAndStruct(const char * name) {
    fclib::StructLID* structLid = getLidByName(name);

    if (structLid != nullptr) {
        return std::make_pair(getStructLidIdx(structLid), structLid);
    }

    return {};
}

void initUnitDependantCache() {
    const static std::array<const char *, 4> consumptionLids {
        LID_NAME_A_MPG, LID_NAME_A_KMPL, LID_NAME_B_MPG, LID_NAME_B_KMPL
    };

    for (const auto & name : consumptionLids) {
        const auto idxAndStruct = getLidIdxAndStruct(name);
        if (idxAndStruct) {
            gConsumptionRawCache[idxAndStruct->first] =
                std::make_pair(idxAndStruct->second, CacheValue {});
        }
    }

    const static std::array<const char *, 5> distanceLids {
        LID_NAME_A_TOTAL_DIST_MILES, LID_NAME_A_TOTAL_DIST_KILOMETERS, LID_NAME_B_TOTAL_DIST_MILES,
        LID_NAME_B_TOTAL_DIST_KILOMETERS, LID_NAME_GAS_RANGE
    };

    for (const auto & name : distanceLids) {
        const auto idxAndStruct = getLidIdxAndStruct(name);
        if (idxAndStruct) {
            gDistanceLidsRawCache[idxAndStruct->first] =
                std::make_pair(idxAndStruct->second, CacheValue {});
        }
    }
}

jint JNI_OnLoad(JavaVM* jvm, void*)
{
    InitializeCommonLogMessages();
    vclib::InitializeLibVehicleConfigLogMessages();
    InitializeFcaCarServiceLogMessages();
    FCSInitLog::InitializeFcaCarServiceInitLogMessages();

    MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_LOAD);

    gJavaVM = jvm;
    JNIEnv* env = nullptr;
    if (jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) == JNI_OK) {
        jclass localClassReference =
            env->FindClass("com/mitsubishielectric/ahu/appservice/fcacarservice/FcaCarService");
        if (localClassReference) {
            gOnSetFailedMethod = env->GetMethodID(localClassReference, "onSetFailed", "(I)V");
            gOnIntChangeMethod = env->GetMethodID(localClassReference, "onIntChange", "(IIZ)V");
            gOnLongChangeMethod = env->GetMethodID(localClassReference, "onLongChange", "(IJZ)V");
            gOnFloatChangeMethod = env->GetMethodID(localClassReference, "onFloatChange", "(IFZ)V");
        }
        else {
            MLOGE(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_CLASS_NOT_FOUND);
            return JNI_ERR;
        }
    }
    else {
        MLOGE(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_GET_ENV_FAILED);
        return JNI_ERR;
    }

    gJavaThread.reset(new ThreadPool(1));
    auto result = gJavaThread->push([jvm]() {
        JavaVMAttachArgs args = {JNI_VERSION_1_6, 0, 0};
        return jvm->AttachCurrentThread(&gJNIEnv, &args);
    });
    if (result.get() != JNI_OK) {
        MLOGE(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_THREAD_ATTACH_FAILED);
        return JNI_ERR;
    }

    gVIDClient = VIDClient::create();
    if (!gVIDClient) {
        MLOGE(FunctionID::fca_car_service_jni_init,
            FCSInitLog::LOG_ID_CREATE_VEHICLE_INFO_CLIENT_FAILED);
        return JNI_ERR;
    }

    gVCRreader = vclib::IVehicleConfigReader::create();
    if (!gVCRreader) {
        MLOGE(FunctionID::fca_car_service_jni_init,
            FCSInitLog::LOG_ID_CREATE_VEHICLE_CONFIG_CLIENT_FAILED);
        return JNI_ERR;
    }

    std::string vehModel = getVehModelFromVcm();
    fclib::CAN_ARCHI_TFX_ID canArchiTfxId = getCanArchiFromVcm(vehModel);

    // determine whether the current system's configuration (canArchi/vehModel set) is supported
    for (int i = 0; i < fclib::CONFIGS_COUNT; ++i) {
        if (canArchiTfxId == fclib::gConfigs[i].canArchiTfxIdx &&
                vehModel == std::string(fclib::gConfigs[i].vehModel)) {
            gConfig = fclib::gConfigs + i;
            break;
        }
    }

    if (!isValidConfig()) {
        // if the system is not configured correctly, it is not considered a JNI error.
        // FcaCarService will be inoperational in this case (will reject all requests).
        MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_INVALID_CONFIG);
        return JNI_VERSION_1_6;
    }

    gJavaThread->push([]() {
        // Get "ConsumptionUnit" and "DistanceUnit"
        int32_t _CacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
        int32_t _CacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
        fclib::StructLID* consumptionUnit = getLidByEnum(fclib::LID_ConsumptionUnit);
        fclib::StructLID* distanceUnit = getLidByEnum(fclib::LID_DistanceUnit);
        if (consumptionUnit) {
            gVIDClient->get(consumptionUnit, _CacheConsumptionUnit);
        }
        if (distanceUnit) {
            gVIDClient->get(distanceUnit, _CacheDistanceUnit);
        }
        MLOGI(FunctionID::fca_car_service_jni_init,
            FCSInitLog::LOG_ID_GET_CONSUMPTION_AND_DISTANCE_UNITS,
            _CacheConsumptionUnit, _CacheDistanceUnit);
        if (!isSupportedConsumptionUnit(_CacheConsumptionUnit)) {
            _CacheConsumptionUnit = VALUE_CONSUMPTION_UNIT_NOT_SUPPORTED;
        }
        if (!isSupportedDistanceUnit(_CacheDistanceUnit)) {
            _CacheDistanceUnit = VALUE_DISTANCE_UNIT_NOT_SUPPORTED;
        }
        {
            std::unique_lock<std::mutex> lock(gCacheMutex);
            gCacheConsumptionUnit = _CacheConsumptionUnit;
            gCacheDistanceUnit = _CacheDistanceUnit;
        }

        for (fclib::StructLID *it = fclib::gStructLIDs,
                              *end = fclib::gStructLIDs + fclib::STRUCTLID_COUNT;
             it != end; ++it) {

            // do not subscribe to LID that can be set by 2nd party apps.
            if (!it->_subscribed) {
                MLOGI(FunctionID::fca_car_service_jni_init,
                    FCSInitLog::LOG_ID_CAN_SIGNAL_NOT_SUBSCRIBED, getStructLidIdx(it));
                continue;
            }

            // do not subscribe to LID that represents Proxy value
            if (isLIDProxy(it)) {
                continue;
            }

            int outCanSignalIdx = 0;

            if (isCanSignalAvailable(it)) {
                if (gVIDClient->subscribe(it, outCanSignalIdx) != vidcommon::SubscriptionResponseStatus::OK) {
                    std::string log_signal(it->_canSignals[outCanSignalIdx]._signal[gConfig->getCanArchiIdxInt()]);
                    log_signal.resize(16, ' ');
                    MLOGW(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_SUBSCRIBE_FAILED,
                        log_signal.c_str());
                }
                // if validity bit signal exists for specific LID, then subscribe to it
                // after sucessful subsription to CAN signal.
                else if (gConfig->validityBitIdx != fclib::VALIDITYBIT_ID::NO_CONFIG_AVAILABLE)
                {
                    if (it->_validity[gConfig->getValidityBitIdxInt()] &&
                            gVIDClient->subscribe(it->_canSignals[outCanSignalIdx]._channel[gConfig->getCanArchiIdxInt()],
                                                   it->_canSignals[outCanSignalIdx]._message[gConfig->getCanArchiIdxInt()],
                                                   it->_validity[gConfig->getValidityBitIdxInt()], it->_type._tfxType) != vidcommon::SubscriptionResponseStatus::OK) {
                        std::string log_validity(it->_validity[gConfig->getValidityBitIdxInt()]);
                        log_validity.resize(16, ' ');
                        MLOGW(FunctionID::fca_car_service_jni_init,
                                FCSInitLog::LOG_ID_SUBSCRIBE_FAILED, log_validity.c_str());
                    }
                }
            } else {
                MLOGI(FunctionID::fca_car_service_jni_init,
                    FCSInitLog::LOG_ID_CAN_SIGNAL_UNAVAILABLE, getStructLidIdx(it));
            }
        }
    });

    initUnitDependantCache();

    MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_LOAD_OK);
    return JNI_VERSION_1_6;
}

void JNI_OnUnload(JavaVM* jvm, void*)
{
    MLOGI(FunctionID::fca_car_service_jni_init, FCSInitLog::LOG_ID_UNLOAD);
    gVCRreader.reset();
    gVIDClient.reset();

    auto result = gJavaThread->push([jvm]() { return jvm->DetachCurrentThread(); });
    result.wait();

    gJavaThread.reset();
    gJavaVM = nullptr;

    TerminateFcaCarServiceLogMessages();
    FCSInitLog::TerminateFcaCarServiceInitLogMessages();
    vclib::TerminateLibVehicleConfigLogMessages();
    TerminateCommonLogMessages();
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_create(JNIEnv*, jobject obj)
{
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CREATE);
    {
        std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
        gFcaCarService = GlobalReference<jobject>(obj, gJavaVM, [](JavaVM*, jobject obj) {
            gJavaThread->push([obj]() { gJNIEnv->DeleteGlobalRef(obj); });
        });
    }

    // the returned value must be synced with constants defined in the FcaCarService.java
    if (isValidConfig()) {
        return gConfig->getCanArchiIdxInt();
    } else {
        // "-1" must be returned to indicate not valid configuration
        return static_cast<int>(fclib::CAN_ARCHI_TFX_ID::INVALID);
    }
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_destroy(JNIEnv*, jobject)
{
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_DESTROY);
    {
        std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
        gFcaCarService = GlobalReference<jobject>();
    }
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setInt(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jint value,
                                                                              jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    gJavaThread->push([lid, value, structLID]() {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_TSET_I, lid, value);
        GlobalReference<jobject> obj;
        {
            std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
            obj = gFcaCarService;
        }
        if (gVIDClient->set<int32_t>(structLID, value) != vidcommon::SetResponseStatus::OK) {
            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnSetFailedMethod, lid);
            }
        }
    });

    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setLong(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jlong value,
                                                                              jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    gJavaThread->push([lid, value, structLID]() {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_TSET_L, lid, value);
        GlobalReference<jobject> obj;
        {
            std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
            obj = gFcaCarService;
        }
        if (gVIDClient->set<int64_t>(structLID, value) != vidcommon::SetResponseStatus::OK) {

            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnSetFailedMethod, lid);
            }
        }
    });

    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_setFloat(JNIEnv* env,
                                                                                jobject,
                                                                                jint lid,
                                                                                jfloat value,
                                                                                jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    gJavaThread->push([lid, value, structLID]() {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_TSET_F, lid, value);
        GlobalReference<jobject> obj;
        {
            std::unique_lock<std::mutex> lock(gFcaCarServiceMutex);
            obj = gFcaCarService;
        }
        if (gVIDClient->set<float>(structLID, value) != vidcommon::SetResponseStatus::OK) {
            if (obj) {
                gJNIEnv->CallVoidMethod(obj, gOnSetFailedMethod, lid);
            }
        }
    });

    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getInt(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0;
    }

    if (isLIDProxy(structLID)) {
        /// INFO: return value from VehicleConfigDaemon

        if (!std::strcmp("Byte", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            uint8_t cvValue = 0;
            if (gVCRreader->getByte(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_I, lid,
                      (int)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return cvValue;
            }
        }
        else if (!std::strcmp("Int", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            int32_t cvValue = 0;
            if (gVCRreader->getInt(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_I, lid,
                      (int)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return cvValue;
            }
        }

        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_PROXY_VALUE_FAILED, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
        return 0;
    }

    if (!is_Connected_Services_Presence_supported(structLID)) {
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0;
    }

    if (structLID->_type._tfxType == fclib::VALUE_TYPE_INT) {
        /// INFO: return value from cache
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CACHE_LID_I, lid,
                  gCacheValues[lid].iValue);
            env->SetIntField(errNo, errNoCodeField, (gCacheValuesValidity[lid].iValue ==
                    fclib::VALID_DATA_INDICATOR_INT32) ? ErrNo::ERR_OK : ErrNo::ERR_INVALID);
            return gCacheValues[lid].iValue;
        }
    }
    if (checkSubscription(structLID, env, errNo, errNoCodeField) == false)
        return 0;

    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_CACHE_VALUE_FAILED, lid);
    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
    return 0;
}

JNIEXPORT jlong JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLong(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0;
    }

    if (isLIDProxy(structLID)) {
        /// INFO: return value from VehicleConfigDaemon

        if (!std::strcmp("Byte", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            uint8_t cvValue = 0;
            if (gVCRreader->getByte(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_I, lid,
                      (int)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return cvValue;
            }
        }
        else if (!std::strcmp("Int", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            int32_t cvValue = 0;
            if (gVCRreader->getInt(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_I, lid,
                      (int)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return cvValue;
            }
        }

        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_PROXY_VALUE_FAILED, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
        return 0;
    }

    if (structLID->_type._tfxType == fclib::VALUE_TYPE_LONG) {
        /// INFO: return value from cache
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CACHE_LID_I, lid,
                  gCacheValues[lid].lValue);
            env->SetIntField(errNo, errNoCodeField, (gCacheValuesValidity[lid].lValue ==
                    fclib::VALID_DATA_INDICATOR_INT64) ? ErrNo::ERR_OK : ErrNo::ERR_INVALID);
            return gCacheValues[lid].lValue;
        }
    }
    if (checkSubscription(structLID, env, errNo, errNoCodeField) == false)
        return 0;

    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_CACHE_VALUE_FAILED, lid);
    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
    return 0;
}

JNIEXPORT jfloat JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getFloat(JNIEnv* env,
                                                                                jobject,
                                                                                jint lid,
                                                                                jobject errNo)
{
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0.0f;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return 0.0f;
    }

    if (isLIDProxy(structLID)) {
        /// INFO: return value from VehicleConfigDaemon
        /// WARNING: IVehicleConfigReader not supported type "float"

        if (!std::strcmp("Byte", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            uint8_t cvValue = 0;
            if (gVCRreader->getByte(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_F, lid,
                      (float)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return (float)cvValue;
            }
        }
        else if (!std::strcmp("Int", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            int32_t cvValue = 0;
            if (gVCRreader->getInt(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_PROXY_LID_F, lid,
                      (float)cvValue);
                env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
                return (float)cvValue;
            }
        }

        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_PROXY_VALUE_FAILED, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
        return 0.0f;
    }

    if (structLID->_type._tfxType == fclib::VALUE_TYPE_FLOAT) {
        /// INFO: return value from cache
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CACHE_LID_F, lid,
                  gCacheValues[lid].fValue);
            env->SetIntField(errNo, errNoCodeField, (gCacheValuesValidity[lid].fValue ==
                    fclib::VALID_DATA_INDICATOR_FLOAT) ? ErrNo::ERR_OK : ErrNo::ERR_INVALID);
            return gCacheValues[lid].fValue;
        }
    }
    if (checkSubscription(structLID, env, errNo, errNoCodeField) == false)
        return 0;

    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_CACHE_VALUE_FAILED, lid);
    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_GENERIC);
    return 0.0f;
}

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_checkLid(JNIEnv* env,
                                                                                jobject,
                                                                                jint lid,
                                                                                jobject errNo)
{
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_CHECK, lid);
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return;
    }

    if (!isLIDProxy(structLID)) {
        if (!is_Connected_Services_Presence_supported(structLID)) {
            env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
            return;
        }
    }

    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);
}

template<typename RET_T>
static RET_T convertToApiType(const int& tfxType, const CacheValue& lidVal) {
    RET_T res {};

    switch (tfxType) {
        case fclib::VALUE_TYPE_INT:
            res = static_cast<RET_T>(lidVal.iValue);
            break;
        case fclib::VALUE_TYPE_LONG:
            res = static_cast<RET_T>(lidVal.lValue);
            break;
        case fclib::VALUE_TYPE_FLOAT:
            res = static_cast<RET_T>(lidVal.fValue);
            break;
    }

    return res;
}

template<typename RET_T, typename DATA_T>
static RET_T convertToApiType(const DATA_T& lidVal) {
    return static_cast<RET_T>(lidVal);
}

JNIEXPORT jobject JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getLidValue(JNIEnv* env,
                                                                                jobject,
                                                                                jstring _lidName)
{
    jclass lidValueCls = env->FindClass("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidValue");
    jclass lidErrorStatusCls = env->FindClass("com/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus");


    jfieldID lidValueTypeField = env->GetStaticFieldID(lidErrorStatusCls , "ERR_NOT_SUPPORTED",
            "Lcom/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus;");
    jobject lidValueTypeErrNotSupported = env->GetStaticObjectField(lidErrorStatusCls, lidValueTypeField);

    lidValueTypeField = env->GetStaticFieldID(lidErrorStatusCls , "ERR_INVALID",
            "Lcom/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus;");
    jobject lidValueTypeErrInvalid = env->GetStaticObjectField(lidErrorStatusCls, lidValueTypeField);

    lidValueTypeField = env->GetStaticFieldID(lidErrorStatusCls , "ERR_GENERIC",
            "Lcom/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus;");
    jobject lidValueTypeErrGeneric = env->GetStaticObjectField(lidErrorStatusCls, lidValueTypeField);

    lidValueTypeField = env->GetStaticFieldID(lidErrorStatusCls , "ERR_AGAIN",
            "Lcom/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus;");
    jobject lidValueTypeErrAgain = env->GetStaticObjectField(lidErrorStatusCls, lidValueTypeField);


    jmethodID lidValueErrorConstructor = env->GetMethodID(lidValueCls, "<init>",
            "(Ljava/lang/String;Lcom/mitsubishielectric/ahu/appservice/liddataproviderinterface/LidErrorStatus;)V");
    jmethodID lidValueIntConstructor = env->GetMethodID(lidValueCls, "<init>", "(Ljava/lang/String;I)V");
    jmethodID lidValueFloatConstructor = env->GetMethodID(lidValueCls, "<init>", "(Ljava/lang/String;F)V");
    jmethodID lidValueLongConstructor = env->GetMethodID(lidValueCls, "<init>", "(Ljava/lang/String;J)V");

    const char* utf = env->GetStringUTFChars(_lidName, nullptr);
    if (!utf) {
        return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrGeneric); // BAD ARG
    }
    std::string libName(utf, env->GetStringUTFLength(_lidName)); /// INFO: Used backward compatible with 7-bit ASCII
    env->ReleaseStringUTFChars(_lidName, utf);

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrNotSupported);
    }

    fclib::StructLID* structLID = getLidByName(libName);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_LID_VALUE_NAME_NOT_FOUND,
            libName.c_str());
        return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrNotSupported);
    }

    int lid = structLID - fclib::gStructLIDs;

    // Return a value from PROXI
    if (isLIDProxy(structLID)) {
        if (!std::strcmp("Byte", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            uint8_t cvValue = 0;
            if (gVCRreader->getByte(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                // NOTE: operate with apiType
                if (structLID->_type._apiType == fclib::VALUE_TYPE_INT) {
                    return env->NewObject(lidValueCls, lidValueIntConstructor, _lidName,
                        convertToApiType<int, uint8_t>(cvValue));
                } else
                if (structLID->_type._apiType == fclib::VALUE_TYPE_FLOAT) {
                    return env->NewObject(lidValueCls, lidValueFloatConstructor, _lidName,
                        convertToApiType<float, uint8_t>(cvValue));
                } else
                if (structLID->_type._apiType == fclib::VALUE_TYPE_LONG) {
                    return env->NewObject(lidValueCls, lidValueLongConstructor, _lidName,
                        convertToApiType<long, uint8_t>(cvValue));
                }
            }
        }
        else if (!std::strcmp("Int", structLID->_proxyType[gConfig->getCanArchiIdxInt()])) {
            int32_t cvValue = 0;
            if (gVCRreader->getInt(structLID->_proxyName[gConfig->getCanArchiIdxInt()], cvValue) == ERR_SUCCESS) {
                // NOTE: operate with apiType
                if (structLID->_type._apiType == fclib::VALUE_TYPE_INT) {
                    return env->NewObject(lidValueCls, lidValueIntConstructor, _lidName,
                        convertToApiType<int, int32_t>(cvValue));
                } else
                if (structLID->_type._apiType == fclib::VALUE_TYPE_FLOAT) {
                    return env->NewObject(lidValueCls, lidValueFloatConstructor, _lidName,
                        convertToApiType<float, int32_t>(cvValue));
                } else
                if (structLID->_type._apiType == fclib::VALUE_TYPE_LONG) {
                    return env->NewObject(lidValueCls, lidValueLongConstructor, _lidName,
                        convertToApiType<long, int32_t>(cvValue));
                }
            }
        }

        return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrGeneric);
    }

    // check whether the requested cached value exists. If negative, return lid value with try again error.
    {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (!gCacheInit[lid]) {
            return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrAgain);
        }
    }

    // Return a value from the cache considering a possible discrepancy between LID's type in Tfx and API
    if (structLID->_type._apiType == fclib::VALUE_TYPE_INT) {

        if (!is_Connected_Services_Presence_supported(structLID)) {
            return env->NewObject(
                lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrNotSupported);
        }

        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            if (gCacheValuesValidity[lid].iValue == fclib::VALID_DATA_INDICATOR_INT32) {
                // int value
                int val = 0;
                if (structLID->_type._apiType != structLID->_type._tfxType) {
                    val = convertToApiType<int>(structLID->_type._tfxType, gCacheValues[lid]);
                } else {
                    val = gCacheValues[lid].iValue;
                }
                return env->NewObject(lidValueCls, lidValueIntConstructor, _lidName, val);
            }
            else {
                return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrInvalid);
            }
        }
    } else
    if (structLID->_type._apiType == fclib::VALUE_TYPE_FLOAT) {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            if (gCacheValuesValidity[lid].fValue == fclib::VALID_DATA_INDICATOR_FLOAT) {
                // float value
                float val = 0;
                if (structLID->_type._apiType != structLID->_type._tfxType) {
                    val = convertToApiType<float>(structLID->_type._tfxType, gCacheValues[lid]);
                } else {
                    val = gCacheValues[lid].fValue;
                }
                return env->NewObject(lidValueCls, lidValueFloatConstructor, _lidName, val);
            }
            else {
                return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrInvalid);
            }
        }
    } else
    if (structLID->_type._apiType == fclib::VALUE_TYPE_LONG) {
        std::unique_lock<std::mutex> lock(gCacheMutex);
        if (gCacheInit[lid]) {
            if (gCacheValuesValidity[lid].lValue == fclib::VALID_DATA_INDICATOR_INT64) {
                // long value
                long val = 0;
                if (structLID->_type._apiType != structLID->_type._tfxType) {
                    val = convertToApiType<long>(structLID->_type._tfxType, gCacheValues[lid]);
                } else {
                    val = gCacheValues[lid].lValue;
                }
                return env->NewObject(lidValueCls, lidValueLongConstructor, _lidName, val);
            }
            else {
                return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrInvalid);
            }
        }
    }

    return env->NewObject(lidValueCls, lidValueErrorConstructor, _lidName, lidValueTypeErrGeneric);
}

JNIEXPORT jint JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_FcaCarService_getLidType(JNIEnv* env,
                                                                              jobject,
                                                                              jint lid,
                                                                              jobject errNo)
{
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_LID_TYPE, lid);
    jclass errNoCls = env->GetObjectClass(errNo);
    jfieldID errNoCodeField = env->GetFieldID(errNoCls, "code", "I");

    if (!isValidConfig()) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_INVALID_CONFIG);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return -1;
    }

    fclib::StructLID* structLID = getLidByEnum(lid);
    if (!structLID) {
        MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_LID_NOT_FOUND_OR_EMPTY_SIG, lid);
        env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_NOSUPPORT);
        return -1;
    }

    env->SetIntField(errNo, errNoCodeField, ErrNo::ERR_OK);

    return structLID->_type._tfxType;
}

JNIEXPORT jobject JNICALL
Java_com_mitsubishielectric_ahu_appservice_fcacarservice_LidDataProviderService_getCanConfig(
                                                                                    JNIEnv* env,
                                                                                    jobject)
{
    MLOGI(FunctionID::fca_car_service_jni, FCSLog::LOG_ID_GET_CAN_CONFIG);

    jclass canConfigCls = env->FindClass(
            "com/mitsubishielectric/ahu/appservice/liddataproviderinterface/CanConfig");
    jmethodID canConfigConstructor = env->GetMethodID(canConfigCls, "<init>", "(BB)V");

    uint8_t vehModel = getVehicleLineFromVcm();
    return env->NewObject(canConfigCls, canConfigConstructor, vehModel, gCachedCanArchiByte);
}
