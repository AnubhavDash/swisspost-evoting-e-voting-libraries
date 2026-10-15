/*
 * (c) Copyright 2026 Swiss Post Ltd.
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

@DisplayName("XMLSignatureService")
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

	private static final String SIGNED_XML_DOCUMENT_STRING = """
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
			  <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#">
			          <ds:SignedInfo>
			              <ds:CanonicalizationMethod Algorithm="http://www.w3.org/2001/10/xml-exc-c14n#"/>
			              <ds:SignatureMethod Algorithm="http://www.w3.org/2007/05/xmldsig-more#rsa-pss"/>
			              <ds:Reference URI="">
			                  <ds:Transforms>
			                      <ds:Transform Algorithm="http://www.w3.org/2000/09/xmldsig#enveloped-signature"/>
			                  </ds:Transforms>
			                  <ds:DigestMethod Algorithm="http://www.w3.org/2001/04/xmlenc#sha256"/>
			                  <ds:DigestValue>hkNmsg/623Dk53oUgYbZw4i2xvKnDNDphjcoFkhoIdw=</ds:DigestValue>
			              </ds:Reference>
			          </ds:SignedInfo>
			          <ds:SignatureValue>SBceFRLGuZZnjOYC/HhVj3zkDOsBBPUTZB2+CQXqCrY3PjV8IWtBx275G7igi8mgp5uvHF+qLf+Z&#13;
			  +Q9Ff4PuSMI3BRS9LLutLdBsdWT4gTIuBdaUHN1KnUOK5t4dFhe6Iuo+0BpiH+di49taKhZpIeTP&#13;
			  tbsQC0UYLRLSO0bgSEILa2OiIiHNLoxGY/jCC74FQaTvYCCaV5oXFjtHTXktS1QRuq4dR9cJSnOf&#13;
			  KX1fLZ8TenxDPCSbMUUY25ENRt1wAQpNXFBb7acEXyQ07xJayfb8oQ0YgQMolx3Sq6CktM3FjpOn&#13;
			  6zai54XcOPWgfLtbXvZOn8E+uGX2Bu1KhpZGNdOdnANnytBSubhdFJZZNDC5TwkHi46tkIAzYpLN&#13;
			  pg2h0PCtuAzemFPBddbv3CgHuW56c6DGRHeOC3u/6KzS7hPpgba4Om9EZIdrVN+fGAeSDTSAVWCZ&#13;
			  XFf1TJ09MpusVgXp4csYASWcNS+uS8KsMLqM1frr2GXY6U+Xe8JsVlrx</ds:SignatureValue>
			      </ds:Signature>
			</test>
			""";

	private static XMLSignatureService xmlSignatureService;
	private static KeyPair keyPair;
	private static X509Certificate signingCertificate;

	@BeforeAll
	static void setUp() throws NoSuchAlgorithmException {
		xmlSignatureService = new XMLSignatureService();
		keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();

		final BigInteger serialNumber = new BigInteger("8AB54947B2F141B5DC03843717E1FFC71A6FEF72", 16);
		signingCertificate = mock(X509Certificate.class);
		when(signingCertificate.getSubjectX500Principal()).thenReturn(new X500Principal("CN=canton,O=Swiss Post"));
		when(signingCertificate.getIssuerX500Principal()).thenReturn(new X500Principal("CN=root,O=Swiss Post"));
		when(signingCertificate.getSerialNumber()).thenReturn(serialNumber);
	}

	@Test
	@DisplayName("signing with null arguments throws")
	void genXMLSignatureWithNullInputsThrows() throws IOException {
		final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		final PrivateKey privateKey = keyPair.getPrivate();

		assertThrowsExactly(NullPointerException.class, () -> xmlSignatureService.genXMLSignature(null, byteArrayOutputStream, privateKey, signingCertificate, null));

		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8))) {
			assertThrowsExactly(NullPointerException.class,
					() -> xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, null, privateKey, signingCertificate));
		}

		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8))) {
			assertThrowsExactly(NullPointerException.class,
					() -> xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, byteArrayOutputStream, null, signingCertificate));
		}
	}

	@Test
	@DisplayName("verifying with null arguments throws")
	void verifyXMLSignatureWithNullInputsThrows() {
		final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(new byte[] {});
		final PublicKey publicKey = keyPair.getPublic();

		assertThrowsExactly(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(byteArrayInputStream, null));
		assertThrowsExactly(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(null, publicKey));
	}

	@Test
	@DisplayName("signing then verifying a valid document succeeds")
	void signThenVerifyXMLSignatureWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate);
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	@DisplayName("signing then verifying in an existing parent node succeeds")
	void signThenVerifyXMLSignatureInParentNodeWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "extra");
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	@DisplayName("signing then verifying in a parent node to be created succeeds")
	void signThenVerifyXMLSignatureInParentNodeToBeCreatedWithValidInputDoesNotThrow() throws IOException {
		try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "field3", "item2", "extra");
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	@DisplayName("re-signing deletes the previous signature")
	void resignDeletesOldSignature() throws IOException {
		try (final ByteArrayInputStream signedXmlDocumentStream = new ByteArrayInputStream(SIGNED_XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream resignedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(signedXmlDocumentStream, resignedDocumentOutput, keyPair.getPrivate(), signingCertificate);
			try (final ByteArrayInputStream resignedDocumentInput = new ByteArrayInputStream(resignedDocumentOutput.toByteArray())) {
				final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(resignedDocumentInput, keyPair.getPublic()));
				assertTrue(result);
			}
		}
	}

	@Test
	@DisplayName("signing throws when the signature parent path is ambiguous")
	void genXMLSignatureWithDuplicateParentElementThrows() throws IOException {
		final String documentWithDuplicateParent = """
				<?xml version="1.0" encoding="UTF-8" standalone="no"?>
				<test>
				  <parent><child/></parent>
				  <parent><child/></parent>
				</test>
				""";
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(documentWithDuplicateParent.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "parent"));
			assertEquals(
					"Expected at most one matching child element at the expected location [childName: parent, namespaceURI: null, matchCount: 2].",
					exception.getMessage());
		}
	}

	@Test
	@DisplayName("re-signing throws when several signatures exist at the expected location")
	void genXMLSignatureWithDuplicateSignatureAtLocationThrows() throws IOException {
		final String documentWithDuplicateSignatures = """
				<?xml version="1.0" encoding="UTF-8" standalone="no"?>
				<test>
				  <field1>value</field1>
				  <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"/>
				  <ds:Signature xmlns:ds="http://www.w3.org/2000/09/xmldsig#"/>
				</test>
				""";
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(documentWithDuplicateSignatures.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			final IllegalArgumentException exception = assertThrowsExactly(IllegalArgumentException.class,
					() -> xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate));
			assertEquals(
					"Expected at most one XML signature element at the expected location [namespaceURI: %s, localName: Signature, matchCount: 2].".formatted(
							XMLSignature.XMLNS),
					exception.getMessage());
		}
	}

	@Test
	@DisplayName("signing ignores a same-local-name decoy element outside the expected path")
	void genXMLSignatureIgnoresDecoyElementOutsideExpectedPath() throws Exception {
		final String documentWithDecoy = """
				<?xml version="1.0" encoding="UTF-8" standalone="no"?>
				<root xmlns="urn:test">
				  <decoy><payload/></decoy>
				  <container><payload/></container>
				</root>
				""";
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(documentWithDecoy.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "container", "payload");

			final byte[] signedDocument = signedDocumentOutput.toByteArray();
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertTrue(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}

			final Document parsedDocument = parseNamespaceAwareDocument(signedDocument);
			final NodeList signatures = parsedDocument.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature");
			assertEquals(1, signatures.getLength());
			final Node signatureParent = signatures.item(0).getParentNode();
			assertEquals("payload", signatureParent.getLocalName());
			assertEquals("container", signatureParent.getParentNode().getLocalName());
		}
	}

	@Test
	@DisplayName("re-signing keeps a wrong-namespace element with a matching local name")
	void genXMLSignatureIgnoresWrongNamespaceSignatureWhenReSigning() throws Exception {
		final String documentWithWrongNamespaceSignature = """
				<?xml version="1.0" encoding="UTF-8" standalone="no"?>
				<test>
				  <field1>value</field1>
				  <Signature xmlns="urn:not-a-signature"/>
				</test>
				""";
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(
				documentWithWrongNamespaceSignature.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate);

			final byte[] signedDocument = signedDocumentOutput.toByteArray();
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertTrue(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}

			final Document parsedDocument = parseNamespaceAwareDocument(signedDocument);
			assertEquals(1, parsedDocument.getElementsByTagNameNS("urn:not-a-signature", "Signature").getLength());
			assertEquals(1, parsedDocument.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature").getLength());
		}
	}

	@Test
	@DisplayName("signing with a certificate adds a KeyInfo with the Common Name and serial number")
	void genXMLSignatureWithCertificateAddsKeyInfoWithCommonNameAndSerialNumber() throws Exception {
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
				final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
			xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate);

			final byte[] signedDocument = signedDocumentOutput.toByteArray();
			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertTrue(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}

			final Document parsedDocument = parseNamespaceAwareDocument(signedDocument);
			final NodeList subjectNames = parsedDocument.getElementsByTagNameNS(XMLSignature.XMLNS, "X509SubjectName");
			assertEquals(1, subjectNames.getLength());
			assertEquals("CN=canton", subjectNames.item(0).getTextContent());
			final NodeList serialNumbers = parsedDocument.getElementsByTagNameNS(XMLSignature.XMLNS, "X509SerialNumber");
			assertEquals(1, serialNumbers.getLength());
			assertEquals(signingCertificate.getSerialNumber().toString(), serialNumbers.item(0).getTextContent());
		}
	}

	private static Document parseNamespaceAwareDocument(final byte[] xmlDocument)
			throws ParserConfigurationException, SAXException, IOException {
		final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		documentBuilderFactory.setNamespaceAware(true);
		try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(xmlDocument)) {
			return documentBuilderFactory.newDocumentBuilder().parse(documentStream);
		}
	}

}
