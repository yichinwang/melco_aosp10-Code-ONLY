/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecucertservice;

import static com.mitsubishielectric.ahu.efw.ecucertservice.Common.ECU_ALIAS;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.res.AssetManager;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CSRType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertType;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    AssetManager.class,
    StringWriter.class,
    JcaPEMWriter.class,
    ECUCertImpl.class,
    Common.class,
    CertificateFactory.class
})
public class ECUCertImplUnitTest {

    private static final String SERIAL_NUMBER = "TF2461779S01350";
    private static final String SUBJECT_NAME = "CN=123121233";

    private static final String CSR_PEM =
            "-----BEGIN CERTIFICATE REQUEST-----\n"
                    + "MIIClzCCAYECAQAwODELMAkGA1UEBhMCTVgxDzANBgNVBAoMBkZDQSBOVjEYMBYG\n"
                    + "A1UEAwwPVEYyNDYxNzc5UzAxMzUwMIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIB\n"
                    + "CgKCAQEAsOkLrvjRfFfpzjMA1yuMyFG5B4hhfkO+GNegaC4ppl21j0+qjG8Qn2Zr\n"
                    + "KNcXNoTWgcY4RgwCp/LwqJ68ZOs8rixXPmR2mY2t8BPVmPQW1PqnPg9tCWdn9829\n"
                    + "N5XYQSENsdOmV12fzUv4IkGT5s3Vx8Re1LEbSvbyHKvbNPsKzOw+IoXHQz1st3n6\n"
                    + "QuWnKVPNhlGFUgsN/rzfnAnesFZmBbDThsKHXn8D+B+7hxwH/COndufiqHo5BEJG\n"
                    + "/UNGe/AJmM0Tt4O24wmuopX+WYfLMvfsJ9pGQse7AsFNeAk7t6Z1Al4UhbgF0Ogo\n"
                    + "gucuGXPSWLeHTLu/zHxnSlYz7ayfhQIDAQABoBwwGgYJKoZIhvcNAQkOMQ0wCzAJ\n"
                    + "BgNVHRMEAjAAMAsGCSqGSIb3DQEBCwOCAQEAA6Hhi1R7Yqu1M/w6VisLyNEDKse7\n"
                    + "ys6yZCHg3/YQfoQQ62mqNbY4e4dS6mMBGU/qeA8RUQrGrFeFxBD8jJ0Dco1j0ovs\n"
                    + "Ocv0GarfjRzgfQhtPUKnVYCCFf2WWaAJrBcxSUED4DFcthlJGhuPJ8H4/oUBUSma\n"
                    + "1zFCVEQk+V0N5uR3kZMQ4fWPZ/qWWFedQCrD0NJivh6SQlDpqB9liVHJy68eryXy\n"
                    + "JYdCks48G61nZxyYOYZrEPFjeolIlDs7cmxL7rSrqJhGRRaRrJBEpEoyqOMm00v1\n"
                    + "iBiuDzolXtbr7MwDXfMuR1Ls7Ht5Hdrlw+1UYgJhTrOb/+zEuI4zPiYQTA==\n"
                    + "-----END CERTIFICATE REQUEST-----\n";

    private static final byte[] CSR_DER = {1, 2, 3};

