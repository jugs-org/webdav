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

package org.jugs.webdav.jaxrs;

/**
 * WebDAV Headers
 * 
 * @author Markus KARG (mkarg@java.net)
 * 
 * @see <a href="http://www.webdav.org/specs/rfc4918.html#http.headers.for.distributed.authoring">Chapter 10 "HTTP Headers for Distributed Authoring" of RFC
 *      4918 "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
 */
public interface Headers {

	/**
	 * WebDAV SEARCH DASL Header
	 * 
	 * @since 3.5
	 * 
	 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-3.2">Chapter 3.2 "The DASL Response Header" of RFC 5323
	 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
	 */
	String DASL = "DASL";

	/**
	 * WebDAV SEARCH DASL Header Value for the mandatory "DAV:basicsearch" grammar.
	 * 
	 * @since 3.5
	 * 
	 * @see <a href="https://www.rfc-editor.org/rfc/rfc5323.html#section-3.2">Chapter 3.2 "The DASL Response Header" of RFC 5323
	 *      "Web Distributed Authoring and Versioning (WebDAV) SEARCH"</a>
	 */
	String DASL_BASICSEARCH = "<DAV:basicsearch>";

	/**
	 * WebDAV DAV Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_DAV">Chapter 10.1 "DAV Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DAV = "DAV";
	
	/**
	 * WebDAV DAV Header Value for compliance class 1.
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_DAV">Chapter 10.1 "DAV Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DAV_1 = "1";
	
	/**
	 * WebDAV DAV Header Value for compliance class 2.
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_DAV">Chapter 10.1 "DAV Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DAV_2 = "2";
	
	/**
	 * WebDAV DAV Header Value for compliance class 3.
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_DAV">Chapter 10.1 "DAV Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DAV_3 = "3";

	/**
	 * WebDAV Depth Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Depth">Chapter 10.2 "Depth Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DEPTH = "Depth";

	/**
	 * WebDAV Depth Header Value "0"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Depth">Chapter 10.2 "Depth Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DEPTH_0 = "0";

	/**
	 * WebDAV Depth Header Value "1"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Depth">Chapter 10.2 "Depth Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DEPTH_1 = "1";

	/**
	 * WebDAV Depth Header Value "infinity"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Depth">Chapter 10.2 "Depth Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DEPTH_INFINITY = "infinity";

	/**
	 * WebDAV Destination Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Destination">Chapter 10.3 "Destination Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String DESTINATION = "Destination";

	/**
	 * WebDAV If Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_If">Chapter 10.4 "If Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String IF = "If";

	/**
	 * WebDAV Lock-Token Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Lock-Token">Chapter 10.5 "Lock-Token Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String LOCK_TOKEN = "Lock-Token";

	/**
	 * WebDAV Overwrite Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Overwrite">Chapter 10.6 "Overwrite Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String OVERWRITE = "Overwrite";

	/**
	 * WebDAV Overwrite Header Value "T"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Overwrite">Chapter 10.6 "Overwrite Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String OVERWRITE_TRUE = "T";

	/**
	 * WebDAV Overwrite Header Value "F"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Overwrite">Chapter 10.6 "Overwrite Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String OVERWRITE_FALSE = "F";

	/**
	 * WebDAV Timeout Header
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Timeout">Chapter 10.7 "Timeout Request Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String TIMEOUT = "Timeout";

	/**
	 * WebDAV Timeout Header Value "Second-"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Timeout">Chapter 10.7 "Timeout Request Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String TIMEOUT_SECOND = "Second-";

	/**
	 * WebDAV Timeout Header Value "Infinite"
	 * 
	 * @see <a href="http://www.webdav.org/specs/rfc4918.html#HEADER_Timeout">Chapter 10.7 "Timeout Request Header" of RFC 4918
	 *      "HTTP Extensions for Web Distributed Authoring and Versioning (WebDAV)"</a>
	 */
	String TIMEOUT_INFINITE = "Infinite";

}
