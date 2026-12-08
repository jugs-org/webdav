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
import jakarta.xml.bind.annotation.XmlElementRef;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.util.Utilities;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV not XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.7">Chapter 5.7 "Boolean Operators: DAV:and, DAV:or, and DAV:not" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "operator" })
@XmlRootElement(name = "not", namespace = "DAV:")
public final class Not implements SearchOperator {

	@XmlElementRef
	private final SearchOperator operator;

	@SuppressWarnings("unused")
	private Not() {
		this.operator = null;
	}

	public Not(final SearchOperator operator) {
		this.operator = notNull(operator, "operator");
	}

	public SearchOperator getOperator() {
		return this.operator;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Not))
			return false;

		final Not that = (Not) o;

		return this.operator.equals(that.operator);
	}

	@Override
	public int hashCode() {
		return this.operator.hashCode();
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.operator);
	}
}
