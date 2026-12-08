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
import org.jugs.webdav.jaxrs.xml.elements.Prop;
import org.jugs.webdav.jaxrs.xml.properties.GetContentLength;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.xml.bind.JAXBException;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for {@link SearchRequest} and the {@code DAV:basicsearch} grammar.
 * 
 * @author oboehm
 */
public final class SearchRequestTest extends AbstractJaxbCoreFunctionality<SearchRequest> {

	@BeforeEach
	void useXsiPrefix() throws JAXBException {
		final Map<String, String> prefixes = new HashMap<String, String>();
		prefixes.put("http://www.w3.org/2001/XMLSchema-instance", "xsi");
		marshaller.setProperty("eclipselink.namespace-prefix-mapper", prefixes);
	}

	private static final Prop CONTENT_LENGTH = new Prop(GetContentLength.GETCONTENTLENGTH);
	private static final Select SELECT_ALLPROP = new Select(AllProp.ALLPROP);
	private static final From FROM_ROOT = new From(new Scope(new HRef("/"), Depth.ZERO));

	private static final Object[] RFC_EXAMPLE = {
			new SearchRequest(new BasicSearch(new Select(CONTENT_LENGTH), new From(new Scope(new HRef("/container1/"), Depth.INFINITY)),
					new Where(new Gt(CONTENT_LENGTH, new Literal("10000"))), new OrderBy(new Order(CONTENT_LENGTH, Ascending.ASCENDING)), null)),
			"<dav:searchrequest xmlns:dav=\"DAV:\"><dav:basicsearch>"
					+ "<dav:select><dav:prop><dav:getcontentlength/></dav:prop></dav:select>"
					+ "<dav:from><dav:scope><dav:href>/container1/</dav:href><dav:depth>infinity</dav:depth></dav:scope></dav:from>"
					+ "<dav:where><dav:gt><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>10000</dav:literal></dav:gt></dav:where>"
					+ "<dav:orderby><dav:order><dav:prop><dav:getcontentlength/></dav:prop><dav:ascending/></dav:order></dav:orderby>"
					+ "</dav:basicsearch></dav:searchrequest>" };

	private static final Object[] MULTI_SCOPE_EXAMPLE = {
			new SearchRequest(new BasicSearch(new Select(CONTENT_LENGTH), new From(
					new Scope(new HRef("/a/"), Depth.ONE, IncludeVersions.INCLUDE_VERSIONS),
					new Scope(new HRef("/b/"), Depth.INFINITY)))),
			"<dav:searchrequest xmlns:dav=\"DAV:\"><dav:basicsearch>"
					+ "<dav:select><dav:prop><dav:getcontentlength/></dav:prop></dav:select>"
					+ "<dav:from>"
					+ "<dav:scope><dav:href>/a/</dav:href><dav:depth>1</dav:depth><dav:include-versions/></dav:scope>"
					+ "<dav:scope><dav:href>/b/</dav:href><dav:depth>infinity</dav:depth></dav:scope>"
					+ "</dav:from>"
					+ "</dav:basicsearch></dav:searchrequest>" };

	private static final Object[] ORDER_BY_SCORE_EXAMPLE = {
			new SearchRequest(new BasicSearch(SELECT_ALLPROP, FROM_ROOT, null,
					new OrderBy(new Order(Score.SCORE, Descending.DESCENDING), new Order(CONTENT_LENGTH, Ascending.ASCENDING, "yes")), null)),
			"<dav:searchrequest xmlns:dav=\"DAV:\"><dav:basicsearch>"
					+ "<dav:select><dav:allprop/></dav:select>"
					+ "<dav:from><dav:scope><dav:href>/</dav:href><dav:depth>0</dav:depth></dav:scope></dav:from>"
					+ "<dav:orderby>"
					+ "<dav:order><dav:score/><dav:descending/></dav:order>"
					+ "<dav:order caseless=\"yes\"><dav:prop><dav:getcontentlength/></dav:prop><dav:ascending/></dav:order>"
					+ "</dav:orderby>"
					+ "</dav:basicsearch></dav:searchrequest>" };

