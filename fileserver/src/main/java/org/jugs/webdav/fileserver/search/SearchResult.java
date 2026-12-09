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

import java.io.File;
import java.net.URI;

import static org.jugs.webdav.util.Utilities.notNull;

/**
 * One resource which matched a SEARCH request.
 *
 * @author oboehm
 * @since 3.5
 */
public final class SearchResult {

    private final File file;
    private final URI uri;

    public SearchResult(final File file, final URI uri) {
        this.file = notNull(file, "file");
        this.uri = notNull(uri, "uri");
    }

    public File getFile() {
        return this.file;
    }

    public URI getUri() {
        return this.uri;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SearchResult)) {
            return false;
        }
        return this.uri.equals(((SearchResult) other).uri);
    }

    @Override
    public int hashCode() {
        return this.uri.hashCode();
    }

    @Override
    public String toString() {
        return this.uri.toString();
    }
}
