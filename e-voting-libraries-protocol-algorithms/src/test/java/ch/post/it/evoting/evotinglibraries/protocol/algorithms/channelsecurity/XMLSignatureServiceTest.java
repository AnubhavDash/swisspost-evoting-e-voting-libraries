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
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.RSAPSSParameterSpec;
import javax.xml.crypto.dsig.spec.SignatureMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.crypto.dsig.spec.XPathFilterParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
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

	private static final SignatureParameters EXPECTED_SIGNATURE_PARAMETERS = new SignatureParameters(CanonicalizationMethod.EXCLUSIVE,
			SignatureMethod.RSA_PSS, null, "", DigestMethod.SHA256, List.of(Transform.ENVELOPED), 1);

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

	@Nested
	@DisplayName("genXMLSignature with")
	class GenXMLSignatureTest {

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() throws IOException {
			final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			final PrivateKey privateKey = keyPair.getPrivate();

			assertThrowsExactly(NullPointerException.class,
					() -> xmlSignatureService.genXMLSignature(null, byteArrayOutputStream, privateKey, signingCertificate, null));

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
		@DisplayName("valid parameters produce a verifiable signature")
		void validParams() throws IOException {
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
		@DisplayName("existing parent node produces a verifiable signature")
		void existingParentNode() throws IOException {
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
		@DisplayName("parent node to be created produces a verifiable signature")
		void parentNodeToBeCreated() throws IOException {
			try (final ByteArrayInputStream unsignedXmlDocumentStream = new ByteArrayInputStream(XML_DOCUMENT_STRING.getBytes(StandardCharsets.UTF_8));
					final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
				xmlSignatureService.genXMLSignature(unsignedXmlDocumentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "field3",
						"item2", "extra");
				try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocumentOutput.toByteArray())) {
					final Boolean result = assertDoesNotThrow(() -> xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
					assertTrue(result);
				}
			}
		}

		@Test
		@DisplayName("already signed document replaces the previous signature")
		void alreadySignedDocument() throws IOException {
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
		@DisplayName("ambiguous signature parent path throws IllegalArgumentException")
		void ambiguousParentPathThrows() throws IOException {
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
						() -> xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate,
								"parent"));
				assertEquals(
						"Expected at most one matching child element at the expected location [childName: parent, namespaceURI: null, matchCount: 2].",
						exception.getMessage());
			}
		}

		@Test
		@DisplayName("several signatures at the expected location throw IllegalArgumentException")
		void duplicateSignaturesThrows() throws IOException {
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
		@DisplayName("same-local-name decoy element outside the expected path is ignored")
		void decoyElementOutsideExpectedPath() throws Exception {
			final String documentWithDecoy = """
					<?xml version="1.0" encoding="UTF-8" standalone="no"?>
					<root xmlns="urn:test">
					  <decoy><payload/></decoy>
					  <container><payload/></container>
					</root>
					""";
			try (final ByteArrayInputStream documentStream = new ByteArrayInputStream(documentWithDecoy.getBytes(StandardCharsets.UTF_8));
					final ByteArrayOutputStream signedDocumentOutput = new ByteArrayOutputStream()) {
				xmlSignatureService.genXMLSignature(documentStream, signedDocumentOutput, keyPair.getPrivate(), signingCertificate, "container",
						"payload");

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
		@DisplayName("wrong-namespace element with a matching local name is kept when re-signing")
		void wrongNamespaceSignatureKept() throws Exception {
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
		@DisplayName("signing certificate adds a KeyInfo with the Common Name and serial number")
		void signingCertificateAddsKeyInfo() throws Exception {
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
	}

	@Nested
	@DisplayName("verifyXMLSignature with")
	class VerifyXMLSignatureTest {

		static Stream<Arguments> unexpectedSignatureParameters() {
			final SignatureParameters expected = EXPECTED_SIGNATURE_PARAMETERS;
			return Stream.of(
					Arguments.of("inclusive canonicalization method", expected.copyWithCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE)),
					Arguments.of("RSA-SHA256 signature method", expected.copyWithSignatureMethod(SignatureMethod.RSA_SHA256)),
					Arguments.of("RSA-PSS with SHA-512 parameters", expected.copyWithSignatureMethodParameters(
							new RSAPSSParameterSpec(new PSSParameterSpec("SHA-512", "MGF1", MGF1ParameterSpec.SHA512, 64,
									PSSParameterSpec.TRAILER_FIELD_BC)))),
					Arguments.of("RSA-PSS with a different salt length", expected.copyWithSignatureMethodParameters(
							new RSAPSSParameterSpec(new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 20,
									PSSParameterSpec.TRAILER_FIELD_BC)))),
					Arguments.of("SHA-512 digest method", expected.copyWithDigestMethod(DigestMethod.SHA512)),
					Arguments.of("reference to a document subset", expected.copyWithReferenceUri("#signed")),
					Arguments.of("two references", expected.copyWithNumberOfReferences(2)),
					Arguments.of("enveloped transform followed by an additional transform",
							expected.copyWithTransforms(List.of(Transform.ENVELOPED, CanonicalizationMethod.EXCLUSIVE))),
					Arguments.of("XPath transform excluding content instead of the enveloped transform",
							expected.copyWithTransforms(List.of(Transform.XPATH)))
			);
		}

		@Test
		@DisplayName("null parameters throw NullPointerException")
		void nullParams() {
			final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(new byte[] {});
			final PublicKey publicKey = keyPair.getPublic();

			assertThrowsExactly(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(byteArrayInputStream, null));
			assertThrowsExactly(NullPointerException.class, () -> xmlSignatureService.verifyXMLSignature(null, publicKey));
		}

		@Test
		@DisplayName("expected signature parameters returns true")
		void expectedParameters() throws Exception {
			final byte[] signedDocument = signWithParameters(EXPECTED_SIGNATURE_PARAMETERS);

			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertTrue(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}
		}

		@Test
		@DisplayName("explicit default RSA-PSS parameters returns true")
		void explicitDefaultRsaPssParameters() throws Exception {
			final RSAPSSParameterSpec defaultRsaPssParameters = new RSAPSSParameterSpec(
					new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, PSSParameterSpec.TRAILER_FIELD_BC));
			final byte[] signedDocument = signWithParameters(EXPECTED_SIGNATURE_PARAMETERS.copyWithSignatureMethodParameters(defaultRsaPssParameters));

			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertTrue(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}
		}

		@ParameterizedTest(name = "{0} returns false")
		@MethodSource("unexpectedSignatureParameters")
		@DisplayName("unexpected signature parameters returns false")
		void unexpectedParameters(final String description, final SignatureParameters signatureParameters) throws Exception {
			final byte[] signedDocument = signWithParameters(signatureParameters);

			try (final ByteArrayInputStream signedDocumentInput = new ByteArrayInputStream(signedDocument)) {
				assertFalse(xmlSignatureService.verifyXMLSignature(signedDocumentInput, keyPair.getPublic()));
			}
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

	// Signs directly with the JSR-105 API to produce signature parameters that GenXMLSignatureAlgorithm never generates.
	private static byte[] signWithParameters(final SignatureParameters parameters) throws Exception {
		final String document = """
				<?xml version="1.0" encoding="UTF-8" standalone="no"?>
				<test><field1 Id="signed">value</field1><field2>10000</field2></test>
				""";
		final Document D = parseNamespaceAwareDocument(document.getBytes(StandardCharsets.UTF_8));
		final Element signedElement = (Element) D.getElementsByTagName("field1").item(0);
		signedElement.setIdAttributeNS(null, "Id", true);

		final XMLSignatureFactory factory = XMLSignatureFactory.getInstance("DOM");
		final List<Transform> transforms = new ArrayList<>();
		for (final String transform : parameters.transforms()) {
			final TransformParameterSpec transformParameters = Transform.XPATH.equals(transform)
					? new XPathFilterParameterSpec("not(ancestor-or-self::field1) and not(ancestor-or-self::ds:Signature)",
					Map.of("ds", XMLSignature.XMLNS))
					: null;
			transforms.add(factory.newTransform(transform, transformParameters));
		}
		final List<Reference> references = new ArrayList<>();
		for (int i = 0; i < parameters.numberOfReferences(); i++) {
			references.add(factory.newReference(parameters.referenceUri(), factory.newDigestMethod(parameters.digestMethod(), null), transforms,
					null, null));
		}
		final SignedInfo signedInfo = factory.newSignedInfo(
				factory.newCanonicalizationMethod(parameters.canonicalizationMethod(), (C14NMethodParameterSpec) null),
				factory.newSignatureMethod(parameters.signatureMethod(), parameters.signatureMethodParameters()),
				references);

		final DOMSignContext signContext = new DOMSignContext(keyPair.getPrivate(), D.getDocumentElement());
		signContext.setDefaultNamespacePrefix("ds");
		factory.newXMLSignature(signedInfo, null).sign(signContext);

		final ByteArrayOutputStream output = new ByteArrayOutputStream();
		TransformerFactory.newInstance().newTransformer().transform(new DOMSource(D), new StreamResult(output));
		return output.toByteArray();
	}

	record SignatureParameters(String canonicalizationMethod, String signatureMethod, SignatureMethodParameterSpec signatureMethodParameters,
							   String referenceUri, String digestMethod, List<String> transforms, int numberOfReferences) {

		SignatureParameters copyWithCanonicalizationMethod(final String value) {
			return new SignatureParameters(value, signatureMethod, signatureMethodParameters, referenceUri, digestMethod, transforms,
					numberOfReferences);
		}

		SignatureParameters copyWithSignatureMethod(final String value) {
			return new SignatureParameters(canonicalizationMethod, value, signatureMethodParameters, referenceUri, digestMethod, transforms,
					numberOfReferences);
		}

		SignatureParameters copyWithSignatureMethodParameters(final SignatureMethodParameterSpec value) {
			return new SignatureParameters(canonicalizationMethod, signatureMethod, value, referenceUri, digestMethod, transforms,
					numberOfReferences);
		}

		SignatureParameters copyWithReferenceUri(final String value) {
			return new SignatureParameters(canonicalizationMethod, signatureMethod, signatureMethodParameters, value, digestMethod, transforms,
					numberOfReferences);
		}

		SignatureParameters copyWithDigestMethod(final String value) {
			return new SignatureParameters(canonicalizationMethod, signatureMethod, signatureMethodParameters, referenceUri, value, transforms,
					numberOfReferences);
		}

		SignatureParameters copyWithTransforms(final List<String> value) {
			return new SignatureParameters(canonicalizationMethod, signatureMethod, signatureMethodParameters, referenceUri, digestMethod, value,
					numberOfReferences);
		}

		SignatureParameters copyWithNumberOfReferences(final int value) {
			return new SignatureParameters(canonicalizationMethod, signatureMethod, signatureMethodParameters, referenceUri, digestMethod,
					transforms, value);
		}
	}
}
