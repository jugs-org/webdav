/*
 * Copyright (c) 2026 by Oli B.
 *
 * This file is part of webdav-jaxrs.
 *
 * webdav-jaxrs is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * webdav-jaxrs is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with webdav-jaxrs.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.jugs.webdav.fileserver;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpOptions;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration test for WebDAV SEARCH (RFC 5323) on the file server.
 *
 * @author oboehm
 * @since 3.5
 */
public class FileServerSearchTest {

    private static final Logger log = LoggerFactory.getLogger(FileServerSearchTest.class);

    private static final int TEST_PORT = 8003;
    private static final URI TEST_URI = URI.create("http://" + FileServerStarter.getHostname() + ":" + TEST_PORT + "/fileserver");
    private static final File TEST_FOLDER = new File("target", "search-test");

    private static final String SCOPE = TEST_URI + "/target/" + TEST_FOLDER.getName();

    private static final String SELECT = "<dav:select><dav:prop><dav:displayname/><dav:getcontentlength/><dav:resourcetype/></dav:prop></dav:select>";

    @BeforeAll
    static void startFileServer() throws IOException {
        createTestData();
        FileServerStarter.start(new String[]{Integer.toString(TEST_PORT)});
    }

    @AfterAll
    static void stopFileServer() {
        FileServerStarter.stop();
    }

    private static void createTestData() throws IOException {
        FileUtils.deleteDirectory(TEST_FOLDER);
        File sub = new File(TEST_FOLDER, "sub");
        assertTrue(sub.mkdirs(), "test folder should be created");
        FileUtils.writeStringToFile(new File(TEST_FOLDER, "alpha.txt"), "hello", StandardCharsets.UTF_8);
        FileUtils.writeStringToFile(new File(TEST_FOLDER, "beta.log"), "world!!", StandardCharsets.UTF_8);
        FileUtils.writeStringToFile(new File(sub, "gamma.txt"), "hi", StandardCharsets.UTF_8);
        log.info("Test data created in '{}'.", TEST_FOLDER.getAbsolutePath());
    }

    @Test
    void optionsAnnouncesSearch() throws IOException {
        HttpResponse response = execute(new HttpOptions(TEST_URI));
        assertEquals(200, response.getStatusLine().getStatusCode());
        assertTrue(header(response, "Allow").contains("SEARCH"), "Allow header should contain SEARCH but was " + header(response, "Allow"));
        assertEquals("<DAV:basicsearch>", header(response, "DASL"));
    }

    @Test
    void searchFindsResourceByDisplayName() throws IOException {
        HttpResponse response = search(SCOPE, "1", eqDisplayName("alpha.txt"), null, null);
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertTrue(xml.contains("<dav:displayname>alpha.txt</dav:displayname>"), xml);
        assertFalse(xml.contains("beta.log"), xml);
        assertFalse(xml.contains("gamma.txt"), xml);
    }

    @Test
    void searchWithAndAndNotCombinesOperators() throws IOException {
        String where = "<dav:and><dav:gt><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>0</dav:literal></dav:gt>"
                + "<dav:not><dav:is-collection/></dav:not></dav:and>";
        HttpResponse response = search(SCOPE, "1", where, null, null);
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertTrue(xml.contains("alpha.txt"), xml);
        assertTrue(xml.contains("beta.log"), xml);
        assertFalse(xml.contains("/sub"), xml);
    }

    @Test
    void searchWithoutMatchReturnsEmptyMultiStatus() throws IOException {
        HttpResponse response = search(SCOPE, "1", eqDisplayName("nirwana.txt"), null, null);
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertTrue(xml.contains("multistatus"), xml);
        assertFalse(xml.contains("<dav:response"), xml);
    }

    @Test
    void searchReturnsCollectionHrefsWithTrailingSlash() throws IOException {
        HttpResponse response = search(SCOPE, "1", "<dav:is-collection/>", null, null);
        String xml = body(response);
        assertEquals(207, response.getStatusLine().getStatusCode(), xml);
        assertTrue(xml.contains("search-test/</dav:href>"), xml);
        assertTrue(xml.contains("search-test/sub/</dav:href>"),
                "collection hrefs should end with a slash but were: " + xml);
    }

    @Test
    void searchWithDepthZeroReturnsTheScopeItself() throws IOException {
        HttpResponse response = search(SCOPE, "0", "<dav:is-collection/>", null, null);
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertTrue(xml.contains("<dav:resourcetype><dav:collection/></dav:resourcetype>"), xml);
        assertFalse(xml.contains("alpha.txt"), xml);
    }

