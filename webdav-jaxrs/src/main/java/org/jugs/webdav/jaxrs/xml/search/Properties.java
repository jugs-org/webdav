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

import java.util.LinkedList;
import java.util.List;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static java.util.Arrays.asList;
import static java.util.Collections.unmodifiableList;

/**
 * WebDAV properties XML Element of the {@code DAV:basicsearchschema}.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.19">Chapter 5.19 "Query Schema for DAV:basicsearch" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "propdescs" })
@XmlRootElement(name = "properties", namespace = "DAV:")
public final class Properties {

	@XmlElement(name = "propdesc", namespace = "DAV:")
	private final List<Propdesc> propdescs;

	@SuppressWarnings("unused")
	private Properties() {
		this.propdescs = new LinkedList<Propdesc>();
	}

	public Properties(final Propdesc... propdescs) {
		this.propdescs = asList(propdescs);
	}

	public List<Propdesc> getPropdescs() {
		return unmodifiableList(this.propdescs);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Properties))
			return false;

		final Properties that = (Properties) o;

		return this.propdescs.equals(that.propdescs);
	}

	@Override
	public int hashCode() {
		return this.propdescs.hashCode();
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.propdescs);
	}
}
