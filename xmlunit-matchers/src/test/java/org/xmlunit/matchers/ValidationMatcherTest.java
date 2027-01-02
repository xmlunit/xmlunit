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
package org.xmlunit.matchers;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.rules.TemporaryFolder;
import org.xmlunit.TestResources;
import org.xmlunit.validation.Languages;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.hamcrest.CoreMatchers.both;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.Matchers.isEmptyString;
import static org.junit.Assert.assertThat;
import static org.junit.Assume.assumeTrue;
import static org.xmlunit.TestResources.TEST_RESOURCE_DIR;
import static org.xmlunit.matchers.ValidationMatcher.valid;

/**
 * Tests for ValidationMatcher.
 */
public class ValidationMatcherTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void shouldSuccessfullyValidateInstance() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   is(valid(new StreamSource(new File(TestResources.BOOK_XSD)))));

    }

    @Test
    public void shouldSuccessfullyValidateInstanceWhenSchemaIsCreatedExternally()
        throws Exception {
        SchemaFactory f = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI);
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   is(valid(f.newSchema(new StreamSource(new File(TestResources.BOOK_XSD))))));

    }

    @Test
    public void shouldFailOnBrokenInstance() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "invalidBook.xml")),
                   is(not(valid(new StreamSource(new File(TestResources.BOOK_XSD))))));
    }

    @Test
    public void shouldFailOnBrokenInstanceWhenSchemaIsCreatedExternally()
        throws Exception {
        SchemaFactory f = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI);
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "invalidBook.xml")),
                   is(not(valid(f.newSchema(new StreamSource(new File(TestResources.BOOK_XSD)))))));
    }

    @Test(expected = AssertionError.class)
    public void shouldThrowOnBrokenInstance() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "invalidBook.xml")),
                   is(valid(new StreamSource(new File(TestResources.BOOK_XSD)))));
    }

    @Test
    public void shouldSuccessfullyValidateInstanceWithoutExplicitSchemaSource() {
        try {
            Class.forName("java.nio.file.FileSystem");
        } catch (Throwable t) {
            assumeTrue("Skipping on Java6 as it doesn't like xmlunit.org's certificate",
                       false);
        }
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   is(new ValidationMatcher()));

    }

    @Test(expected = AssertionError.class)
    public void shouldThrowOnBrokenInstanceWithoutExplicitSchemaSource() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "invalidBook.xml")),
                   is(new ValidationMatcher()));

    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowWhenSchemaSourcesContainsNull() {
        valid(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowWhenSchemaSourcesIsNull() {
        new ValidationMatcher((Object[]) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowWhenSchemaIsNull() {
        new ValidationMatcher((Schema) null);
    }

    /**
     * Really only tests there is no NPE.
     * @see "https://github.com/xmlunit/xmlunit/issues/81"
     */
    @Test(expected = AssertionError.class)
    public void canBeCombinedWithFailingMatcher() {
        assertThat("not empty", both(isEmptyString())
                   .and(valid(new StreamSource(new File(TestResources.BOOK_XSD)))));
    }

    @Test
    public void canBeCombinedWithPassinggMatcher() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   both(not(nullValue()))
                   .and(valid(new StreamSource(new File(TestResources.BOOK_XSD)))));

    }

    @Test
    public void createsAUsefulMessageWhenFailingCombinedWithNot() throws Exception {
        thrown.expect(AssertionError.class);
        thrown.expectMessage("not  that");
        thrown.expectMessage("validates");
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   not(valid(new StreamSource(new File(TestResources.BOOK_XSD)))));

    }

    @Test
    public void accessesExternalEntityByDefault() throws Exception {
        assertThat(instanceWithExternalEntity(), is(valid(schemaRequiringExternalContent())));
    }

    @Test
    public void canDisableAccessToExternalEntity() throws Exception {
        assertThat(instanceWithExternalEntity(),
                   is(not(valid(schemaRequiringExternalContent()).withExternalDtdAccessDisabled())));
    }

    @Test
    public void accessesExternalDtdByDefault() throws Exception {
        assertThat(instanceWithExternalDtd(), is(valid(schemaRequiringExternalContent())));
    }

    @Test
    public void canDisableAccessToExternalDtd() throws Exception {
        assertThat(instanceWithExternalDtd(),
                   is(not(valid(schemaRequiringExternalContent()).withExternalDtdAccessDisabled())));
    }

    @Test
    public void canDisableExternalDtdAccessWhenSchemaIsCreatedExternally() throws Exception {
        Schema schema = SchemaFactory.newInstance(Languages.W3C_XML_SCHEMA_NS_URI)
            .newSchema(schemaRequiringExternalContent());
        assertThat(instanceWithExternalEntity(),
                   is(not(valid(schema).withExternalDtdAccessDisabled())));
    }

    @Test
    public void stillValidatesInstanceWhenExternalDtdAccessIsDisabled() {
        assertThat(new StreamSource(new File(TEST_RESOURCE_DIR + "BookXsdGenerated.xml")),
                   is(valid(new StreamSource(new File(TestResources.BOOK_XSD)))
                      .withExternalDtdAccessDisabled()));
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
