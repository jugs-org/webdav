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

import org.jugs.webdav.jaxrs.xml.search.BasicSearch;

/**
 * Evaluates a <code>DAV:basicsearch</code> request against a {@link SearchScope}. Implementations are stateless, so one engine can be shared by all
 * resources.
 *
 * @author oboehm
 * @since 3.5
 */
public interface SearchEngine {

    /**
     * Evaluates the given search.
     *
     * @param search the search request including the query and the ordering
     * @param scope  the resolved scope to search in
     * @return the matching resources, possibly empty but never <code>null</code>
     * @throws SearchEngineException if the request contains an operator which is not supported or if a literal is malformed
     */
    ResultSet search(BasicSearch search, SearchScope scope) throws SearchEngineException;
}
