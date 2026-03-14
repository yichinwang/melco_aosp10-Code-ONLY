/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientMgr.h"
#include "DeviceID.h"
#include "FileSystemOperations.h"
#include "VPDEventHandler.h"
#include "VPDEventListener.h"
#include "NativeClientCreator.h"
#include "LibVehiclePwrLog.h"
#include "SecNotifier.h"
#include "AuthDataFactory.h"
#include "AuthDataFilesMgr.h"
#include "ValidityCounter.h"
#include "ServerSocketImpl.h"
#include "OpenSslHelper.h"
#include "JsonParser.h"
#include <MelcoCertProvider.h>
#include <csignal>
#include "DAuthDaemonLog.h"
#include "libMelcoCommon.h"
#include "AuthDataMedia.h"
#include "DeviceID.h"
#include <functional>

using namespace com::mitsubishielectric::ahu::dauth;
using namespace com::mitsubishielectric::ahu::mcp;

typedef bool(AuthDataFactory::*pmf)(const std::string&, std::shared_ptr<ISecNotifier>, bool);

int main()
{
    using namespace std::placeholders;
    int retCode = 0;
    com::mitsubishielectric::ahu::common::InitializeCommonLogMessages();
    com::mitsubishielectric::ahu::vehiclepwrmgr::lib::InitializeLibVehiclePwrLogMessages();
    InitializeDAuthDaemonLogMessages();

    auto clientMgr = std::make_shared<ClientMgr>();
    auto fso = std::make_shared<FileSystemOperations>();
    auto notifier = std::make_shared<SecNotifier>(clientMgr, fso);
    auto peerCon = std::make_unique<PeerCon>();
    auto socket = std::make_unique<ServerSocketImpl>(clientMgr, notifier, std::move(peerCon));
    socket->start();

    auto mcp = std::make_shared<MelcoCertProvider>();
    auto openSsl = std::make_unique<OpenSslHelper>(mcp);
    auto jsonParser = std::make_shared<JsonParser>();
    std::string devID;

    std::unique_ptr<DeviceID> devId;
    if (DeviceID(fso).getDeviceId(devID) != true)
    {
        MLOGE(LogFuncId::DAUTH, GetDeviceIDFailed);
        retCode = 1;
    }

    if (retCode == 0)
    {
        MLOGD(LogFuncId::DAUTH, GotDeviceID, devID.c_str());

        auto filesMgr = std::make_shared<AuthDataFilesMgr>(fso);
        auto validityCounter = std::make_shared<ValidityCounter>(fso);
        auto factory = std::make_unique<AuthDataFactory>(
            fso, filesMgr, std::move(openSsl), jsonParser, validityCounter, devID);
        auto cb = std::bind(static_cast<pmf>(&AuthDataFactory::createAuthData), factory.get(), _1, notifier, false);
        auto eventHandler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
        std::unique_ptr<INativeClient> nativeClient(NativeClientCreator::create());
        auto vpd_event = std::make_unique<VPDEventListener>(std::move(eventHandler),
                                                            std::move(nativeClient));
        vpd_event->start();

        auto dongleInput = std::make_unique<AuthDataMedia>(cb, notifier);
        dongleInput->start();

        TerminateDAuthDaemonLogMessages();
        com::mitsubishielectric::ahu::vehiclepwrmgr::lib::TerminateLibVehiclePwrLogMessages();
        com::mitsubishielectric::ahu::common::TerminateCommonLogMessages();
    }

    return retCode;
}