    private static final String ECU_LEAF_CERT =
            "-----BEGIN CERTIFICATE-----\n"
                    + "MIIEmjCCA4KgAwIBAgIULjhHf7fyKyleIx1oR61/SYqPdzwwDQYJKoZIhvcNAQELB\n"
                    + "QAwgYExNzA1BgNVBAMMLkRFVl9SMUxfTWl0c3ViaXNoaV9FbGVjdHJpY19Db3Jwb3\n"
                    + "JhdGlvbl9FSURfQ0ExDzANBgNVBAoMBkZDQSBOVjEPMA0GA1UEBwwGTG9uZG9uMRc\n"
                    + "wFQYDVQQIDA5Vbml0ZWQgS2luZ2RvbTELMAkGA1UEBhMCR0IwIBcNMjAwMTIxMTEw\n"
                    + "NzI3WhgPMjA2MDA4MDMwOTQ1MTVaMDgxGDAWBgNVBAMMD1RGMjQ2MTc3OVMwMTM1M\n"
                    + "DEPMA0GA1UECgwGRkNBIE5WMQswCQYDVQQGEwJNWDCCASIwDQYJKoZIhvcNAQEBBQ\n"
                    + "ADggEPADCCAQoCggEBAMnfuPDa8GHk8v0UxhKZV/Huml+7er6u00K/dlyc704rz8F\n"
                    + "wFUrEhB774p61wD0N+drkmqQeIP1WbGNuHy0CxyMco+RB8xHpHMQbw1LgLdmmbHzw\n"
                    + "YsQa3n6sBckLMGsr/0wXWTZfjsvjmJpAs1mGYYjmur+Cq9kgk1O1ZB/6SfBmCitJj\n"
                    + "PwI7rfD/BCrP7P3B/6s6QXO6hMMrHqRgNjaM4dkHp/gFWj9j52Akoi8+ghWJgsO+0\n"
                    + "5M8iKW3sj9ro5USmWmJnJvFpTArjBomyL8oeO565fQmLAF44Y7fE+AtWCbqzfmqob\n"
                    + "UmlyAPvfthvGAKPHmzV3umAQCUNnHCYZSXLsCAwEAAaOCAU4wggFKMAkGA1UdEwQC\n"
                    + "MAAwDgYDVR0PAQH/BAQDAgO4MFAGA1UdHwRJMEcwRaBDoEGGP2h0dHA6Ly9ndmMtZ\n"
                    + "GV2LmV4dHJhLmZjYWdyb3VwLmNvbS9jcmxzL2RiMDYxYWRhYTlkZjVhYWJiZjRjZD\n"
                    + "llNDAdBgNVHQ4EFgQUrViE66UfQSCV/mCDc4AI0tq2vgMwgbsGA1UdIwSBszCBsIA\n"
                    + "UpWzAVZdiur6aMsfe0kqVT0VV7CqhgYGkfzB9MTMwMQYDVQQDDCpERVZfTWl0c3Vi\n"
                    + "aXNoaV9FbGVjdHJpY19Db3Jwb3JhdGlvbl9FSURfQ0ExDzANBgNVBAoMBkZDQSBOV\n"
                    + "jEPMA0GA1UEBwwGTG9uZG9uMRcwFQYDVQQIDA5Vbml0ZWQgS2luZ2RvbTELMAkGA1\n"
                    + "UEBhMCR0KCFE17y/QiQr5nPnObyZFOKGBZfCwgMA0GCSqGSIb3DQEBCwUAA4IBAQB\n"
                    + "NPwDpGsT9DKpR0RgjqZooz5t3qQiNSnMPAWHUk7d3FuyNMnjr83YYKDJQFIBzON+O\n"
                    + "kvCn3YNilA3Dol+LCqetrnn5lMrGX9aXQXmUxIK9tYsCZfT27f3ZZR74Ky9zgSDpg\n"
                    + "uSXEXFhcsp0D2i5OwLCZZRWTvCsNrpaFVtMC+vzlKnqqpjIH/u8iIPuKhZFnyVgsl\n"
                    + "wkae68UY9MKWEDpPhzd63ZpAicmK1d0Jt/pHFYYpfdgGAffEBZ6//Cxd9Gd9Uskrd\n"
                    + "7wGTdCStXZxmrmcSVm3KBs22gTIfhnw81VcJXqD1pIkVLEDKwvsrJpSHq+aKVc58d\n"
                    + "CFTacFf1694KC4Q0\n"
                    + "-----END CERTIFICATE-----\n";

