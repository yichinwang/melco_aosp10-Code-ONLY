/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuthDataFactory.h"
#include "JsonParser_mock.h"
#include "OpenSslHelper_mock.h"
#include "FileSystemOperations_mock.h"
#include "AuthDataFilesMgr_mock.h"
#include "SecNotifier_mock.h"
#include "ValidityCounter_mock.h"

using ::testing::SetArgReferee;
using ::testing::Return;
using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class AuthDataFactory_test: public ::testing::Test
{
public:
    std::unique_ptr <JsonParserMock> jsonParser;
    std::unique_ptr <OpenSslHelperMock> openSsl;
    std::unique_ptr <FileSystemOperationsMock> fso;
    std::shared_ptr <AuthDataFilesMgrMock> authDataMgr;
    std::shared_ptr <SecNotifierMock> secNotifier;
    std::shared_ptr <ValidityCounterMock> validityCounter;
    std::string correctUniqueID = "24P0ABCD";
    std::string path = "path/to/sdcard";
    std::string correctCfg = "24P0ABCD_SAM_DebuggingL1.json";
    std::string correctCrt = "SAMcert.pem";
    std::string correctSig = "24P0ABCD_SAM_DebuggingL1.sig";
    std::string oldDauthCfg = "24P0ABCD_SAM_DebuggingL2.json";
    std::string oldDauthCrt = correctCrt;
    std::string oldDauthSig = "24P0ABCD_SAM_DebuggingL2.sig";

    AuthDataFactory_test()
    {
        jsonParser = std::make_unique<JsonParserMock>();
        openSsl = std::make_unique<OpenSslHelperMock>();
        fso = std::make_unique<FileSystemOperationsMock>();
        authDataMgr = std::make_shared<AuthDataFilesMgrMock>();
        secNotifier = std::make_shared<SecNotifierMock>();
        validityCounter = std::make_shared<ValidityCounterMock>();
    }

    AuthData createValidAuthData()
    {
        AuthData aData;
        aData.signatureFileName = correctSig;
        aData.certificateFileName = correctCrt;
        aData.install = true;
        aData.deviceUniqueID = correctUniqueID;
        aData.validityCounter = 0;
        aData.samType = SAMType::DEBUGGING_L1;
        aData.timeStamp = 132073013194479015;

        return aData;
    }

    /* backed up AuthData stored at /data/vendor/dauth */
    AuthData createOldValidAuthData()
    {
        AuthData aData = createValidAuthData();
        aData.signatureFileName = oldDauthSig;
        return aData;
    }

    std::vector<std::string> validAuthDataFiles()
    {
        std::vector<std::string> files;
        files.push_back(correctCfg);
        files.push_back(correctCrt);
        files.push_back(correctSig);
        return files;
    }

    std::vector<std::string> oldAuthDataFiles()
    {
        std::vector<std::string> files;
        files.push_back(oldDauthCfg);
        files.push_back(oldDauthCrt);
        files.push_back(oldDauthSig);
        return files;
    }

    void verifyAuthDataRead()
    {
        EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, path, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<2>(validAuthDataFiles()),
                            Return(true)));
        EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctCfg, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
        EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctCrt, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
        EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctSig, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
    }

    void verifyOldAuthDataRead()
    {
        EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, DAUTH_PATH, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<2>(oldAuthDataFiles()),
                            Return(true)));
        EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCfg), _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
        EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCrt), _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
        EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthSig), _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                            Return(IOErrorCode::OK)));
    }

    void verifyOldAuthDataUnlinked()
    {
        EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, DAUTH_PATH, _))
            .Times(1)
            .WillOnce(DoAll(SetArgReferee<2>(oldAuthDataFiles()),
                            Return(true)));
        EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthCfg))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
        EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthCrt))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
        EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthSig))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
    }

    void verifyAuthDataDumped()
    {
        EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctCfg, _))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
        EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctCrt, _))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
        EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctSig, _))
            .Times(1)
            .WillOnce(Return(IOErrorCode::OK));
    }

    ~AuthDataFactory_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(AuthDataFactory_test, createAuthData_NF)
{
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(createValidAuthData()),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    verifyAuthDataDumped();
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_InstallFalse_NF)
{
    AuthData aData = createValidAuthData();
    aData.install = false;

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    /* no dump */
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_getOldAuthDataFilesFailed_EF)
{
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(createValidAuthData()),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    /* can't get old files */
    EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, DAUTH_PATH, _))
        .Times(1)
        .WillOnce(Return(false));
    /* no unlinks */
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    verifyAuthDataDumped();
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_emptyFile_EF)
{
    EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, path, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<2>(validAuthDataFiles()),
                        Return(true)));
    EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctCfg, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()), /* empty */
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctCrt, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(path + "/" + correctSig, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_certificateNotValid_EF)
{
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::CERTIFICATE_NOT_VALID));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_parseError_EF)
{
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(createValidAuthData()),
                        Return(ParsingResult::JSON_CORRUPTED)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_putFileContentError_authData_EF)
{
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(createValidAuthData()),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctCfg, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::WRITE_ERROR));
    EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctCrt, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::WRITE_ERROR));
     EXPECT_CALL(*fso, putFileContent(DAUTH_PATH + correctSig, _))
        .Times(1)
        .WillOnce(Return(IOErrorCode::WRITE_ERROR));
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_incorrectSerialNumber_EF)
{
    AuthData aData = createValidAuthData();
    aData.deviceUniqueID = "incorrectId";

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_invalidSamType_EF)
{
    AuthData aData = createValidAuthData();
    aData.samType = SAMType::INVALID;

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_invalidCertFilename_EF)
{
    AuthData aData = createValidAuthData();
    aData.certificateFileName = "invalid";

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_invalidSigFilename_EF)
{
    AuthData aData = createValidAuthData();
    aData.signatureFileName = "invalid";

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_invalidValidityCounter_EF)
{
    AuthData aData = createValidAuthData();

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_getNewAuthDataFilesFailed_EF)
{
    EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, path, _))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_isBoot_NF)
{
    verifyOldAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(createOldValidAuthData()),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*fso, unlink(_))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(DAUTH_PATH, secNotifier, true));
}

