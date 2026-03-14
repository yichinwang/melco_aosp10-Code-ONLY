/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSystemOperations_mock.h"
#include "IAuthData.h"
#include "AuthDataFilesMgr.h"

using ::testing::SetArgReferee;
using ::testing::Return;
using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class AuthDataFilesMgr_test: public ::testing::Test
{
public:
    std::shared_ptr<FileSystemOperationsMock> fso;
    std::shared_ptr<AuthDataFilesMgr> mgr;
    std::string UNIQUE_ID = "7398485150";
    std::string PATH = "path/to/sdcard";
    std::string CFG  = "7398485150_SAM_DebuggingL2.json";
    std::string CRT  = "SAMcert.pem";
    std::string SIG  = "7398485150_SAM_DebuggingL2.sig";
    const uint32_t ADATA_FILES_AMOUNT = 3;

    AuthDataFilesMgr_test()
    {
        fso = std::make_shared<FileSystemOperationsMock>();
        mgr = std::make_shared<AuthDataFilesMgr>(fso);
    }

    ~AuthDataFilesMgr_test() {}
    void SetUp() {}
    void TearDown() {}

    std::vector<std::string> dongle(std::string& cfg, std::string& crt, std::string& sig)
    {
        std::vector<std::string> files;
        files.push_back(cfg);
        files.push_back(crt);
        files.push_back(sig);
        return files;
    }
};

TEST_F(AuthDataFilesMgr_test, getAuthDataFiles_NF)
{
    EXPECT_CALL(*fso, getFilesFromPath(PATH, _))
        .WillOnce(DoAll(SetArgReferee<1>(dongle(CFG, CRT, SIG)),
                        Return(IOErrorCode::OK)));

    std::vector<std::string> out;
    EXPECT_TRUE(mgr->getAuthDataFiles(UNIQUE_ID, PATH, out));
    EXPECT_EQ(CFG, out[0]);
    EXPECT_EQ(CRT, out[1]);
    EXPECT_EQ(SIG, out[2]);
}

/*
 *  Test valid regular expression
 */
TEST_F(AuthDataFilesMgr_test, getAuthDataFiles_ValidRegex)
{
    std::vector<std::string> valCfgs;
    valCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL1.json");
    valCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL2.json");
    valCfgs.push_back(UNIQUE_ID + "_SAM_LoggingL1.json");
    valCfgs.push_back(UNIQUE_ID + "_SAM_LoggingL2.json");

    for (auto & elem : valCfgs) {
        EXPECT_CALL(*fso, getFilesFromPath(PATH, _))
            .WillOnce(DoAll(SetArgReferee<1>(dongle(elem, CRT, SIG)),
                            Return(IOErrorCode::OK)));

        std::vector<std::string> out;
        EXPECT_TRUE(mgr->getAuthDataFiles(UNIQUE_ID, PATH, out));
        EXPECT_EQ(ADATA_FILES_AMOUNT, out.size());
        EXPECT_EQ(elem, out[0]);
    }
}

TEST_F(AuthDataFilesMgr_test, getAuthDataFiles_WrongPath)
{
    EXPECT_CALL(*fso, getFilesFromPath(_, _))
         .WillOnce(Return(IOErrorCode::OPEN_FAILED));

    std::vector<std::string> out;
    EXPECT_FALSE(mgr->getAuthDataFiles(UNIQUE_ID, PATH, out));
    EXPECT_EQ(true, out.empty());
}

TEST_F(AuthDataFilesMgr_test, getAuthDataFiles_WrongFilesAmount)
{
    std::vector<std::string> allFiles;
    allFiles.push_back(CFG);
    allFiles.push_back(CRT);

    EXPECT_CALL(*fso, getFilesFromPath(PATH, _))
        .WillOnce(DoAll(SetArgReferee<1>(allFiles),
                        Return(IOErrorCode::OK)));

    std::vector<std::string> out;
    EXPECT_FALSE(mgr->getAuthDataFiles(UNIQUE_ID, PATH, out));
    EXPECT_NE(ADATA_FILES_AMOUNT, allFiles.size());
}

TEST_F (AuthDataFilesMgr_test, getAuthDataFiles_EmptyDeviceId)
{
    EXPECT_CALL(*fso, getFilesFromPath(PATH, _))
        .WillOnce(DoAll(SetArgReferee<1>(dongle(CFG, CRT, SIG)),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(_, _))
        .Times(0);

    std::vector<std::string> out;
    EXPECT_FALSE(mgr->getAuthDataFiles("", PATH, out));
}

/*
 *  Test invalid regular expression
 */
TEST_F(AuthDataFilesMgr_test, getAuthDataFiles_InvalidRegex)
{
    std::vector<std::string> invalCfgs;
    invalCfgs.push_back("739848.json");
    invalCfgs.push_back("0_SAM_DebuggingL1.json");
    invalCfgs.push_back("_SAM_DebuggingL1.json");
    invalCfgs.push_back("6398485150_SAM_DebuggingL2.json");
    invalCfgs.push_back("1" + UNIQUE_ID + "_SAM_DebuggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL13.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL3.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_InvalidL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_ABC_DebuggingL2.json");
    invalCfgs.push_back(UNIQUE_ID + "_sAM_DebuggingL1.Json");
    invalCfgs.push_back(UNIQUE_ID + "_S0M_DebuggingL2.js0n");
    invalCfgs.push_back(UNIQUE_ID + "_MAS_DebuggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_LoggingL1.jsonn");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_debuggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAMDebuggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL1..json");
    invalCfgs.push_back(UNIQUE_ID + "SAM_LoggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "SAMDebuggingL1.json");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_LoggingL2.nosj");
    invalCfgs.push_back(UNIQUE_ID + "_SAM_DebuggingL1.txtw");

    for (auto & elem : invalCfgs) {
        EXPECT_CALL(*fso, getFilesFromPath(PATH, _))
            .WillOnce(DoAll(SetArgReferee<1>(dongle(elem, CRT, SIG)),
                            Return(IOErrorCode::OK)));

        std::vector<std::string> out;
        EXPECT_FALSE(mgr->getAuthDataFiles(UNIQUE_ID, PATH, out));
        EXPECT_NE(ADATA_FILES_AMOUNT, out.size());
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
