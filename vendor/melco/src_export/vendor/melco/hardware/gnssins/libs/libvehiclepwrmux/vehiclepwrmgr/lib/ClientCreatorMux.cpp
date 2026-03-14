/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "libvehiclepwrmux"

#include "ClientCreatorMux.h"

#include <cstdint>
#include <cinttypes>
#include <memory>
#include <unordered_map>
#include <mutex>
#include <condition_variable>

#include <log/log.h>

#include <ThreadPool.h>

#include <INativeCallback.h>
#include <INativeClient.h>
#include <ClientCreator.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehiclepwrmgr {
namespace lib {
namespace mux {

// libvehiclepwr NativeClient multiplexer
//
// +- <<process>> -+
// | main() driver |-------+
// | (client #1)   |       |
// +---------------+       |
//  |  +-------------+     |
//  +->| libfoo.so   |-----+->O INativeClient
//  |  | (client #3) |     |  |
//  |  +-------------+     | +------------------------+
//  |  +-------------+     | | multiplexer            |
//  +->| libbar.so   |     | | ++------------------++ |
//     |             |     | | || nativeContextMux || |
//     +-------------+     | | ++------------------++ |
//      |  +-------------+ | +------------------------+
//      +->| libbaz.so   |-+  |
//         | (client #2) |    +->O INativeClient
//         +-------------+       |
//                              +------------------+        +- <<process>> -+
//                              | libvehiclepwr.so |------->| vehicle       |
//                              | ++-----------++  | socket | power         |
//                              | || messenger ||  |        | daemon        |
//                              | ++-----------++  |        |               |
//                              +------------------+        +---------------+
//


using com::mitsubishielectric::ahu::common::ThreadPool;


struct INativeContextMux {
    virtual ~INativeContextMux() = default;
    virtual void dispose(int32_t id) = 0;
    virtual common::EVpdState getVPDState() = 0;
    virtual void stopProcessingComplete(int32_t id) = 0;
    virtual void subscribe(int32_t id, INativeCallback* callback) = 0;
};


struct NativeContext {
    INativeCallback* callback;
    bool stopPending;
};


class NativeContextMux : public INativeContextMux,  public INativeCallback {
public:
    NativeContextMux()
        : mThreadPool{1},
          mNativeClient{ClientCreator::CreateNativeClient()},
          mIds{0} {
        if (mNativeClient != nullptr) {
            mNativeClient->subscribe(this);
        }
    }

    virtual ~NativeContextMux() {
        if (mNativeClient != nullptr) {
            mNativeClient->unsubscribe();
        }
    }

private:
    int32_t maxId() const {
        return std::min<size_t>({
                UINT16_MAX,
                mContexts.max_bucket_count()
            });
    }

public:
    int32_t allocContext() {
        auto callable = [this]() -> int32_t {
            std::lock_guard<std::mutex> lock(mMutex);
            if (mIds == maxId()) {
                ALOGE("%s]: allocContext: "
                      "reaches max allocation times = %" PRId32,
                      __func__, mIds);
                return 0;
            }
            mIds += 1;
            mContexts.emplace(mIds, NativeContext{});
            return mIds;
        };
        return mThreadPool.push(std::move(callable)).get();
    }

    void deallocContext(int32_t id) {
        auto callable = [this](int32_t id) {
            std::lock_guard<std::mutex> lock(mMutex);
            mContexts.erase(id);
        };
        mThreadPool.push(std::move(callable), id).wait();
    }

public:
    // INativeContextMux implementation

    void dispose(int32_t id) override {
        deallocContext(id);
    }

    common::EVpdState getVPDState() override {
        if (mNativeClient == nullptr) {
            return common::EVpdState::APP_START_NA;
        }
        return mNativeClient->GetVPDState();
    }

    void stopProcessingComplete(int32_t id) override {
        if (mNativeClient == nullptr) {
            return;
        }
        auto callable = [this](int32_t id) {
            {
                std::lock_guard<std::mutex> lock(mMutex);
                bool stopPending = false;
                for (auto& i : mContexts) {
                    if (i.first == id) {
                        i.second.stopPending = false;
                    }
                    stopPending |= i.second.stopPending;
                }
                if (stopPending) {
                    return;
                }
                mCond.notify_all();
            }
            mNativeClient->stopProcessingComplete();
        };
        mThreadPool.push(std::move(callable), id);
    }

