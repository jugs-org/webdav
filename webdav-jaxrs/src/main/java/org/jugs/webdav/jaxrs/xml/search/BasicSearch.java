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
 * WebDAV basicsearch XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.2">Chapter 5.2 "The DAV:basicsearch DTD" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "select", "from", "where", "orderBy", "limit" })
@XmlRootElement(name = "basicsearch", namespace = "DAV:")
public final class BasicSearch extends SearchGrammar {

	@XmlElement(name = "select", namespace = "DAV:")
	private final Select select;

	@XmlElement(name = "from", namespace = "DAV:")
	private final From from;

	@XmlElement(name = "where", namespace = "DAV:")
	private final Where where;

	@XmlElement(name = "orderby", namespace = "DAV:")
	private final OrderBy orderBy;

	@XmlElement(name = "limit", namespace = "DAV:")
	private final Limit limit;

	@SuppressWarnings("unused")
	private BasicSearch() {
		this.select = null;
		this.from = null;
		this.where = null;
		this.orderBy = null;
		this.limit = null;
	}

	public BasicSearch(final Select select, final From from) {
		this(select, from, null, null, null);
	}

	public BasicSearch(final Select select, final From from, final Where where, final OrderBy orderBy, final Limit limit) {
		this.select = notNull(select, "select");
		this.from = notNull(from, "from");
		this.where = where;
		this.orderBy = orderBy;
		this.limit = limit;
	}

	public Select getSelect() {
		return this.select;
	}

	public From getFrom() {
		return this.from;
	}

	public Where getWhere() {
		return this.where;
	}

	public OrderBy getOrderBy() {
		return this.orderBy;
	}

	public Limit getLimit() {
		return this.limit;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof BasicSearch))
			return false;

		final BasicSearch that = (BasicSearch) o;

		return Arrays.equals(array(this.select, this.from, this.where, this.orderBy, this.limit),
				array(that.select, that.from, that.where, that.orderBy, that.limit));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.select, this.from, this.where, this.orderBy, this.limit);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.select, this.from, this.where, this.orderBy, this.limit);
	}
}
