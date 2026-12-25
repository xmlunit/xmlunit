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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.xmlunit.ConfigurationException;

/**
 * Configures DocumentBuilderFactories.
 *
 * @since XMLUnit 2.6.0
 */
public class DocumentBuilderFactoryConfigurer {

    private final Map<String, Object> attributes, safeAttributes;
    private final Map<String, Boolean> features, safeFeatures;
    private final boolean xIncludeAware, expandEntityRefs;

    private DocumentBuilderFactoryConfigurer(Map<String, Object> attributes, Map<String, Object> safeAttributes,
            Map<String, Boolean> features, Map<String, Boolean> safeFeatures, boolean xIncludeAware,
            boolean expandEntityRefs) {
        this.attributes = attributes;
        this.safeAttributes = safeAttributes;
        this.features = features;
        this.safeFeatures = safeFeatures;
        this.xIncludeAware = xIncludeAware;
        this.expandEntityRefs = expandEntityRefs;
    }

    /**
     * Applies the current configuration.
     *
     * @param factory the factory to configure
     * @return the configured factory
     * @throws ConfigurationException if any of the attributes or
     * features set is not supported.
     */
    public DocumentBuilderFactory configure(DocumentBuilderFactory factory) {
        for (Map.Entry<String, Object> attr : attributes.entrySet()) {
            try {
                factory.setAttribute(attr.getKey(), attr.getValue());
            } catch (IllegalArgumentException ex) {
                throw new ConfigurationException("Error setting attribute " + attr.getKey(), ex);
            }
        }
        for (Map.Entry<String, Object> attr : safeAttributes.entrySet()) {
            try {
                factory.setAttribute(attr.getKey(), attr.getValue());
            } catch (IllegalArgumentException ex) {
                // swallow
            }
        }
        for (Map.Entry<String, Boolean> feat : features.entrySet()) {
            try {
                factory.setFeature(feat.getKey(), feat.getValue());
            } catch (ParserConfigurationException ex) {
                throw new ConfigurationException("Error setting feature " + feat.getKey(), ex);
            }
        }
        for (Map.Entry<String, Boolean> feat : safeFeatures.entrySet()) {
            try {
                factory.setFeature(feat.getKey(), feat.getValue());
            } catch (ParserConfigurationException ex) {
                // swallow
            }
        }
        factory.setXIncludeAware(xIncludeAware);
        factory.setExpandEntityReferences(expandEntityRefs);
        return factory;
    }

    /**
     * Creates a builder for DocumentBuilderFactoryConfigurers.
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The default instance.
     *
     * <p>Tries to set the features <code>http://xerces.apache.org/xerces2-j/features.html#disallow-doctype-decl"</code>
     * and <code>http://apache.org/xml/features/disallow-doctype-decl</code>. Will silently fail to disable DTD parsing
     * if the {@code DocumentBuilderFactory} doesn't support either.</p>
     *
     * <p>Tries to set the features
     * <code>http://xerces.apache.org/xerces-j/features.html#external-general-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-general-entities</code>
     * <code>http://xml.org/sax/features/external-general-entities</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-dtd-grammar</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-external-dtd</code>,
     * <code>http://xerces.apache.org/xerces-j/features.html#external-parameter-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities</code>, and
     * <code>http://xml.org/sax/features/external-parameter-entities</code> . Will silently fail to disable DTD loading
     * if the {@code DocumentBuilderFactory} doesn't support either.</p>
     *
     */
    public static final DocumentBuilderFactoryConfigurer Default = builder()
        .withDTDParsingDisabled()
        .withDTDLoadingDisabled()
        .withXIncludeAware(false)
        .withExpandEntityReferences(false)
        .build();

    /**
     * A relaxed instance that allows DTD parsing but prohibits loading of external entities.
     *
     * <p>Tries to set the features
     * <code>http://xerces.apache.org/xerces-j/features.html#external-general-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-general-entities</code>
     * <code>http://xml.org/sax/features/external-general-entities</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-dtd-grammar</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-external-dtd</code>,
     * <code>http://xerces.apache.org/xerces-j/features.html#external-parameter-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities</code>, and
     * <code>http://xml.org/sax/features/external-parameter-entities</code> . Will silently fail to disable DTD loading
     * if the {@code DocumentBuilderFactory} doesn't support either.</p>
     *
     * @since XMLUnit 2.12.0
     */
    public static final DocumentBuilderFactoryConfigurer DefaultWithDTDParsing = builder()
        .withDTDLoadingDisabled()
        .withXIncludeAware(false)
        .withExpandEntityReferences(false)
        .build();

    /**
     * Like {@link #DefaultWithDTDParsing} but expands entity references.
     *
     * <p>{@link #DefaultWithDTDParsing} leaves an unexpanded {@code EntityReference} node in the DOM and the
     * replacement text is not part of the comparison at all - two documents whose entity declarations expand to
     * different text are seen as identical. Use this instance when the replacement text is content that should be
     * compared.</p>
     *
     * <p>Tries to set the features
     * <code>http://xerces.apache.org/xerces-j/features.html#external-general-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-general-entities</code>
     * <code>http://xml.org/sax/features/external-general-entities</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-dtd-grammar</code>,
     * <code>http://apache.org/xml/features/nonvalidating/load-external-dtd</code>,
     * <code>http://xerces.apache.org/xerces-j/features.html#external-parameter-entities</code>,
     * <code>http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities</code>, and
     * <code>http://xml.org/sax/features/external-parameter-entities</code> . Will silently fail to disable DTD loading
     * if the {@code DocumentBuilderFactory} doesn't support either.</p>
     *
     * <p>No external entity is loaded as DTD loading is still disabled.</p>
     *
     * @since XMLUnit 2.14.1
     */
    public static final DocumentBuilderFactoryConfigurer DefaultWithDTDParsingAndEntityExpansion = builder()
        .withDTDLoadingDisabled()
        .withXIncludeAware(false)
        .withExpandEntityReferences(true)
        .build();

