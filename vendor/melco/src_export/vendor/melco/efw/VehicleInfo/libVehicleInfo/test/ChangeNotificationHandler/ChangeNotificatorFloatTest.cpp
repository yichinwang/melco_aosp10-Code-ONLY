/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <ChangeNotificatorFloat.h>
#include <IVehicleInfoListenerMock.h>

#include "MockIDataPacker.h"
#include <DataPacker.h>
#include <SignalNameConverter.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using namespace common;

class ChangeNotificatorFloatTest : public Test {
protected:
    void SetUp() override
    {
        mChangeNotificatorFloat.reset(new ChangeNotificatorFloat(mDataPacker));
        mListenerMock = new IVehicleInfoListenerMock();
        sharedPtr.reset(mListenerMock);
        listener = sharedPtr;
    }

    common::DataPacker mDataPacker;
    // NiceMock<MockIDataPacker> mMockIDataPacker;

    std::unique_ptr<ChangeNotificatorFloat> mChangeNotificatorFloat;
    IVehicleInfoListenerMock* mListenerMock;

    const std::string mCanChannelName{"FB8"};
    const std::string mFrameName{"Frame_ABCD"};
    const std::string mSignalName{"param_name_A"};

    const std::string mUniqueSignalName{
        common::SignalNameConverter::assembleFullName(mCanChannelName, mFrameName, mSignalName)};

    float floatValue = 123.5;
    std::vector<uint8_t> data = mDataPacker.pack(floatValue);
    std::shared_ptr<IVehicleInfoListenerMock> sharedPtr;
    std::weak_ptr<IVehicleInfoListenerMock> listener;
};

TEST_F(ChangeNotificatorFloatTest, notifyListener)
{
    mChangeNotificatorFloat->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<float>(floatValue)))
        .Times(AtLeast(1));
    mChangeNotificatorFloat->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorFloatTest, notifyListenerFail)
{
    mChangeNotificatorFloat->setListener(listener);
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<float>(floatValue)))
        .Times(0);
    sharedPtr.reset(new IVehicleInfoListenerMock);

    mChangeNotificatorFloat->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorFloatTest, listenerNotSet)
{
    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<float>(floatValue)))
        .Times(0);

    mChangeNotificatorFloat->notifyChange(mUniqueSignalName, data);
}

TEST_F(ChangeNotificatorFloatTest, must_output_log_message_if_unpacked_data_is_empty)
{
    mChangeNotificatorFloat->setListener(listener);

    EXPECT_CALL(*mListenerMock,
                notifyChange(mCanChannelName, mFrameName, mSignalName, Matcher<float>(_)))
        .Times(0);

    std::vector<uint8_t> emptyData;
    mChangeNotificatorFloat->notifyChange(mUniqueSignalName, emptyData);
}

TEST_F(ChangeNotificatorFloatTest, must_output_log_message_if_signal_name_is_invalid)
{
    mChangeNotificatorFloat->setListener(listener);

    EXPECT_CALL(*mListenerMock, notifyChange(_, _, _, Matcher<float>(_))).Times(0);

    const std::string invalidSignalName{""};
    mChangeNotificatorFloat->notifyChange(invalidSignalName, data);
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
