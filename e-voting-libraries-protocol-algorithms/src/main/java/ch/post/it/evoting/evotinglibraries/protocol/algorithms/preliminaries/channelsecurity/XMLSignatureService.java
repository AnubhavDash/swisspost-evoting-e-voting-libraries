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
package ch.post.it.evoting.evotinglibraries.protocol.algorithms.preliminaries.channelsecurity;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.List;

import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class XMLSignatureService {

	private final String DEFAULT_NAMESPACE_PREFIX = "ds";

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
	 * @param signatureParentElementNames the parent element of the signature. If null, the signature will be added to the end of the xml document.
	 */
	@SuppressWarnings("java:S117")
	public void genXMLSignature(final InputStream xmlDocumentStream, final OutputStream signedXmlDocumentStream, final PrivateKey signingKey,
			final String... signatureParentElementNames) {
		checkNotNull(xmlDocumentStream);
		final OutputStream D_signed = checkNotNull(signedXmlDocumentStream);
		final PrivateKey sk = checkNotNull(signingKey);

		// Operation
		final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		documentBuilderFactory.setNamespaceAware(true);
		final Document D;
		try {
			D = documentBuilderFactory.newDocumentBuilder().parse(xmlDocumentStream);
		} catch (final SAXException | ParserConfigurationException | IOException e) {
			throw new IllegalArgumentException("Cannot parse XML document", e);
		}

		// Create a DOMSignContext and specify the RSA PrivateKey and
		// location of the resulting XMLSignature's parent element
		final Element documentElement = D.getDocumentElement();
		final DOMSignContext domSignContext = new DOMSignContext(sk, documentElement);
		domSignContext.setDefaultNamespacePrefix(DEFAULT_NAMESPACE_PREFIX);

		final Node parentNode = getParentNode(signatureParentElementNames, documentElement, D);
		domSignContext.setParent(parentNode);

		// Create a DOM XMLSignatureFactory that will be used to generate the enveloped signature
		final XMLSignatureFactory xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
		final CanonicalizationMethod canonicalizationMethod;
		final Transform transform;
		final DigestMethod digestMethod;
		final SignatureMethod signatureMethod;
		try {
			canonicalizationMethod = xmlSignatureFactory.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE, (C14NMethodParameterSpec) null);
			transform = xmlSignatureFactory.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null);
			digestMethod = xmlSignatureFactory.newDigestMethod(DigestMethod.SHA256, null);
			signatureMethod = xmlSignatureFactory.newSignatureMethod(SignatureMethod.RSA_PSS, null);
		} catch (final InvalidAlgorithmParameterException e) {
			throw new IllegalStateException("Cannot invoke the specified algorithm.", e);
		} catch (final NoSuchAlgorithmException e) {
			throw new IllegalStateException("The specified algorithm does not exist.", e);
		}

		// Create a Reference to the enveloped document (in this case we are
		// signing the whole document, so a URI of "" signifies that) and
		// also specify the SHA256 digest algorithm and the ENVELOPED Transform.
		final Reference ref = xmlSignatureFactory.newReference("", digestMethod, List.of(transform), null, null);

		// Create the SignedInfo
		final SignedInfo SI = xmlSignatureFactory.newSignedInfo(
				canonicalizationMethod,
				signatureMethod, List.of(ref));

		// Create the XMLSignature (but don't sign it yet)
		final XMLSignature signature = xmlSignatureFactory.newXMLSignature(SI, null);

		// Marshal, generate (and sign) the enveloped signature
		try {
			signature.sign(domSignContext);
		} catch (final MarshalException e) {
			throw new RuntimeException(e);
		} catch (final XMLSignatureException e) {
			throw new IllegalStateException(e);
		}

		// output the resulting document
		try {
			final TransformerFactory transformerFactory = TransformerFactory.newInstance();
			final Transformer transformer = transformerFactory.newTransformer();
			transformer.transform(new DOMSource(D), new StreamResult(D_signed));
		} catch (final TransformerException e) {
			throw new IllegalStateException("Could not transform xml document", e);
		}

	}

	private static Node getParentNode(final String[] signatureParentElementNames, final Element documentElement, final Document D) {
		Node parentNode = documentElement;
		if (signatureParentElementNames != null) {
			for (final String childNodeName : signatureParentElementNames) {
				final NodeList childNodes = parentNode.getChildNodes();
				boolean found = false;
				for (int j = 0; j < childNodes.getLength(); j++) {
					final Node childNode = childNodes.item(j);
					if (childNode.getNodeType() == Node.ELEMENT_NODE && childNode.getNodeName().equals(childNodeName)) {
						parentNode = childNode;
						found = true;
						break;
					}
				}
				if (!found) {
					final Element childElement = D.createElement(childNodeName);
					parentNode.appendChild(childElement);
					parentNode = childElement;
				}
			}
		}
		return parentNode;
	}

	/**
	 * Verifies the signature of a xml document.
	 *
	 * @param signedXmlDocumentStream the stream of the signed xml document to be verified. Must be non-null.
	 * @param publicKey               the public key to be used for the signature verification. Must be non-null.
	 * @return true if the verification is successful, false otherwise.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyXMLSignature(final InputStream signedXmlDocumentStream, final PublicKey publicKey) {
		checkNotNull(signedXmlDocumentStream);
		checkNotNull(publicKey);
		final DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
		documentBuilderFactory.setNamespaceAware(true);
		final Document D_signed;
		try {
			D_signed = documentBuilderFactory.newDocumentBuilder().parse(signedXmlDocumentStream);
		} catch (final SAXException | ParserConfigurationException | IOException e) {
			throw new IllegalArgumentException("Cannot parse signed XML document", e);
		}

		final NodeList nodeList = D_signed.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature");
		if (nodeList.getLength() == 0) {
			throw new IllegalArgumentException("Cannot find Signature element");
		}

		final DOMValidateContext domValidateContext = new DOMValidateContext(publicKey, nodeList.item(0));
		domValidateContext.setDefaultNamespacePrefix(DEFAULT_NAMESPACE_PREFIX);
		final XMLSignatureFactory xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
		final XMLSignature signature;
		try {
			signature = xmlSignatureFactory.unmarshalXMLSignature(domValidateContext);
		} catch (final MarshalException e) {
			throw new IllegalStateException("Cannot unmarshal the signature.", e);
		}

		try {
			return signature.validate(domValidateContext);
		} catch (final XMLSignatureException e) {
			throw new IllegalStateException(
					"An error occurred while verifying the xml signature.", e);
		}
	}
}
