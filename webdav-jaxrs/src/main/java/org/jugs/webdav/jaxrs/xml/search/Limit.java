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
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.util.Utilities;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV limit XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.17">Chapter 5.17 "Limiting the Result Set" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "nResults" })
@XmlRootElement(name = "limit", namespace = "DAV:")
public final class Limit {

	@XmlElement(name = "nresults", namespace = "DAV:")
	private final NResults nResults;

	@SuppressWarnings("unused")
	private Limit() {
		this.nResults = null;
	}

	public Limit(final NResults nResults) {
		this.nResults = notNull(nResults, "nResults");
	}

	public NResults getNResults() {
		return this.nResults;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Limit))
			return false;

		final Limit that = (Limit) o;

		return this.nResults.equals(that.nResults);
	}

	@Override
	public int hashCode() {
		return this.nResults.hashCode();
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.nResults);
	}
}
