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

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public class XMLSignatureService {

	private static final String DEFAULT_NAMESPACE_PREFIX = "ds";
	private final GenXMLSignatureAlgorithm genXMLSignatureAlgorithm;
	private final VerifyXMLSignatureAlgorithm verifyXMLSignatureAlgorithm;
	private final TransformerFactory transformerFactory;
	private final DocumentBuilderFactory documentBuilderFactory;

	public XMLSignatureService() {
		this.genXMLSignatureAlgorithm = new GenXMLSignatureAlgorithm(DEFAULT_NAMESPACE_PREFIX);
		this.verifyXMLSignatureAlgorithm = new VerifyXMLSignatureAlgorithm(DEFAULT_NAMESPACE_PREFIX);
		this.transformerFactory = TransformerFactory.newInstance();
		this.documentBuilderFactory = DocumentBuilderFactory.newInstance();

		documentBuilderFactory.setNamespaceAware(true);
		documentBuilderFactory.setExpandEntityReferences(false);
		try {
			documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			documentBuilderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
			documentBuilderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		} catch (final ParserConfigurationException e) {
			throw new IllegalArgumentException("Cannot set features for the document builder factory", e);
		}
	}

	/**
	 * Generates a signature for a xml document.
	 * <p>
	 * The generated signature is generated as an enveloped signature and will be added to the end of the xml with the following info:
	 * <ul>
	 *     <li>Canonicalization method algorithm: <a href="http://www.w3.org/2001/10/xml-exc-c14n#">Exclusive C14N</a></li>
	 *     <li>Signature method: <a href="http://www.w3.org/2007/05/xmldsig-more#rsa-pss">RSA-PSS</a></li>
	 *     <li>Transform algorithm: <a href="http://www.w3.org/2000/09/xmldsig#enveloped-signature">enveloped signature</a></li>
	 *     <li>Digest method algorithm: <a href="http://www.w3.org/2001/04/xmlenc#sha256">sha256</a></li>
	 * </ul>
	 *
	 * @param xmlDocumentStream           the stream containing the xml document to be signed. Must be non-null.
	 * @param signedXmlDocumentStream     the stream in which to write the signed xml document. Must be non-null.
	 * @param signingKey                  the keypair to be used for signing the xml document. Must be non-null.
	 * @param signingCertificate          the certificate whose subject Common Name and serial number identify the signer, or null to omit the
	 * @param signatureParentElementNames the parent element of the signature. If null, the signature will be added to the end of the xml document.
	 *                                    Missing elements of the path are created and an existing signature under the parent element is removed
	 *                                    before the digest is computed.
	 */
	@SuppressWarnings("java:S117")
	public void genXMLSignature(final InputStream xmlDocumentStream, final OutputStream signedXmlDocumentStream, final PrivateKey signingKey,
			final X509Certificate signingCertificate, final String... signatureParentElementNames) {
		checkNotNull(xmlDocumentStream);
		checkNotNull(signedXmlDocumentStream);
		checkNotNull(signingKey);

		final Document D = readXmlDocument(xmlDocumentStream);

		final Document signedDocument = genXMLSignatureAlgorithm.genXMLSignature(D, signingKey, signingCertificate,
				signatureParentElementNames);

		writeXmlDocument(signedDocument, signedXmlDocumentStream);
	}

	/**
	 * Verifies the signature of a xml document.
	 *
	 * @param signedXmlDocumentStream the stream of the signed xml document to be verified. Must be non-null.
	 * @param publicKey               the public key to be used for the signature verification. Must be non-null.
	 * @return true if the verification is successful, false otherwise.
	 */
	public boolean verifyXMLSignature(final InputStream signedXmlDocumentStream, final PublicKey publicKey) {
		checkNotNull(signedXmlDocumentStream);
		checkNotNull(publicKey);

		final Document signedDocument = readXmlDocument(signedXmlDocumentStream);

		return verifyXMLSignatureAlgorithm.verifyXMLSignature(signedDocument, publicKey);
	}

	private Document readXmlDocument(final InputStream xmlDocumentStream) {
		final Document document;
		try {
			document = documentBuilderFactory.newDocumentBuilder().parse(xmlDocumentStream);
		} catch (final SAXException | ParserConfigurationException | IOException e) {
			throw new IllegalArgumentException("Cannot parse XML document", e);
		}
		return document;
	}

	private void writeXmlDocument(final Document document, final OutputStream outputStream) {
		try {
			final Transformer transformer = transformerFactory.newTransformer();
			transformer.transform(new DOMSource(document), new StreamResult(outputStream));
		} catch (final TransformerException e) {
			throw new IllegalStateException("Could not transform xml document", e);
		}
	}
}
