/*
 * (c) Copyright 2024 Swiss Post Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ch.post.it.evoting.evotinglibraries.xml.hashable;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import ch.post.it.evoting.cryptoprimitives.hashing.Hashable;
import ch.post.it.evoting.evotinglibraries.xml.xmlns.evotingconfig.Configuration;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

class HashableCantonConfigFactoryTest {

	@Test
	void fromConfiguration() throws JAXBException, ParserConfigurationException, SAXException {
		try (final InputStream inputXml = this.getClass().getClassLoader()
				.getResourceAsStream("testdata/election-events/Post_E2E_DEV/D1/data-integration-service/configuration-anonymized.xml")) {
			final JAXBContext context = JAXBContext.newInstance(Configuration.class);
			final Unmarshaller unmarshaller = context.createUnmarshaller();

			final SAXParserFactory spf = SAXParserFactory.newInstance();
			spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			spf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			spf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			spf.setNamespaceAware(true);
			final Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(inputXml));

			final Configuration configuration = (Configuration) unmarshaller.unmarshal(xmlSource);
			final Hashable hashableConfiguration = HashableCantonConfigFactory.fromConfiguration(configuration);

			assertNotNull(hashableConfiguration);
		} catch (final IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
