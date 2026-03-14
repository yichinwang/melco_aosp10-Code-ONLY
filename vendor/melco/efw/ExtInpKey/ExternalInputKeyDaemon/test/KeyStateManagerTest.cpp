/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyStateManager.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyConverter/KeyUniqueId.h"
#include "mock/mock_CpuCom.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::InSequence;
using ::testing::MockFunction;
using ::testing::NiceMock;

using ::testing::DoAll;
using ::testing::Return;
using ::testing::SaveArg;

namespace {
const common::CpuCommand kKeyStateChangedCommand{0x11, 0x80};
}  // namespace

class KeyStateManagerTest : public ::testing::Test {
public:
    KeyStateManagerTest()
    {
        auto cpuCom = std::make_unique<NiceMock<cpucom::v2::mock_ICpuCom>>();
        m_cpuCom = cpuCom.get();
        m_keyStateManager = std::make_unique<KeyStateManager>(std::move(cpuCom));

        ON_CALL(*m_cpuCom, initialize(_, _)).WillByDefault(Return(true));
        ON_CALL(*m_cpuCom, connect()).WillByDefault(Return(true));
        ON_CALL(*m_cpuCom, subscribe(kKeyStateChangedCommand, _))
            .WillByDefault(SaveArg<1>(&m_cpuComCallback));
    }

protected:
    virtual void SetUp() override { extinpkey::impl::InitializeExternalInputKeyLogMessages(); }
    virtual void TearDown() override { extinpkey::impl::TerminateExternalInputKeyLogMessages(); }

    cpucom::v2::mock_ICpuCom* m_cpuCom;
    cpucom::v2::ICpuCom::OnCommand m_cpuComCallback;

    std::unique_ptr<KeyStateManager> m_keyStateManager;
    MockFunction<void(KeyUniqueId, KeyState, int)> m_onKeyStateChanged;
};

TEST_F(KeyStateManagerTest, InitializeFailCpuComInit)
{
    EXPECT_CALL(*m_cpuCom, initialize(_, _)).WillOnce(Return(false));
    bool result = m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());
    EXPECT_FALSE(result);
}

TEST_F(KeyStateManagerTest, InitializeFailCpuComConnect)
{
    EXPECT_CALL(*m_cpuCom, connect()).WillOnce(Return(false));
    bool result = m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());
    EXPECT_FALSE(result);
}

TEST_F(KeyStateManagerTest, PressReleaseEvents)
{
    InSequence sequence;
    m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());

    // Empty payload
    m_cpuComCallback(kKeyStateChangedCommand, {});

    // Browse/Enter key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BROWSE_ENTER, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x01});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BROWSE_ENTER, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00});

    // Screen off key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SCREEN_OFF, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x08});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SCREEN_OFF, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00});

    // Seek up key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SEEK_UP, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x40});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SEEK_UP, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00});

    // Seek down key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SEEK_DOWN, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x01});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SEEK_DOWN, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00});

    // Phone answer key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_ANSWER, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x04});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_ANSWER, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00});

    // Phone hangup key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_HANGUP, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x10});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_HANGUP, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00});

    // Mode advance key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::MODE_ADVANCE, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x40});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::MODE_ADVANCE, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00});

    // Voice recognition key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::VOICE_RECOGNITION, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x01});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::VOICE_RECOGNITION, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Preset advance key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PRESET, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x04});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PRESET, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Right key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::RIGHT, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x40});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::RIGHT, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Left key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::LEFT, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x04});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::LEFT, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Ok key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::OK, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x10});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::OK, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Phone key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x40});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // back key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BACK, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x10});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BACK, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00});
}

TEST_F(KeyStateManagerTest, IgnoredKeys)
{
    m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());

    EXPECT_CALL(m_onKeyStateChanged, Call(_, _, _)).Times(0);
    m_cpuComCallback(kKeyStateChangedCommand, {0x40});
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x20, 0x00, 0x00});
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x20});
}

// Daemon ignores reserved(0x02) and Signal not available(0x03) CAN button states
// Make sure that receiving such commands does not affect press/release behavior
TEST_F(KeyStateManagerTest, IgnoredCanStates)
{
    InSequence sequence;
    m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());

    // Released -> SNA -> Released
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x02});
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Released -> SNA -> Pressed
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x02});
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::VOICE_RECOGNITION, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x01});

    // Pressed -> Reserved -> Released
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x03});
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::VOICE_RECOGNITION, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
}

TEST_F(KeyStateManagerTest, InterleavedEvents)
{
    InSequence sequence;
    m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());

    // Browse/Enter key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BROWSE_ENTER, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x01, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Screen off key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SCREEN_OFF, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x09, 0x00, 0x00, 0x00, 0x00, 0x00});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::BROWSE_ENTER, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x08, 0x00, 0x00, 0x00, 0x00, 0x00});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::SCREEN_OFF, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});

    // Phone answer key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_ANSWER, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x04, 0x00});

    // Phone hangup key
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_HANGUP, KeyState::Pressed, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x14, 0x00});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_ANSWER, KeyState::Released, _));
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::PHONE_HANGUP, KeyState::Released, _));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
}

TEST_F(KeyStateManagerTest, TurnedEvents)
{
    InSequence sequence;
    m_keyStateManager->initialize(m_onKeyStateChanged.AsStdFunction());

    // Increment
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::TUNE_SCROLL, KeyState::Turned, 0));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x40});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::TUNE_SCROLL, KeyState::Turned, 12));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x4C});

    // Decrement
    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::TUNE_SCROLL, KeyState::Turned, 0));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0x80});

    EXPECT_CALL(m_onKeyStateChanged, Call(KeyUniqueId::TUNE_SCROLL, KeyState::Turned, -56));
    m_cpuComCallback(kKeyStateChangedCommand, {0x00, 0xB8});
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
