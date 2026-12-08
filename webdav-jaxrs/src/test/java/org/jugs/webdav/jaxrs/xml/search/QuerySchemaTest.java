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
import org.w3c.dom.Element;

import jakarta.xml.bind.JAXBException;
import java.io.StringReader;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test for the query schema discovery (QSD) elements of the {@code DAV:basicsearch} grammar.
 * 
 * @author oboehm
 */
public final class QuerySchemaTest extends AbstractJaxbCoreFunctionality<QuerySchema> {

	private static final Prop CONTENT_LENGTH = new Prop(GetContentLength.GETCONTENTLENGTH);

	private static final Object[] QSD_EXAMPLE = {
			new QuerySchema(new BasicSearchSchema(
					new Properties(new Propdesc(CONTENT_LENGTH, null, Searchable.SEARCHABLE, Selectable.SELECTABLE, Sortable.SORTABLE,
							Caseless.CASELESS)),
					new Operators(new Opdesc("no", IsCollection.IS_COLLECTION, OperandProperty.OPERAND_PROPERTY,
							OperandLiteral.OPERAND_LITERAL)))),
			"<dav:query-schema xmlns:dav=\"DAV:\"><dav:basicsearchschema>"
					+ "<dav:properties><dav:propdesc>"
					+ "<dav:prop><dav:getcontentlength/></dav:prop>"
					+ "<dav:searchable/><dav:selectable/><dav:sortable/><dav:caseless/>"
					+ "</dav:propdesc></dav:properties>"
					+ "<dav:operators><dav:opdesc allow-pcdata=\"no\">"
					+ "<dav:is-collection/><dav:operand-property/><dav:operand-literal/>"
					+ "</dav:opdesc></dav:operators>"
					+ "</dav:basicsearchschema></dav:query-schema>" };

	private static final Object[] ANY_OTHER_PROPERTY_EXAMPLE = {
			new QuerySchema(new BasicSearchSchema(
					new Properties(new Propdesc(AnyOtherProperty.ANY_OTHER_PROPERTY, null, Searchable.SEARCHABLE, Selectable.SELECTABLE,
							Sortable.SORTABLE, Caseless.CASELESS)),
					new Operators(new Opdesc(OperandTypedLiteral.OPERAND_TYPED_LITERAL)))),
			"<dav:query-schema xmlns:dav=\"DAV:\"><dav:basicsearchschema>"
					+ "<dav:properties><dav:propdesc>"
					+ "<dav:any-other-property/>"
					+ "<dav:searchable/><dav:selectable/><dav:sortable/><dav:caseless/>"
					+ "</dav:propdesc></dav:properties>"
					+ "<dav:operators><dav:opdesc><dav:operand-typed-literal/></dav:opdesc></dav:operators>"
					+ "</dav:basicsearchschema></dav:query-schema>" };

	@Test
	void marshallingQsdExample() throws JAXBException {
		marshalling(QSD_EXAMPLE);
	}

	@Test
	void unmarshallingQsdExample() throws JAXBException {
		unmarshalling(QSD_EXAMPLE);
	}

	@Test
	void marshallingAnyOtherPropertyExample() throws JAXBException {
		marshalling(ANY_OTHER_PROPERTY_EXAMPLE);
	}

	@Test
	void unmarshallingAnyOtherPropertyExample() throws JAXBException {
		unmarshalling(ANY_OTHER_PROPERTY_EXAMPLE);
	}

	@Test
	void datatypeKeepsItsContentElement() throws JAXBException {
		// given
		final String xml = "<dav:query-schema xmlns:dav=\"DAV:\"><dav:basicsearchschema><dav:properties><dav:propdesc>"
				+ "<dav:prop><dav:getcontentlength/></dav:prop>"
				+ "<dav:datatype><xs:integer xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"/></dav:datatype>"
				+ "</dav:propdesc></dav:properties><dav:operators/></dav:basicsearchschema></dav:query-schema>";

		// when
		final QuerySchema querySchema = (QuerySchema) unmarshaller.unmarshal(new StringReader(xml));

		// then
		final BasicSearchSchema schema = (BasicSearchSchema) querySchema.getContent();
		final Datatype datatype = schema.getProperties().getPropdescs().get(0).getDatatype();
		assertThat(datatype.getContent(), instanceOf(Element.class));
		final Element element = (Element) datatype.getContent();
		assertThat(element.getLocalName(), is("integer"));
		assertThat(element.getNamespaceURI(), is("http://www.w3.org/2001/XMLSchema"));
	}

	@Test
	void querySchemaDiscoveryKeepsItsGrammar() throws JAXBException {
		// given
		final String xml = "<dav:query-schema-discovery xmlns:dav=\"DAV:\"><dav:basicsearch/></dav:query-schema-discovery>";

		// when
		final QuerySchemaDiscovery discovery = (QuerySchemaDiscovery) unmarshaller.unmarshal(new StringReader(xml));

		// then
		assertThat(discovery.getContent(), instanceOf(BasicSearch.class));
		assertThat(discovery.hashCode(), is(discovery.getContent().hashCode()));
		assertThat(discovery.toString(), is("QuerySchemaDiscovery[BasicSearch[null, null, null, null, null]]"));
	}

