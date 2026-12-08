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
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.util.Utilities;

import java.util.Arrays;
import java.util.Objects;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;
import static org.jugs.webdav.util.Utilities.array;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV order XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.6">Chapter 5.6 "DAV:orderby" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "prop", "score", "ascending", "descending" })
@XmlRootElement(name = "order", namespace = "DAV:")
public final class Order {

	@XmlElement(name = "prop", namespace = "DAV:")
	private final Prop prop;

	@XmlElement(name = "score", namespace = "DAV:")
	private final Score score;

	@XmlElement(name = "ascending", namespace = "DAV:")
	private final Ascending ascending;

	@XmlElement(name = "descending", namespace = "DAV:")
	private final Descending descending;

	@XmlAttribute(name = "caseless")
	private final String caseless;

	@SuppressWarnings("unused")
	private Order() {
		this.prop = null;
		this.score = null;
		this.ascending = null;
		this.descending = null;
		this.caseless = null;
	}

	private Order(final Prop prop, final Score score, final Ascending ascending, final Descending descending, final String caseless) {
		this.prop = prop;
		this.score = score;
		this.ascending = ascending;
		this.descending = descending;
		this.caseless = caseless;
	}

	public Order(final Prop prop) {
		this(notNull(prop, "prop"), null, null, null, null);
	}

	public Order(final Prop prop, final Ascending ascending) {
		this(notNull(prop, "prop"), null, ascending, null, null);
	}

	public Order(final Prop prop, final Descending descending) {
		this(notNull(prop, "prop"), null, null, descending, null);
	}

	public Order(final Prop prop, final Ascending ascending, final String caseless) {
		this(notNull(prop, "prop"), null, ascending, null, caseless);
	}

	public Order(final Prop prop, final Descending descending, final String caseless) {
		this(notNull(prop, "prop"), null, null, descending, caseless);
	}

	public Order(final Score score) {
		this(null, notNull(score, "score"), null, null, null);
	}

	public Order(final Score score, final Ascending ascending) {
		this(null, notNull(score, "score"), ascending, null, null);
	}

	public Order(final Score score, final Descending descending) {
		this(null, notNull(score, "score"), null, descending, null);
	}

	public Order(final Score score, final Ascending ascending, final String caseless) {
		this(null, notNull(score, "score"), ascending, null, caseless);
	}

	public Order(final Score score, final Descending descending, final String caseless) {
		this(null, notNull(score, "score"), null, descending, caseless);
	}

	public Prop getProp() {
		return this.prop;
	}

	public Score getScore() {
		return this.score;
	}

	public Ascending getAscending() {
		return this.ascending;
	}

	public Descending getDescending() {
		return this.descending;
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

		if (!(o instanceof Order))
			return false;

		final Order that = (Order) o;

		return Arrays.equals(array(this.prop, this.score, this.ascending, this.descending, this.caseless),
				array(that.prop, that.score, that.ascending, that.descending, that.caseless));
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.prop, this.score, this.ascending, this.descending, this.caseless);
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.prop, this.score, this.ascending, this.descending, this.caseless);
	}
}
