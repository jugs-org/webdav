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
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.jaxrs.xml.properties.GetContentLength;
import org.junit.jupiter.api.Test;

import jakarta.xml.bind.JAXBException;
import java.io.StringReader;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for the search operators of the {@code DAV:basicsearch} grammar.
 * 
 * @author oboehm
 */
public final class SearchOperatorsTest extends AbstractJaxbCoreFunctionality<Where> {

	private static final Prop CONTENT_LENGTH = new Prop(GetContentLength.GETCONTENTLENGTH);

	private static final Object[] OR = {
			new Where(new Or(new Eq(CONTENT_LENGTH, new Literal("100")), IsCollection.IS_COLLECTION)),
			"<dav:where xmlns:dav=\"DAV:\"><dav:or>"
					+ "<dav:eq><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>100</dav:literal></dav:eq>"
					+ "<dav:is-collection/>"
					+ "</dav:or></dav:where>" };

	private static final Object[] NOT = {
			new Where(new Not(IsCollection.IS_COLLECTION)),
			"<dav:where xmlns:dav=\"DAV:\"><dav:not><dav:is-collection/></dav:not></dav:where>" };

	private static final Object[] IS_COLLECTION = {
			new Where(IsCollection.IS_COLLECTION),
			"<dav:where xmlns:dav=\"DAV:\"><dav:is-collection/></dav:where>" };

	private static final Object[] IS_DEFINED = {
			new Where(new IsDefined(CONTENT_LENGTH)),
			"<dav:where xmlns:dav=\"DAV:\"><dav:is-defined><dav:prop><dav:getcontentlength/></dav:prop></dav:is-defined></dav:where>" };

	private static final Object[] LANGUAGE_DEFINED = {
			new Where(new LanguageDefined(CONTENT_LENGTH)),
			"<dav:where xmlns:dav=\"DAV:\"><dav:language-defined><dav:prop><dav:getcontentlength/></dav:prop></dav:language-defined></dav:where>" };

	private static final Object[] LANGUAGE_MATCHES = {
			new Where(new LanguageMatches(CONTENT_LENGTH, new Literal("en"))),
			"<dav:where xmlns:dav=\"DAV:\"><dav:language-matches><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>en</dav:literal></dav:language-matches></dav:where>" };

	private static final Object[] LIKE = {
			new Where(new Like(CONTENT_LENGTH, new Literal("1%"), "yes")),
			"<dav:where xmlns:dav=\"DAV:\"><dav:like caseless=\"yes\"><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>1%</dav:literal></dav:like></dav:where>" };

	private static final Object[] CONTAINS = {
			new Where(new Contains("WebDAV")),
			"<dav:where xmlns:dav=\"DAV:\"><dav:contains>WebDAV</dav:contains></dav:where>" };

	private static final Object[] LTE = {
			new Where(new Lte(CONTENT_LENGTH, new Literal("100"))),
			"<dav:where xmlns:dav=\"DAV:\"><dav:lte><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>100</dav:literal></dav:lte></dav:where>" };

	private static final Object[] GTE = {
			new Where(new Gte(CONTENT_LENGTH, new Literal("100"))),
			"<dav:where xmlns:dav=\"DAV:\"><dav:gte><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>100</dav:literal></dav:gte></dav:where>" };

	private static final Object[] NESTED = {
			new Where(new And(new Or(new Eq(CONTENT_LENGTH, new Literal("100")), new Lt(CONTENT_LENGTH, new Literal("200"))),
					new Not(IsCollection.IS_COLLECTION))),
			"<dav:where xmlns:dav=\"DAV:\"><dav:and><dav:or>"
					+ "<dav:eq><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>100</dav:literal></dav:eq>"
					+ "<dav:lt><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>200</dav:literal></dav:lt>"
					+ "</dav:or><dav:not><dav:is-collection/></dav:not></dav:and></dav:where>" };

	@Test
	void marshallingOr() throws JAXBException {
		marshalling(OR);
	}

	@Test
	void unmarshallingOr() throws JAXBException {
		unmarshalling(OR);
	}

	@Test
	void marshallingNot() throws JAXBException {
		marshalling(NOT);
	}

	@Test
	void unmarshallingNot() throws JAXBException {
		unmarshalling(NOT);
	}

	@Test
	void marshallingIsCollection() throws JAXBException {
		marshalling(IS_COLLECTION);
	}

