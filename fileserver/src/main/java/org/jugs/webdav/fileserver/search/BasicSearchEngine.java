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

import org.jugs.webdav.fileserver.search.SearchEngineException.Reason;
import org.jugs.webdav.jaxrs.xml.search.And;
import org.jugs.webdav.jaxrs.xml.search.BasicSearch;
import org.jugs.webdav.jaxrs.xml.search.ComparisonOperator;
import org.jugs.webdav.jaxrs.xml.search.Contains;
import org.jugs.webdav.jaxrs.xml.search.Eq;
import org.jugs.webdav.jaxrs.xml.search.Gt;
import org.jugs.webdav.jaxrs.xml.search.Gte;
import org.jugs.webdav.jaxrs.xml.search.IsCollection;
import org.jugs.webdav.jaxrs.xml.search.IsDefined;
import org.jugs.webdav.jaxrs.xml.search.LanguageDefined;
import org.jugs.webdav.jaxrs.xml.search.LanguageMatches;
import org.jugs.webdav.jaxrs.xml.search.Like;
import org.jugs.webdav.jaxrs.xml.search.Limit;
import org.jugs.webdav.jaxrs.xml.search.Lt;
import org.jugs.webdav.jaxrs.xml.search.Lte;
import org.jugs.webdav.jaxrs.xml.search.Not;
import org.jugs.webdav.jaxrs.xml.search.Or;
import org.jugs.webdav.jaxrs.xml.search.Order;
import org.jugs.webdav.jaxrs.xml.search.OrderBy;
import org.jugs.webdav.jaxrs.xml.search.SearchOperator;
import org.jugs.webdav.jaxrs.xml.search.Where;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Default implementation of the {@link SearchEngine}. It evaluates the operators <code>and</code>, <code>or</code>, <code>not</code>,
 * <code>eq</code>, <code>lt</code>, <code>lte</code>, <code>gt</code>, <code>gte</code>, <code>like</code>, <code>is-defined</code> and
 * <code>is-collection</code> on the live properties of the local file system. Content search (<code>contains</code>) and language operators are
 * rejected, since they are either expensive or not applicable to a plain file system. Operators are evaluated with the three-valued logic of RFC
 * 5323, Appendix A: a comparison on a property which is not defined for a resource yields {@link Truth#UNKNOWN}, and only resources whose
 * <code>DAV:where</code> clause is {@link Truth#TRUE} are returned.
 *
 * @author oboehm
 * @since 3.5
 */
public final class BasicSearchEngine implements SearchEngine {

    @Override
    public ResultSet search(final BasicSearch search, final SearchScope scope) throws SearchEngineException {
        final List<SearchResult> results = new ArrayList<>();
        for (final File file : scope.files()) {
            if (matches(file, search.getWhere()).isTrue()) {
                results.add(new SearchResult(file, scope.uriOf(file)));
            }
        }
        sort(results, search.getOrderBy());
        return limit(results, search.getLimit());
    }

    private static Truth matches(final File file, final Where where) throws SearchEngineException {
        return where == null ? Truth.TRUE : matches(file, where.getOperator());
    }

    private static Truth matches(final File file, final SearchOperator operator) throws SearchEngineException {
        if (operator instanceof And) {
            return allMatch(file, ((And) operator).getOperators());
        }
        if (operator instanceof Or) {
            return anyMatch(file, ((Or) operator).getOperators());
        }
        if (operator instanceof Not) {
            return matches(file, ((Not) operator).getOperator()).not();
        }
        if (operator instanceof IsCollection) {
            return Truth.of(file.isDirectory());
        }
        if (operator instanceof IsDefined) {
            return Truth.of(PropertyAccessor.read(((IsDefined) operator).getProp(), file).isPresent());
        }
        if (operator instanceof ComparisonOperator) {
            return matches(file, (ComparisonOperator) operator);
        }
        if (operator instanceof Like) {
            return matches(file, (Like) operator);
        }
        if (operator instanceof Contains) {
            throw unsupported("DAV:contains");
        }
        if (operator instanceof LanguageMatches) {
            throw unsupported("DAV:language-matches");
        }
        if (operator instanceof LanguageDefined) {
            throw unsupported("DAV:language-defined");
        }
        throw unsupported(operator.getClass().getSimpleName());
    }

    /**
     * Evaluates all operands, even if the result is already decided. This is intentional: an unsupported operator must be reported as an error
     * instead of being silently ignored because another operand already decided the result of the conjunction.
     */
    private static Truth allMatch(final File file, final List<SearchOperator> operands) throws SearchEngineException {
        if (operands.isEmpty()) {
            throw malformed("A DAV:and element requires at least one operator.");
        }
        Truth result = Truth.TRUE;
        for (final SearchOperator operand : operands) {
            result = result.and(matches(file, operand));
        }
        return result;
    }

    /**
     * Evaluates all operands, even if the result is already decided. This is intentional: an unsupported operator must be reported as an error
     * instead of being silently ignored because another operand already decided the result of the disjunction.
     */
    private static Truth anyMatch(final File file, final List<SearchOperator> operands) throws SearchEngineException {
        if (operands.isEmpty()) {
            throw malformed("A DAV:or element requires at least one operator.");
        }
        Truth result = Truth.FALSE;
        for (final SearchOperator operand : operands) {
            result = result.or(matches(file, operand));
        }
        return result;
    }

    private static Truth matches(final File file, final ComparisonOperator operator) throws SearchEngineException {
        final Optional<PropertyValue> property = PropertyAccessor.read(operator.getProp(), file);
        if (property.isEmpty()) {
            return Truth.UNKNOWN;
        }
        final PropertyValue actual = property.get();
        final PropertyValue expected = literal(operator, actual.getType());
        final int result = actual.compareTo(expected, isCaseless(operator.getCaseless()));
        if (operator instanceof Eq) {
            return Truth.of(result == 0);
        }
        if (operator instanceof Lt) {
            return Truth.of(result < 0);
        }
        if (operator instanceof Lte) {
            return Truth.of(result <= 0);
        }
        if (operator instanceof Gt) {
            return Truth.of(result > 0);
        }
        if (operator instanceof Gte) {
            return Truth.of(result >= 0);
        }
        throw unsupported(operator.getClass().getSimpleName());
    }

    private static Truth matches(final File file, final Like like) {
        final Optional<PropertyValue> property = PropertyAccessor.read(like.getProp(), file);
        if (property.isEmpty()) {
            return Truth.UNKNOWN;
        }
        final int flags = isCaseless(like.getCaseless()) ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0;
        return Truth.of(Pattern.compile(LikePattern.toRegex(like.getLiteral().getValue()), flags).matcher(property.get().getText()).matches());
    }

    private static PropertyValue literal(final ComparisonOperator operator, final PropertyValue.Type type) throws SearchEngineException {
        if (operator.getLiteral() != null) {
            return PropertyValue.parse(type, operator.getLiteral().getValue());
        }
        if (operator.getTypedLiteral() != null) {
            return PropertyValue.parse(type, operator.getTypedLiteral().getValue());
        }
        throw new SearchEngineException(Reason.UNSUPPORTED_OPERATOR, "The comparison operator contains no DAV:literal.");
    }

    private static boolean isCaseless(final String caseless) {
        return "yes".equalsIgnoreCase(caseless);
    }

    private static void sort(final List<SearchResult> results, final OrderBy orderBy) throws SearchEngineException {
        if (orderBy == null) {
            return;
        }
        final List<Order> orders = orderBy.getOrders();
        if (orders.isEmpty()) {
            throw malformed("A DAV:orderby element requires at least one DAV:order element.");
        }
        Comparator<SearchResult> comparator = compareBy(orders.get(0));
        for (final Order order : orders.subList(1, orders.size())) {
            comparator = comparator.thenComparing(compareBy(order));
        }
        results.sort(comparator);
    }

    private static Comparator<SearchResult> compareBy(final Order order) throws SearchEngineException {
        if (order.getScore() != null) {
            throw unsupported("DAV:score");
        }
        final Object property = PropertyAccessor.singleProperty(order.getProp());
        if (property == null) {
            throw new SearchEngineException(Reason.UNSUPPORTED_OPERATOR, "The DAV:order contains no property.");
        }
        final boolean caseless = isCaseless(order.getCaseless());
        final int direction = order.getDescending() != null ? -1 : 1;
        return (left, right) -> compare(left.getFile(), right.getFile(), property, caseless, direction);
    }

    private static int compare(final File left, final File right, final Object property, final boolean caseless, final int direction) {
        final Optional<PropertyValue> leftValue = PropertyAccessor.read(property, left);
        final Optional<PropertyValue> rightValue = PropertyAccessor.read(property, right);
        if (leftValue.isEmpty() || rightValue.isEmpty()) {
            return direction * compareNulls(leftValue, rightValue);
        }
        return direction * leftValue.get().compareTo(rightValue.get(), caseless);
    }

    /**
     * Compares two possibly undefined property values as required by RFC 5323, Section 5.6: null values collate before any actual value. The caller
     * applies the sort direction, so a descending order puts null values last.
     */
    private static int compareNulls(final Optional<PropertyValue> left, final Optional<PropertyValue> right) {
        if (left.isEmpty() && right.isEmpty()) {
            return 0;
        }
        return left.isEmpty() ? -1 : 1;
    }

    private static ResultSet limit(final List<SearchResult> results, final Limit limit) throws SearchEngineException {
        if (limit == null) {
            return new ResultSet(results, false);
        }
        if (limit.getNResults() == null) {
            throw malformed("A DAV:limit element requires a DAV:nresults element.");
        }
        final int max = limit.getNResults().getNResults();
        if (results.size() > max) {
            return new ResultSet(new ArrayList<>(results.subList(0, max)), true);
        }
        return new ResultSet(results, false);
    }

    private static SearchEngineException malformed(final String message) {
        return new SearchEngineException(Reason.MALFORMED_REQUEST, message);
    }

    private static SearchEngineException unsupported(final String element) {
        return new SearchEngineException(Reason.UNSUPPORTED_OPERATOR, "'" + element + "' is not supported by the file server's search engine.");
    }

}
