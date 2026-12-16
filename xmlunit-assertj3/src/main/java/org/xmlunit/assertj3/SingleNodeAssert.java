/*
  This file is licensed to You under the Apache License, Version 2.0
  (the "License"); you may not use this file except in compliance with
  the License.  You may obtain a copy of the License at

  http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
package org.xmlunit.assertj3;

import org.assertj.core.api.AbstractAssert;
import org.w3c.dom.Node;
import org.xmlunit.xpath.XPathEngine;

import static org.xmlunit.assertj3.error.ShouldHaveAttribute.shouldHaveAttribute;
import static org.xmlunit.assertj3.error.ShouldHaveAttribute.shouldHaveAttributeWithValue;
import static org.xmlunit.assertj3.error.ShouldHaveXPath.shouldHaveXPath;
import static org.xmlunit.assertj3.error.ShouldNotHaveAttribute.shouldNotHaveAttribute;
import static org.xmlunit.assertj3.error.ShouldNotHaveAttribute.shouldNotHaveAttributeWithValue;

/**
 * Assertion methods for {@link Node}.
 *
 * <p><b>Simple Example</b></p>
 *
 * <pre>
 * import static org.xmlunit.assertj.XmlAssert.assertThat;
 *
 * final String xml = &quot;&lt;a&gt;&lt;b attr=\&quot;abc\&quot;&gt;&lt;/b&gt;&lt;/a&gt;&quot;;
 *
 * assertThat(xml).nodesByXPath("//a/b").first().hasAttribute("attr", "abc").
 * </pre>
 *
 * @since XMLUnit 2.8.1
 */
public class SingleNodeAssert extends AbstractAssert<SingleNodeAssert, Node> {

    private final XPathEngine engine;

    SingleNodeAssert(Node node, XPathEngine engine) {
        super(node, SingleNodeAssert.class);
        this.engine = engine;
    }

    /**
     * Verifies that the actual node has attribute with given name.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has not attribute with given name.
     * @param attributeName name of the expected attribute
     * @return this
     */
    public SingleNodeAssert hasAttribute(String attributeName) {
        isNotNull();

        final String value = NodeUtils.attributeValue(actual, attributeName);
        if (value == null) {
            throwAssertionError(shouldHaveAttribute(actual.getNodeName(), attributeName));
        }
        return this;
    }

    /**
     * Verifies that the actual node has attribute with given name and value.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has not attribute with given name and value.
     * @param attributeName name of the expected attribute
     * @param attributeValue expected attribute value
     * @return this
     */
    public SingleNodeAssert hasAttribute(String attributeName, String attributeValue) {
        isNotNull();

        final String value = NodeUtils.attributeValue(actual, attributeName);
        if (value == null || !value.equals(attributeValue)) {
            throwAssertionError(shouldHaveAttributeWithValue(actual.getNodeName(), attributeName, attributeValue));
        }

        return this;
    }

    /**
     * Verifies that the actual node has not attribute with given name.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has attribute with given name.
     * @param attributeName name of the not-expected attribute
     * @return this
     */
    public SingleNodeAssert doesNotHaveAttribute(String attributeName) {
        isNotNull();

        final String value = NodeUtils.attributeValue(actual, attributeName);
        if (value != null) {
            throwAssertionError(shouldNotHaveAttribute(actual.getNodeName(), attributeName));
        }
        return this;
    }

    /**
     * Verifies that the actual node has not attribute with given name and value.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has attribute with given name and value.
     * @param attributeName name of the expected attribute
     * @param attributeValue not-expected attribute value
     * @return this
     */
    public SingleNodeAssert doesNotHaveAttribute(String attributeName, String attributeValue) {
        isNotNull();

        final String value = NodeUtils.attributeValue(actual, attributeName);
        if (value != null && value.equals(attributeValue)) {
            throwAssertionError(shouldNotHaveAttributeWithValue(actual.getNodeName(), attributeName, attributeValue));
        }

        return this;
    }

