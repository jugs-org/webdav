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

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV basicsearchschema XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.19">Chapter 5.19 "Query Schema for DAV:basicsearch" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "properties", "operators" })
@XmlRootElement(name = "basicsearchschema", namespace = "DAV:")
public final class BasicSearchSchema {

	@XmlElement(name = "properties", namespace = "DAV:")
	private final Properties properties;

	@XmlElement(name = "operators", namespace = "DAV:")
	private final Operators operators;

	@SuppressWarnings("unused")
	private BasicSearchSchema() {
		this.properties = null;
		this.operators = null;
	}

	public BasicSearchSchema(final Properties properties, final Operators operators) {
		this.properties = notNull(properties, "properties");
		this.operators = notNull(operators, "operators");
	}

	public Properties getProperties() {
		return this.properties;
	}

	public Operators getOperators() {
		return this.operators;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof BasicSearchSchema))
			return false;

		final BasicSearchSchema that = (BasicSearchSchema) o;

		return Arrays.equals(array(this.properties, this.operators), array(that.properties, that.operators));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.properties, this.operators);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.properties, this.operators);
	}
}
