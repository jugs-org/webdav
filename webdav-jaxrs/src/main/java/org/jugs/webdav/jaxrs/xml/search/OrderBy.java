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
import static java.util.Collections.unmodifiableList;
import static org.jugs.webdav.util.Utilities.append;
import static org.jugs.webdav.util.Utilities.notNull;

/**
 * WebDAV orderby XML Element.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.6">Chapter 5.6 "DAV:orderby" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlAccessorType(FIELD)
@XmlType(propOrder = { "orders" })
@XmlRootElement(name = "orderby", namespace = "DAV:")
public final class OrderBy {

	@XmlElement(name = "order", namespace = "DAV:")
	private final List<Order> orders;

	@SuppressWarnings("unused")
	private OrderBy() {
		this.orders = new LinkedList<Order>();
	}

	public OrderBy(final Order order, final Order... orders) {
		this.orders = append(notNull(order, "order"), orders);
	}

	public List<Order> getOrders() {
		return unmodifiableList(this.orders);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o)
			return true;

		if (!(o instanceof OrderBy))
			return false;

		final OrderBy that = (OrderBy) o;

		return this.orders.equals(that.orders);
	}

	@Override
	public int hashCode() {
		return this.orders.hashCode();
	}

	@Override
	public String toString() {
		return Utilities.toString(this, this.orders);
	}
}
