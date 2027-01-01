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
package org.xmlunit.diff;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import org.junit.Before;
import org.junit.Test;
import org.xmlunit.util.Linqy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class DefaultNodeMatcherTest {

    private Document doc;

    @Before
    public void createDoc() throws Exception {
        doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .newDocument();
    }

    @Test
    public void elementSelectorsAreQueriedInSequence() {
        Element control1 = doc.createElement("a");
        control1.appendChild(doc.createTextNode("foo"));
        Element control2 = doc.createElement("a");
        control2.appendChild(doc.createTextNode("bar"));

        Element test1 = doc.createElement("a");
        test1.appendChild(doc.createTextNode("baz"));
        Element test2 = doc.createElement("a");
        test2.appendChild(doc.createTextNode("foo"));

        DefaultNodeMatcher m =
            new DefaultNodeMatcher(ElementSelectors.byNameAndText, ElementSelectors.byName);
        List<Map.Entry<Node, Node>> result =
            Linqy.asList(m.match(Arrays.<Node>asList(control1, control2),
                Arrays.<Node>asList(test1, test2)));
        assertEquals(2, result.size());

        // byNameAndText
        assertSame(control1, result.get(0).getKey());
        assertSame(test2, result.get(0).getValue());

        // byName
        assertSame(control2, result.get(1).getKey());
        assertSame(test1, result.get(1).getValue());
    }

    @Test
    // https://github.com/xmlunit/xmlunit/issues/197
    public void elementSelectorsAreQueriedInSequenceWithConditionalSelector() {
        Element control1 = doc.createElement("a");
        control1.appendChild(doc.createTextNode("foo"));
        Element control2 = doc.createElement("a");
        control2.appendChild(doc.createTextNode("bar"));

        Element test1 = doc.createElement("a");
        test1.appendChild(doc.createTextNode("baz"));
        Element test2 = doc.createElement("a");
        test2.appendChild(doc.createTextNode("foo"));

        DefaultNodeMatcher m =
            new DefaultNodeMatcher(ElementSelectors.selectorForElementNamed("a", ElementSelectors.byNameAndText),
                ElementSelectors.byName);
        List<Map.Entry<Node, Node>> result =
            Linqy.asList(m.match(Arrays.<Node>asList(control1, control2),
                Arrays.<Node>asList(test1, test2)));
        assertEquals(2, result.size());

        // byNameAndText
        assertSame(control1, result.get(0).getKey());
        assertSame(test2, result.get(0).getValue());

        // byName
        assertSame(control2, result.get(1).getKey());
        assertSame(test1, result.get(1).getValue());
    }

    @Test
    public void elementSelectorsAreQueriedInSequenceWithControlNodesSwapped() {
        Element control1 = doc.createElement("a");
        control1.appendChild(doc.createTextNode("bar"));
        Element control2 = doc.createElement("a");
        control2.appendChild(doc.createTextNode("foo"));

        Element test1 = doc.createElement("a");
        test1.appendChild(doc.createTextNode("foo"));
        Element test2 = doc.createElement("a");
        test2.appendChild(doc.createTextNode("baz"));

        DefaultNodeMatcher m =
            new DefaultNodeMatcher(ElementSelectors.byNameAndText, ElementSelectors.byName);
        List<Map.Entry<Node, Node>> result =
            Linqy.asList(m.match(Arrays.<Node>asList(control1, control2),
                Arrays.<Node>asList(test1, test2)));
        assertEquals(2, result.size());

        // byNameAndText
        assertSame(control2, result.get(0).getKey());
        assertSame(test1, result.get(0).getValue());

        // byName
        assertSame(control1, result.get(1).getKey());
        assertSame(test2, result.get(1).getValue());
    }

    @Test
    public void matchingContinuesAfterLastMatchBeforeWrappingAround() {
        // control1 can only match test2, control2 can match test1 or test3,
        // control3 can only match test1.  Preferring test nodes after the
        // last match pairs control2 with test3, leaving test1 for control3;
        // always restarting at the first test node would steal test1 for
        // control2 and leave control3 unmatched.
        Element control1 = elementWithText("2");
        Element control2 = elementWithText("1");
        Element control3 = elementWithText("x");

        Element test1 = elementWithText("1,x");
        Element test2 = elementWithText("2");
        Element test3 = elementWithText("1");

        ElementSelector shareToken = new ElementSelector() {
            @Override
            public boolean canBeCompared(Element controlElement,
                                         Element testElement) {
                for (String controlToken
                         : controlElement.getTextContent().split(",")) {
                    for (String testToken
                             : testElement.getTextContent().split(",")) {
                        if (controlToken.equals(testToken)) {
                            return true;
                        }
                    }
                }
                return false;
            }
        };

        DefaultNodeMatcher m = new DefaultNodeMatcher(shareToken);
        List<Map.Entry<Node, Node>> result =
            Linqy.asList(m.match(Arrays.<Node>asList(control1, control2,
                                                     control3),
                                 Arrays.<Node>asList(test1, test2, test3)));
        assertEquals(3, result.size());
        assertSame(control1, result.get(0).getKey());
        assertSame(test2, result.get(0).getValue());
        assertSame(control2, result.get(1).getKey());
        assertSame(test3, result.get(1).getValue());
        assertSame(control3, result.get(2).getKey());
        assertSame(test1, result.get(2).getValue());
    }

    private Element elementWithText(String text) {
        Element element = doc.createElement("a");
        element.appendChild(doc.createTextNode(text));
        return element;
    }
}
