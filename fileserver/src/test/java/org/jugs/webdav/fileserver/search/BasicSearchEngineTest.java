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
package org.jugs.webdav.fileserver.search;

import org.jugs.webdav.fileserver.search.SearchEngineException.Reason;
import org.jugs.webdav.jaxrs.xml.elements.AllProp;
import org.jugs.webdav.jaxrs.xml.elements.Depth;
import org.jugs.webdav.jaxrs.xml.elements.HRef;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.jaxrs.xml.properties.DisplayName;
import org.jugs.webdav.jaxrs.xml.properties.GetContentLength;
import org.jugs.webdav.jaxrs.xml.properties.GetContentType;
import org.jugs.webdav.jaxrs.xml.properties.GetLastModified;
import org.jugs.webdav.jaxrs.xml.properties.ResourceType;
import org.jugs.webdav.jaxrs.xml.search.And;
import org.jugs.webdav.jaxrs.xml.search.BasicSearch;
import org.jugs.webdav.jaxrs.xml.search.Contains;
import org.jugs.webdav.jaxrs.xml.search.Descending;
import org.jugs.webdav.jaxrs.xml.search.Eq;
import org.jugs.webdav.jaxrs.xml.search.From;
import org.jugs.webdav.jaxrs.xml.search.Gt;
import org.jugs.webdav.jaxrs.xml.search.IsCollection;
import org.jugs.webdav.jaxrs.xml.search.IsDefined;
import org.jugs.webdav.jaxrs.xml.search.Like;
import org.jugs.webdav.jaxrs.xml.search.Limit;
import org.jugs.webdav.jaxrs.xml.search.Literal;
import org.jugs.webdav.jaxrs.xml.search.NResults;
import org.jugs.webdav.jaxrs.xml.search.Not;
import org.jugs.webdav.jaxrs.xml.search.Or;
import org.jugs.webdav.jaxrs.xml.search.Order;
import org.jugs.webdav.jaxrs.xml.search.OrderBy;
import org.jugs.webdav.jaxrs.xml.search.Scope;
import org.jugs.webdav.jaxrs.xml.search.Select;
import org.jugs.webdav.jaxrs.xml.search.SearchOperator;
import org.jugs.webdav.jaxrs.xml.search.Where;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for the {@link BasicSearchEngine}.
 *
 * @author oboehm
 * @since 3.5
 */
class BasicSearchEngineTest {

    private static final URI ROOT_URI = URI.create("http://localhost:8001/fileserver/");

    private static final Prop DISPLAY_NAME = new Prop(DisplayName.DISPLAYNAME);
    private static final Prop CONTENT_LENGTH = new Prop(GetContentLength.GETCONTENTLENGTH);
    private static final Prop CONTENT_TYPE = new Prop(GetContentType.GETCONTENTTYPE);
    private static final Prop RESOURCE_TYPE = new Prop(ResourceType.RESOURCETYPE);

    private static final Select SELECT_ALLPROP = new Select(AllProp.ALLPROP);

    private final SearchEngine engine = new BasicSearchEngine();

    @TempDir
    File folder;

    private SearchScope scope;

    @BeforeEach
    void createTestFiles() throws IOException {
        writeFile("alpha.txt", "hello");
        writeFile("beta.log", "world!!");
        final File sub = new File(this.folder, "sub");
        assertTrue(sub.mkdir(), "sub folder should be created");
        writeFile("sub/gamma.txt", "hi");
        this.scope = new SearchScope(this.folder, ROOT_URI, Depth.ONE);
    }

    @Test
    void eqFindsOnlyMatchingResources() throws SearchEngineException {
        final ResultSet result = search(new Where(new Eq(DISPLAY_NAME, new Literal("alpha.txt"))));

        assertEquals(List.of("alpha.txt"), names(result));
    }

    @Test
    void gtComparesNumbers() throws SearchEngineException {
        final ResultSet result = search(new Where(new Gt(CONTENT_LENGTH, new Literal("5"))));

        assertEquals(List.of("beta.log"), names(result));
    }

    @Test
    void andOrNotCombineOperators() throws SearchEngineException {
        final SearchOperator text = new Eq(CONTENT_TYPE, new Literal("application/octet-stream"));
        final SearchOperator folder = IsCollection.IS_COLLECTION;
        final ResultSet allFiles = search(new Where(new And(text, new Not(folder))));
        final ResultSet allOrFolder = search(new Where(new Or(new Eq(DISPLAY_NAME, new Literal("sub")), text)));

        assertEquals(List.of("alpha.txt", "beta.log"), names(allFiles));
        assertEquals(List.of("alpha.txt", "beta.log", "sub"), names(allOrFolder));
    }

