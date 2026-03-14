/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ChangeNotificatorRaw.h>
#include <IVehicleInfoListenerMock.h>

#include <SignalNameConverter.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;

class ChangeNotificatorRawTest : public Test {
protected:
    void SetUp() override
    {
        mChangeNotificatorRaw.reset(new ChangeNotificatorRaw());
        mListenerMock = new IVehicleInfoListenerMock();
        sharedPtr.reset(mListenerMock);
        listener = sharedPtr;
    }

    std::unique_ptr<ChangeNotificatorRaw> mChangeNotificatorRaw;
    IVehicleInfoListenerMock* mListenerMock;

    const std::string mCanChannelName{"FB8"};
    const std::string mFrameName{"Frame_ABCD"};
    const std::string mSignalName{"param_name_A"};

    const std::string mUniqueSignalName{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mSignalName)};

    std::vector<uint8_t> data{1, 2, 3};
    std::shared_ptr<IVehicleInfoListenerMock> sharedPtr;
    std::weak_ptr<IVehicleInfoListenerMock> listener;
};

TEST_F(ChangeNotificatorRawTest, notifyListener)
{
    mChangeNotificatorRaw->setListener(listener);
    EXPECT_CALL(*mListenerMock, notifyChange(mCanChannelName, mFrameName, mSignalName, data))
        .Times(AtLeast(1));
    mChangeNotificatorRaw->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorRawTest, notifyListenerFail)
{
    mChangeNotificatorRaw->setListener(listener);
    EXPECT_CALL(*mListenerMock, notifyChange(mCanChannelName, mFrameName, mSignalName, data))
        .Times(0);
    sharedPtr.reset(new IVehicleInfoListenerMock);

    mChangeNotificatorRaw->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorRawTest, listenerNotSet)
{
    EXPECT_CALL(*mListenerMock, notifyChange(mCanChannelName, mFrameName, mSignalName, data))
        .Times(0);

    mChangeNotificatorRaw->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorRawTest, must_output_log_message_if_signal_name_is_invalid)
{
    mChangeNotificatorRaw->setListener(listener);

    EXPECT_CALL(*mListenerMock, notifyChange(_, _, _, Matcher<std::vector<uint8_t>>(_))).Times(0);

    const std::string invalidSignalName{""};
    mChangeNotificatorRaw->notifyChange(invalidSignalName, data);
}
}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