    @Test
    void searchOrdersDescending() throws IOException {
        String order = "<dav:order><dav:prop><dav:displayname/></dav:prop><dav:descending/></dav:order>";
        HttpResponse response = search(SCOPE, "1", null, order, null);
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        int sub = xml.indexOf("search-test/sub");
        int beta = xml.indexOf("search-test/beta.log");
        int alpha = xml.indexOf("search-test/alpha.txt");
        assertTrue(sub >= 0 && beta >= 0 && alpha >= 0, xml);
        assertTrue(sub < beta && beta < alpha, "descending order expected but was: " + xml);
    }

    @Test
    void searchLimitsResultAndReportsTruncation() throws IOException {
        HttpResponse response = search(SCOPE, "1", null, null, "1");
        assertEquals(207, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertEquals(2, countOccurrences(xml, "<dav:response>"), "one result plus the truncation response expected but was: " + xml);
        assertTrue(xml.contains("507"), "truncation response expected but was: " + xml);
    }

    @Test
    void searchWithInvalidScopeIsRejected() throws IOException {
        final String invalidScope = SCOPE + "/nirwana";
        HttpResponse response = search(invalidScope, "1", null, null, null);
        assertEquals(409, response.getStatusLine().getStatusCode());
        String xml = body(response);
        assertTrue(xml.contains("search-scope-valid"), xml);
        assertTrue(xml.contains(invalidScope), "the condition should point to the invalid scope, but was: " + xml);
        assertTrue(xml.contains("404"), "the condition should report the status of the invalid scope, but was: " + xml);
    }

    @Test
    void searchWithoutBodyIsRejected() throws IOException {
        HttpResponse response = execute(new HttpSearch(TEST_URI));
        assertEquals(400, response.getStatusLine().getStatusCode(), body(response));
    }

    @Test
    void searchAcceptsChunkedRequestWithoutContentLength() throws IOException {
        String request = "<dav:searchrequest xmlns:dav=\"DAV:\"><dav:basicsearch>"
                + SELECT + scope(SCOPE, "1") + "</dav:basicsearch></dav:searchrequest>";
        HttpResponse response = postSearch(TEST_URI, request, true);
        String xml = body(response);
        assertEquals(207, response.getStatusLine().getStatusCode(), xml);
        assertTrue(xml.contains("alpha.txt"), xml);
    }

    @Test
    void searchWithQuerySchemaDiscoveryIsRejected() throws IOException {
        String request = "<dav:query-schema-discovery xmlns:dav=\"DAV:\"><dav:basicsearch/></dav:query-schema-discovery>";
        HttpResponse response = postSearch(TEST_URI, request);
        String xml = body(response);
        assertEquals(422, response.getStatusLine().getStatusCode(), xml);
        assertTrue(xml.contains("search-grammar-discovery-supported"), xml);
    }

    @Test
    void searchWithFileScopeAppliesOnlyToThatFile() throws IOException {
        // RFC 5323, Section 5.4: for a non-collection scope the depth is ignored and only that resource is searched.
        HttpResponse response = search(SCOPE + "/alpha.txt", "infinity", null, null, null);
        String xml = body(response);
        assertEquals(207, response.getStatusLine().getStatusCode(), xml);
        assertTrue(xml.contains("search-test/alpha.txt<"), xml);
        assertFalse(xml.contains("search-test/alpha.txt/"), "file hrefs must not have a trailing slash: " + xml);
        assertFalse(xml.contains("search-test/beta.log"), xml);
        assertFalse(xml.contains("search-test/sub"), xml);
    }

    @Test
    void searchWithIncludeVersionsIsRejected() throws IOException {
        HttpResponse response = executeSearch(TEST_URI, scope(SCOPE, "1", "<dav:include-versions/>"), null, null, "");
        String xml = body(response);
        assertEquals(409, response.getStatusLine().getStatusCode(), xml);
        assertTrue(xml.contains("search-scope-valid"), xml);
        assertTrue(xml.contains(SCOPE), "the condition should point to the scope, but was: " + xml);
    }

    @Test
    void searchWithUnsupportedOperatorIsRejected() throws IOException {
        HttpResponse response = search(SCOPE, "1", "<dav:contains>alpha</dav:contains>", null, null);
        assertEquals(422, response.getStatusLine().getStatusCode());
    }

    @Test
    void searchWithEmptyOrderByIsRejected() throws IOException {
        HttpResponse response = search(SCOPE, "1", null, "", null);
        assertEquals(422, response.getStatusLine().getStatusCode(), body(response));
    }

    @Test
    void searchWithLimitWithoutNResultsIsRejected() throws IOException {
        HttpResponse response = executeSearch(TEST_URI, scope(SCOPE, "1"), null, null, "<dav:limit/>");
        assertEquals(422, response.getStatusLine().getStatusCode(), body(response));
    }

    @Test
    void searchWithEmptyAndIsRejected() throws IOException {
        HttpResponse response = search(SCOPE, "1", "<dav:and/>", null, null);
        assertEquals(422, response.getStatusLine().getStatusCode(), body(response));
    }

    @Test
    void searchWithEmptyOrIsRejected() throws IOException {
        HttpResponse response = search(SCOPE, "1", "<dav:or/>", null, null);
        assertEquals(422, response.getStatusLine().getStatusCode(), body(response));
    }

    @Test
    void searchOnMissingResourceIsRejected() throws IOException {
        HttpResponse response = search(URI.create(TEST_URI + "/nirwana"), scope(SCOPE, "1"), null, null, null);
        assertEquals(404, response.getStatusLine().getStatusCode());
    }

    @Test
    void optionsOfFileAnnouncesSearch() throws IOException {
        HttpResponse response = execute(new HttpOptions(URI.create(SCOPE + "/alpha.txt")));
        assertEquals(200, response.getStatusLine().getStatusCode());
        assertTrue(header(response, "Allow").contains("SEARCH"), "Allow header should contain SEARCH but was " + header(response, "Allow"));
        assertEquals("<DAV:basicsearch>", header(response, "DASL"));
    }

    private static String eqDisplayName(String name) {
        return "<dav:eq><dav:prop><dav:displayname/></dav:prop><dav:literal>" + name + "</dav:literal></dav:eq>";
    }

    private static HttpResponse search(String scope, String depth, String where, String orderBy, String limit) throws IOException {
        return search(TEST_URI, scope(scope, depth), where, orderBy, limit);
    }

    private static HttpResponse search(URI target, String from, String where, String orderBy, String limit) throws IOException {
        final String limitElement = limit == null ? "" : "<dav:limit><dav:nresults>" + limit + "</dav:nresults></dav:limit>";
        return executeSearch(target, from, where, orderBy, limitElement);
    }

    private static HttpResponse executeSearch(URI target, String from, String where, String orderBy, String limitElement) throws IOException {
        String request = "<dav:searchrequest xmlns:dav=\"DAV:\"><dav:basicsearch>"
                + SELECT
                + from
                + (where == null ? "" : "<dav:where>" + where + "</dav:where>")
                + (orderBy == null ? "" : "<dav:orderby>" + orderBy + "</dav:orderby>")
                + limitElement
                + "</dav:basicsearch></dav:searchrequest>";
        return postSearch(target, request);
    }

    private static HttpResponse postSearch(URI target, String request) throws IOException {
        return postSearch(target, request, false);
    }

    private static HttpResponse postSearch(URI target, String request, boolean chunked) throws IOException {
        HttpSearch method = new HttpSearch(target);
        method.setHeader("Content-Type", "application/xml");
        StringEntity entity = new StringEntity(request, StandardCharsets.UTF_8);
        entity.setChunked(chunked);
        method.setEntity(entity);
        return execute(method);
    }

    private static String scope(String href, String depth) {
        return scope(href, depth, "");
    }

    private static String scope(String href, String depth, String extraElements) {
        return "<dav:from><dav:scope><dav:href>" + href + "</dav:href>"
                + "<dav:depth>" + depth + "</dav:depth>" + extraElements + "</dav:scope></dav:from>";
    }

    private static String header(HttpResponse response, String name) {
        Header[] headers = response.getHeaders(name);
        return headers.length == 0 ? "" : headers[0].getValue();
    }

    private static String body(HttpResponse response) throws IOException {
        String xml = IOUtils.toString(response.getEntity().getContent(), StandardCharsets.UTF_8);
        log.debug("Response body is:\n{}", xml);
        return xml;
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        int index = text.indexOf(token);
        while (index >= 0) {
            count++;
            index = text.indexOf(token, index + token.length());
        }
        return count;
    }

    private static HttpResponse execute(HttpUriRequest method) throws IOException {
        try (CloseableHttpClient client = HttpClientBuilder.create().build()) {
            HttpResponse response = client.execute(method);
            HttpEntity entity = response.getEntity();
            return wrap(response, entity == null ? new byte[0] : IOUtils.toByteArray(entity.getContent()));
        }
    }

    private static HttpResponse wrap(HttpResponse response, byte[] content) {
        org.apache.http.entity.BasicHttpEntity filled = new org.apache.http.entity.BasicHttpEntity();
        filled.setContent(new java.io.ByteArrayInputStream(content));
        response.setEntity(filled);
        return response;
    }

    /**
     * Minimal HTTP client method for the WebDAV SEARCH method, which is not part of Apache HttpClient.
     */
    private static final class HttpSearch extends HttpEntityEnclosingRequestBase {

        private HttpSearch(URI uri) {
            setURI(uri);
        }

        @Override
        public String getMethod() {
            return "SEARCH";
        }
    }
}
