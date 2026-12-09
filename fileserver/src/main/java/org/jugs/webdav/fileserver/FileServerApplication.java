/*
 * Copyright 2008, 2009 Daniel MANZKE
 *
 * This file is part of webdav-jaxrs.
 *
 * webdav-jaxrs is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * webdav-jaxrs is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with webdav-jaxrs.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.jugs.webdav.fileserver;

import jakarta.ws.rs.core.Application;
import org.jugs.webdav.fileserver.resources.FileServerResource;
import org.jugs.webdav.jaxrs.WebDAV;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


public class FileServerApplication extends Application {
	public final static String RESOURCE_NAME = "fileserver";
	
	protected Set<Class<?>> entityClasses = new HashSet<>();
	protected Set<Class<?>> serviceClasses = new HashSet<>();

	private static final Logger logger = LoggerFactory.getLogger(FileServerApplication.class.getName());

	public FileServerApplication() {
		registerService(FileServerResource.class);
		logger.debug("FileServerApplication is instantiated.");
	}
	
	public void registerEntity(Class<?>... additionalClasses){
		entityClasses.addAll(Arrays.asList(additionalClasses));
	}
	
	public void registerService(Class<?>... additionalClasses){
		serviceClasses.addAll(Arrays.asList(additionalClasses));
	}

	@Override
	public Set<Class<?>> getClasses() {
		return serviceClasses;
	}

	/**
	 * Registers the {@link WebDAV} feature instead of the deprecated {@code WebDavContextResolver}. Only the feature creates a JAXB context which
	 * knows all WebDAV XML elements including the ones of WebDAV SEARCH (RFC 5323).
	 *
	 * @return the feature as single provider instance
	 */
	@Override
	public Set<Object> getSingletons() {
		return new HashSet<Object>(Collections.singletonList(new WebDAV()));
	}

	/**
	 * @return the custom XML elements registered via {@link #registerEntity(Class[])}, as expected by the {@link WebDAV} feature
	 */
	@Override
	public Map<String, Object> getProperties() {
		if (entityClasses.isEmpty()) {
			return Collections.emptyMap();
		}
		return Collections.<String, Object>singletonMap(WebDAV.CUSTOM_EXTENSIONS, new ArrayList<>(entityClasses));
	}
}
