/*
 * #%L
 * WebDAV Support for JAX-RS
 * %%
 * Copyright (C) 2008 - 2026 Java User Group Stuttgart
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the 
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public 
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */

package org.jugs.webdav.jaxrs.xml.search;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAnyElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.util.Utilities;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV query-schema-discovery XML Element.
 * <p>
 * Its single child element identifies the query grammar and the scope for which the query schema is requested.
 * </p>
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-4.1">Chapter 4.1 "Additional SEARCH Semantics" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType
@XmlRootElement(name = "query-schema-discovery", namespace = "DAV:")
public final class QuerySchemaDiscovery {

	@XmlAnyElement(lax = true)
	private final Object content;

	@SuppressWarnings("unused")
	private QuerySchemaDiscovery() {
		this.content = null;
	}

	public QuerySchemaDiscovery(final Object content) {
		this.content = notNull(content, "content");
	}

	public Object getContent() {
		return this.content;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof QuerySchemaDiscovery))
			return false;

		final QuerySchemaDiscovery that = (QuerySchemaDiscovery) o;

		return this.content.equals(that.content);
	}

	@Override
	public int hashCode() {
		return this.content.hashCode();
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.content);
	}
}