    private static final String ECU_INTERMEDIATE_CERT_1 =
            "-----BEGIN CERTIFICATE-----\n"
                    + "MIIEzDCCA7SgAwIBAgIUTXvL9CJCvmc+c5vJkU4oYFl8LCAwDQYJKoZIhvcNAQELB\n"
                    + "QAwfTEzMDEGA1UEAwwqREVWX01pdHN1YmlzaGlfRWxlY3RyaWNfQ29ycG9yYXRpb2\n"
                    + "5fRUlEX0NBMQ8wDQYDVQQKDAZGQ0EgTlYxDzANBgNVBAcMBkxvbmRvbjEXMBUGA1U\n"
                    + "ECAwOVW5pdGVkIEtpbmdkb20xCzAJBgNVBAYTAkdCMCAXDTE4MTIxMjAwMDAwMFoY\n"
                    + "DzIwNTgxMjExMjM1OTU5WjCBgTE3MDUGA1UEAwwuREVWX1IxTF9NaXRzdWJpc2hpX\n"
                    + "0VsZWN0cmljX0NvcnBvcmF0aW9uX0VJRF9DQTEPMA0GA1UECgwGRkNBIE5WMQ8wDQ\n"
                    + "YDVQQHDAZMb25kb24xFzAVBgNVBAgMDlVuaXRlZCBLaW5nZG9tMQswCQYDVQQGEwJ\n"
                    + "HQjCCASIwDQYJKoZIhvcNAQEBBQADggEPADCCAQoCggEBALmtDB1+72oD4ajKJoU1\n"
                    + "JfT+JXhgcLGhhnKg+lKP1nS2JTsII16P1yu1vYJWEcFTFU2yQnjr0Wbsi7AdJ0GCZ\n"
                    + "WcuEM5B+j7A2wFG80JU7GX62Tsdw3xluLX8gf0K7d4ALyKD0Mt84vS7vLZQBHI/Iv\n"
                    + "PcBnrphcjPO7trC3opcyU91ORH6YqlJuGDfiInUISKyznOFXrAWjzW8VHOEaHM4wW\n"
                    + "/1TwSIsqsi26BCOe5UlLfacTOackPZ/WlxbXQ1K7oBswULOsyiRkf4rUJpCt4xYq4\n"
                    + "4Nr9S6GfJHxjxeW2phTTTArgDYBa/tN3UUGxaE9yp5fjBJgbyWwHe1nsIj4rnaMCA\n"
                    + "wEAAaOCATswggE3MA8GA1UdEwEB/wQFMAMBAf8wDgYDVR0PAQH/BAQDAgEGMFAGA1\n"
                    + "UdHwRJMEcwRaBDoEGGP2h0dHA6Ly9ndmMtZGV2LmV4dHJhLmZjYWdyb3VwLmNvbS9\n"
                    + "jcmxzLzc3ZjEzZDQzODk1ZDQ2YTk4N2M4ZDFkYTAdBgNVHQ4EFgQUpWzAVZdiur6a\n"
                    + "Msfe0kqVT0VV7CowgaIGA1UdIwSBmjCBl4AUI7RSFmAt8IlHeEyND8tBVWwqsbKha\n"
                    + "aRnMGUxGzAZBgNVBAMMEkRFVl9GQ0FfSURfUk9PVF9DQTEPMA0GA1UECgwGRkNBIE\n"
                    + "5WMQ8wDQYDVQQHDAZMb25kb24xFzAVBgNVBAgMDlVuaXRlZCBLaW5nZG9tMQswCQY\n"
                    + "DVQQGEwJHQoIUOQc+Md2HuZJHeD+wRhcwj4sQLIUwDQYJKoZIhvcNAQELBQADggEB\n"
                    + "ALXGdz8hRZs0wAYkveVMGTwRmBGRLkm5QtMXKOlrmTaXJIPfJPK5KYejwpPO6H//7\n"
                    + "e9Brfv6AUPPSUsnqj1rsgJ9xr5unKuoEMR6He2rPdgf1zJ/hgRGoaQTGgExdgW7DQ\n"
                    + "CP2wE02wb+rpRV6ZWGDNUn4iIF97IUC7K8R69OOR53beS7ziiwngeO8xLGTmJrP3t\n"
                    + "VArhpFd6MZVTA4ghbjt9EL+VFcWqwrar5NicVIC417ZOxaZmFH/tNn7fO17hJYfq6\n"
                    + "nSAwghQo8EIUuFvE5vC1aB1t2ZqwQGzk0oFxS5YVIA9Q+WJyAjaasGtwlFgCQebKe\n"
                    + "fy8z5mZS+eZbEVTDi4=\n"
                    + "-----END CERTIFICATE-----\n";

