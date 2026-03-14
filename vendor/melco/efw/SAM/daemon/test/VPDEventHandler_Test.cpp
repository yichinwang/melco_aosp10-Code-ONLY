/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuthDataFactory_mock.h"
#include "SecNotifier_mock.h"
#include "VPDEventHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

using ::testing::Return;
using ::testing::_;

class VPDEventHandler_Test : public ::testing::Test
{
public:
    std::unique_ptr<AuthDataFactoryMock> factory;
    std::shared_ptr<SecNotifierMock> notifier;
    std::unique_ptr<VPDEventHandler> handler;

    VPDEventHandler_Test()
    {
        factory = std::make_unique<AuthDataFactoryMock>();
        notifier = std::make_shared<SecNotifierMock>();
    }
    ~VPDEventHandler_Test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(VPDEventHandler_Test, startNa_NF)
{
    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_START_NA_Event();
}

TEST_F(VPDEventHandler_Test, startColdboot_NF)
{
    EXPECT_CALL(*notifier, resetSequenceId())
        .Times(1);
    EXPECT_CALL(*notifier, sendNotificationOff())
        .Times(1);
    EXPECT_CALL(*factory, createAuthData(DAUTH_PATH, _, true))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*notifier, sendNotificationOn(""))
        .Times(1);

    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_START_COLDBOOT_Event();
}

TEST_F(VPDEventHandler_Test, startColdboot_EF)
{
    EXPECT_CALL(*notifier, resetSequenceId())
        .Times(1);
    EXPECT_CALL(*notifier, sendNotificationOff())
        .Times(1);
    EXPECT_CALL(*factory, createAuthData(DAUTH_PATH, _, true))
        .Times(1)
        .WillOnce(Return(false));

    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_START_COLDBOOT_Event();
}

TEST_F(VPDEventHandler_Test, stop_NF)
{
    EXPECT_CALL(*notifier, removeAuthData())
        .Times(1);

    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_STOP_Event();
}

TEST_F(VPDEventHandler_Test, resume_NF)
{
    EXPECT_CALL(*notifier, loadSequenceId())
        .Times(1);
    EXPECT_CALL(*notifier, sendNotificationOff())
        .Times(1);
    EXPECT_CALL(*factory, createAuthData(DAUTH_PATH, _, true))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*notifier, sendNotificationOn(""))
        .Times(1);

    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_RESUME_Event();
}

TEST_F(VPDEventHandler_Test, resume_EF)
{
    EXPECT_CALL(*notifier, loadSequenceId())
        .Times(1);
    EXPECT_CALL(*notifier, sendNotificationOff())
        .Times(1);
    EXPECT_CALL(*factory, createAuthData(DAUTH_PATH, _, true))
        .Times(1)
        .WillOnce(Return(false));

    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_RESUME_Event();
}

TEST_F(VPDEventHandler_Test, restart_NF)
{
    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_APP_RESTART_Event();
}

TEST_F(VPDEventHandler_Test, default_NF)
{
    handler = std::make_unique<VPDEventHandler>(std::move(factory), notifier);
    handler->on_Default();
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
