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
import org.jugs.webdav.jaxrs.xml.properties.*;
import org.jugs.webdav.jaxrs.xml.search.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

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
    void notOverUndefinedPropertyIsUnknownAndDoesNotMatch() throws SearchEngineException {
        // Directories have no getcontentlength, so the comparison is UNKNOWN and not(UNKNOWN) remains UNKNOWN.
        final ResultSet result = search(new Where(new Not(new Eq(CONTENT_LENGTH, new Literal("0")))));

        assertEquals(List.of("alpha.txt", "beta.log"), names(result));
    }

    @Test
    void unknownAndFalseIsFalseEvenWhenNegated() throws SearchEngineException {
        // Files: FALSE AND FALSE = FALSE, directories: UNKNOWN AND TRUE = UNKNOWN - only the negation of FALSE matches.
        final ResultSet result = search(new Where(new Not(new And(new Eq(CONTENT_LENGTH, new Literal("0")), IsCollection.IS_COLLECTION))));

        assertEquals(List.of("alpha.txt", "beta.log"), names(result));
    }

    @Test
    void unknownOrFalseIsUnknownAndDoesNotMatch() throws SearchEngineException {
        // Directories: UNKNOWN OR FALSE = UNKNOWN (no getcontentlength, display name does not match), files: FALSE OR FALSE = FALSE.
        final ResultSet result = search(new Where(
                new Not(new Or(new Eq(CONTENT_LENGTH, new Literal("0")), new Eq(DISPLAY_NAME, new Literal("no-such-file"))))));

        assertEquals(List.of("alpha.txt", "beta.log"), names(result));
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
    void likeResolvesEscapedWildcards() throws SearchEngineException, IOException {
        writeFile("100%_done.txt", "escaped");
        writeFile("100X_done.txt", "wildcard");

        final ResultSet escaped = search(new Where(new Like(DISPLAY_NAME, new Literal("100\\%\\_done.txt"))));
        final ResultSet unescaped = search(new Where(new Like(DISPLAY_NAME, new Literal("100%_done.txt"))));

        assertEquals(List.of("100%_done.txt"), fileNames(escaped), "escaped % and _ must match literally");
        assertEquals(List.of("100%_done.txt", "100X_done.txt"), fileNames(unescaped), "unescaped % and _ are wildcards");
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
    void nullValuesCollateBeforeAnyValueWhenAscending() throws SearchEngineException {
        // Directories have no getcontentlength: RFC 5323, Section 5.6 requires them to collate before actual values.
        final BasicSearch query = new BasicSearch(SELECT_ALLPROP, from(), null,
                new OrderBy(new Order(CONTENT_LENGTH, Ascending.ASCENDING)), null);

        assertEquals(List.of("", "sub", "alpha.txt", "beta.log"), names(this.engine.search(query, this.scope)));
    }

    @Test
    void nullValuesCollateAfterAnyValueWhenDescending() throws SearchEngineException {
        // The sort direction applies to the null comparison as well, so a descending order puts missing values last.
        final BasicSearch query = new BasicSearch(SELECT_ALLPROP, from(), null,
                new OrderBy(new Order(CONTENT_LENGTH, Descending.DESCENDING)), null);

        assertEquals(List.of("beta.log", "alpha.txt", "", "sub"), names(this.engine.search(query, this.scope)));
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
    void unsupportedOperatorsAreRejectedEvenInDecidedBranches() {
        // and/or evaluate every operand, so an unsupported operator must not be hidden by an operand which already decides the result.
        final SearchOperator unsupported = new Contains("hello");
        final BasicSearch andDecidedFalse = query(new Where(new And(new Eq(DISPLAY_NAME, new Literal("no-such-file")), unsupported)));
        final BasicSearch orDecidedTrue = query(new Where(new Or(new Eq(DISPLAY_NAME, new Literal("alpha.txt")), unsupported)));

        assertEquals(Reason.UNSUPPORTED_OPERATOR,
                assertThrows(SearchEngineException.class, () -> this.engine.search(andDecidedFalse, this.scope)).getReason());
        assertEquals(Reason.UNSUPPORTED_OPERATOR,
                assertThrows(SearchEngineException.class, () -> this.engine.search(orDecidedTrue, this.scope)).getReason());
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
        final List<String> one = new SearchScope(this.folder, ROOT_URI, Depth.ONE).files().stream().map(File::getName).toList();
        final List<String> infinity = new SearchScope(this.folder, ROOT_URI, Depth.INFINITY).files().stream().map(File::getName)
                .toList();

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
                // collection hrefs end with a slash; the tests only care about which resources matched
                .map(relative -> relative.endsWith("/") ? relative.substring(0, relative.length() - 1) : relative)
                .collect(Collectors.toList());
    }

    private static List<String> fileNames(final ResultSet result) {
        return result.getResults().stream()
                .map(searchResult -> searchResult.getFile().getName())
                .collect(Collectors.toList());
    }

    private void writeFile(final String name, final String content) throws IOException {
        final File file = new File(this.folder, name);
        Files.writeString(file.toPath(), content);
        assertTrue(file.isFile(), "test file should be created: " + file);
    }
}
