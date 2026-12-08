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
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.XmlValue;
import org.jugs.webdav.util.Utilities;

import javax.xml.XMLConstants;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV typed-literal XML Element.
 * <p>
 * The data type is specified using the {@code xsi:type} attribute. If it is not provided, the data type defaults to {@code xs:string}.
 * </p>
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.11">Chapter 5.11 "DAV:typed-literal (Optional)" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType
@XmlRootElement(name = "typed-literal", namespace = "DAV:")
public final class TypedLiteral {

	@XmlValue
	private final String value;

	@XmlAttribute(name = "type", namespace = XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI)
	private final String type;

	@SuppressWarnings("unused")
	private TypedLiteral() {
		this.value = null;
		this.type = null;
	}

	public TypedLiteral(final String value) {
		this(value, null);
	}

	public TypedLiteral(final String value, final String type) {
		this.value = notNull(value, "value");
		this.type = type;
	}

	public String getValue() {
		return this.value;
	}

	/**
	 * @return The qualified data type (e. g. {@code "xs:integer"}), or {@code null} if none was provided.
	 */
	public String getType() {
		return this.type;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof TypedLiteral))
			return false;

		final TypedLiteral that = (TypedLiteral) o;

		return this.value.equals(that.value) && Objects.equals(this.type, that.type);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.value, this.type);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.value, this.type);
	}
}