    @Test
    void isDefinedAndIsCollectionFilterResources() throws SearchEngineException {
        final ResultSet directories = search(new Where(IsCollection.IS_COLLECTION));
        final ResultSet withContentLength = search(new Where(new IsDefined(CONTENT_LENGTH)));

        assertEquals(List.of("", "sub"), names(directories));
        assertEquals(List.of("alpha.txt", "beta.log"), names(withContentLength));
    }

    @Test
    void likeSupportsWildcards() throws SearchEngineException {
        final ResultSet result = search(new Where(new Like(DISPLAY_NAME, new Literal("%.txt"))));

        assertEquals(List.of("alpha.txt"), names(result));
    }

    @Test
    void orderByAndLimitAreApplied() throws SearchEngineException {
        final BasicSearch orderBy = new BasicSearch(SELECT_ALLPROP, from(),
                new Where(new IsDefined(CONTENT_LENGTH)), new OrderBy(new Order(DISPLAY_NAME, Descending.DESCENDING)), new Limit(new NResults(1)));

        final ResultSet result = this.engine.search(orderBy, this.scope);

        assertEquals(List.of("beta.log"), names(result));
        assertTrue(result.isTruncated(), "result should be truncated");
    }

    @Test
    void datesAreComparedChronologically() throws SearchEngineException {
        final Prop lastModified = new Prop(GetLastModified.GETLASTMODIFIED);
        final String yesterday = Instant.now().minus(1, ChronoUnit.DAYS).toString();
        final ResultSet recent = search(new Where(new Gt(lastModified, new Literal(yesterday))));

        assertEquals(List.of("", "alpha.txt", "beta.log", "sub"), names(recent));
    }

    @Test
    void containsIsRejected() {
        final BasicSearch contains = query(new Where(new Contains("hello")));

        final SearchEngineException exception = assertThrows(SearchEngineException.class, () -> this.engine.search(contains, this.scope));

        assertEquals(Reason.UNSUPPORTED_OPERATOR, exception.getReason());
    }

    @Test
    void malformedLiteralIsRejected() {
        final BasicSearch malformed = query(new Where(new Gt(CONTENT_LENGTH, new Literal("not-a-number"))));

        final SearchEngineException exception = assertThrows(SearchEngineException.class, () -> this.engine.search(malformed, this.scope));

        assertEquals(Reason.MALFORMED_LITERAL, exception.getReason());
    }

    @Test
    void resourceTypeIsReportedAsCollectionOrEmpty() {
        assertEquals("collection", PropertyAccessor.read(RESOURCE_TYPE, new File(this.folder, "sub")).get().getText());
        assertEquals("", PropertyAccessor.read(RESOURCE_TYPE, new File(this.folder, "alpha.txt")).get().getText());
    }

    @Test
    void scopeWalkHonoursDepth() {
        final List<String> one = new SearchScope(this.folder, ROOT_URI, Depth.ONE).files().stream().map(File::getName).collect(Collectors.toList());
        final List<String> infinity = new SearchScope(this.folder, ROOT_URI, Depth.INFINITY).files().stream().map(File::getName)
                .collect(Collectors.toList());

        assertEquals(4, one.size(), "scope, alpha.txt, beta.log and sub, but not sub/gamma.txt: " + one);
        assertTrue(infinity.contains("gamma.txt"), "gamma.txt should be found: " + infinity);
    }

    @Test
    void deepHierarchyIsWalkedUpToMaxDepth() {
        File deepest = this.folder;
        for (int level = 0; level < SearchScope.MAX_DEPTH + 5; level++) {
            deepest = new File(deepest, "level-" + level);
        }
        assertTrue(deepest.mkdirs(), "deep hierarchy should be created");

        final List<File> files = new SearchScope(this.folder, ROOT_URI, Depth.INFINITY).files();
        final int deepestLevel = files.stream()
                .mapToInt(file -> this.folder.toPath().relativize(file.toPath()).getNameCount())
                .max().orElse(0);

        assertEquals(SearchScope.MAX_DEPTH, deepestLevel, "the walk should stop at the maximum depth");
    }

    private ResultSet search(final Where where) throws SearchEngineException {
        return this.engine.search(query(where), this.scope);
    }

    private BasicSearch query(final Where where) {
        return new BasicSearch(SELECT_ALLPROP, from(), where, null, null);
    }

    private static From from() {
        return new From(new Scope(new HRef(ROOT_URI), Depth.ONE));
    }

    private static List<String> names(final ResultSet result) {
        return result.getResults().stream()
                .map(searchResult -> searchResult.getUri().toString().substring(ROOT_URI.toString().length()))
                .collect(Collectors.toList());
    }

    private void writeFile(final String name, final String content) throws IOException {
        final File file = new File(this.folder, name);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        assertTrue(file.isFile(), "test file should be created: " + file);
    }
}
