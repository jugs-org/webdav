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

import org.jugs.webdav.jaxrs.ResponseStatus;
import org.jugs.webdav.jaxrs.xml.elements.HRef;
import org.jugs.webdav.jaxrs.xml.elements.MultiStatus;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.jaxrs.xml.elements.PropStat;
import org.jugs.webdav.jaxrs.xml.elements.Response;
import org.jugs.webdav.jaxrs.xml.elements.Status;
import org.jugs.webdav.jaxrs.xml.search.BasicSearch;
import org.jugs.webdav.jaxrs.xml.search.Select;

import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static jakarta.ws.rs.core.Response.Status.NOT_FOUND;
import static jakarta.ws.rs.core.Response.Status.OK;

/**
 * Builds the <code>DAV:multistatus</code> document which is returned for a SEARCH request.
 * <p>
 * If the result set was cut down to <code>DAV:limit</code>, an additional response with status <code>507</code> (Insufficient Storage) is added for the
 * search arbiter, as required by RFC 5323.
 *
 * @author oboehm
 * @since 3.5
 */
public final class SearchResponseBuilder {

    private SearchResponseBuilder() {
    }

    /**
     * @param resultSet the result of the engine
     * @param search    the search request which produced the result
     * @param arbiter   the URI of the search arbiter, used for the truncation response
     * @return the multi-status document
     */
    public static MultiStatus build(final ResultSet resultSet, final BasicSearch search, final URI arbiter) {
        final List<Response> responses = new ArrayList<>();
        for (final SearchResult result : resultSet.getResults()) {
            responses.add(toResponse(result, search.getSelect()));
        }
        if (resultSet.isTruncated()) {
            responses.add(new Response(new Status(ResponseStatus.INSUFFICIENT_STORAGE), null, null, null, new HRef(arbiter)));
        }
        return new MultiStatus(responses.toArray(new Response[0]));
    }

    private static Response toResponse(final SearchResult result, final Select select) {
        final File file = result.getFile();
        final List<Object> found = new ArrayList<>();
        final List<Object> notFound = new ArrayList<>();
        if (select == null || select.getAllProp() != null) {
            for (final String name : PropertyAccessor.allProperties()) {
                final Object property = PropertyAccessor.valueFor(name, file);
                if (property != null) {
                    found.add(property);
                }
            }
        } else if (select.getProp() != null) {
            for (final Object requested : select.getProp().getProperties()) {
                final String name = PropertyAccessor.localName(requested);
                final Object property = name == null ? null : PropertyAccessor.valueFor(name, file);
                if (property == null) {
                    notFound.add(requested);
                } else {
                    found.add(property);
                }
            }
        }
        final HRef href = new HRef(result.getUri());
        final PropStat ok = new PropStat(new Prop(found.toArray()), new Status(OK));
        if (notFound.isEmpty()) {
            return new Response(href, null, null, null, ok);
        }
        return new Response(href, null, null, null, ok, new PropStat(new Prop(notFound.toArray()), new Status(NOT_FOUND)));
    }
}
