/*
 * Copyright (c) 2026 by Oli B.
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
package org.jugs.webdav.fileserver.search;

import org.jugs.webdav.jaxrs.xml.elements.Depth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.jugs.webdav.util.Utilities.notNull;

/**
 * The resolved scope of a SEARCH request: a resource of the local file system, the URI it is published under and the requested depth.
 *
 * @author oboehm
 * @since 3.5
 */
public final class SearchScope {

    private static final Logger log = LoggerFactory.getLogger(SearchScope.class);

    /**
     * Maximum number of directory levels which are walked for {@link Depth#INFINITY}. This guard keeps a search request from running into a timeout on
     * deeply nested or recursive directory structures.
     */
    public static final int MAX_DEPTH = 64;

    /**
     * Maximum number of resources which are inspected for one search request.
     */
    public static final int MAX_RESOURCES = 100_000;

    private final File root;
    private final URI rootUri;
    private final Depth depth;

    public SearchScope(final File root, final URI rootUri, final Depth depth) {
        this.root = notNull(root, "root");
        this.rootUri = notNull(rootUri, "rootUri");
        this.depth = notNull(depth, "depth");
    }

    public File getRoot() {
        return this.root;
    }

    public URI getRootUri() {
        return this.rootUri;
    }

    public Depth getDepth() {
        return this.depth;
    }

    /**
     * Builds the URI under which the given file is published.
     *
     * @param file a file which is located below {@link #getRoot()}
     * @return the URI of that file
     */
    public URI uriOf(final File file) {
        final String relative = this.root.toPath().relativize(file.toPath()).toString().replace(File.separatorChar, '/');
        if (relative.isEmpty() && !file.isDirectory()) {
            // a file scope has no child path and must not get the trailing slash of a collection
            return this.rootUri;
        }
        final String basePath = this.rootUri.getPath().endsWith("/") ? this.rootUri.getPath() : this.rootUri.getPath() + "/";
        final String path = basePath + relative;
        try {
            return new URI(this.rootUri.getScheme(), this.rootUri.getAuthority(),
                    file.isDirectory() && !path.endsWith("/") ? path + "/" : path, null, null);
        } catch (final URISyntaxException e) {
            throw new IllegalStateException("Cannot build URI for '" + file + "'.", e);
        }
    }

    /**
     * Walks the scope according to its depth.
     *
     * @return the scope root, followed by the resources found in it - never <code>null</code>
     */
    public List<File> files() {
        final int maxDepth = switch (this.depth) {
            case ONE -> 1;
            case INFINITY -> MAX_DEPTH;
            default -> 0;
        };
        final Walk walk = new Walk(maxDepth, maxDepth == MAX_DEPTH);
        walk.collect(this.root, 0);
        walk.logLimits(this.rootUri);
        return walk.files;
    }

    /**
     * A single depth-first walk. It remembers whether a safety limit stopped it, so that this is logged once per search request instead of once per
     * directory.
     */
    private static final class Walk {

        private final int maxDepth;
        private final boolean depthIsLimited;
        private final List<File> files = new ArrayList<>();
        private boolean depthLimitHit;
        private boolean resourceLimitHit;

        private Walk(final int maxDepth, final boolean depthIsLimited) {
            this.maxDepth = maxDepth;
            this.depthIsLimited = depthIsLimited;
        }

        private void collect(final File file, final int level) {
            if (this.files.size() >= MAX_RESOURCES) {
                this.resourceLimitHit = true;
                return;
            }
            this.files.add(file);
            if (level >= this.maxDepth) {
                if (this.depthIsLimited && file.isDirectory()) {
                    this.depthLimitHit = true;
                }
                return;
            }
            if (!file.isDirectory()) {
                return;
            }
            final File[] children = file.listFiles();
            if (children == null) {
                return;
            }
            // sorted for reproducible responses; File is comparable by its path
            Arrays.sort(children);
            for (final File child : children) {
                if (this.files.size() >= MAX_RESOURCES) {
                    this.resourceLimitHit = true;
                    return;
                }
                collect(child, level + 1);
            }
        }

        private void logLimits(final URI rootUri) {
            if (this.depthLimitHit) {
                log.debug("SEARCH scope {} is limited to {} directory levels; deeper resources are not searched.", rootUri, MAX_DEPTH);
            }
            if (this.resourceLimitHit) {
                log.debug("SEARCH scope {} is limited to {} resources; not all resources were searched.", rootUri, MAX_RESOURCES);
            }
        }
    }

    @Override
    public String toString() {
        return "SearchScope[" + this.rootUri + ", " + this.depth + "]";
    }
}
