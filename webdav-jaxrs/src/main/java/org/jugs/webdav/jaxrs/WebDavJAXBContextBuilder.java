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

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import org.eclipse.persistence.jaxb.JAXBContextProperties;
import org.jugs.webdav.jaxrs.xml.conditions.*;
import org.jugs.webdav.jaxrs.xml.elements.*;
import org.jugs.webdav.jaxrs.xml.elements.Error;
import org.jugs.webdav.jaxrs.xml.properties.*;
import org.jugs.webdav.jaxrs.xml.search.*;
import org.jugs.webdav.util.Utilities;

import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Provides support for custom extensions to WebDAV, like custom Properties and XML Elements.<br>
 * 
 * WebDAV allows custom extensions for XML Elements and Properties. To enable JAX-RS to deal with these, each of them must be implemented as a JAXB class and
 * registered by passing it to the constructor of this factory.
 * 
 * @author Markus KARG (mkarg@java.net)
 * 
 * @see <a href="http://www.webdav.org/specs/rfc4918.html#xml-extensibility">Chapter 17 "XML Extensibility in DAV" of RFC 2616
 *      "Hypertext Transfer Protocol -- HTTP/1.1"</a>
 */
final class WebDavJAXBContextBuilder {

	/**
	 * Builds a JAXB context for WebDAV.
	 * 
	 * @param auxiliaryClasses
	 *            Optional set of custom XML elements which shall get part of the context.
	 * @throws JAXBException
	 *             If JAXB cannot create the context.
	 */
	public static JAXBContext build(final Class<?>... auxiliaryClasses) throws JAXBException {
		final Class<?>[] webDavClasses = new Class<?>[] {ActiveLock.class, AllProp.class, CannotModifyProtectedProperty.class, Collection.class,
                                                         CreationDate.class, Depth.class, DisplayName.class, Error.class, Exclusive.class, GetContentLanguage.class, GetContentLength.class,
                                                         GetContentType.class, GetETag.class, GetLastModified.class, HRef.class, Include.class, Location.class, LockDiscovery.class, LockEntry.class,
                                                         LockInfo.class, LockRoot.class, LockScope.class, LockToken.class, LockTokenMatchesRequestUri.class, LockTokenSubmitted.class, LockType.class,
                                                         MultiStatus.class, NoConflictingLock.class, NoExternalEntities.class, Owner.class, PreservedLiveProperties.class, Prop.class,
                                                         PropertyUpdate.class, PropFind.class, PropFindFiniteDepth.class, PropName.class, PropStat.class, Remove.class, ResourceType.class,
                                                         Response.class, ResponseDescription.class, Set.class, Shared.class, Status.class, SupportedLock.class, TimeOut.class, Write.class,
														 DepthWrapper.class, Depth.class,
                                                         // WebDAV SEARCH (RFC 5323)
                                                         SupportedQueryGrammarSet.class, SupportedQueryGrammar.class, Grammar.class,
                                                         SearchGrammarDiscoverySupported.class, SearchGrammarSupported.class, SearchMultipleScopeSupported.class,
                                                         SearchScopeValid.class,
                                                         SearchGrammar.class, SearchRequest.class, QuerySchemaDiscovery.class, QuerySchema.class, BasicSearch.class,
                                                         Select.class, From.class, Scope.class, IncludeVersions.class, Where.class, And.class, Or.class, Not.class, Eq.class, Lt.class, Lte.class, Gt.class, Gte.class,
                                                         IsCollection.class, IsDefined.class, LanguageDefined.class, LanguageMatches.class, Like.class, Contains.class,
                                                         Literal.class, TypedLiteral.class, OrderBy.class, Order.class, Ascending.class, Descending.class, Score.class,
                                                         Limit.class, NResults.class, BasicSearchSchema.class, Properties.class, Propdesc.class, Datatype.class,
                                                         AnyOtherProperty.class, Searchable.class, Selectable.class, Sortable.class, Caseless.class, Operators.class,
                                                         Opdesc.class, OperandLiteral.class, OperandTypedLiteral.class, OperandProperty.class };
		final Class<?>[] allClasses = Utilities.append(webDavClasses, auxiliaryClasses);
		return build(allClasses, "/mappings/elements-oxm.xml", "/mappings/properties-oxm.xml", "/mappings/conditions-oxm.xml",
				"/mappings/search-oxm.xml");
	}

	private static JAXBContext build(Class<?>[] allClasses, String elementsResource, String propertiesResource, String conditionsResource,
			String searchResource) throws JAXBException {
		try (InputStream elemStream = WebDavJAXBContextBuilder.class.getResourceAsStream(elementsResource);
			 InputStream propStream = WebDavJAXBContextBuilder.class.getResourceAsStream(propertiesResource);
			 InputStream condStream = WebDavJAXBContextBuilder.class.getResourceAsStream(conditionsResource);
			 InputStream searchStream = WebDavJAXBContextBuilder.class.getResourceAsStream(searchResource)) {
			Map<String, Source> metadata = new HashMap<>();
			metadata.put("org.jugs.webdav.jaxrs.xml.elements", new StreamSource(elemStream));
			metadata.put("org.jugs.webdav.jaxrs.xml.properties", new StreamSource(propStream));
			metadata.put("org.jugs.webdav.jaxrs.xml.conditions", new StreamSource(condStream));
			metadata.put("org.jugs.webdav.jaxrs.xml.search", new StreamSource(searchStream));
			Map<String, Object> props = new HashMap<>();
			props.put(JAXBContextProperties.OXM_METADATA_SOURCE, metadata);
			return JAXBContext.newInstance(allClasses, props);
		} catch (IOException ex) {
			throw new IllegalArgumentException("cannot load resource " + elementsResource, ex);
		}
	}

}
