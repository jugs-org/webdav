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
import org.jugs.webdav.jaxrs.xml.elements.AllProp;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.util.Utilities;

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV select XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.3">Chapter 5.3 "DAV:select" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "allProp", "prop" })
@XmlRootElement(name = "select", namespace = "DAV:")
public final class Select {

	@XmlElement(name = "allprop", namespace = "DAV:")
	private final AllProp allProp;

	@XmlElement(name = "prop", namespace = "DAV:")
	private final Prop prop;

	@SuppressWarnings("unused")
	private Select() {
		this.allProp = null;
		this.prop = null;
	}

	public Select(final AllProp allProp) {
		this.allProp = notNull(allProp, "allProp");
		this.prop = null;
	}

	public Select(final Prop prop) {
		this.allProp = null;
		this.prop = notNull(prop, "prop");
	}

	public AllProp getAllProp() {
		return this.allProp;
	}

	public Prop getProp() {
		return this.prop;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Select))
			return false;

		final Select that = (Select) o;

		return Arrays.equals(array(this.allProp, this.prop), array(that.allProp, that.prop));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.allProp, this.prop);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.allProp, this.prop);
	}
}
