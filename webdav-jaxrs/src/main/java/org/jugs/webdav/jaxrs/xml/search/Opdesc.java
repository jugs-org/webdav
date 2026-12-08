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
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.jaxrs.NullArgumentException;
import org.jugs.webdav.util.Utilities;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static java.util.Arrays.asList;
import static java.util.Collections.unmodifiableList;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV opdesc XML Element of the {@code DAV:basicsearchschema}.
 * <p>
 * The operator itself is the first child element, followed by one element per operand.
 * </p>
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.19.8">Chapter 5.19.8 "The DAV:operators XML Element" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "content" })
@XmlRootElement(name = "opdesc", namespace = "DAV:")
public final class Opdesc {

	@XmlAnyElement(lax = true)
	private final List<Object> content;

	@XmlAttribute(name = "allow-pcdata")
	private final String allowPcdata;

	@SuppressWarnings("unused")
	private Opdesc() {
		this.content = new LinkedList<Object>();
		this.allowPcdata = null;
	}

	public Opdesc(final Object... content) {
		this(null, content);
	}

	public Opdesc(final String allowPcdata, final Object... content) {
		if (content == null || content.length == 0)
			throw new NullArgumentException("content");

		for (final Object element : content)
			notNull(element, "content");

		this.content = asList(content);
		this.allowPcdata = allowPcdata;
	}

	/**
	 * @return The operator element followed by one element per operand.
	 */
	public List<Object> getContent() {
		return unmodifiableList(this.content);
	}

	/**
	 * @return The value of the {@code allow-pcdata} attribute ({@code "yes"} or {@code "no"}), or {@code null} if the attribute was not provided.
	 */
	public String getAllowPcdata() {
		return this.allowPcdata;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Opdesc))
			return false;

		final Opdesc that = (Opdesc) o;

		return this.content.equals(that.content) && Objects.equals(this.allowPcdata, that.allowPcdata);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.content, this.allowPcdata);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.content, this.allowPcdata);
	}
}
