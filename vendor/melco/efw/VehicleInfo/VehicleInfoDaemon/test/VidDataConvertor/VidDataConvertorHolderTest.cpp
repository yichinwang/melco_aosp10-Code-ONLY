/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VidDataConvertorHolder.h"
#include "MockICanSignalConfigProvider.h"
#include "MockICyclicSignalConfigProvider.h"
#include "MockIVidDataConvertor.h"

#include <gtest/gtest.h>

#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace testing;

class VidDataConvertorHolderTest : public Test {
protected:
    VidDataConvertorHolderTest()
    {
        ON_CALL(mMockCyclicSignalConfigProvider, getCyclicSignalConfig())
            .WillByDefault(ReturnRef(mCyclicSignalConfig));

        ON_CALL(mMockCanSignalConfigProvider, getCanSignalConfig())
            .WillByDefault(ReturnRef(mCanSignalConfig));
    }

    std::unordered_map<std::string, FrameParamConfig> mCyclicSignalConfig;
    std::unordered_map<std::string, CanSignalConfig> mCanSignalConfig;

    NiceMock<MockICyclicSignalConfigProvider> mMockCyclicSignalConfigProvider;
    NiceMock<MockICanSignalConfigProvider> mMockCanSignalConfigProvider;
};

TEST_F(VidDataConvertorHolderTest, must_return_RXDataConverter)
{
    VidDataConvertorHolder dataConvertorHolder{mMockCyclicSignalConfigProvider,
                                               mMockCanSignalConfigProvider};

    IVidDataConvertor& rxDataConverter{dataConvertorHolder.getRXDataConverter()};
}

TEST_F(VidDataConvertorHolderTest, must_return_TXDataConverter)
{
    VidDataConvertorHolder dataConvertorHolder{mMockCyclicSignalConfigProvider,
                                               mMockCanSignalConfigProvider};

    IVidDataConvertor& txDataConverter{dataConvertorHolder.getTXDataConverter()};
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
