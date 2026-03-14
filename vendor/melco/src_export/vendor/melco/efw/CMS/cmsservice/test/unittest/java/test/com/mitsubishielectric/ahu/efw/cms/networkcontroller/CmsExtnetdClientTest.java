package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import com.mitsubishielectric.ahu.efw.cms.mocks.CppClientMock;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;

import junit.framework.TestCase;

public class CmsExtnetdClientTest extends TestCase {

    private CmsExtnetdClient mCmsExtnetdClient;
    private CppClientMock mCppClient;

    public void testAddIpRuleOk() {
        LinuxIpRule rule = new LinuxIpRule("", "127.0.0.1", "main");
        assertTrue(mCmsExtnetdClient.addIpRule(rule));
    }

    public void testAddIpRuleCommandFail() {
        LinuxIpRule rule = new LinuxIpRule("", "127.0.0.1", "main");

        mCppClient.setResultError();
        assertFalse(mCmsExtnetdClient.addIpRule(rule));
    }

    public void testAddIpRuleRuleIsNull() {
        assertFalse(mCmsExtnetdClient.addIpRule(null));
    }

    public void testRemoveIpRuleOk() {
        LinuxIpRule rule = new LinuxIpRule("", "127.0.0.1", "main");
        assertTrue(mCmsExtnetdClient.removeIpRule(rule));
    }

    public void testRemoveIpRuleCommandFail() {
        LinuxIpRule rule = new LinuxIpRule("", "127.0.0.1", "main");

        mCppClient.setResultError();
        assertFalse(mCmsExtnetdClient.removeIpRule(rule));
    }

    public void testRemoveIpRuleRuleIsNull() {
        assertFalse(mCmsExtnetdClient.removeIpRule(null));
    }

    public void testAddRouteOk() {
        LinuxRoute route = new LinuxRoute(
                "", "", "nonnull", "", "", "", "");

        assertTrue(mCmsExtnetdClient.addRoute(route));
    }

    public void testAddRouteCommandFail() {
        LinuxRoute route = new LinuxRoute(
                "", "", "nonnull", "", "", "", "");

        mCppClient.setResultError();
        assertFalse(mCmsExtnetdClient.addRoute(route));
    }

    public void testAddRouteRouteIsNull() {
        assertFalse(mCmsExtnetdClient.addRoute(null));
    }

    public void testRemoveRouteOk() {
        LinuxRoute route = new LinuxRoute(
                "", "", "nonnull", "", "", "", "");

        assertTrue(mCmsExtnetdClient.removeRoute(route));
    }

    public void testRemoveRouteCommandFail() {
        LinuxRoute route = new LinuxRoute(
                "", "", "nonnull", "", "", "", "");

        mCppClient.setResultError();
        assertFalse(mCmsExtnetdClient.removeRoute(route));
    }

    public void testRemoveRouteRouteIsNull() {
        assertFalse(mCmsExtnetdClient.removeRoute(null));
    }

    @Override
    protected void setUp() {
        mCppClient = new CppClientMock();
        mCmsExtnetdClient = new CmsExtnetdClient(mCppClient);
    }

}
