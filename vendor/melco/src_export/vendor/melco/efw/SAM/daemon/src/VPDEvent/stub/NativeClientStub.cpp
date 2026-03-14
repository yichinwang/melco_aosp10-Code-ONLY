/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ISecNotifier.h"
#include "stub/NativeClientStub.h"
#include <json/json.h>
#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

namespace {
    const std::string VPD_CONFIG = DAUTH_PATH + "VpdConfig.json";
    const int64_t MILLISEC_PER_SEC = 1000; /* milliseconds per second */
}

NativeClientStub::NativeClientStub(std::shared_ptr<IFileSystemOperations> fso)
    : mFso(fso)
{
}

EVpdState NativeClientStub::GetVPDState()
{
    return EVpdState::APP_START_NA;
}

void NativeClientStub::subscribe(INativeCallback* callback)
{
    mThread.reset(new std::thread(&NativeClientStub::subscribeImpl, this, callback));
    MLOGD(LogFuncId::DAUTH, VpdStubThreadCreated);
}

void NativeClientStub::unsubscribe()
{
    mThread->join();
    MLOGD(LogFuncId::DAUTH, VpdStubThreadJoined);
}

void NativeClientStub::subscribeImpl(INativeCallback* callback)
{
    FileData data;
    IOErrorCode fsoStatus = mFso->getFileContent(VPD_CONFIG, data);

    if (fsoStatus == IOErrorCode::OK)
    {
        std::string cntnt = std::string(data.begin(), data.end());
        Json::Reader reader;
        Json::Value root;

        MLOGD(LogFuncId::DAUTH, VpdConfigRead, cntnt.c_str());
        if (reader.parse(cntnt, root, false))
        {
            if (root.isArray())
            {
                MLOGD(LogFuncId::DAUTH, VpdConfigArray, root.size());
                for (uint32_t i = 0; i < root.size(); i++)
                {
                    const std::string PAUSE = "pause";
                    const std::string EVENT = "event";

                    if (root[i].isObject()
                        && root[i][PAUSE].isNumeric() && root[i][EVENT].isString())
                    {
                        float pause = root[i][PAUSE].asFloat();
                        std::string event = root[i][EVENT].asString();
                        EVpdState vpdEvent;

                        MLOGD(LogFuncId::DAUTH, VpdConfigItem, i, pause, event);
                        std::this_thread::sleep_for(std::chrono::milliseconds(
                            static_cast<int64_t>(pause * MILLISEC_PER_SEC)));
                        if (event == "APP_START_NA") {
                            vpdEvent = EVpdState::APP_START_NA;
                        } else if (event == "APP_START_COLDBOOT") {
                            vpdEvent = EVpdState::APP_START_COLDBOOT;
                        } else if (event == "APP_STOP") {
                            vpdEvent = EVpdState::APP_STOP;
                        } else if (event == "APP_RESUME") {
                            vpdEvent = EVpdState::APP_RESUME;
                        } else if (event == "APP_RESTART") {
                            vpdEvent = EVpdState::APP_RESTART;
                        } else {
                            MLOGW(LogFuncId::DAUTH, VpdConfigUnknownCmd, event.c_str());
                            break;
                        }

                        MLOGD(LogFuncId::DAUTH, VpdConfigCallback, event.c_str());
                        callback->onSystemStateChange(vpdEvent);
                    }
                    else
                    {
                        MLOGW(LogFuncId::DAUTH, VpdConfigCmdError);
                    }
                }
            }
            else
            {
                MLOGW(LogFuncId::DAUTH, VpdConfigError);
            }
        }
        else
        {
            MLOGW(LogFuncId::DAUTH, VpdConfigParseError);
        }
    }
    else
    {
        MLOGD(LogFuncId::DAUTH, VpdConfigDefaultCallback);
        callback->onSystemStateChange(EVpdState::APP_START_COLDBOOT);
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