	@Test
	void unmarshallingIsCollection() throws JAXBException {
		unmarshalling(IS_COLLECTION);
	}

	@Test
	void marshallingIsDefined() throws JAXBException {
		marshalling(IS_DEFINED);
	}

	@Test
	void unmarshallingIsDefined() throws JAXBException {
		unmarshalling(IS_DEFINED);
	}

	@Test
	void marshallingLanguageDefined() throws JAXBException {
		marshalling(LANGUAGE_DEFINED);
	}

	@Test
	void unmarshallingLanguageDefined() throws JAXBException {
		unmarshalling(LANGUAGE_DEFINED);
	}

	@Test
	void marshallingLanguageMatches() throws JAXBException {
		marshalling(LANGUAGE_MATCHES);
	}

	@Test
	void unmarshallingLanguageMatches() throws JAXBException {
		unmarshalling(LANGUAGE_MATCHES);
	}

	@Test
	void marshallingLike() throws JAXBException {
		marshalling(LIKE);
	}

	@Test
	void unmarshallingLike() throws JAXBException {
		unmarshalling(LIKE);
	}

	@Test
	void marshallingContains() throws JAXBException {
		marshalling(CONTAINS);
	}

	@Test
	void unmarshallingContains() throws JAXBException {
		unmarshalling(CONTAINS);
	}

	@Test
	void marshallingLte() throws JAXBException {
		marshalling(LTE);
	}

	@Test
	void unmarshallingLte() throws JAXBException {
		unmarshalling(LTE);
	}

	@Test
	void marshallingGte() throws JAXBException {
		marshalling(GTE);
	}

	@Test
	void unmarshallingGte() throws JAXBException {
		unmarshalling(GTE);
	}

	@Test
	void marshallingNestedOperators() throws JAXBException {
		marshalling(NESTED);
	}

	@Test
	void unmarshallingNestedOperators() throws JAXBException {
		unmarshalling(NESTED);
	}

	@Test
	void unmarshallingIsCollectionReturnsSingleton() throws JAXBException {
		// given
		final String xml = "<dav:is-collection xmlns:dav=\"DAV:\"/>";

		// when
		final Object operator = unmarshaller.unmarshal(new StringReader(xml));

		// then
		assertThat(operator, sameInstance(IsCollection.IS_COLLECTION));
	}

