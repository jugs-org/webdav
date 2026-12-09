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

import java.util.Collections;
import java.util.List;

import static org.jugs.webdav.util.Utilities.notNull;

/**
 * The result of a SEARCH request: the matching resources in the requested order, and whether the result was cut down to the requested
 * <code>DAV:limit</code>.
 *
 * @author oboehm
 * @since 3.5
 */
public final class ResultSet {

    private final List<SearchResult> results;
    private final boolean truncated;

    public ResultSet(final List<SearchResult> results, final boolean truncated) {
        this.results = Collections.unmodifiableList(notNull(results, "results"));
        this.truncated = truncated;
    }

    /**
     * @return the matching resources, possibly empty but never <code>null</code>
     */
    public List<SearchResult> getResults() {
        return this.results;
    }

    /**
     * @return <code>true</code> if more resources matched than were requested by <code>DAV:limit</code>
     */
    public boolean isTruncated() {
        return this.truncated;
    }

    @Override
    public String toString() {
        return "ResultSet[" + this.results + (this.truncated ? ", truncated" : "") + "]";
    }
}