    /**
     * Verifies that the actual node has an attribute whose local name is the given name,
     * no matter which namespace the attribute belongs to.
     * <p>
     * Namespace declarations are attributes as well, so an element declaring
     * {@code xmlns:attr} has an attribute with local name {@code attr}.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has no attribute with given local name.
     * @param attributeLocalName local name of the expected attribute
     * @return this
     * @since XMLUnit 2.14.1
     */
    public SingleNodeAssert hasAttributeWithLocalName(String attributeLocalName) {
        isNotNull();

        final String value = NodeUtils.attributeValueByLocalName(actual, attributeLocalName);
        if (value == null) {
            throwAssertionError(shouldHaveAttribute(actual.getNodeName(), attributeLocalName));
        }
        return this;
    }

    /**
     * Verifies that the actual node has an attribute whose local name is the given name and
     * whose value is the given value, no matter which namespace the attribute belongs to.
     * <p>
     * Namespace declarations are attributes as well, so an element declaring
     * {@code xmlns:attr} has an attribute with local name {@code attr}.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has no attribute with given local name and value.
     * @param attributeLocalName local name of the expected attribute
     * @param attributeValue expected attribute value
     * @return this
     * @since XMLUnit 2.14.1
     */
    public SingleNodeAssert hasAttributeWithLocalName(String attributeLocalName, String attributeValue) {
        isNotNull();

        final String value = NodeUtils.attributeValueByLocalName(actual, attributeLocalName);
        if (value == null || !value.equals(attributeValue)) {
            throwAssertionError(shouldHaveAttributeWithValue(actual.getNodeName(), attributeLocalName, attributeValue));
        }

        return this;
    }

    /**
     * Verifies that the actual node has no attribute whose local name is the given name,
     * no matter which namespace the attribute belongs to.
     * <p>
     * Namespace declarations are attributes as well, so an element declaring
     * {@code xmlns:attr} has an attribute with local name {@code attr}.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has an attribute with given local name.
     * @param attributeLocalName local name of the not-expected attribute
     * @return this
     * @since XMLUnit 2.14.1
     */
    public SingleNodeAssert doesNotHaveAttributeWithLocalName(String attributeLocalName) {
        isNotNull();

        final String value = NodeUtils.attributeValueByLocalName(actual, attributeLocalName);
        if (value != null) {
            throwAssertionError(shouldNotHaveAttribute(actual.getNodeName(), attributeLocalName));
        }
        return this;
    }

    /**
     * Verifies that the actual node has no attribute whose local name is the given name and
     * whose value is the given value, no matter which namespace the attribute belongs to.
     * <p>
     * Namespace declarations are attributes as well, so an element declaring
     * {@code xmlns:attr} has an attribute with local name {@code attr}.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has an attribute with given local name and value.
     * @param attributeLocalName local name of the expected attribute
     * @param attributeValue not-expected attribute value
     * @return this
     * @since XMLUnit 2.14.1
     */
    public SingleNodeAssert doesNotHaveAttributeWithLocalName(String attributeLocalName, String attributeValue) {
        isNotNull();

        final String value = NodeUtils.attributeValueByLocalName(actual, attributeLocalName);
        if (value != null && value.equals(attributeValue)) {
            throwAssertionError(shouldNotHaveAttributeWithValue(actual.getNodeName(), attributeLocalName, attributeValue));
        }

        return this;
    }

    /**
     * Verifies that the actual node or any child node matches given {@code xPath}.
     * The actual node is the root for {@code xPath}.
     *
     * @throws AssertionError if the actual node is {@code null}.
     * @throws AssertionError if node has attribute with given name and value.
     * @param xPath XPath expression to check
     * @return this
     * @since XMLUnit 2.6.4
     */
    public SingleNodeAssert hasXPath(String xPath) {
        isNotNull();

        if (isNodeSetEmpty(xPath)) {
            throwAssertionError(shouldHaveXPath(actual.getNodeName(), xPath));
        }

        return this;
    }

    boolean isNodeSetEmpty(String xPath) {
        return !engine.selectNodes(xPath, actual).iterator().hasNext();
    }
}