    private static final String ECU_INTERMEDIATE_CERT_2 =
            "-----BEGIN CERTIFICATE-----\n"
                    + "MIIETDCCAzSgAwIBAgIUOQc+Md2HuZJHeD+wRhcwj4sQLIUwDQYJKoZIhvcNAQELB\n"
                    + "QAwZTEbMBkGA1UEAwwSREVWX0ZDQV9JRF9ST09UX0NBMQ8wDQYDVQQKDAZGQ0EgTl\n"
                    + "YxDzANBgNVBAcMBkxvbmRvbjEXMBUGA1UECAwOVW5pdGVkIEtpbmdkb20xCzAJBgN\n"
                    + "VBAYTAkdCMCIYDzIwMTgwNzA5MDA1ODI0WhgPMjExNjA3MDkwMDU4MjRaMH0xMzAx\n"
                    + "BgNVBAMMKkRFVl9NaXRzdWJpc2hpX0VsZWN0cmljX0NvcnBvcmF0aW9uX0VJRF9DQ\n"
                    + "TEPMA0GA1UECgwGRkNBIE5WMQ8wDQYDVQQHDAZMb25kb24xFzAVBgNVBAgMDlVuaX\n"
                    + "RlZCBLaW5nZG9tMQswCQYDVQQGEwJHQjCCASIwDQYJKoZIhvcNAQEBBQADggEPADC\n"
                    + "CAQoCggEBAL/9PRIVNpRjSMwyfadXWxklNTF+R7GyqlyUbudrYhXhUzhsT4pqvwxp\n"
                    + "M/7lvwCS7l/8D30YSjg+doaqA+YuYcFFDxiwUBOrRDXVA8d67Ho8+uKf58ymw0Fwq\n"
                    + "JL5pIdmsrAnBh370KD9s5e3/uHXVhORxCS/V/eSY0RZYpHU69DXLV34utYUiTDXzR\n"
                    + "p3H91rQLUAY1GSgL/HEOIP7BWhksmh3lVgJcZWVTEF0HwCKBL+S7L4x/HrlLwkvRy\n"
                    + "5DPf9+Pk3kDVGIWoSGgPBqLPr8F7nFFZWTMIG5pu4h2ETkTgwdJrvoCB+ybk8n/RW\n"
                    + "CYa2l3v5CdSjnslB5kJlgCmgcDkCAwEAAaOB1zCB1DAPBgNVHRMBAf8EBTADAQH/M\n"
                    + "B0GA1UdDgQWBBQjtFIWYC3wiUd4TI0Py0FVbCqxsjAOBgNVHQ8BAf8EBAMCAQYwgZ\n"
                    + "EGA1UdIwSBiTCBhoAU+6y8OQUy2ye5CckB7ZAtQIPRDRChaaRnMGUxGzAZBgNVBAM\n"
                    + "MEkRFVl9GQ0FfSURfUk9PVF9DQTEPMA0GA1UECgwGRkNBIE5WMQ8wDQYDVQQHDAZM\n"
                    + "b25kb24xFzAVBgNVBAgMDlVuaXRlZCBLaW5nZG9tMQswCQYDVQQGEwJHQoIDBP0bM\n"
                    + "A0GCSqGSIb3DQEBCwUAA4IBAQAticg+jOu2PYUSGGllvOICo0sYuNmCTl8cNAiJVN\n"
                    + "Dx7msRFLY/+fJAD9uw69hKnSHjBVZM58Lt1upwahbRW/VaEtxLVf/3QVz5a/v2PUP\n"
                    + "Bi9jQmcwk5IMxomJ9y661vHVOSDF7CSfV8a/zfjy/dzgvByTNwHramzrw6sRuYPih\n"
                    + "UtHUGgGDeSg8b/oYStpE6pXJWEqvlE7CgmtLDQ6yCbcI3ta7HevN8tMqqlhg1uXmJ\n"
                    + "MovHfVhru11wXWCSd5P1OLkQNy7DhJaR8uGcwc5xfhUoX6YQQXHJleQq2rIUInhSw\n"
                    + "2ahVqjpUORiGfYS/8U4VVvUBZblub6aodHtXotBR6G\n"
                    + "-----END CERTIFICATE-----\n";