	@Test
	void unmarshallingMarkerElementsReturnsSingletons() throws JAXBException {
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:searchable xmlns:dav=\"DAV:\"/>")), sameInstance(Searchable.SEARCHABLE));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:selectable xmlns:dav=\"DAV:\"/>")), sameInstance(Selectable.SELECTABLE));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:sortable xmlns:dav=\"DAV:\"/>")), sameInstance(Sortable.SORTABLE));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:caseless xmlns:dav=\"DAV:\"/>")), sameInstance(Caseless.CASELESS));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:any-other-property xmlns:dav=\"DAV:\"/>")),
				sameInstance(AnyOtherProperty.ANY_OTHER_PROPERTY));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:operand-literal xmlns:dav=\"DAV:\"/>")),
				sameInstance(OperandLiteral.OPERAND_LITERAL));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:operand-typed-literal xmlns:dav=\"DAV:\"/>")),
				sameInstance(OperandTypedLiteral.OPERAND_TYPED_LITERAL));
		assertThat(unmarshaller.unmarshal(new StringReader("<dav:operand-property xmlns:dav=\"DAV:\"/>")),
				sameInstance(OperandProperty.OPERAND_PROPERTY));
	}

	@Test
	void datatypeEqualsComparesItsContent() throws JAXBException {
		// given
		final String xml = "<dav:datatype xmlns:dav=\"DAV:\"><xs:integer xmlns:xs=\"http://www.w3.org/2001/XMLSchema\"/></dav:datatype>";
		final Datatype datatype = (Datatype) unmarshaller.unmarshal(new StringReader(xml));

		// then
		assertThat(datatype.equals(datatype), is(true));
		assertThat(datatype.equals(null), is(false));
		assertThat(datatype.equals("datatype"), is(false));
		assertThat(datatype.hashCode(), is(datatype.getContent().hashCode()));
		assertThat(datatype.toString(), is(notNullValue()));
	}

	@Test
	void querySchemaDiscoveryEqualsComparesItsContent() throws JAXBException {
		// given
		final String xml = "<dav:query-schema-discovery xmlns:dav=\"DAV:\"><dav:basicsearch/></dav:query-schema-discovery>";
		final QuerySchemaDiscovery discovery = (QuerySchemaDiscovery) unmarshaller.unmarshal(new StringReader(xml));
		final QuerySchemaDiscovery other = (QuerySchemaDiscovery) unmarshaller.unmarshal(new StringReader(xml));

		// then
		assertThat(discovery.equals(other), is(true));
		assertThat(discovery.equals(null), is(false));
		assertThat(discovery.equals("discovery"), is(false));
	}

	@Test
	void markerElementsProvideSingletonBehaviour() {
		assertSingleton(Searchable.SEARCHABLE);
		assertSingleton(Selectable.SELECTABLE);
		assertSingleton(Sortable.SORTABLE);
		assertSingleton(Caseless.CASELESS);
		assertSingleton(AnyOtherProperty.ANY_OTHER_PROPERTY);
		assertSingleton(OperandLiteral.OPERAND_LITERAL);
		assertSingleton(OperandTypedLiteral.OPERAND_TYPED_LITERAL);
		assertSingleton(OperandProperty.OPERAND_PROPERTY);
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
		assertThrows(NullArgumentException.class, () -> new BasicSearchSchema(null, new Operators()));
		assertThrows(NullArgumentException.class, () -> new BasicSearchSchema(new Properties(), null));
		assertThrows(NullArgumentException.class, () -> new QuerySchema(null));
		assertThrows(NullArgumentException.class, () -> new QuerySchemaDiscovery(null));
		assertThrows(NullArgumentException.class, () -> new Datatype(null));
		assertThrows(NullArgumentException.class, () -> new Opdesc((Object[]) null));
		assertThrows(NullArgumentException.class, () -> new Opdesc());
		assertThrows(NullArgumentException.class, () -> new Propdesc((Prop) null));
		assertThrows(NullArgumentException.class, () -> new Propdesc((AnyOtherProperty) null));
	}

	@Test
	void opdescWithoutContentIsRejected() {
		assertThrows(NullArgumentException.class, () -> new Opdesc((Object) null));
	}

	@Test
	void equalsRejectsForeignObjects() {
		assertThat(new Properties().equals(null), is(false));
		assertThat(new Properties().equals("properties"), is(false));
		assertThat(new Operators().equals(null), is(false));
		assertThat(new Operators().equals("operators"), is(false));
		assertThat(new BasicSearchSchema(new Properties(), new Operators())
				.equals(new BasicSearchSchema(new Properties(), new Operators())), is(true));
		assertThat(new QuerySchema(new BasicSearchSchema(new Properties(), new Operators()))
				.equals(new QuerySchema(new BasicSearchSchema(new Properties(), new Operators()))), is(true));
		assertThat(new QuerySchema(new BasicSearchSchema(new Properties(), new Operators())).equals(null), is(false));
	}

	@Override
	protected QuerySchema getInstance() {
		return new QuerySchema(new BasicSearchSchema(new Properties(), new Operators()));
	}

	@Override
	protected String getString() {
		return "QuerySchema[BasicSearchSchema[Properties[[]], Operators[[]]]]";
	}
}
