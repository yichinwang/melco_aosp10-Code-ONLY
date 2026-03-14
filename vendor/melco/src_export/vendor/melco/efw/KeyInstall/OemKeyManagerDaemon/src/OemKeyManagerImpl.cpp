/*
* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

#include "OemKeyManagerImpl.h"
#include "ThreadPolicy.h"
#include "OemKeyManagerLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace oemkeymanager {
namespace impl {

using libkeyinstallcommon::IS_State;

using libkeyinstalldaemoncommunication::CANStatus;
using libkeyinstalldaemoncommunication::OemKeyManagerReply;
using libkeyinstalldaemoncommunication::OemKeyManagerReplyMessage;


template <typename threadEvents, typename threadRequests>
OemKeyManagerImpl<threadEvents, threadRequests>::OemKeyManagerImpl(
        std::unique_ptr<common::ServerSocket> &&serverSocket,
        std::unique_ptr<IPartitionManager> &&partitionMan,
        std::unique_ptr<IBlobManager> &&blobMan,
        std::unique_ptr<IKeysKeeper> &&keysKeeper,
        std::unique_ptr<IInstallSequence> &&installSequence,
        std::unique_ptr<IKeysInstaller> &&keysInstaller,
        std::unique_ptr<IAttestKeyManager> &&attestKeyMan,
        std::unique_ptr<IRpmbProvision> &&rpmbProvision)
    : OemKeyManagerBaseImpl<threadEvents, threadRequests, OemKeyManagerRequest,
      OemKeyManagerRequestMessageParser, SocketRequestHandler>(
          std::vector<SocketRequestHandler>
          ({
               std::bind(&OemKeyManagerImpl::handlers_getInstalledKeysStatus, this,
               std::placeholders::_1, std::placeholders::_2),
               std::bind(&OemKeyManagerImpl::handlers_getKeyBlob, this, std::placeholders::_1,
               std::placeholders::_2),
           }),
          std::move(serverSocket))
    , m_partitionMan(std::move(partitionMan))
    , m_blobMan(std::move(blobMan))
    , m_keysKeeper(std::move(keysKeeper))
    , m_installSequence(std::move(installSequence))
    , m_keysInstaller(std::move(keysInstaller))
    , m_attestKeyMan(std::move(attestKeyMan))
    , m_rpmbProvision(std::move(rpmbProvision))
{}

template <typename threadEvents, typename threadRequests>
void OemKeyManagerImpl<threadEvents, threadRequests>::start()
{
    if (m_attestKeyMan->isAttestKeyArtifactExists())
    {
        if (m_attestKeyMan->isAttestKeyInstalled() == true)
        {
            bool res = false;

            LOGD(GuardWrapper::getGuard().getLogger(),
                "OemKeyManagerImpl: rpmbProvision.initialize");
            int32_t ret = m_rpmbProvision->initialize();
            if (!ret)
            {
                uint32_t securityState = 0;
                LOGD(GuardWrapper::getGuard().getLogger(),
                    "OemKeyManagerImpl: rpmbProvision.initStorDevice");
                ret = m_rpmbProvision->initStorDevice();
                if (ret)
                {
                    LOGW(GuardWrapper::getGuard().getLogger(),
                        "OemKeyManagerImpl: rpmbProvision.initStorDevice failed");
                }
                ret = m_rpmbProvision->getSecurityState(securityState);
                if (!ret)
                {
                    LOGD(GuardWrapper::getGuard().getLogger(),
                        "0:SB_RPMB-Provisioned 2:SB_NotSetup 4:RPMB-Not_Provisioned 6:SB_RPMB-Not_Provisioned (state: %d)",
                        securityState);
                }
                else
                {
                    LOGW(GuardWrapper::getGuard().getLogger(),
                        "OemKeyManagerImpl: rpmbProvision.getSecurityState failed");
                }
            }
            else
            {
                LOGW(GuardWrapper::getGuard().getLogger(),
                    "OemKeyManagerImpl: rpmbProvision.initialize failed");
            }

            res = m_attestKeyMan->deleteAttestKeyArtifact();
            LOGD(GuardWrapper::getGuard().getLogger(),
                "OemKeyManagerImpl: attest key artifact (test_keyboxes.xml): %s",
                            ((res) ? "deleted." : "is not existed."));
        }
        else
        {
            //Attempt to install Attestation key after restart daemon
            LOGD(GuardWrapper::getGuard().getLogger(),
                "OemKeyManagerImpl: attestation key is not installed.");
            m_attestKeyMan->setSysProperty("vendor.meaa.install_attest_key", "1");
        }
    }

    m_keysInstaller->startSequence();
    OemKeyManagerBaseImpl<threadEvents, threadRequests, OemKeyManagerRequest,
            OemKeyManagerRequestMessageParser, SocketRequestHandler>::start();
}

template <typename threadEvents, typename threadRequests>
void OemKeyManagerImpl<threadEvents, threadRequests>::stop()
{
    m_keysInstaller->stopSequence();
    OemKeyManagerBaseImpl<threadEvents, threadRequests, OemKeyManagerRequest,
            OemKeyManagerRequestMessageParser, SocketRequestHandler>::stop();
}

template <typename threadEvents, typename threadRequests>
void OemKeyManagerImpl<threadEvents, threadRequests>::handlers_getInstalledKeysStatus(
        const std::vector<uint8_t>&, std::shared_ptr<common::Socket> client)
{
    LOGD(GuardWrapper::getGuard().getLogger(),
        "OemKeyManagerImpl: status request received");
    CANStatus status = m_partitionMan->readInstalledKeysStatus();
    LOGD(GuardWrapper::getGuard().getLogger(),
        "OemKeyManagerImpl: status error code: %d", (int)status.errcode);
    OemKeyManagerReplyMessage reply(OemKeyManagerReply::getInstalledKeysStatus,
                                    common::pack(status));
    client->write(reply.serialize());
}

template <typename threadEvents, typename threadRequests>
void OemKeyManagerImpl<threadEvents, threadRequests>::handlers_getKeyBlob(
        const std::vector<uint8_t> &data, std::shared_ptr<common::Socket> client)
{
    std::string keyName;
    if (common::unpack(data, keyName) == data.cend())
    {
        std::optional<std::vector<uint8_t>> optionalKeyBlob = std::nullopt;
        auto installState = m_installSequence->getState();
        if (installState == IS_State::INSTALLED)
        {
            optionalKeyBlob = m_keysKeeper->getClientBlob(keyName);
        }
        else if ((installState == IS_State::NOT_INSTALLED) ||
                 (installState == IS_State::ERROR) ||
                 (installState == IS_State::VERIFICATION_REQUIRED))
        {
            optionalKeyBlob = m_keysKeeper->getDefaultClientBlob(keyName);
        }
        if (optionalKeyBlob)
        {
            OemKeyManagerReplyMessage reply(OemKeyManagerReply::getKeyBlob,
                                            common::pack(*optionalKeyBlob));
            client->write(reply.serialize());
        }
        else
        {
            LOGW(GuardWrapper::getGuard().getLogger(),
                "OemKeyManagerImpl: could not get keyblob %s", keyName.c_str());
        }
    }
    else
    {
        LOGW(GuardWrapper::getGuard().getLogger(),
            "OemKeyManagerImpl: could not unpack data");
    }
}

#ifdef UNIT_TEST
template class OemKeyManagerImpl<SendSameThreadPolicy, ReceiveSameThreadPolicy>;
#else
template class OemKeyManagerImpl<ProcessEventsInWorkerThreadThreadPolicy,
                                 ProcessClientRequestsInWorkerThreadPolicy>;
#endif
} // impl
} // oemkeymanager
} // ahu
} // mitsubishielectric
} // com
