/*
 * (c) Copyright 2025 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.channelsecurity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class XMLSignatureServiceTest {

	private static final String XML_DOCUMENT_STRING = """
			<?xml version="1.0" encoding="UTF-8" standalone="no"?>
			<test>
			  <field1>value</field1>
			  <field2>10000</field2>
			  <field3>
			  	<item1>name</item1>
			  	<item2>
			  	  <subitem1>value</subitem1>
			  	</item2>
			  </field3>
			  <extra/>
			</test>
			""";

	private static XMLSignatureService xmlSignatureService;
	private static KeyPair keyPair;

	@BeforeAll
	static void setUp() throws NoSuchAlgorithmException {
		xmlSignatureService = new XMLSignatureService();
		keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
	}

	@Test
	void genXMLSignatureWithNullInputsThrows() throws IOException {
		final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		final PrivateKey privateKey = keyPair.getPrivate();

		assertThrows(NullPointerException.class, () -> xmlSignatureService.genXMLSignature(null, byteArrayOutputStream, privateKey));

		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8))) {
			assertThrows(NullPointerException.class,
					() -> xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, null, privateKey));
		}

		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8))) {
			assertThrows(NullPointerException.class,
					() -> xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, byteArrayOutputStream, null));
		}
	}

	@Test
	void verifyXMLSignatureWithNullInputsThrows() {
		final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(new byte[] {});
		final PublicKey publicKey = keyPair.getPublic();

		assertThrows(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(byteArrayInputStream, null));
		assertThrows(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(null, publicKey));
	}

	@Test
	void signThenVerifyXMLSignatureWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate());
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	void signThenVerifyXMLSignatureInParentNodeWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), "extra");
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	void signThenVerifyXMLSignatureInParentNodeToBeCreatedWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), "field3", "item2", "extra");
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

}
