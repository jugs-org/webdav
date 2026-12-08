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
import org.jugs.webdav.jaxrs.NullArgumentException;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.util.Utilities;

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;

/**
 * WebDAV propdesc XML Element of the {@code DAV:basicsearchschema}.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.19.2">Chapter 5.19.2 "DAV:propdesc Element" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "prop", "anyOtherProperty", "datatype", "searchable", "selectable", "sortable", "caseless" })
@XmlRootElement(name = "propdesc", namespace = "DAV:")
public final class Propdesc {

	@XmlElement(name = "prop", namespace = "DAV:")
	private final Prop prop;

	@XmlElement(name = "any-other-property", namespace = "DAV:")
	private final AnyOtherProperty anyOtherProperty;

	@XmlElement(name = "datatype", namespace = "DAV:")
	private final Datatype datatype;

	@XmlElement(name = "searchable", namespace = "DAV:")
	private final Searchable searchable;

	@XmlElement(name = "selectable", namespace = "DAV:")
	private final Selectable selectable;

	@XmlElement(name = "sortable", namespace = "DAV:")
	private final Sortable sortable;

	@XmlElement(name = "caseless", namespace = "DAV:")
	private final Caseless caseless;

	@SuppressWarnings("unused")
	private Propdesc() {
		this.prop = null;
		this.anyOtherProperty = null;
		this.datatype = null;
		this.searchable = null;
		this.selectable = null;
		this.sortable = null;
		this.caseless = null;
	}

	private Propdesc(final Prop prop, final AnyOtherProperty anyOtherProperty, final Datatype datatype, final Searchable searchable,
			final Selectable selectable, final Sortable sortable, final Caseless caseless) {
		if (prop == null && anyOtherProperty == null)
			throw new NullArgumentException("prop");

		this.prop = prop;
		this.anyOtherProperty = anyOtherProperty;
		this.datatype = datatype;
		this.searchable = searchable;
		this.selectable = selectable;
		this.sortable = sortable;
		this.caseless = caseless;
	}

	public Propdesc(final Prop prop) {
		this(prop, null, null, null, null, null, null);
	}

	public Propdesc(final Prop prop, final Datatype datatype, final Searchable searchable, final Selectable selectable, final Sortable sortable,
			final Caseless caseless) {
		this(prop, null, datatype, searchable, selectable, sortable, caseless);
	}

	public Propdesc(final AnyOtherProperty anyOtherProperty) {
		this(null, anyOtherProperty, null, null, null, null, null);
	}

	public Propdesc(final AnyOtherProperty anyOtherProperty, final Datatype datatype, final Searchable searchable, final Selectable selectable,
			final Sortable sortable, final Caseless caseless) {
		this(null, anyOtherProperty, datatype, searchable, selectable, sortable, caseless);
	}

	public Prop getProp() {
		return this.prop;
	}

	public AnyOtherProperty getAnyOtherProperty() {
		return this.anyOtherProperty;
	}

	public Datatype getDatatype() {
		return this.datatype;
	}

	public Searchable getSearchable() {
		return this.searchable;
	}

	public Selectable getSelectable() {
		return this.selectable;
	}

	public Sortable getSortable() {
		return this.sortable;
	}

	public Caseless getCaseless() {
		return this.caseless;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof Propdesc))
			return false;

		final Propdesc that = (Propdesc) o;

		return Arrays.equals(array(this.prop, this.anyOtherProperty, this.datatype, this.searchable, this.selectable, this.sortable, this.caseless),
				array(that.prop, that.anyOtherProperty, that.datatype, that.searchable, that.selectable, that.sortable, that.caseless));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.prop, this.anyOtherProperty, this.datatype, this.searchable, this.selectable, this.sortable, this.caseless);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.prop, this.anyOtherProperty, this.datatype, this.searchable, this.selectable, this.sortable, this.caseless);
	}
}