	private static final Object[] COMPLETE_EXAMPLE = {
			new SearchRequest(new BasicSearch(SELECT_ALLPROP, FROM_ROOT,
					new Where(new And(new Eq(CONTENT_LENGTH, new Literal("100"), "yes"),
							new Lt(CONTENT_LENGTH, new TypedLiteral("200", "xs:integer")))),
					new OrderBy(new Order(CONTENT_LENGTH, Descending.DESCENDING)), new Limit(new NResults(10)))),
			"<dav:searchrequest xmlns:dav=\"DAV:\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"><dav:basicsearch>"
					+ "<dav:select><dav:allprop/></dav:select>"
					+ "<dav:from><dav:scope><dav:href>/</dav:href><dav:depth>0</dav:depth></dav:scope></dav:from>"
					+ "<dav:where><dav:and>"
					+ "<dav:eq caseless=\"yes\"><dav:prop><dav:getcontentlength/></dav:prop><dav:literal>100</dav:literal></dav:eq>"
					+ "<dav:lt><dav:prop><dav:getcontentlength/></dav:prop><dav:typed-literal xsi:type=\"xs:integer\">200</dav:typed-literal></dav:lt>"
					+ "</dav:and></dav:where>"
					+ "<dav:orderby><dav:order><dav:prop><dav:getcontentlength/></dav:prop><dav:descending/></dav:order></dav:orderby>"
					+ "<dav:limit><dav:nresults>10</dav:nresults></dav:limit>"
					+ "</dav:basicsearch></dav:searchrequest>" };

	@Test
	void constructorDoesNotAcceptNullGrammar() {
		assertThrows(NullArgumentException.class, () -> new SearchRequest(null));
	}

	@Test
	void constructorDoesNotAcceptNullSelect() {
		assertThrows(NullArgumentException.class, () -> new BasicSearch(null, FROM_ROOT));
	}

	@Test
	void constructorDoesNotAcceptNullFrom() {
		assertThrows(NullArgumentException.class, () -> new BasicSearch(SELECT_ALLPROP, null));
	}

	@Test
	void constructorDoesNotAcceptNullAllProp() {
		assertThrows(NullArgumentException.class, () -> new Select((AllProp) null));
	}

	@Test
	void constructorDoesNotAcceptNullProp() {
		assertThrows(NullArgumentException.class, () -> new Select((Prop) null));
	}

	@Test
	void constructorDoesNotAcceptNullScope() {
		assertThrows(NullArgumentException.class, () -> new From(null));
	}

	@Test
	void constructorDoesNotAcceptNullHRef() {
		assertThrows(NullArgumentException.class, () -> new Scope(null, Depth.ZERO));
	}

	@Test
	void constructorDoesNotAcceptNullDepth() {
		assertThrows(NullArgumentException.class, () -> new Scope(new HRef("/"), null));
	}

	@Test
	void constructorDoesNotAcceptNullOperator() {
		assertThrows(NullArgumentException.class, () -> new Where(null));
	}

	@Test
	void constructorDoesNotAcceptNullOrder() {
		assertThrows(NullArgumentException.class, () -> new OrderBy(null));
	}

	@Test
	void constructorDoesNotAcceptNullNResults() {
		assertThrows(NullArgumentException.class, () -> new Limit(null));
	}

	@Test
	void nresultsMustBePositive() {
		assertThrows(IllegalArgumentException.class, () -> new NResults(0));
		assertThrows(IllegalArgumentException.class, () -> new NResults(-1));
	}

	@Test
	void orderRequiresPropOrScore() {
		assertThrows(NullArgumentException.class, () -> new Order((Prop) null));
		assertThrows(NullArgumentException.class, () -> new Order((Score) null));
		assertThrows(NullArgumentException.class, () -> new Order((Prop) null, Ascending.ASCENDING));
		assertThrows(NullArgumentException.class, () -> new Order((Prop) null, Descending.DESCENDING));
		assertThrows(NullArgumentException.class, () -> new Order((Prop) null, Ascending.ASCENDING, "yes"));
		assertThrows(NullArgumentException.class, () -> new Order((Prop) null, Descending.DESCENDING, "yes"));
		assertThrows(NullArgumentException.class, () -> new Order((Score) null, Ascending.ASCENDING, "yes"));
		assertThrows(NullArgumentException.class, () -> new Order((Score) null, Descending.DESCENDING, "yes"));
	}

	@Test
	void orderProvidesCaselessVariants() {
		// given
		final Order propAscending = new Order(CONTENT_LENGTH, Ascending.ASCENDING, "yes");
		final Order propDescending = new Order(CONTENT_LENGTH, Descending.DESCENDING, "yes");
		final Order scoreAscending = new Order(Score.SCORE, Ascending.ASCENDING, "no");
		final Order scoreDescending = new Order(Score.SCORE, Descending.DESCENDING, "no");

		// then
		assertThat(propAscending.getCaseless(), is("yes"));
		assertThat(propDescending.getCaseless(), is("yes"));
		assertThat(scoreAscending.getCaseless(), is("no"));
		assertThat(scoreDescending.getCaseless(), is("no"));

		assertThat(propAscending.getProp(), is(CONTENT_LENGTH));
		assertThat(propAscending.getAscending(), is(Ascending.ASCENDING));
		assertThat(propDescending.getProp(), is(CONTENT_LENGTH));
		assertThat(propDescending.getDescending(), is(Descending.DESCENDING));
		assertThat(scoreAscending.getScore(), is(Score.SCORE));
		assertThat(scoreAscending.getAscending(), is(Ascending.ASCENDING));
		assertThat(scoreDescending.getScore(), is(Score.SCORE));
		assertThat(scoreDescending.getDescending(), is(Descending.DESCENDING));
	}