    /**
     * Builder for a DocumentBuilderFactoryConfigurer.
     *
     * @since XMLUnit 2.6.0
     */
    public static class Builder {
        private final Map<String, Object> attributes = new HashMap<String, Object>();
        private final Map<String, Object> safeAttributes = new HashMap<String, Object>();
        private final Map<String, Boolean> features = new HashMap<String, Boolean>();
        private final Map<String, Boolean> safeFeatures = new HashMap<String, Boolean>();
        private boolean xIncludeAware = false;
        private boolean expandEntityRefs = false;

        /**
         * Builds a DocumentBuilderFactoryConfigurer.
         * @return the built configurer
         */
        public DocumentBuilderFactoryConfigurer build() {
            return new DocumentBuilderFactoryConfigurer(Collections.unmodifiableMap(attributes),
                Collections.unmodifiableMap(safeAttributes), Collections.unmodifiableMap(features),
                Collections.unmodifiableMap(safeFeatures), xIncludeAware, expandEntityRefs);
        }

        /**
         * Configures the factory with the given attribute, causes an
         * exception in {@link #configure} if the attribute is not
         * supported.
         * @param key key of the attribute
         * @param value value for the attribute
         * @return this
         */
        public Builder withAttribute(String key, Object value) {
            attributes.put(key, value);
            return this;
        }

        /**
         * Configures the factory with the given attribute if it is
         * supported.
         * @param key key of the attribute
         * @param value value for the attribute
         * @return this
         */
        public Builder withSafeAttribute(String key, Object value) {
            safeAttributes.put(key, value);
            return this;
        }

        /**
         * Configures the factory with the given feature, causes an
         * exception in {@link #configure} if the feature is not
         * supported.
         * @param key key of the feature
         * @param value value for the feature
         * @return this
         */
        public Builder withFeature(String key, boolean value) {
            features.put(key, value);
            return this;
        }

        /**
         * Configures the factory with the given feature if it is
         * supported.
         * @param key key of the feature
         * @param value value for the feature
         * @return this
         */
        public Builder withSafeFeature(String key, boolean value) {
            safeFeatures.put(key, value);
            return this;
        }

        private static final List<String> DTD_LOAD_DISABLERS = Arrays.asList(
            "http://xerces.apache.org/xerces-j/features.html#external-general-entities",
            "http://xerces.apache.org/xerces2-j/features.html#external-general-entities",
            "http://xml.org/sax/features/external-general-entities",
            "http://apache.org/xml/features/nonvalidating/load-dtd-grammar",
            "http://apache.org/xml/features/nonvalidating/load-external-dtd",
            "http://xerces.apache.org/xerces-j/features.html#external-parameter-entities",
            "http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities",
            "http://xml.org/sax/features/external-parameter-entities"
        );

        /**
         * Configures the factory to not load any external DTDs.
         *
         * <p>Tries to set the features
         * <code>http://xerces.apache.org/xerces-j/features.html#external-general-entities</code>,
         * <code>http://xerces.apache.org/xerces2-j/features.html#external-general-entities</code>
         * <code>http://xml.org/sax/features/external-general-entities</code>,
         * <code>http://apache.org/xml/features/nonvalidating/load-dtd-grammar</code>,
         * <code>http://apache.org/xml/features/nonvalidating/load-external-dtd</code>,
         * <code>http://xerces.apache.org/xerces-j/features.html#external-parameter-entities</code>,
         * <code>http://xerces.apache.org/xerces2-j/features.html#external-parameter-entities</code>, and
         * <code>http://xml.org/sax/features/external-parameter-entities</code> . Will silently fail to disable DTD
         * loading if the {@code DocumentBuilderFactory} doesn't support either.</p>
         *
         * @return this
         */
        public Builder withDTDLoadingDisabled() {
            for (String feature : DTD_LOAD_DISABLERS) {
                withSafeFeature(feature, false);
            }
            return this;
        }

        private static final List<String> DTD_PARSE_DISABLERS = Arrays.asList(
            "http://xerces.apache.org/xerces2-j/features.html#disallow-doctype-decl",
            "http://apache.org/xml/features/disallow-doctype-decl"
        );

        /**
         * Configures the factory to not parse any DTDs.
         *
         * <p>Tries to set the features
         * <code>http://xerces.apache.org/xerces2-j/features.html#disallow-doctype-decl</code> and
         * <code>http://apache.org/xml/features/disallow-doctype-decl</code>. Will silently fail to disable DTD parsing
         * if the {@code DocumentBuilderFactory} doesn't support either.</p>
         *
         * @return this
         */
        public Builder withDTDParsingDisabled() {
            for (String feature : DTD_PARSE_DISABLERS) {
                withSafeFeature(feature, true);
            }
            return this;
        }

        /**
         * Configure the factory's XInclude awareness.
         * @param b whether the factory should be XInclude aware
         * @return this
         */
        public Builder withXIncludeAware(boolean b) {
            xIncludeAware = b;
            return this;
        }

        /**
         * Configure whether the factory's expands entity references.
         *
         * <p>Due to <a href="https://bugs.openjdk.org/browse/JDK-8206132">a bug in Java</a> setting this to {@code
         * false} will not have the desired effect in versions of Java prior to Java 13.</p>
         *
         * @param b whether the factory should expand entity references
         * @return this
         */
        public Builder withExpandEntityReferences(boolean b) {
            expandEntityRefs = b;
            return this;
        }
    }
}