TEST_F(AuthDataFactory_test, createAuthData_isBoot_emptyCfg_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCfg), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()), /* empty */
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCrt), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthSig), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                        Return(IOErrorCode::OK)));
    verifyOldAuthDataUnlinked();
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(DAUTH_PATH, secNotifier, true));
}

TEST_F(AuthDataFactory_test, createAuthData_isBoot_emptySig_EF)
{
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCfg), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData({'f', 'a', 'k', 'e'})),
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthCrt), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()), /* empty */
                        Return(IOErrorCode::OK)));
    EXPECT_CALL(*fso, getFileContentFileData(DAUTH_PATH + ("/" + oldDauthSig), _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(FileData()), /* empty */
                        Return(IOErrorCode::OK)));
    verifyOldAuthDataUnlinked();
    EXPECT_CALL(*fso, putFileContent(_, _))
        .Times(0);
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(DAUTH_PATH, secNotifier, true));
}

TEST_F(AuthDataFactory_test, createAuthData_unlinkAll_EF)
{
    AuthData aData = createValidAuthData();
    aData.install = false;

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*authDataMgr, getAuthDataFiles(correctUniqueID, DAUTH_PATH, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<2>(oldAuthDataFiles()),
                        Return(true)));
    EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthCfg))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OPEN_FAILED));
    EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthCrt))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*fso, unlink(DAUTH_PATH + oldDauthSig))
        .Times(1)
        .WillOnce(Return(IOErrorCode::OK));
    EXPECT_CALL(*validityCounter, update(_))
        .Times(0);
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);
    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_validityCounterUpdate_EF)
{
    AuthData aData = createValidAuthData();

    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    verifyAuthDataDumped();
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(0);
    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_FALSE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_NoDump_LOGGING_L1)
{
    AuthData aData = createValidAuthData();
    aData.samType = SAMType::LOGGING_L1;
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    /* no dump */
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(path, secNotifier, false));
}

TEST_F(AuthDataFactory_test, createAuthData_NoDump_LOGGING_L2)
{
    AuthData aData = createValidAuthData();
    aData.samType = SAMType::LOGGING_L2;
    verifyAuthDataRead();
    EXPECT_CALL(*openSsl, verifyFileSignature(_, _, _))
        .Times(1)
        .WillOnce(Return(VerifyResult::VERIFIED));
    EXPECT_CALL(*jsonParser, parse(_, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(aData),
                        Return(ParsingResult::OK)));
    EXPECT_CALL(*validityCounter, valid(_, _))
        .Times(1)
        .WillOnce(Return(true));
    verifyOldAuthDataUnlinked();
    /* no dump */
    EXPECT_CALL(*validityCounter, update(_))
        .Times(1)
        .WillOnce(Return(true));
    EXPECT_CALL(*secNotifier, setAuthData(_))
        .Times(1);

    auto authDataFactory = std::make_shared<AuthDataFactory>(std::move(fso),
                                                             authDataMgr,
                                                             std::move(openSsl),
                                                             std::move(jsonParser),
                                                             validityCounter,
                                                             correctUniqueID);
    EXPECT_TRUE(authDataFactory->createAuthData(path, secNotifier, false));
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
