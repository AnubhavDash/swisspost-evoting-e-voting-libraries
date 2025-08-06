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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.CollapsedStringAdapter;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

class XmlFileRepositoryTest {

	@TempDir
	static Path tempDir;
	private static String schemaPathString;
	private static TestXmlFileRepository xmlFileRepository;

	@BeforeAll
	static void setup() {
		schemaPathString = "/XmlFileRepositoryTest/test.xsd";
		xmlFileRepository = new TestXmlFileRepository();
	}

	@Test
	void cycleThroughFileRepresentationIsNotEquivalent() throws IOException {
		final Path tempFile = Files.createFile(tempDir.resolve("test1.xml"));

		final TestXmlClass dataToWrite = new TestXmlClass().withToken("test  two spaces");

		xmlFileRepository.write(dataToWrite, schemaPathString, tempFile);
		final TestXmlClass readData = xmlFileRepository.read(tempFile, schemaPathString, TestXmlClass.class);

		assertNotEquals(dataToWrite.getToken(), readData.getToken());
	}

	@Test
	void cycleThroughFileRepresentationWithNormalisationIsEquivalent() throws IOException {
		final Path tempFile = Files.createFile(tempDir.resolve("test2.xml"));

		final TestXmlClass data = new TestXmlClass().withToken("test  two spaces");
		data.setToken(XmlUtils.xsTokenNormalize(data.getToken()));

		final TestXmlFileRepository testXmlFileRepository = new TestXmlFileRepository();
		testXmlFileRepository.write(data, schemaPathString, tempFile);
		final TestXmlClass readData = testXmlFileRepository.read(tempFile, schemaPathString, TestXmlClass.class);
		assertEquals(data.getToken(), readData.getToken());
	}


	static class TestXmlFileRepository extends XmlFileRepository<TestXmlClass> {}

	@XmlRootElement(name = "test")
	@XmlAccessorType(XmlAccessType.FIELD)
	@XmlType(name = "test", propOrder = { "token" })
	static public class TestXmlClass {

		@XmlElement(required = true)
		@XmlJavaTypeAdapter(CollapsedStringAdapter.class)
		@XmlSchemaType(name = "token")
		protected String token;

		public String getToken() {
			return token;
		}

		public void setToken(final String value) {
			this.token = value;
		}

		public TestXmlClass withToken(final String value) {
			setToken(value);
			return this;
		}

	}

}
