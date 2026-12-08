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
import org.jugs.webdav.jaxrs.xml.elements.AllProp;
import org.jugs.webdav.jaxrs.xml.elements.Depth;
import org.jugs.webdav.jaxrs.xml.elements.HRef;
import org.jugs.webdav.jaxrs.xml.properties.Grammar;
import org.jugs.webdav.jaxrs.xml.properties.SupportedQueryGrammar;
import org.jugs.webdav.jaxrs.xml.properties.SupportedQueryGrammarSet;
import org.junit.jupiter.api.Test;

import jakarta.xml.bind.JAXBException;
import java.io.StringReader;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for {@code DAV:supported-query-grammar-set}.
 * 
 * @author oboehm
 */
public final class SupportedQueryGrammarTest extends AbstractJaxbCoreFunctionality<SupportedQueryGrammarSet> {

	private static final Object[] EXAMPLE = {
			new SupportedQueryGrammarSet(new SupportedQueryGrammar(new Grammar(
					new BasicSearch(new Select(AllProp.ALLPROP), new From(new Scope(new HRef("/"), Depth.ZERO)))))),
			"<dav:supported-query-grammar-set xmlns:dav=\"DAV:\">"
					+ "<dav:supported-query-grammar><dav:grammar><dav:basicsearch>"
					+ "<dav:select><dav:allprop/></dav:select>"
					+ "<dav:from><dav:scope><dav:href>/</dav:href><dav:depth>0</dav:depth></dav:scope></dav:from>"
					+ "</dav:basicsearch></dav:grammar></dav:supported-query-grammar>"
					+ "</dav:supported-query-grammar-set>" };

	@Test
	void marshallingExample() throws JAXBException {
		marshalling(EXAMPLE);
	}

	@Test
	void unmarshallingExample() throws JAXBException {
		unmarshalling(EXAMPLE);
	}

	@Test
	void grammarKeepsItsContentElement() throws JAXBException {
		// given
		final String xml = "<dav:grammar xmlns:dav=\"DAV:\"><dav:basicsearch/></dav:grammar>";

		// when
		final Grammar grammar = (Grammar) unmarshaller.unmarshal(new StringReader(xml));

		// then
		assertThat(grammar.getContent(), instanceOf(BasicSearch.class));
		assertThat(grammar.hashCode(), is(grammar.getContent().hashCode()));
		assertThat(grammar.toString(), is("Grammar[BasicSearch[null, null, null, null, null]]"));
	}

	@Test
	void constructorDoesNotAcceptNullValues() {
		assertThrows(NullArgumentException.class, () -> new SupportedQueryGrammarSet((SupportedQueryGrammar) null));
		assertThrows(NullArgumentException.class, () -> new SupportedQueryGrammar(null));
		assertThrows(NullArgumentException.class, () -> new Grammar(null));
	}

	@Test
	void equalsRejectsForeignObjects() {
		assertThat(new SupportedQueryGrammarSet(new SupportedQueryGrammar(new Grammar(IsCollection.IS_COLLECTION)))
				.equals(new SupportedQueryGrammarSet(new SupportedQueryGrammar(new Grammar(IsCollection.IS_COLLECTION)))), is(true));
		assertThat(new SupportedQueryGrammarSet(new SupportedQueryGrammar(new Grammar(IsCollection.IS_COLLECTION))).equals(null), is(false));
		assertThat(new Grammar(IsCollection.IS_COLLECTION).equals("grammar"), is(false));
	}

	@Override
	protected SupportedQueryGrammarSet getInstance() {
		return new SupportedQueryGrammarSet(new SupportedQueryGrammar(new Grammar(IsCollection.IS_COLLECTION)));
	}

	@Override
	protected String getString() {
		return "SupportedQueryGrammarSet[[SupportedQueryGrammar[Grammar[IsCollection[]]]]]";
	}
}
