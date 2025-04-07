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
package ch.post.it.evoting.evotinglibraries.xml;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

public class XmlFileRepository<T> {

	private static final Logger LOGGER = LoggerFactory.getLogger(XmlFileRepository.class);

	private static final String XML_EXTENSION = ".xml";
	private static final String XSD_EXTENSION = ".xsd";
	private static final String WRONG_SCHEMA_MESSAGE = "The provided schema file path does not target an XSD file. [schemaResourceName: %s]";

	/**
	 * Reads the provided source file, validates it against the provided schema file and returns the object of type {@code clazz} representing the
	 * source file.
	 *
	 * @param sourceFilePath     the path to the source file.
	 * @param schemaResourceName the path to the schema file.
	 * @param clazz              the class of the object to be returned.
	 * @return the object of type {@code clazz} representing the source file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the source file has not the XML extension or does not exist.</li>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                  </ul>
	 */
	public T read(final Path sourceFilePath, final String schemaResourceName, final Class<T> clazz) {
		checkNotNull(sourceFilePath);
		checkNotNull(schemaResourceName);
		checkNotNull(clazz);

		checkArgument(sourceFilePath.toString().toLowerCase(Locale.ENGLISH).endsWith(XML_EXTENSION),
				"The provided source file path does not target an XML file. [sourceFilePath: %s]", sourceFilePath);
		checkArgument(Files.exists(sourceFilePath), "The provided source file does not exist. [sourceFilePath: %s]", sourceFilePath);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION), WRONG_SCHEMA_MESSAGE, schemaResourceName);

		return readFromPath(sourceFilePath, schemaResourceName, clazz);
	}

	/**
	 * Reads the provided source file without schema validation and returns the object of type {@code clazz} representing the
	 * source file.
	 *
	 * @param sourceFilePath     the path to the source file.
	 * @param clazz              the class of the object to be returned.
	 * @return the object of type {@code clazz} representing the source file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if the source file has not the XML extension or does not exist.
	 */
	public T readWithoutSchemaValidation(final Path sourceFilePath, final Class<T> clazz) {
		checkNotNull(sourceFilePath);
		checkNotNull(clazz);

		checkArgument(sourceFilePath.toString().toLowerCase(Locale.ENGLISH).endsWith(XML_EXTENSION),
				"The provided source file path does not target an XML file. [sourceFilePath: %s]", sourceFilePath);
		checkArgument(Files.exists(sourceFilePath), "The provided source file does not exist. [sourceFilePath: %s]", sourceFilePath);

		LOGGER.warn("Reading file without schema validation. [sourceFilePath: {}]", sourceFilePath);

		return readFromPath(sourceFilePath, null, clazz);
	}

	/**
	 * Reads the provided input stream, validates it against the provided schema file and returns the object of type {@code clazz} representing the
	 * source file.
	 *
	 * @param inputStream        the input stream to the file to be read.
	 * @param schemaResourceName the path to the schema file.
	 * @param clazz              the class of the object to be returned.
	 * @return the object of type {@code clazz} representing the source file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the source file has not the XML extension or does not exist.</li>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                  </ul>
	 */
	public T read(final InputStream inputStream, final String schemaResourceName, final Class<T> clazz) {
		checkNotNull(inputStream);
		checkNotNull(schemaResourceName);
		checkNotNull(clazz);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION), WRONG_SCHEMA_MESSAGE, schemaResourceName);

		return readFromInputStream(inputStream, schemaResourceName, clazz);
	}

	private T readFromPath(final Path sourceFilePath, final String schemaResourceName, final Class<T> clazz) {
		try (final InputStream inputStream = Files.newInputStream(sourceFilePath)) {
			return readFromInputStream(inputStream, schemaResourceName, clazz);
		} catch (final IOException e) {
			throw new UncheckedIOException(String.format("Could not read file. [sourceFilePath: %s]", sourceFilePath), e);
		}
	}

	private T readFromInputStream(final InputStream inputStream, final String schemaResourceName, final Class<T> clazz) {
		final JAXBContext jaxbContext = newJaxbContext(clazz);
		final Unmarshaller jaxbUnmarshaller = createUnmarshaller(jaxbContext);

		if (schemaResourceName != null) {
			final Schema schema = loadSchema(schemaResourceName);
			jaxbUnmarshaller.setSchema(schema);
		}

		try {
			final SAXParserFactory spf = SAXParserFactory.newInstance();
			spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			spf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			spf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			spf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			spf.setNamespaceAware(true);
			final Source xmlSource = new SAXSource(spf.newSAXParser().getXMLReader(), new InputSource(inputStream));

			return clazz.cast(jaxbUnmarshaller.unmarshal(xmlSource));
		} catch (final JAXBException | ParserConfigurationException | SAXException e) {
			throw new IllegalStateException("Failed to read xml file from InputStream.", e);
		}
	}

	/**
	 * Writes the provided object in the provided destination path while validating it against the provided schema file.
	 *
	 * @param object              the object to be written.
	 * @param schemaResourceName  the path to the schema file.
	 * @param destinationFilePath the path to the destination file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                      <li>the destination file has not the XML extension.</li>
	 *                                  </ul>
	 */
	public Path write(final T object, final String schemaResourceName, final Path destinationFilePath) {
		checkNotNull(object);
		checkNotNull(schemaResourceName);
		checkNotNull(destinationFilePath);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION), WRONG_SCHEMA_MESSAGE, schemaResourceName);

		checkArgument(destinationFilePath.toString().toLowerCase(Locale.ENGLISH).endsWith(XML_EXTENSION),
				"The provided destination file path does not target an XML file. [destinationFilePath: %s]", destinationFilePath);

		final JAXBContext jaxbContext = newJaxbContext(object.getClass());
		final Schema schema = loadSchema(schemaResourceName);
		final Marshaller jaxbMarshaller = createMarshaller(jaxbContext, schema);
		final Document document = newDocument();

		try {
			jaxbMarshaller.marshal(object, document);
		} catch (final JAXBException e) {
			throw new IllegalStateException(e);
		}

		final Transformer transformer = newTransformer();

		try (final OutputStream fileOutput = Files.newOutputStream(destinationFilePath)) {
			transformer.transform(new DOMSource(document), new StreamResult(fileOutput));
		} catch (final TransformerException e) {
			throw new IllegalStateException("Unable to create XML file.", e);
		} catch (final IOException e) {
			throw new IllegalStateException("Failed to create xml output file.", e);
		}

		return destinationFilePath;
	}

	/**
	 * Writes the provided object to an {@link OutputStream} while validating it against the provided schema file.
	 *
	 * @param object              the object to be written.
	 * @param schemaResourceName  the path to the schema file.
	 * @throws NullPointerException     if any of the inputs is null.
	 * @throws IllegalArgumentException if
	 *                                  <ul>
	 *                                      <li>the schema file has not the XSD extension or does not exist.</li>
	 *                                      <li>the destination file has not the XML extension.</li>
	 *                                  </ul>
	 */
	public void write(final OutputStream out, final T object, final String schemaResourceName) {
		checkNotNull(object);
		checkNotNull(schemaResourceName);

		checkArgument(schemaResourceName.toLowerCase(Locale.ENGLISH).endsWith(XSD_EXTENSION), WRONG_SCHEMA_MESSAGE, schemaResourceName);

		final JAXBContext jaxbContext = newJaxbContext(object.getClass());
		final Schema schema = loadSchema(schemaResourceName);
		final Marshaller jaxbMarshaller = createMarshaller(jaxbContext, schema);

		try {
			jaxbMarshaller.marshal(object, out);
		} catch (final JAXBException e) {
			throw new IllegalStateException(e);
		}
	}

	private static Unmarshaller createUnmarshaller(final JAXBContext jaxbContext) {
		final Unmarshaller jaxbUnmarshaller;
		try {
			jaxbUnmarshaller = jaxbContext.createUnmarshaller();
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create unmarshaller", e);
		}
		return jaxbUnmarshaller;
	}

	private Schema loadSchema(final String schemaResourceName) {
		try {
			final SchemaFactory schemaFactory = SchemaFactory.newDefaultInstance();
			schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,nested");

			final URL schemaUrl = this.getClass().getResource(schemaResourceName);
			return schemaFactory.newSchema(schemaUrl);
		} catch (final SAXException e) {
			throw new IllegalStateException(String.format("Could not create new schema. [schemaResourceName: %s]", schemaResourceName), e);
		}

	}

	private static Transformer newTransformer() {
		final TransformerFactory transformerFactory = TransformerFactory.newDefaultInstance();
		transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");

		final Transformer transformer;
		try {
			transformer = transformerFactory.newTransformer();
		} catch (final TransformerConfigurationException e) {
			throw new IllegalStateException("Failed to create transformer.", e);
		}
		transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		return transformer;
	}

	private static Marshaller createMarshaller(final JAXBContext jaxbContext, final Schema schema) {
		final Marshaller jaxbMarshaller;
		try {
			jaxbMarshaller = jaxbContext.createMarshaller();
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create marshaller.", e);
		}
		jaxbMarshaller.setSchema(schema);
		return jaxbMarshaller;
	}

	private static JAXBContext newJaxbContext(final Class<?> clazz) {
		final JAXBContext jaxbContext;
		try {
			jaxbContext = JAXBContext.newInstance(clazz);
		} catch (final JAXBException e) {
			throw new IllegalStateException("Failed to create JAXBContext.", e);
		}
		return jaxbContext;
	}

	private static Document newDocument() {
		final Document document;
		try {
			document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
		} catch (final ParserConfigurationException e) {
			throw new IllegalStateException("Failed to create Document.", e);
		}
		return document;
	}

}
