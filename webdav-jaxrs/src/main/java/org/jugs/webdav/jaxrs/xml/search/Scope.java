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
import org.jugs.webdav.jaxrs.xml.elements.Depth;
import org.jugs.webdav.jaxrs.xml.elements.HRef;
import org.jugs.webdav.util.Utilities;

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV scope XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.4">Chapter 5.4 "DAV:from" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "hRef", "depth", "includeVersions" })
@XmlRootElement(name = "scope", namespace = "DAV:")
public final class Scope {

	@XmlElement(name = "href", namespace = "DAV:")
	private final HRef hRef;

	@XmlElement(name = "depth", namespace = "DAV:")
	private final Depth depth;

	@XmlElement(name = "include-versions", namespace = "DAV:")
	private final IncludeVersions includeVersions;

	@SuppressWarnings("unused")
	private Scope() {
		this.hRef = null;
		this.depth = null;
		this.includeVersions = null;
	}

	public Scope(final HRef hRef, final Depth depth) {
		this(hRef, depth, null);
	}

	public Scope(final HRef hRef, final Depth depth, final IncludeVersions includeVersions) {
		this.hRef = notNull(hRef, "hRef");
		this.depth = notNull(depth, "depth");
		this.includeVersions = includeVersions;
	}

	public HRef getHRef() {
		return this.hRef;
	}

	public Depth getDepth() {
		return this.depth;
	}

	public IncludeVersions getIncludeVersions() {
		return this.includeVersions;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Scope))
			return false;

		final Scope that = (Scope) o;

		return Arrays.equals(array(this.hRef, this.depth, this.includeVersions), array(that.hRef, that.depth, that.includeVersions));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.hRef, this.depth, this.includeVersions);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.hRef, this.depth, this.includeVersions);
	}
}