    private static final String INVALID_CERT =
            "-----BEGIN CERTIFICATE-----\n"
                    + "MIIETDCCAzSgAwIBAgIUOQc+Md2HuZJHeD+wRhcwj4sQLIUwDQYJKoZIhvcNAQELB\n"
                    + "QAwZTEbMBkGA1UEAwwSREVWX0ZDQV9JRF9ST09UX0NBMQ8wDQYDVQQKDAZGQ0EgTl\n"
                    + "YxDzANBgNVBAcMBkxvbmRvbjEXMBUGA1UECAwOVW5pdGVkIEtpbmdkb20xCzAJBgN\n"
                    + "VBAYTAkdCMCIYDzIwMTgwNzA5MDA1ODI0WhgPMjExNjA3MDkwMDU4MjRaMH0xMzAx\n"
                    + "BgNVBAMMKkRFVl9NaXRzdWJpc2hpX0VsZW3233N0cmljX0NvcnBvcmF0aW9uX0VJRF9DQ\n"
                    + "TEPMA0GA1UECgwGRkNBIE5WMQ8wDQYDVQQHDAZMb25kb24xFzAVBgNVBAgMDlVuaX\n"
                    + "RlZCBLaW5nZG9tMQswCQYDVQQGEwJHQjCCASIwDQYJKoZIhvcNAQEBBQADggEPADC\n"
                    + "CAQoCggEBAL/9PRIVNpRjSMwyfadXWxklNTF+R7GyqlyUbudrYhXhUzhsT4pqvwxp\n"
                    + "M/7lvwCS7l/8D30YSjg+doaqA+YuYcFFDxiwUBOrRDXVA8d67Ho8+uKf58ymw0Fwq\n"
                    + "JL5pIdmsrAnBh370KD9s5e3/uHXVhORxCS/V/eSY0RZYpHU69DXLV34utYUiTDXzR\n"
                    + "p3H91rQLUAY1GSgL/HEOIP7BWhksmh3lVgJcZWVTEF0HwCKBL+S7L4x/HrlLwkvRy\n"
                    + "5DPf9+Pk3kDVGIWoSGgPBqLPr8F7nFFZWTMIG5pu4h2ETkTgwdJrvoCB+ybk8n/RW\n"
                    + "CYa2l3v5CdSjnslB5kJlgCmgcDkCAwEAAaOB1zCB1DAPBgNVHRMBAf8EBTADAQH/M\n"
                    + "B0GA1UdDgQWBBQjtFIWYC3wiUd4TI0Py0FVbCqxsjAOBgNVHQ8BAf8EBAMCAQYwgZ\n"
                    + "EGA1UdIwSBiTCBhoAU+6y8OQUy2ye5CckB7ZAtQIPRDRChaaRnMGUxGzAZBgNVBAM\n"
                    + "MEkRFVl9GQ0FfSURfUk9PVF9DQTEPMA0GA1UECgwGRkNBIE5WMQ8wDQYDVQQHDAZM\n"
                    + "b25kb24xFzAVBgNVBAgMDlVuaXRlZCBLaW5nZG9tMQswCQYDVQQGEwJHQoIDBP0bM\n"
                    + "A0GCSqGSIb3DQEBCwUAA4IBAQAticg+jOu2PYUSGGllvOICo0sYuNmCTl8cNAiJVN\n"
                    + "Dx7msRFLY/+fJAD9uw69hKnSHjBVZM58Lt1upwahbRW/VaEtxLVf/3QVz5a/v2PUP\n"
                    + "Bi9jQmcwk5IMxomJ9y661vHVOSDF7CSfV8a/zfjy/dzgvByTNwHramzrw6sRuYPih\n"
                    + "UtHUGgGDeSg8b/oYStpE6pXJWEqvlE7CgmtLDQ6yCbcI3ta7HevN8tMqqlhg1uXmJ\n"
                    + "MovHfVhru11wXWCSd5P1OLkQNy7DhJaR8uGcwc5xfhUoX6YQQXHJleQq2rIUInhSw\n"
                    + "2ahVqjpUORiGfYS/8U4VVvUBZblub6aodHtXotBR6G\n"
                    + "-----END CERTIFICATE-----\n";

    private static final int MANAGER_UID = 35;
    private static final int APP_UID = 25;

    @Mock IECUConnector ecuConnector;

    @Mock IAndroidKeyStore androidKeyStoreWrapper;

    @Mock ICSRGenerator csrGenerator;

    @Mock ISerialNumber serialNumber;

    @Mock IDTCManager dtcManager;

    @Mock IInstallationStatusManager installationStatusManager;

    @Mock IMelcoCertProvider melcoCertProvider;

    @Mock CertificateFactory certificateFactoryMock;

    @Mock Context mContext;

    @Mock AssetManager mAssetManager;

    @Mock InputStream mInputStream;