	@Test
	void marshallingRfcExample() throws JAXBException {
		marshalling(RFC_EXAMPLE);
	}

	@Test
	void unmarshallingRfcExample() throws JAXBException {
		unmarshalling(RFC_EXAMPLE);
	}

	@Test
	void marshallingMultiScopeExample() throws JAXBException {
		marshalling(MULTI_SCOPE_EXAMPLE);
	}

	@Test
	void unmarshallingMultiScopeExample() throws JAXBException {
		unmarshalling(MULTI_SCOPE_EXAMPLE);
	}

	@Test
	void marshallingOrderByScoreExample() throws JAXBException {
		marshalling(ORDER_BY_SCORE_EXAMPLE);
	}

	@Test
	void unmarshallingOrderByScoreExample() throws JAXBException {
		unmarshalling(ORDER_BY_SCORE_EXAMPLE);
	}

	@Test
	void marshallingCompleteExample() throws JAXBException {
		marshalling(COMPLETE_EXAMPLE);
	}

	@Test
	void unmarshallingCompleteExample() throws JAXBException {
		unmarshalling(COMPLETE_EXAMPLE);
	}

	@Test
	void gettersProvideProvidedValues() {
		// given
		final SearchRequest searchRequest = (SearchRequest) COMPLETE_EXAMPLE[0];
		final BasicSearch basicSearch = (BasicSearch) searchRequest.getGrammar();

		// then
		assertThat(basicSearch.getSelect(), is(SELECT_ALLPROP));
		assertThat(basicSearch.getFrom(), is(FROM_ROOT));
		assertThat(basicSearch.getWhere().getOperator(), instanceOf(And.class));
		assertThat(basicSearch.getOrderBy().getOrders().size(), is(1));
		assertThat(basicSearch.getLimit().getNResults().getNResults(), is(10));
	}

	@Test
	void scopeGettersProvideProvidedValues() {
		// given
		final BasicSearch basicSearch = (BasicSearch) ((SearchRequest) MULTI_SCOPE_EXAMPLE[0]).getGrammar();

		// when
		final Scope scope = basicSearch.getFrom().getScopes().get(0);

		// then
		assertThat(scope.getHRef(), is(new HRef("/a/")));
		assertThat(scope.getDepth(), is(Depth.ONE));
		assertThat(scope.getIncludeVersions(), is(IncludeVersions.INCLUDE_VERSIONS));
		assertThat(basicSearch.getFrom().getScopes().get(1).getIncludeVersions(), is((IncludeVersions) null));
	}

	@Test
	void orderGettersProvideProvidedValues() {
		// given
		final BasicSearch basicSearch = (BasicSearch) ((SearchRequest) ORDER_BY_SCORE_EXAMPLE[0]).getGrammar();
		final Order scoreOrder = basicSearch.getOrderBy().getOrders().get(0);
		final Order propOrder = basicSearch.getOrderBy().getOrders().get(1);

		// then
		assertThat(scoreOrder.getScore(), is(Score.SCORE));
		assertThat(scoreOrder.getDescending(), is(Descending.DESCENDING));
		assertThat(scoreOrder.getProp(), is((Prop) null));
		assertThat(propOrder.getProp(), is(CONTENT_LENGTH));
		assertThat(propOrder.getAscending(), is(Ascending.ASCENDING));
		assertThat(propOrder.getCaseless(), is("yes"));
	}

	@Test
	void selectGettersProvideProvidedValues() {
		// given
		final Select allProp = (Select) ((BasicSearch) ((SearchRequest) COMPLETE_EXAMPLE[0]).getGrammar()).getSelect();

		// then
		assertThat(allProp.getAllProp(), is(AllProp.ALLPROP));
		assertThat(allProp.getProp(), is((Prop) null));
	}

	@Override
	protected SearchRequest getInstance() {
		return new SearchRequest(new BasicSearch(SELECT_ALLPROP, FROM_ROOT));
	}

	@Override
	protected String getString() {
		return "SearchRequest[BasicSearch[Select[AllProp[], null], From[[Scope[HRef[/], ZERO, null]]], null, null, null]]";
	}
}
