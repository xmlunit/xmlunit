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

import org.w3c.dom.Node;
import org.xmlunit.builder.Input;
import org.xmlunit.util.Convert;
import org.xmlunit.util.Nodes;

import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.transform.Source;

class NodeUtils {

    private NodeUtils() {
    }

    static String attributeValue(Node node, String attributeName) {
        return attributeValue(node, attributeName, false);
    }

    // matches on the local name alone, so the name matches an attribute
    // in any namespace as well as a namespace declaration carrying that
    // local name
    static String attributeValueByLocalName(Node node, String attributeLocalName) {
        return attributeValue(node, attributeLocalName, true);
    }

    private static String attributeValue(Node node, String name, boolean localNameOnly) {

        Map<QName, String> attributes = Nodes.getAttributes(node);

        for (Map.Entry<QName, String> entry : attributes.entrySet()) {
            final QName qName = entry.getKey();
            final boolean matches = localNameOnly
                    ? qName.getLocalPart().equals(name)
                    : matchQName(qName, name);
            if (matches) {
                return entry.getValue();
            }
        }

        return null;
    }

    static Node parseSource(Object xmlSource, XmlAssertConfig config) {
        Source s = Input.from(xmlSource).build();
        return config.dbf != null ? Convert.toNode(s, config.dbf) : Convert.toNode(s);
    }

    // an attribute is matched by the qualified name it carries inside
    // the document or by its {NS-URI}LOCAL-NAME form, so a name
    // without a prefix only matches an attribute without a prefix
    private static boolean matchQName(QName qName, String name) {

        final String prefix = qName.getPrefix();
        final String qualifiedName = XMLConstants.DEFAULT_NS_PREFIX.equals(prefix)
                ? qName.getLocalPart()
                : prefix + ":" + qName.getLocalPart();

        return qualifiedName.equals(name)
                || qName.toString().equals(name);
    }
}
