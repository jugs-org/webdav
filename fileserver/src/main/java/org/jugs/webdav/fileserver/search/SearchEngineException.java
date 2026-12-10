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

import java.io.Serial;
import java.util.Optional;

/**
 * Signals that a SEARCH request cannot be processed by the {@link SearchEngine}. The {@link Reason} tells the resource how to map the failure onto a
 * HTTP status code and a RFC 5323 precondition.
 *
 * @author oboehm
 * @since 3.5
 */
public final class SearchEngineException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Reason why a SEARCH request was rejected.
     */
    public enum Reason {
        /** A search operator is not supported by the engine (e.g. <code>contains</code>) - maps to <code>422</code>. */
        UNSUPPORTED_OPERATOR,
        /** A literal cannot be interpreted as the type of the compared property - maps to <code>422</code>. */
        MALFORMED_LITERAL,
        /**
         * The request is well-formed XML but violates the <code>DAV:basicsearch</code> grammar, e.g. an empty
         * <code>DAV:orderby</code> or a <code>DAV:limit</code> without <code>DAV:nresults</code> - maps to <code>422</code>.
         */
        MALFORMED_REQUEST,
        /** The requested scope does not exist or is not a collection - maps to <code>409</code>. */
        INVALID_SCOPE,
        /** More than one scope was requested - maps to <code>422</code>. */
        MULTIPLE_SCOPES
    }

    private final Reason reason;
    private final String scopeHref;

    public SearchEngineException(final Reason reason, final String message) {
        this(reason, message, null, null);
    }

    public SearchEngineException(final Reason reason, final String message, final Throwable cause) {
        this(reason, message, null, cause);
    }

    private SearchEngineException(final Reason reason, final String message, final String scopeHref, final Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.scopeHref = scopeHref;
    }

    /**
     * Creates an exception for a scope which cannot be used, so that the response can point the client to the offending scope.
     *
     * @param href    the scope href as sent by the client
     * @param message the reason why the scope is invalid
     * @return the exception, with {@link Reason#INVALID_SCOPE}
     */
    public static SearchEngineException invalidScope(final String href, final String message) {
        return new SearchEngineException(Reason.INVALID_SCOPE, message, href, null);
    }

    /**
     * Creates an exception for a scope which cannot be used, so that the response can point the client to the offending scope.
     *
     * @param href    the scope href as sent by the client
     * @param message the reason why the scope is invalid
     * @param cause   the cause of the failure
     * @return the exception, with {@link Reason#INVALID_SCOPE}
     */
    public static SearchEngineException invalidScope(final String href, final String message, final Throwable cause) {
        return new SearchEngineException(Reason.INVALID_SCOPE, message, href, cause);
    }

    public Reason getReason() {
        return this.reason;
    }

    /**
     * @return the href of the scope which caused an {@link Reason#INVALID_SCOPE} error, if the resolver knew it
     */
    public Optional<String> getInvalidScopeHref() {
        return Optional.ofNullable(this.scopeHref);
    }
}