	@Test
	void unmarshallingAscendingAndDescendingReturnsSingletons() throws JAXBException {
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:ascending xmlns:dav=\"DAV:\"/>")), sameInstance(Ascending.ASCENDING));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:descending xmlns:dav=\"DAV:\"/>")), sameInstance(Descending.DESCENDING));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:score xmlns:dav=\"DAV:\"/>")), sameInstance(Score.SCORE));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:include-versions xmlns:dav=\"DAV:\"/>")), sameInstance(IncludeVersions.INCLUDE_VERSIONS));
	}

	@Test
	void gettersProvideProvidedValues() {
		// given
		final Where where = (Where) NESTED[0];
		final And and = (And) where.getOperator();
		final Or or = (Or) and.getOperators().get(0);
		final Not not = (Not) and.getOperators().get(1);

		// then
		assertThat(or.getOperators().size(), is(2));
		assertThat(or.getOperators().get(0), instanceOf(Eq.class));
		assertThat(or.getOperators().get(1), instanceOf(Lt.class));
		assertThat(not.getOperator(), sameInstance(IsCollection.IS_COLLECTION));
	}

	@Test
	void constructorDoesNotAcceptNullOperators() {
		assertThrows(NullArgumentException.class, () -> new And((SearchOperator) null));
		assertThrows(NullArgumentException.class, () -> new Or((SearchOperator) null));
		assertThrows(NullArgumentException.class, () -> new Not(null));
		assertThrows(NullArgumentException.class, () -> new IsDefined(null));
		assertThrows(NullArgumentException.class, () -> new LanguageDefined(null));
		assertThrows(NullArgumentException.class, () -> new LanguageMatches(null, new Literal("en")));
		assertThrows(NullArgumentException.class, () -> new LanguageMatches(CONTENT_LENGTH, null));
		assertThrows(NullArgumentException.class, () -> new Like(null, new Literal("1%")));
		assertThrows(NullArgumentException.class, () -> new Like(CONTENT_LENGTH, null));
		assertThrows(NullArgumentException.class, () -> new Contains(null));
		assertThrows(NullArgumentException.class, () -> new Eq(null, new Literal("100")));
		assertThrows(NullArgumentException.class, () -> new Eq(CONTENT_LENGTH, (Literal) null));
		assertThrows(NullArgumentException.class, () -> new Eq(CONTENT_LENGTH, (TypedLiteral) null));
		assertThrows(NullArgumentException.class, () -> new Lt(null, new Literal("100")));
		assertThrows(NullArgumentException.class, () -> new Lte(null, new Literal("100")));
		assertThrows(NullArgumentException.class, () -> new Gt(null, new Literal("100")));
		assertThrows(NullArgumentException.class, () -> new Gte(null, new Literal("100")));
	}

	@Test
	void literalDoesNotAcceptNullValue() {
		assertThrows(NullArgumentException.class, () -> new Literal(null));
		assertThrows(NullArgumentException.class, () -> new TypedLiteral(null));
	}

	@Test
	void comparisonOperatorsProvideAllVariants() {
		// given
		final List<ComparisonOperator> operators = Arrays.asList(
				new Eq(CONTENT_LENGTH, new Literal("1")),
				new Eq(CONTENT_LENGTH, new Literal("1"), "yes"),
				new Eq(CONTENT_LENGTH, new TypedLiteral("1", "xs:int")),
				new Lt(CONTENT_LENGTH, new Literal("1")),
				new Lt(CONTENT_LENGTH, new Literal("1"), "no"),
				new Lt(CONTENT_LENGTH, new TypedLiteral("1", "xs:int")),
				new Lte(CONTENT_LENGTH, new Literal("1")),
				new Lte(CONTENT_LENGTH, new Literal("1"), "no"),
				new Lte(CONTENT_LENGTH, new TypedLiteral("1", "xs:int")),
				new Gt(CONTENT_LENGTH, new Literal("1")),
				new Gt(CONTENT_LENGTH, new Literal("1"), "no"),
				new Gt(CONTENT_LENGTH, new TypedLiteral("1", "xs:int")),
				new Gte(CONTENT_LENGTH, new Literal("1")),
				new Gte(CONTENT_LENGTH, new Literal("1"), "no"),
				new Gte(CONTENT_LENGTH, new TypedLiteral("1", "xs:int")));

		// then
		for (final ComparisonOperator operator : operators) {
			assertThat(operator.getProp(), is(CONTENT_LENGTH));
			assertThat(operator.equals(operator), is(true));
			assertThat(operator.equals(null), is(false));
			assertThat(operator.equals("operator"), is(false));
			assertThat(operator.hashCode(), is(operator.hashCode()));
			assertThat(operator.toString(), is(notNullValue()));
		}

		assertThat(operators.get(0).getLiteral(), is(new Literal("1")));
		assertThat(operators.get(1).getCaseless(), is("yes"));
		assertThat(operators.get(2).getTypedLiteral(), is(new TypedLiteral("1", "xs:int")));
		assertThat(operators.get(0).equals(operators.get(1)), is(false));
	}

	@Test
	void markerElementsProvideSingletonBehaviour() {
		assertSingleton(IsCollection.IS_COLLECTION);
		assertSingleton(Ascending.ASCENDING);
		assertSingleton(Descending.DESCENDING);
		assertSingleton(Score.SCORE);
		assertSingleton(IncludeVersions.INCLUDE_VERSIONS);
	}

	private static void assertSingleton(final Object marker) {
		assertThat(marker.equals(marker), is(true));
		assertThat(marker.equals(null), is(false));
		assertThat(marker.equals("marker"), is(false));
		assertThat(marker.hashCode(), is(1));
		assertThat(marker.toString(), is(notNullValue()));
	}

	@Test
	void equalsRejectsForeignObjects() {
		assertThat(IsCollection.IS_COLLECTION.equals(IsCollection.IS_COLLECTION), is(true));
		assertThat(IsCollection.IS_COLLECTION.equals(null), is(false));
		assertThat(IsCollection.IS_COLLECTION.equals("is-collection"), is(false));
		assertThat(new Contains("a").equals(new Contains("b")), is(false));
		assertThat(new Literal("a").equals(new Literal("b")), is(false));
		assertThat(new TypedLiteral("a", "xs:string").equals(new TypedLiteral("a", "xs:int")), is(false));
	}

	@Override
	protected Where getInstance() {
		return new Where(IsCollection.IS_COLLECTION);
	}

	@Override
	protected String getString() {
		return "Where[IsCollection[]]";
	}
}
