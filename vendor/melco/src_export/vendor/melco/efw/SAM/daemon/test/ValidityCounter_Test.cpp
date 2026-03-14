/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSystemOperations_mock.h"
#include "ValidityCounter.h"

using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class ValidityCounter_test: public ::testing::Test
{
public:
    std::shared_ptr<FileSystemOperationsMock> fso;
    uint64_t defaultTs;
    std::string defaultTsStr;
    FileData defaultTsFileData;
    uint16_t defaultVc;
    FileData defaultVcFileData;

    ValidityCounter_test()
    {
        fso = std::make_shared<FileSystemOperationsMock>();
        defaultTs = 132073013194479015;
        defaultTsStr = "132073013194479015";
        defaultTsFileData = FileData(defaultTsStr.begin(), defaultTsStr.end());
        defaultVc = 2;
        defaultVcFileData = FileData({'2'});
    }

    ~ValidityCounter_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(ValidityCounter_test, valid_sameTimestamp_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->valid(defaultTs, 5));
}

TEST_F(ValidityCounter_test, update_sameTimestamp_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, FileData({'3'})))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->update(defaultTs));
}

TEST_F(ValidityCounter_test, valid_newerTimestamp_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->valid(defaultTs + 1, 5));
}

TEST_F(ValidityCounter_test, update_newerTimestamp_NF)
{
    uint64_t newerTs       =  132073013194479016;
    std::string newerTsStr = "132073013194479016";
    FileData newerTsFd = FileData(newerTsStr.begin(), newerTsStr.end());

    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, FileData({'1'})))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*fso, putFileContent(TS_PATH, newerTsFd))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->update(newerTs));
}

TEST_F(ValidityCounter_test, update_setTimeStampFailed_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, putFileContent(TS_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::WRITE_ERROR));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_FALSE(vc->update(defaultTs + 1));
}

TEST_F(ValidityCounter_test, valid_oldTimestamp_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_FALSE(vc->valid(defaultTs - 1, 5));
}

TEST_F(ValidityCounter_test, update_oldTimestamp_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_FALSE(vc->update(defaultTs - 1));
}

TEST_F(ValidityCounter_test, valid_expiredValidityCounter_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->valid(defaultTs, defaultVc + 1));
}

TEST_F(ValidityCounter_test, valid_firstEverDongle_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OPEN_FAILED));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OPEN_FAILED));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->valid(defaultTs, defaultVc));
}

TEST_F(ValidityCounter_test, update_firstEverDongle_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OPEN_FAILED));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OPEN_FAILED));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, FileData({'1'})))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*fso, putFileContent(TS_PATH, defaultTsFileData))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->update(defaultTs));
}

TEST_F(ValidityCounter_test, updateUntilExpired_NF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, FileData({'1'})))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, FileData({'2'})))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*fso, putFileContent(TS_PATH, defaultTsFileData))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_TRUE(vc->valid(defaultTs, defaultVc));
    EXPECT_TRUE(vc->update(defaultTs));
    EXPECT_TRUE(vc->valid(defaultTs, defaultVc));
    EXPECT_TRUE(vc->update(defaultTs));
    EXPECT_FALSE(vc->valid(defaultTs, defaultVc));
}

TEST_F(ValidityCounter_test, update_setValidityCounterFail_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(TS_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultTsFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(VC_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(defaultVcFileData),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, putFileContent(VC_PATH, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::WRITE_ERROR));

    auto vc = std::make_shared<ValidityCounter>(fso);
    EXPECT_FALSE(vc->update(defaultTs));
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
