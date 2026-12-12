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

import jakarta.ws.rs.core.UriInfo;
import org.jugs.webdav.fileserver.FileServerApplication;
import org.jugs.webdav.fileserver.search.SearchEngineException.Reason;
import org.jugs.webdav.jaxrs.xml.elements.Depth;
import org.jugs.webdav.jaxrs.xml.search.From;
import org.jugs.webdav.jaxrs.xml.search.Scope;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

/**
 * Translates the <code>DAV:from</code> element of a SEARCH request into a {@link SearchScope} of the local file system.
 * <p>
 * Version 1 of the search engine supports exactly one scope. A scope must point to an existing resource below the published folder; everything else
 * is rejected with {@link Reason#INVALID_SCOPE} or {@link Reason#MULTIPLE_SCOPES}.
 *
 * @author oboehm
 * @since 3.5
 */
public final class ScopeResolver {

    private static final String CONTEXT_PATH = "/" + FileServerApplication.RESOURCE_NAME;

    private ScopeResolver() {
    }

    /**
     * Resolves the single scope of a SEARCH request.
     *
     * @param from       the <code>DAV:from</code> element of the request
     * @param uriInfo    the URI information of the current request
     * @param serverRoot the folder which is published by the file server
     * @return the resolved scope
     * @throws SearchEngineException if the scope is invalid or if more than one scope was requested
     */
    public static SearchScope resolve(final From from, final UriInfo uriInfo, final File serverRoot) throws SearchEngineException {
        final List<Scope> scopes = from == null ? List.of() : from.getScopes();
        if (scopes.size() != 1) {
            throw new SearchEngineException(Reason.MULTIPLE_SCOPES, "Exactly one scope is supported, but " + scopes.size() + " were requested.");
        }
        final Scope scope = scopes.get(0);
        final String href = hrefOf(scope);
        if (scope.getIncludeVersions() != null) {
            throw SearchEngineException.invalidScope(href, "DAV:include-versions is not supported.");
        }
        final Depth depth = scope.getDepth();
        if (depth == null) {
            throw SearchEngineException.invalidScope(href, "The scope contains no DAV:depth.");
        }
        final String relative = relativePath(href);
        final File root = resolveFile(serverRoot, relative, href);
        if (!root.exists()) {
            throw SearchEngineException.invalidScope(href, "'" + relative + "' is not an existing resource.");
        }
        return new SearchScope(root, absoluteUri(uriInfo, relative, href), depth);
    }

    private static String hrefOf(final Scope scope) {
        return scope.getHRef() == null ? "" : scope.getHRef().getValue();
    }

    private static String relativePath(final String href) throws SearchEngineException {
        final String path;
        try {
            path = new URI(href).getPath();
        } catch (final URISyntaxException e) {
            throw SearchEngineException.invalidScope(href, "'" + href + "' is not a valid URI.", e);
        }
        if (path == null || path.isEmpty()) {
            throw SearchEngineException.invalidScope(href, "'" + href + "' contains no path.");
        }
        // URI.getPath() returns the already decoded path, so it must not be decoded a second time
        if (!path.startsWith("/")) {
            return path;
        }
        if (path.equals(CONTEXT_PATH)) {
            return "";
        }
        if (!path.startsWith(CONTEXT_PATH + "/")) {
            throw SearchEngineException.invalidScope(href, "'" + href + "' is outside of " + CONTEXT_PATH + ".");
        }
        return path.substring(CONTEXT_PATH.length() + 1);
    }

    private static File resolveFile(final File serverRoot, final String relative, final String href) throws SearchEngineException {
        try {
            final File root = serverRoot.getCanonicalFile();
            final File file = new File(serverRoot, relative).getCanonicalFile();
            if (!isInside(root, file)) {
                throw SearchEngineException.invalidScope(href, "'" + relative + "' is outside of the published folder.");
            }
            return file;
        } catch (final IOException e) {
            throw SearchEngineException.invalidScope(href, "Cannot resolve '" + relative + "'.", e);
        }
    }

    /**
     * Checks whether a file belongs to a folder or one of its subfolders.
     *
     * @param canonicalRoot the canonical path of the folder
     * @param file          the file to check; it is canonicalized, so symbolic links are resolved
     * @return <code>true</code> if <code>file</code> is the folder itself or located below it
     * @throws IOException if the canonical path of <code>file</code> cannot be determined
     */
    static boolean isInside(final File canonicalRoot, final File file) throws IOException {
        final File canonicalFile = file.getCanonicalFile();
        return canonicalFile.equals(canonicalRoot)
                || canonicalFile.getPath().startsWith(canonicalRoot.getPath() + File.separator);
    }

    private static URI absoluteUri(final UriInfo uriInfo, final String relative, final String href) throws SearchEngineException {
        try {
            return uriInfo.getBaseUri().resolve(new URI(null, null, FileServerApplication.RESOURCE_NAME + "/" + relative, null));
        } catch (final URISyntaxException e) {
            throw SearchEngineException.invalidScope(href, "Cannot build the URI of the scope.", e);
        }
    }
}
