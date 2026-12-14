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
package org.xmlunit.util;

import java.io.StringReader;
import java.lang.reflect.Method;

import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.junit.Assume;
import org.junit.Test;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.diff.Diff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DocumentBuilderFactoryConfigurerTest {

    private static final String DOCTYPE_DOC =
        "<!DOCTYPE foo><foo/>";

    private static final String ENTITY_DOC_A =
        "<!DOCTYPE foo [<!ENTITY e \"AAA\">]><foo><bar>&e;</bar></foo>";

    private static final String ENTITY_DOC_B =
        "<!DOCTYPE foo [<!ENTITY e \"BBB\">]><foo><bar>&e;</bar></foo>";

    private static boolean parses(DocumentBuilderFactory factory) throws Exception {
        factory.setNamespaceAware(true);
        try {
            factory.newDocumentBuilder()
                .parse(new InputSource(new StringReader(DOCTYPE_DOC)));
            return true;
        } catch (org.xml.sax.SAXParseException ex) {
            return false;
        }
    }

    @Test
    public void withDTDParsingDisabledRejectsDoctype() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactoryConfigurer.builder()
            .withDTDParsingDisabled()
            .build()
            .configure(DocumentBuilderFactory.newInstance());
        if (parses(factory)) {
            fail("expected DOCTYPE declaration to be rejected");
        }
    }

    @Test
    public void defaultRejectsDoctype() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactoryConfigurer.Default
            .configure(DocumentBuilderFactory.newInstance());
        if (parses(factory)) {
            fail("expected DOCTYPE declaration to be rejected by Default");
        }
    }

    @Test
    public void defaultWithDtdParsingAcceptsDoctype() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactoryConfigurer.DefaultWithDTDParsing
            .configure(DocumentBuilderFactory.newInstance());
        if (!parses(factory)) {
            fail("expected DOCTYPE declaration to be accepted by DefaultWithDTDParsing");
        }
    }

    @Test
    public void defaultWithDtdParsingDoesNotExpandInternalEntityReferences() throws Exception {
        Assume.assumeTrue("skippped because of https://bugs.openjdk.org/browse/JDK-8206132",
                          isAtLeastJava13());
        DocumentBuilderFactory factory = DocumentBuilderFactoryConfigurer.DefaultWithDTDParsing
            .configure(DocumentBuilderFactory.newInstance());
        factory.setNamespaceAware(true);
        Document d = factory.newDocumentBuilder()
            .parse(new InputSource(new StringReader(ENTITY_DOC_A)));
        assertEquals("", d.getDocumentElement().getTextContent());
    }

    @Test
    public void defaultWithDtdParsingAndEntityExpansionAcceptsDoctype() throws Exception {
        DocumentBuilderFactory factory =
            DocumentBuilderFactoryConfigurer.DefaultWithDTDParsingAndEntityExpansion
            .configure(DocumentBuilderFactory.newInstance());
        if (!parses(factory)) {
            fail("expected DOCTYPE declaration to be accepted by DefaultWithDTDParsingAndEntityExpansion");
        }
    }

    @Test
    public void defaultWithDtdParsingAndEntityExpansionExpandsInternalEntityReferences() throws Exception {
        DocumentBuilderFactory factory =
            DocumentBuilderFactoryConfigurer.DefaultWithDTDParsingAndEntityExpansion
            .configure(DocumentBuilderFactory.newInstance());
        factory.setNamespaceAware(true);
        Document d = factory.newDocumentBuilder()
            .parse(new InputSource(new StringReader(ENTITY_DOC_A)));
        assertEquals("AAA", d.getDocumentElement().getTextContent());
    }

    @Test
    public void defaultWithDtdParsingAndEntityExpansionDetectsDifferingEntityReplacementText() {
        Diff diff = DiffBuilder.compare(Input.fromString(ENTITY_DOC_A))
            .withTest(Input.fromString(ENTITY_DOC_B))
            .withDocumentBuilderFactory(
                DocumentBuilderFactoryConfigurer.DefaultWithDTDParsingAndEntityExpansion
                .configure(DocumentBuilderFactory.newInstance()))
            .build();
        assertTrue("expected differing entity replacement text to be detected",
                   diff.hasDifferences());
    }

    // deliberately crude method to determine whether currrent JVM is at least Java 13
    private static boolean isAtLeastJava13() {
        try {
            Class<?> runtime = Class.forName("java.lang.Runtime");
            Method versionMethod = runtime.getMethod("version", new Class[0]);
            Object versionObject = versionMethod.invoke(null , new Object[0]);
            Method featureMethod = versionObject.getClass()
                .getMethod("feature", new Class[0]);
            Object feature = featureMethod.invoke(versionObject, new Object[0]);
            return 13 <= ((int) feature);
        } catch (Throwable t) {
            return false;
        }
    }
}
