/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "CpuCommands.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::CpuCommand;
using cpucom::ICpuCommandErrorListener;
using cpucom::ICpuCommandListener;
using std::vector;
using namespace std::chrono_literals;

CpuComClient::CpuComClient(CpuComProxy& cpuComProxy, IDispatcherFactory& dispatcherFactory)
    : mCpuComProxy{cpuComProxy}
    , mIsActivated{false}
    , mCommandDispatcher{dispatcherFactory.createDispatcher()}
{
    if (!mCommandDispatcher) {
        MLOGE(LogFuncId::NRVC, LogId::CpuComClient_CpuComClient_DispatcherCreationFailed);
    }
}

CpuComClient::~CpuComClient()
{
    cleanup();

    // stop dispatcher to finish all tasks
    if (mCommandDispatcher) {
        mCommandDispatcher->Stop();
        mCommandDispatcher.reset();
    }
}

bool CpuComClient::activate()
{
    bool ret = false;

    if (mCpuComProxy.isValidClient() && !mIsActivated) {
        for (const auto& listener : CmdStorage::mListeners) {
            MLOGD(LogFuncId::NRVC, LogId::CpuComClient_activate_SubscribingForNotification,
                  convertCpuCommand(listener.first.get()));
            mCpuComProxy.subscribe(listener.first.get(), this);
        }
        mCpuComProxy.setErrorCallback(this);
        mIsActivated = true;
        sendRequests();
        ret = true;
        notifyListeners<&ICpuComActivationListener::onCpuComActivationCompleted>();
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CpuComClient_CannotActivate);
    }

    return ret;
}

void CpuComClient::cleanup()
{
    if (mIsActivated) {
        mIsActivated = false;
        for (const auto& listener : CmdStorage::mListeners) {
            mCpuComProxy.unsubscribe(listener.first.get(), this);
        }
        mCpuComProxy.setErrorCallback(nullptr);
    }
}

void CpuComClient::deactivate() { cleanup(); }

bool CpuComClient::sendRequests()
{
    bool ret = false;

    if (mIsActivated) {
        for (const auto& listener : CmdStorage::mListeners) {
            const CpuCommand& request = listener.second.getRequestCommand();
            if (NA_REQUEST != request) {
                MLOGD(LogFuncId::NRVC, LogId::CpuComClient_sendRequests_SendingRequest,
                      convertCpuCommand(request));
                mCpuComProxy.send(request, {});
            }
        }
        ret = true;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CpuComClient_sendRequests_ClientIsntActivated);
    }

    return ret;
}

bool CpuComClient::sendCommand(const common::CpuCommand& command, const std::vector<uint8_t>& data)
{
    bool ret = false;

    if (mCpuComProxy.isValidClient()) {
        mCpuComProxy.send(command, data);
        ret = true;
    }

    return ret;
}

void CpuComClient::onReceiveCommand(const CpuCommand& command, const vector<uint8_t>& data)
{
    auto processCommandTask = [this](const CpuCommand& command, const vector<uint8_t>& data) {
        auto result = processCommand(command, data);
        if (!result.first) {
            MLOGW(LogFuncId::NRVC, LogId::CpuComClient_onReceiveCommand_UnknownCommand,
                  convertCpuCommand(command));
        }
    };

    if (mCommandDispatcher) {
        mCommandDispatcher->RunAsync(0ms, std::bind(processCommandTask, command, data));
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CpuComClient_onReceiveCommand_DispatcherIsNullptr);
        processCommandTask(command, data);
    }
}

void CpuComClient::onError(const CpuCommand& command, __attribute__((unused)) int errorCode)
{
    MLOGW(LogFuncId::NRVC, LogId::CpuComClient_onError_FailedToSendCommand,
          convertCpuCommand(command));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
