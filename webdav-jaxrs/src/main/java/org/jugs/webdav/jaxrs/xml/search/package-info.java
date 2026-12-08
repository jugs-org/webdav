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

/**
 * This package contains the XML Elements of the WebDAV SEARCH (DASL) grammar {@code DAV:basicsearch}.
 * 
 * @author oboehm
 * @since 3.5
 * 
 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-5">Chapter 5 "The DAV:basicsearch Grammar" of RFC 5323
 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
 */
@XmlSchema(namespace = "DAV:", xmlns = { @XmlNs(prefix = "dav", namespaceURI = "DAV:"),
		@XmlNs(prefix = "xsi", namespaceURI = "http://www.w3.org/2001/XMLSchema-instance") }, elementFormDefault = QUALIFIED)
package org.jugs.webdav.jaxrs.xml.search;

import static jakarta.xml.bind.annotation.XmlNsForm.QUALIFIED;

import jakarta.xml.bind.annotation.XmlNs;
import jakarta.xml.bind.annotation.XmlSchema;
