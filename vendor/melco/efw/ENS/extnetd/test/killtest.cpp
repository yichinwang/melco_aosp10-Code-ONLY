/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <gtest/gtest.h>
#include <string>

#include "commands/kill.h"
#include "constant.h"
#include "mockapiwrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {
namespace test {

class KillTest : public ::testing::Test {
private:
    std::shared_ptr<utils::MockApiWrapper> apiWrapperMock_;
public:
    void SetUp() override
    {
        apiWrapperMock_ = std::make_shared<utils::MockApiWrapper>();
        auto apiWrapper = std::static_pointer_cast<utils::ApiWrapper>(apiWrapperMock_);
        Command::setApiWrapper(apiWrapper);
    }

    void TearDown() override
    {
        apiWrapperMock_ = nullptr;
    }

    auto& getWrapperMock() {
        return *apiWrapperMock_;
    }
};

// Disabled for a time being since design was changed.
TEST_F(KillTest, DISABLED_executeCorrect)
{
    KillCommand command{"-INT 123"};
    ASSERT_EQ(command.execute(), 0);

    getWrapperMock().setForkResult(1000);
    ASSERT_EQ(command.execute(), 0);
}

TEST_F(KillTest, executeError)
{
    getWrapperMock().setExecResult(-1);
    KillCommand command{"-INT 123"};
    ASSERT_EQ(command.execute(), -1);
}

TEST_F(KillTest, forkError)
{
    getWrapperMock().setForkResult(-1);
    KillCommand command{"-INT 123"};
    ASSERT_EQ(command.execute(), -1);
}

TEST_F(KillTest, conversionException)
{
    KillCommand command{""};
    ASSERT_EQ(command.execute(), 0);
}

}  // namespace test
}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