    @Test
    public void exportCSRInPemFormat() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(Boolean.TRUE);
        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS))
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count++ == 1) return keyPair;
                                return null;
                            }
                        });
        when(serialNumber.getSubjectName()).thenReturn(SUBJECT_NAME);
        when(ecuConnector.restoreKey(MANAGER_UID, ECU_ALIAS)).thenReturn(Boolean.TRUE);
        when(csrGenerator.generateCSR(CSRType.PEM, keyPair, SUBJECT_NAME))
                .thenReturn(CSR_PEM.getBytes());
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);
        assertEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void exportCSRInPemFormatRSAKeysNotBackedUP() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(Boolean.TRUE);
        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS)).thenReturn(null);
        when(serialNumber.getSubjectName()).thenReturn(SUBJECT_NAME);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(Boolean.FALSE);
        when(csrGenerator.generateCSR(CSRType.PEM, keyPair, SUBJECT_NAME))
                .thenReturn(CSR_PEM.getBytes());
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);
        assertNotEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void exportCSRSubjectNameIsEmpty() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);

        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(serialNumber.getSubjectName()).thenReturn("");

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);

        assertNotEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void exportCSRKeyPairIsNull() {
        KeyPair keyPair = null;

        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(serialNumber.getSubjectName()).thenReturn("");

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);

        assertNotEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void exportCSRInDerFormat() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);

        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(serialNumber.getSubjectName()).thenReturn(SUBJECT_NAME);
        when(csrGenerator.generateCSR(CSRType.DER, keyPair, SUBJECT_NAME)).thenReturn(CSR_DER);

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.DER, MANAGER_UID);

        assertEquals(CSR_DER, csr);
    }

    @Test
    public void getKeyAlias() {
        when(ecuConnector.copyKey(APP_UID, MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        String keyAlias = ecuCert.getKeyAlias(APP_UID, MANAGER_UID);
        assertEquals(0, ECU_ALIAS.compareTo(keyAlias));
    }

    @Test
    public void getKeyAliasWrongAppUID() {
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        String keyAlias = ecuCert.getKeyAlias(-1, MANAGER_UID);
        assertEquals(0, "".compareTo(keyAlias));
    }

    @Test
    public void getKeyAliasWrongManagerUID() {
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        String keyAlias = ecuCert.getKeyAlias(APP_UID, -1);
        assertEquals(0, "".compareTo(keyAlias));
    }

    @Test
    public void getKeyAliasCopyKeyError() {
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        when(ecuConnector.copyKey(APP_UID, MANAGER_UID, ECU_ALIAS)).thenReturn(false);
        String keyAlias = ecuCert.getKeyAlias(APP_UID, MANAGER_UID);
        assertEquals(0, "".compareTo(keyAlias));
    }

    @Test
    public void getKeyAliasCertificateNotInstalled() {
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        String keyAlias = ecuCert.getKeyAlias(APP_UID, MANAGER_UID);

        assertEquals(0, "".compareTo(keyAlias));
        verify(ecuConnector, never()).copyKey(anyInt(), anyInt(), anyString());
    }

    @Test
    public void importECUCertChain() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(true);

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS, operationResult);
    }

    @Test
    public void importECUEmptyChain() {
        List<byte[]> data = new ArrayList<>();
        CertificateChain certChain = new CertificateChain(data);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.NOT_VALID_CERTIFICATE, operationResult);
    }

    @Test
    public void importECUCertChainSerialNumberIsEmpty() {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(serialNumber.getSerialNumber()).thenReturn("");

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainStoreCertChainException() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);

        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);
        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainCertChainInstallError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_2_INSTALLATION_ERROR);
        when(dtcManager.healDTC()).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(true);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS, operationResult);
    }

    @Test
    public void importECUCertChainStoreCertChainError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(false);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);

        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainVerifyCertChainError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.SIGNATURE_VALIDATION_ERROR);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);

        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.SIGNATURE_VALIDATION_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainValidatePrivKeyError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(false);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.WRONG_PUBLIC_KEY, operationResult);
    }

    @Test
    public void importECUCertChainStoreKeyError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(false);

        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainWrongManageId() {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, -1, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainUpdateInstallationStatusError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(false);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainValidatePrivKeyErrorAndUpdateInstallStatusError()
            throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(false);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainValidatePrivKeyErrorAndRaiseDTCError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(false);

        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(dtcManager.raiseDTC()).thenReturn(false);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void importECUCertChainValidatePrivKeyErrorAndUpdateStatusError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(false);

        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(false);
        when(dtcManager.raiseDTC()).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(false);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);

        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }

    @Test
    public void getECUIdentityNumber() {
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        String id = ecuCert.getECUIdentityNumber();
        assertEquals(SERIAL_NUMBER, id);
    }

    @Test
    public void resetInstallState() {
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED))
                .thenReturn(true);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertEquals(true, ecuCert.resetInstallState());
    }

    @Test
    public void resetInstallStateNotUpdated() {
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED))
                .thenReturn(false);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertEquals(false, ecuCert.resetInstallState());
    }

    @Test
    public void exportCertificatePEM() throws Exception {
        CertType certType = CertType.PEM;
        Certificate certificate = mock(Certificate.class);
        StringWriter mStringWriter = mock(StringWriter.class);
        JcaPEMWriter mJcaPEMWriter = mock(JcaPEMWriter.class);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        whenNew(StringWriter.class).withNoArguments().thenReturn(mStringWriter);
        whenNew(JcaPEMWriter.class).withArguments(mStringWriter).thenReturn(mJcaPEMWriter);
        when(mStringWriter.toString()).thenReturn("test");
        when(androidKeyStoreWrapper.exportCertificate(ECU_ALIAS)).thenReturn(certificate);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertArrayEquals(
                "test".getBytes(StandardCharsets.UTF_8), ecuCert.exportCertificate(certType));
    }

    @Test
    public void exportCertificateDER() throws Exception {
        CertType certType = CertType.DER;
        Certificate certificate = mock(Certificate.class);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        when(androidKeyStoreWrapper.exportCertificate(ECU_ALIAS)).thenReturn(certificate);
        when(certificate.getEncoded()).thenReturn("test".getBytes());
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertArrayEquals(
                "test".getBytes(StandardCharsets.UTF_8), ecuCert.exportCertificate(certType));
    }

    @Test
    public void exportCertificateDER_BASE64() throws Exception {
        CertType certType = CertType.DER_BASE64;
        Certificate certificate = mock(Certificate.class);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        when(androidKeyStoreWrapper.exportCertificate(ECU_ALIAS)).thenReturn(certificate);
        when(certificate.getEncoded()).thenReturn("test".getBytes());
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertArrayEquals(
                Base64.getEncoder()
                        .encodeToString("test".getBytes(StandardCharsets.UTF_8))
                        .getBytes(),
                ecuCert.exportCertificate(certType));
    }

    @Test
    public void exportCertificateCertificateEncodingException() throws Exception {
        CertType certType = CertType.DER_BASE64;
        Certificate certificate = mock(Certificate.class);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        when(androidKeyStoreWrapper.exportCertificate(ECU_ALIAS)).thenReturn(certificate);
        when(certificate.getEncoded()).thenThrow(CertificateEncodingException.class);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertEquals(0, ecuCert.exportCertificate(certType).length);
    }

    @Test
    public void exportCertificateCertNeverDownloaded() {
        CertType certType = CertType.DER;
        Certificate certificate = mock(Certificate.class);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(androidKeyStoreWrapper.exportCertificate(ECU_ALIAS)).thenReturn(certificate);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        assertEquals(0, ecuCert.exportCertificate(certType).length);
    }

    @Test
    public void importCertificate() throws IOException {
        mockStatic(Common.class);
        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_LEAF_CERT.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(true);
        when(installationStatusManager.getInstallationStatus(true))
                .thenReturn(CertChainInstallStatus.CERT_0_NEVER_DOWNLOADED);
        when(Common.isOnline(mContext)).thenReturn(false);

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult =
                ecuCert.importCertificate(ECU_LEAF_CERT.getBytes(), MANAGER_UID);

        assertEquals(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS, operationResult);
    }

    @Test
    public void importECUCertChainEmptyCert() {
        List<byte[]> data = new ArrayList<>();
        CertificateChain certChain = new CertificateChain(data);

        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(true);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_2_INSTALLATION_ERROR);
        when(dtcManager.healDTC()).thenReturn(true);

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.NOT_VALID_CERTIFICATE, operationResult);
    }

    @Test
    public void getInstallationStatus() {
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        CertChainInstallStatus status = ecuCert.getInstallationStatus();
        assertEquals(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED, status);
    }

    @Test
    public void raiseDTC() {
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);
        when(dtcManager.raiseDTC()).thenReturn(true);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        boolean res = ecuCert.raiseDTC();
        assertEquals(true, res);
    }

    @Test
    public void raiseDTCError() {
        when(dtcManager.raiseDTC()).thenReturn(false);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        boolean res = ecuCert.raiseDTC();
        assertEquals(false, res);
    }

    @Test
    public void raiseDTCUpdateInstallationStatusError() {
        when(dtcManager.raiseDTC()).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(false);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        boolean res = ecuCert.raiseDTC();
        assertEquals(false, res);
    }

    @Test
    public void getECUCertStatus() {
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        when(installationStatusManager.getInstallationStatus(true))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        assertEquals(
                CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED.ordinal(),
                ecuCert.getECUCertStatus());
    }

    @Test
    public void exportCSRInPemFormatRSAKeysNotGenerated() {
        KeyPair keyPair = null;
        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS)).thenReturn(keyPair);
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(true);
        when(serialNumber.getSubjectName()).thenReturn(SUBJECT_NAME);
        when(csrGenerator.generateCSR(CSRType.PEM, keyPair, SUBJECT_NAME))
                .thenReturn(CSR_PEM.getBytes());

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);

        assertNotEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void exportCSRInPemFormatRSAKeysGenerared() {
        PublicKey publicKey = null;
        PrivateKey privateKey = null;
        KeyPair keyPair = new KeyPair(publicKey, privateKey);
        when(androidKeyStoreWrapper.getRSAKeyPair(ECU_ALIAS))
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation) {
                                if (count++ == 1) return keyPair;
                                return null;
                            }
                        });
        when(androidKeyStoreWrapper.generateRSAKeyPair(ECU_ALIAS)).thenReturn(true);
        when(serialNumber.getSubjectName()).thenReturn(SUBJECT_NAME);
        when(csrGenerator.generateCSR(CSRType.PEM, keyPair, SUBJECT_NAME))
                .thenReturn(CSR_PEM.getBytes());
        when(ecuConnector.restoreKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        byte[] csr = ecuCert.exportCSR(CSRType.PEM, MANAGER_UID);
        assertEquals(0, CSR_PEM.compareTo(new String(csr)));
    }

    @Test
    public void getKeyAliasRSAKeysCopyFail() {
        when(ecuConnector.copyKey(APP_UID, MANAGER_UID, ECU_ALIAS)).thenReturn(false);
        when(installationStatusManager.getInstallationStatus(true))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED);
        String keyAlias = ecuCert.getKeyAlias(APP_UID, MANAGER_UID);
        assertEquals("", keyAlias);
    }

    @Test
    public void importECUCertChainCertEmpry() throws IOException, CertificateException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);
        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        mockStatic(CertificateFactory.class);
        when(certificateFactoryMock.generateCertificate(any(ByteArrayInputStream.class)))
                .thenThrow(CertificateException.class);
        when(CertificateFactory.getInstance("X.509"))
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation)
                                    throws CertificateException {
                                if (count++ == 1) return certificateFactoryMock;
                                return CertificateFactory.getInstance("X.509");
                            }
                        });
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(false);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);
        assertEquals(DetailErrorCode.NOT_VALID_CERTIFICATE, operationResult);
    }

    @Test
    public void importECUCertChainNotValidCertificate() throws CertificateException, IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);
        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        mockStatic(CertificateFactory.class);
        when(certificateFactoryMock.generateCertificate(any(ByteArrayInputStream.class)))
                .thenThrow(CertificateException.class);
        when(CertificateFactory.getInstance("X.509"))
                .thenAnswer(
                        new Answer() {
                            private int count = 0;

                            public Object answer(InvocationOnMock invocation)
                                    throws CertificateException {
                                if (count++ == 1) return certificateFactoryMock;
                                return CertificateFactory.getInstance("X.509");
                            }
                        });
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(false);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_2_INSTALLATION_ERROR))
                .thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);
        assertEquals(DetailErrorCode.NOT_VALID_CERTIFICATE, operationResult);
    }

    @Test
    public void importECUCertChainHealDTC() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.updateInstallationStatus(
                        CertChainInstallStatus.CERT_1_DOWNLOADED_AND_INSTALLED))
                .thenReturn(true);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_2_INSTALLATION_ERROR);
        when(dtcManager.healDTC()).thenReturn(true);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS, operationResult);
    }

    @Test
    public void importECUCertChainHealDTCError() throws IOException {
        List<byte[]> data = new ArrayList<>();
        data.add(ECU_LEAF_CERT.getBytes());
        data.add(ECU_INTERMEDIATE_CERT_1.getBytes());
        data.add(ECU_INTERMEDIATE_CERT_2.getBytes());
        CertificateChain certChain = new CertificateChain(data);

        when(androidKeyStoreWrapper.storeCertChain(eq(ECU_ALIAS), any(Certificate[].class)))
                .thenReturn(true);
        when(melcoCertProvider.verifyCertChain(
                        eq("(^|.*, )CN = " + SERIAL_NUMBER + "(, .*|$)"),
                        any(CertificateChain.class)))
                .thenReturn(DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS);
        when(serialNumber.getSerialNumber()).thenReturn(SERIAL_NUMBER);
        when(androidKeyStoreWrapper.validateCertificateAgainstPrivateKey(
                        eq(ECU_ALIAS), any(Certificate.class)))
                .thenReturn(true);
        when(ecuConnector.storeKey(MANAGER_UID, ECU_ALIAS)).thenReturn(true);
        when(installationStatusManager.getInstallationStatus(false))
                .thenReturn(CertChainInstallStatus.CERT_2_INSTALLATION_ERROR);

        when(mContext.getAssets()).thenReturn(mAssetManager);
        when(mAssetManager.open(anyString())).thenReturn(mInputStream);
        when(mInputStream.available()).thenReturn(ECU_INTERMEDIATE_CERT_1.length());
        when(mInputStream.read(any(byte[].class)))
                .thenAnswer(
                        invocation -> {
                            InputStream testInputStream =
                                    new ByteArrayInputStream(ECU_INTERMEDIATE_CERT_1.getBytes());
                            return testInputStream.read(invocation.getArgument(0));
                        });

        ECUCertImpl ecuCert =
                new ECUCertImpl(
                        androidKeyStoreWrapper,
                        ecuConnector,
                        csrGenerator,
                        melcoCertProvider,
                        installationStatusManager,
                        dtcManager,
                        serialNumber,
                        mContext);
        DetailErrorCode operationResult = ecuCert.importCertChain(certChain, MANAGER_UID, true);

        assertEquals(DetailErrorCode.INTERNAL_ERROR, operationResult);
    }
}
