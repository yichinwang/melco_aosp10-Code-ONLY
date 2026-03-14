package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.Images;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.remote.Executor;

public class ImagesTest extends DlTestCase {

    private void fillValidImage(Images.Image img) {
        img.format = Images.ImageFormat.SXM_IMAGE_JPEG;
        img.size = 10;
        img.desc = new Images.ImageDesc();
        img.desc.type = "type";
        img.desc.module = "module";
        img.desc.file = "file";
    }

    /* Test normal path */
    public void testPath() throws DlException {
        Images s = getImages();
        assertNotNull("Null Images", s);
        Images.Image in = new Images.Image();
        Images.ImagePathOut out = new Images.ImagePathOut();

        fillValidImage(in);

        /* Test normal path with null out */
        Images.SXMError err = s.path(in, null);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_FAULT, err);

        /* Test normal path with invalid format */
        in.format = Images.ImageFormat.SXM_IMAGE_PNG;
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal path with invalid size */
        in.format = Images.ImageFormat.SXM_IMAGE_JPEG;
        in.size = 5;
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal path with invalid desc type */
        in.size = 10;
        in.desc.type = "epyt";
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal path with invalid desc module */
        in.desc.type = "type";
        in.desc.module = "eludom";
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal path with invalid desc file */
        in.desc.module = "module";
        in.desc.file = "elif";
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normalpath with valid parameters */
        in.desc.file = "file";
        err = s.path(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong path", "test_stub_path", out.path);
    }

    /* Test path with broken url. DlException expected */
    public void testPathBroken() throws DlException {
        Images s = getBrokenImages();
        assertNotNull("Null Images", s);
        Images.Image in = new Images.Image();
        Images.ImagePathOut out = new Images.ImagePathOut();

        try {
            Images.SXMError err = s.path(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal content */
    public void testContent() throws DlException {
        Images s = getImages();
        assertNotNull("Null Images", s);
        Images.Image in = new Images.Image();
        Binary out = new Binary();

        fillValidImage(in);

        /* Test normal content with null out */
        Images.SXMError err = s.content(in, null);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_FAULT, err);

        /* Test normal content with invalid format */
        in.format = Images.ImageFormat.SXM_IMAGE_PNG;
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal content with invalid size */
        in.format = Images.ImageFormat.SXM_IMAGE_JPEG;
        in.size = 5;
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal content with invalid desc type */
        in.size = 10;
        in.desc.type = "epyt";
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal content with invalid desc module */
        in.desc.type = "type";
        in.desc.module = "eludom";
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal content with invalid desc file */
        in.desc.module = "module";
        in.desc.file = "elif";
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_PARAM, err);

        /* Test normal content with valid parameters */
        in.desc.file = "file";
        err = s.content(in, out);
        assertEquals("Wrong error code", Images.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test path with broken url. DlException expected */
    public void testContentBroken() throws DlException {
        Images s = getBrokenImages();
        assertNotNull("Null Images", s);
        Images.Image in = new Images.Image();
        Binary out = new Binary();

        try {
            Images.SXMError err = s.content(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Images.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Images.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
