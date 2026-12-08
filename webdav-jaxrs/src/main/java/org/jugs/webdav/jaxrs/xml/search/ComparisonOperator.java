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
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.jaxrs.NullArgumentException;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.util.Utilities;

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * Abstract base class of the comparison operators {@code DAV:eq}, {@code DAV:lt}, {@code DAV:lte}, {@code DAV:gt} and {@code DAV:gte}.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.9">Chapter 5.9 "DAV:lt, DAV:lte, DAV:gt, DAV:gte" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "prop", "literal", "typedLiteral" })
public abstract class ComparisonOperator implements SearchOperator {

	@XmlElement(name = "prop", namespace = "DAV:")
	private final Prop prop;

	@XmlElement(name = "literal", namespace = "DAV:")
	private final Literal literal;

	@XmlElement(name = "typed-literal", namespace = "DAV:")
	private final TypedLiteral typedLiteral;

	@XmlAttribute(name = "caseless")
	private final String caseless;

	@SuppressWarnings("unused")
	protected ComparisonOperator() {
		this.prop = null;
		this.literal = null;
		this.typedLiteral = null;
		this.caseless = null;
	}

	protected ComparisonOperator(final Prop prop, final Literal literal, final TypedLiteral typedLiteral, final String caseless) {
		this.prop = notNull(prop, "prop");

		if (literal == null && typedLiteral == null)
			throw new NullArgumentException("literal");

		this.literal = literal;
		this.typedLiteral = typedLiteral;
		this.caseless = caseless;
	}

	public Prop getProp() {
		return this.prop;
	}

	public Literal getLiteral() {
		return this.literal;
	}

	public TypedLiteral getTypedLiteral() {
		return this.typedLiteral;
	}

	/**
	 * @return The value of the {@code caseless} attribute ({@code "yes"} or {@code "no"}), or {@code null} if the attribute was not provided.
	 */
	public String getCaseless() {
		return this.caseless;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (o == null || this.getClass() != o.getClass())
			return false;

		final ComparisonOperator that = (ComparisonOperator) o;

		return this.prop.equals(that.prop)
				&& Arrays.equals(array(this.literal, this.typedLiteral, this.caseless), array(that.literal, that.typedLiteral, that.caseless));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.prop, this.literal, this.typedLiteral, this.caseless);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.prop, this.literal, this.typedLiteral, this.caseless);
	}
}
