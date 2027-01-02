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
package org.xmlunit.assertj;

import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.xmlunit.TestResources;
import org.xmlunit.validation.Languages;
import org.xmlunit.assertj.util.SetEnglishLocaleRule;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.regex.Pattern;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import static org.xmlunit.assertj.ExpectedException.none;
import static org.xmlunit.assertj.XmlAssert.assertThat;

public class XmlAssertValidationTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Rule
    public ExpectedException thrown = none();

    @ClassRule
    public static SetEnglishLocaleRule locale = new SetEnglishLocaleRule();

    @Test
    public void testIsValidAgainst_shouldPass() {
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        assertThat(xml).isValidAgainst(xsd);
    }

    @Test
    public void testIsValidAgainst_withExternallyCreatedSchemaInstance_shouldPass() throws Exception {
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        SchemaFactory factory = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(xsd);

        assertThat(xml).isValidAgainst(schema);
    }

    @Test
    public void testIsNotValidAgainst_withBrokenXml_shouldPass() {
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        assertThat(xml).isNotValidAgainst(xsd);
    }

    @Test
    public void testIsNotValidAgainst_withBrokenXml_andExternallyCreatedSchemaInstance_shouldPass() throws Exception {
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        SchemaFactory factory = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(xsd);

        assertThat(xml).isNotValidAgainst(schema);
    }

    @Test
    public void testIsValidAgainst_withBrokenXml_shouldFail() {

        thrown.expectAssertionErrorPattern("^(\\r\\n?|\\n)Expecting:(\\r\\n?|\\n) <.*" + Pattern.quote(TestResources.TEST_RESOURCE_DIR) + "invalidBook.xml>(\\r\\n?|\\n)to be valid but found following problems:(\\r\\n?|\\n).*");
        thrown.expectAssertionError("1. line=9; column=8; type=ERROR;" +
                " message=cvc-complex-type.2.4.b: The content of element 'Book' is not complete." +
                " One of '{\"https://www.xmlunit.org/publishing\":Publisher}' is expected.");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        assertThat(xml).isValidAgainst(xsd);
    }

    @Test
    public void isValidAgainstUsesCustomFailMessage() {

        thrown.expectAssertionError("Alarm alarm!");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        assertThat(xml)
            .withFailMessage("Alarm alarm!")
            .isValidAgainst(xsd);
    }

    @Test
    public void testIsValidAgainst_withEmptySourcesArray_shouldPass() {

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml).isValidAgainst();
        assertThat(xml).isValidAgainst(new Object[0]);
    }

    @Test
    public void testIsValidAgainst_withBrokenXmlAndEmptySourcesArray_shouldFail() {

        thrown.expectAssertionError("1. line=9; column=8; type=ERROR;" +
                " message=cvc-complex-type.2.4.b: The content of element 'Book' is not complete." +
                " One of '{\"https://www.xmlunit.org/publishing\":Publisher}' is expected.");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));

        assertThat(xml).isValidAgainst();
    }

    @Test
    public void testIsValidAgainst_withBrokenXmlAndEmptySourcesArray_shouldUseCustomFailMessage() {

        thrown.expectAssertionError("Alarm alarm!");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));

        assertThat(xml)
            .withFailMessage("Alarm alarm!")
            .isValidAgainst();
    }

    @Test
    public void testIsValid_shouldPass() {

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml).isValid();
    }

    @Test
    public void testIsValid_withBrokenXml_shouldPass() {

        thrown.expectAssertionError("1. line=9; column=8; type=ERROR;" +
                " message=cvc-complex-type.2.4.b: The content of element 'Book' is not complete." +
                " One of '{\"https://www.xmlunit.org/publishing\":Publisher}' is expected.");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));

        assertThat(xml).isValid();
    }

    @Test
    public void testIsInvalid_withBrokenXml_shouldPass() {

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "invalidBook.xml"));

        assertThat(xml).isInvalid();
    }

    @Test
    public void testIsInvalid_shouldFail() {

        thrown.expectAssertionErrorPattern("^(\\r\\n?|\\n)Expecting:(\\r\\n?|\\n) <.*"
            + Pattern.quote(TestResources.TEST_RESOURCE_DIR) + "BookXsdGenerated.xml>(\\r\\n?|\\n)to be invalid");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml).isInvalid();
    }

    @Test
    public void testIsInvalidUsesCustomFailMessage() {

        thrown.expectAssertionError("Alarm alarm!");
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml)
            .withFailMessage("Alarm alarm!")
            .isInvalid();
    }

    @Test
    public void testIsValidAgainst_withNullSchemaSources_shouldFail() {

        thrown.expectAssertionError("actual not to be null");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml).isValidAgainst((Object[]) null);
    }

    @Test
    public void testIsValidAgainst_withNullSchema_shouldFail() {

        thrown.expectAssertionError("actual not to be null");

        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));

        assertThat(xml).isValidAgainst((Schema) null);
    }

    @Test
    public void testIsValidAgainst_withPercentSignInProblemMessage_shouldFail() {

        thrown.expectAssertionError("1. line=1; column=11; type=ERROR;" +
                " message=cvc-datatype-valid.1.2.1: '50%%' is not a valid value for 'integer'.");

        String xml = "<a>50%</a>";
        String xsd = "<xs:schema xmlns:xs=\"http://www.w3.org/2001/XMLSchema\">"
            + "<xs:element name=\"a\" type=\"xs:integer\"/>"
            + "</xs:schema>";

        assertThat(xml).isValidAgainst(new StreamSource(new StringReader(xsd)));
    }

    @Test
    public void testIsValidAgainst_shouldAccessExternalEntityByDefault() throws Exception {
        assertThat(instanceWithExternalEntity()).isValidAgainst(schemaRequiringExternalContent());
    }

    @Test
    public void testIsNotValidAgainst_withExternalDtdAccessDisabled_shouldNotAccessExternalEntity() throws Exception {
        assertThat(instanceWithExternalEntity())
            .withExternalDtdAccessDisabled()
            .isNotValidAgainst(schemaRequiringExternalContent());
    }

    @Test
    public void testIsValidAgainst_shouldAccessExternalDtdByDefault() throws Exception {
        assertThat(instanceWithExternalDtd()).isValidAgainst(schemaRequiringExternalContent());
    }

    @Test
    public void testIsNotValidAgainst_withExternalDtdAccessDisabled_shouldNotAccessExternalDtd() throws Exception {
        assertThat(instanceWithExternalDtd())
            .withExternalDtdAccessDisabled()
            .isNotValidAgainst(schemaRequiringExternalContent());
    }

    @Test
    public void testIsNotValidAgainst_withSchemaAndExternalDtdAccessDisabled_shouldNotAccessExternalEntity()
        throws Exception {
        Schema schema = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI)
            .newSchema(schemaRequiringExternalContent());

        assertThat(instanceWithExternalEntity())
            .withExternalDtdAccessDisabled()
            .isNotValidAgainst(schema);
    }

    @Test
    public void testIsInvalid_withExternalDtdAccessDisabled_shouldNotAccessExternalEntity() throws Exception {
        String instance = instanceWithExternalEntity()
            .replace("<root>", "<root xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance'"
                     + " xsi:noNamespaceSchemaLocation='" + schemaRequiringExternalContent().getSystemId() + "'>");

        assertThat(instance).isValid();
        assertThat(instance).withExternalDtdAccessDisabled().isInvalid();
    }

    @Test
    public void testIsValidAgainst_withExternalDtdAccessDisabled_shouldPass() {
        StreamSource xml = new StreamSource(new File(TestResources.TEST_RESOURCE_DIR + "BookXsdGenerated.xml"));
        StreamSource xsd = new StreamSource(new File(TestResources.BOOK_XSD));

        assertThat(xml).withExternalDtdAccessDisabled().isValidAgainst(xsd);
    }

    private String instanceWithExternalEntity() throws IOException {
        return "<!DOCTYPE root [<!ENTITY ext SYSTEM '" + write("entity.txt", "INJECTED") + "'>]>"
            + "<root>&ext;</root>";
    }

    private String instanceWithExternalDtd() throws IOException {
        return "<!DOCTYPE root SYSTEM '" + write("root.dtd", "<!ENTITY ext 'INJECTED'>") + "'>"
            + "<root>&ext;</root>";
    }

    /** Only accepts INJECTED, i.e. the content that is only present in the external entity or DTD. */
    private StreamSource schemaRequiringExternalContent() throws IOException {
        return new StreamSource(write("root.xsd",
            "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
            + "<xs:element name='root'><xs:simpleType><xs:restriction base='xs:string'>"
            + "<xs:enumeration value='INJECTED'/>"
            + "</xs:restriction></xs:simpleType></xs:element></xs:schema>"));
    }

    private String write(String name, String content) throws IOException {
        File f = tempFolder.newFile(name);
        FileWriter w = new FileWriter(f);
        try {
            w.write(content);
        } finally {
            w.close();
        }
        return f.toURI().toString();
    }
}
