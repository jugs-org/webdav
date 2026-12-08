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

import org.jugs.webdav.jaxrs.AbstractJaxbCoreFunctionality;
import org.jugs.webdav.jaxrs.NullArgumentException;
import org.jugs.webdav.jaxrs.xml.conditions.SearchGrammarDiscoverySupported;
import org.jugs.webdav.jaxrs.xml.conditions.SearchGrammarSupported;
import org.jugs.webdav.jaxrs.xml.conditions.SearchMultipleScopeSupported;
import org.jugs.webdav.jaxrs.xml.conditions.SearchScopeValid;
import org.jugs.webdav.jaxrs.xml.elements.HRef;
import org.jugs.webdav.jaxrs.xml.elements.Response;
import org.jugs.webdav.jaxrs.xml.elements.Status;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.core.Response.StatusType;
import jakarta.xml.bind.JAXBException;
import java.io.StringReader;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for the WebDAV SEARCH preconditions.
 * 
 * @author oboehm
 */
public final class SearchConditionsTest extends AbstractJaxbCoreFunctionality<SearchScopeValid> {

	private static final StatusType NOT_FOUND = jakarta.ws.rs.core.Response.Status.NOT_FOUND;

	private static final Object[] INVALID_SCOPE = {
			new SearchScopeValid(new Response(new Status(NOT_FOUND), null, null, null, new HRef("/container1/"))),
			"<dav:search-scope-valid xmlns:dav=\"DAV:\"><dav:response>"
					+ "<dav:href>/container1/</dav:href>"
					+ "<dav:status>HTTP/1.1 404 Not Found</dav:status>"
					+ "</dav:response></dav:search-scope-valid>" };

	@Test
	void marshallingInvalidScope() throws JAXBException {
		marshalling(INVALID_SCOPE);
	}

	@Test
	void unmarshallingInvalidScope() throws JAXBException {
		unmarshalling(INVALID_SCOPE);
	}

	@Test
	void unmarshallingMarkerPreconditionsReturnsSingletons() throws JAXBException {
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:search-grammar-discovery-supported xmlns:dav=\"DAV:\"/>")),
				sameInstance(SearchGrammarDiscoverySupported.SEARCH_GRAMMAR_DISCOVERY_SUPPORTED));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:search-grammar-supported xmlns:dav=\"DAV:\"/>")),
				sameInstance(SearchGrammarSupported.SEARCH_GRAMMAR_SUPPORTED));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:search-multiple-scope-supported xmlns:dav=\"DAV:\"/>")),
				sameInstance(SearchMultipleScopeSupported.SEARCH_MULTIPLE_SCOPE_SUPPORTED));
	}

	@Test
	void markerPreconditionsProvideSingletonBehaviour() {
		assertSingleton(SearchGrammarDiscoverySupported.SEARCH_GRAMMAR_DISCOVERY_SUPPORTED);
		assertSingleton(SearchGrammarSupported.SEARCH_GRAMMAR_SUPPORTED);
		assertSingleton(SearchMultipleScopeSupported.SEARCH_MULTIPLE_SCOPE_SUPPORTED);
	}

	private static void assertSingleton(final Object marker) {
		assertThat(marker.equals(marker), is(true));
		assertThat(marker.equals(null), is(false));
		assertThat(marker.equals("marker"), is(false));
		assertThat(marker.hashCode(), is(1));
		assertThat(marker.toString(), is(notNullValue()));
	}

	@Test
	void constructorDoesNotAcceptNullValues() {
		assertThrows(NullArgumentException.class, () -> new SearchScopeValid((Response) null));
	}

	@Test
	void equalsRejectsForeignObjects() {
		assertThat(new SearchScopeValid(new Response(new Status(NOT_FOUND), null, null, null, new HRef("/")))
				.equals(new SearchScopeValid(new Response(new Status(NOT_FOUND), null, null, null, new HRef("/")))), is(true));
		assertThat(new SearchScopeValid(new Response(new Status(NOT_FOUND), null, null, null, new HRef("/"))).equals(null), is(false));
	}

	@Override
	protected SearchScopeValid getInstance() {
		return new SearchScopeValid(new Response(new Status(NOT_FOUND), null, null, null, new HRef("/")));
	}

	@Override
	protected String getString() {
		return "SearchScopeValid[[Response[Status[HTTP/1.1 404 Not Found], [], null, null, null, null]]]";
	}
}
