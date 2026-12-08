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
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.jugs.webdav.util.Utilities;

import static jakarta.xml.bind.annotation.XmlAccessType.FIELD;

/**
 * WebDAV operand-literal XML Element.
 * 
 * <p>
 * This is a singleton. All instances are absolutely identical, hence can be compared using {@code ==} and share one unique hash code. Use
 * {@link #OPERAND_LITERAL} always.
 * </p>
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5.19.1">Chapter 5.19.1 "DTD for DAV:basicsearch QSD" of RFC 5323</a>
 */
@XmlAccessorType(FIELD)
@XmlType(factoryMethod = "createSingleton")
@XmlRootElement(name = "operand-literal", namespace = "DAV:")
public final class OperandLiteral {

	/**
	 * Singleton instance, providing improved performance and the ability to compare by <em>same</em> instance.
	 */
	public static final OperandLiteral OPERAND_LITERAL = new OperandLiteral();

	/**
	 * Singleton factory to be used solely by JAXB.
	 */
	@SuppressWarnings("unused")
	private static OperandLiteral createSingleton() {
		return OPERAND_LITERAL;
	}

	private OperandLiteral() {
		// For unmarshalling only.
	}

	@Override
	public boolean equals(final Object other) {
		return other instanceof OperandLiteral;
	}

	@Override
	public int hashCode() {
		return 1;
	}

	@Override
	public String toString() {
		return Utilities.toString(this);
	}
}
