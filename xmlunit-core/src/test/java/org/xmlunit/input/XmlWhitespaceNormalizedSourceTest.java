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
package org.xmlunit.input;

import static org.junit.Assert.*;

import javax.xml.transform.dom.DOMSource;
import org.junit.Test;
import org.w3c.dom.Element;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.diff.Diff;

public class XmlWhitespaceNormalizedSourceTest {

    @Test
    public void normalizesXmlWhitespace() {
        Element child = firstChild(new XmlWhitespaceNormalizedSource(
            Input.fromString("<root><child attr=' a \t b '>\n c \r\n d \n</child></root>")
            .build()));
        assertEquals("c d", child.getFirstChild().getNodeValue());
        assertEquals("a b", child.getAttribute("attr"));
    }

    @Test
    public void leavesNonXmlWhitespaceAlone() {
        Element child = firstChild(new XmlWhitespaceNormalizedSource(
            Input.fromString("<root><child attr='\u3000a\u3000b'>c\u3000\u3000d</child></root>")
            .build()));
        assertEquals("c\u3000\u3000d", child.getFirstChild().getNodeValue());
        assertEquals("\u3000a\u3000b", child.getAttribute("attr"));
    }

    @Test
    public void reportsDifferenceForIdeographicSpace() {
        Diff d = DiffBuilder
            .compare(new XmlWhitespaceNormalizedSource(Input.fromString("<a><b>Test Value</b></a>").build()))
            .withTest(new XmlWhitespaceNormalizedSource(Input.fromString("<a><b>Test\u3000Value</b></a>").build()))
            .build();
        assertTrue(d.toString(), d.hasDifferences());
    }

    @Test
    public void whitespaceNormalizedSourceFoldsIdeographicSpace() {
        Diff d = DiffBuilder
            .compare(new WhitespaceNormalizedSource(Input.fromString("<a><b>Test Value</b></a>").build()))
            .withTest(new WhitespaceNormalizedSource(Input.fromString("<a><b>Test\u3000Value</b></a>").build()))
            .build();
        assertFalse(d.toString(), d.hasDifferences());
    }

    private static Element firstChild(DOMSource s) {
        return (Element) s.getNode().getFirstChild().getFirstChild();
    }
}
