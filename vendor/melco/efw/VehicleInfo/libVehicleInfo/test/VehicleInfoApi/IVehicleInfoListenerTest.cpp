/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IVehicleInfoListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

class IVehicleInfoListenerTest : public ::testing::Test {
public:
    IVehicleInfoListenerTest()
        : mChannelName{"Channel Name"}
        , mFrameName{"Frame Name"}
        , mSignalName{"Signal Name"}
        , mVehicleInfoListener{}
    {
    }

    const std::string mChannelName;
    const std::string mFrameName;
    const std::string mSignalName;

    IVehicleInfoListener mVehicleInfoListener;
};

TEST_F(IVehicleInfoListenerTest, notifyChange_must_output_log_message_for_ByteArray_overload)
{
    mVehicleInfoListener.notifyChange(mChannelName, mFrameName, mSignalName,
                                      std::vector<uint8_t>{});
}

TEST_F(IVehicleInfoListenerTest, notifyChange_must_output_log_message_for_Int32_overload)
{
    mVehicleInfoListener.notifyChange(mChannelName, mFrameName, mSignalName, int32_t{});
}

TEST_F(IVehicleInfoListenerTest, notifyChange_must_output_log_message_for_Int64_overload)
{
    mVehicleInfoListener.notifyChange(mChannelName, mFrameName, mSignalName, int64_t{});
}

TEST_F(IVehicleInfoListenerTest, notifyChange_must_output_log_message_for_Float_overload)
{
    mVehicleInfoListener.notifyChange(mChannelName, mFrameName, mSignalName, float{});
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