    void subscribe(int32_t id, INativeCallback* callback) override {
        auto callable = [this](int32_t id, INativeCallback* callback) {
            std::lock_guard<std::mutex> lock(mMutex);
            auto i = mContexts.find(id);
            if (i == mContexts.end()) {
                return;
            }
            i->second.callback = callback;
            if (i->second.callback != nullptr) {
                common::EVpdState state = mNativeClient->GetVPDState();
                i->second.stopPending |= (state == common::EVpdState::APP_STOP);
                i->second.callback->onSystemStateChange(state);
            }
        };
        mThreadPool.push(std::move(callable), id, callback);
    }

public:
    // INativeCallback implementation

    void onSystemStateChange(common::EVpdState state) override {
        {
            std::unique_lock<std::mutex> lock(mMutex);
            mCond.wait(lock, [this] {
                for (auto& i : mContexts) {
                    if (i.second.stopPending) {
                        return false;
                    }
                }
                return true;
            });
        }
        auto callable = [this](common::EVpdState state) {
            std::lock_guard<std::mutex> lock(mMutex);
            bool stopPending = (state == common::EVpdState::APP_STOP);
            for (auto& i : mContexts) {
                if (i.second.callback != nullptr) {
                    i.second.stopPending |= stopPending;
                    i.second.callback->onSystemStateChange(state);
                }
            }
        };
        mThreadPool.push(std::move(callable), std::move(state));
    }

private:
    ThreadPool mThreadPool;
    std::mutex mMutex;
    std::condition_variable mCond;
    std::unique_ptr<INativeClient> mNativeClient;
    int32_t mIds;
    std::unordered_map<int32_t, NativeContext> mContexts;
};


class NativeClient : public INativeClient {
public:
    NativeClient(int32_t id, const std::shared_ptr<INativeContextMux>& mux)
        : mId{id}, mMux{mux} {}

    virtual ~NativeClient() {
        if (mMux != nullptr) {
            mMux->dispose(mId);
            mMux = nullptr;
        }
    };

public:
    // INativeClient implementation

    common::EVpdState GetVPDState() override {
        if (mMux == nullptr) {
            return common::EVpdState::APP_START_NA;
        }
        return mMux->getVPDState();
    }

    void stopProcessingComplete() override {
        if (mMux == nullptr) {
            return;
        }
        mMux->stopProcessingComplete(mId);
    }

    void subscribe(INativeCallback* callback) override {
        if (mMux == nullptr) {
            return;
        }
        mMux->subscribe(mId, callback);
    }

    void unsubscribe() override {
        if (mMux == nullptr) {
            return;
        }
        mMux->subscribe(mId, nullptr);
    }

private:
    int32_t mId;
    std::shared_ptr<INativeContextMux> mMux;
};


struct Module {
    ~Module() {
        nativeContextMux = nullptr;
    }

    std::mutex mutex;
    std::shared_ptr<mux::NativeContextMux> nativeContextMux;
} gModule{};

}  // namespace mux


INativeClient* ClientCreatorMux::CreateNativeClient() {
    std::lock_guard<std::mutex> lock{mux::gModule.mutex};
    if (mux::gModule.nativeContextMux == nullptr) {
        mux::gModule.nativeContextMux = std::make_shared<mux::NativeContextMux>();
        if (mux::gModule.nativeContextMux == nullptr) {
            ALOGE("%s]: "
                  "std::make_shared<mux::NativeContextMux>() returns nullptr",
                  __func__);
            return nullptr;
        }
    }

    int32_t id = mux::gModule.nativeContextMux->allocContext();
    if (id < 1) {
        ALOGE("%s]: "
              "nativeContextMux->allocContext() returns id=%" PRId32,
              __func__, id);
        return nullptr;
    }

    return new mux::NativeClient(id, mux::gModule.nativeContextMux);
}

}  // namespace lib
}  // namespace vehiclepwrmgr
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
