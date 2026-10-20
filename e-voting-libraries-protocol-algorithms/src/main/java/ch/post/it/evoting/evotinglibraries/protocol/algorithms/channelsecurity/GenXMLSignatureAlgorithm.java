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

import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import javax.naming.ldap.Rdn;
import javax.security.auth.x500.X500Principal;
import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;
import javax.xml.crypto.dsig.keyinfo.X509IssuerSerial;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@SuppressWarnings("java:S117")
class GenXMLSignatureAlgorithm {

	private static final String XML_SIGNATURE_NAMESPACE_URI = XMLSignature.XMLNS;
	private static final String XML_SIGNATURE_LOCAL_NAME = "Signature";

	private final String defaultNamespacePrefix;
	private final XMLSignatureFactory xmlSignatureFactory;

	public GenXMLSignatureAlgorithm(final String defaultNamespacePrefix) {
		this.defaultNamespacePrefix = defaultNamespacePrefix;
		this.xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
	}

	/**
	 * Generates a signature for a xml document.
	 * <p>
	 * Before the digest is computed, the signature location is prepared: the missing elements of the signature location path are created and an
	 * existing signature directly under the parent element is removed. Hence, the digest covers the document as it is embedded. The generated
	 * signature is generated as an enveloped signature and will be added to the end of the xml (or at the position specified in signatureLocation)
	 * with the following info:
	 * <ul>
	 *     <li>Canonicalization method algorithm: <a href="http://www.w3.org/2001/10/xml-exc-c14n#">Exclusive C14N</a></li>
	 *     <li>Signature method: <a href="http://www.w3.org/2007/05/xmldsig-more#rsa-pss">RSA-PSS</a></li>
	 *     <li>Transform algorithm: <a href="http://www.w3.org/2000/09/xmldsig#enveloped-signature">enveloped signature</a></li>
	 *     <li>Digest method algorithm: <a href="http://www.w3.org/2001/04/xmlenc#sha256">sha256</a></li>
	 * </ul>
	 * <p>
	 * When {@code signingCertificate} is non-null, a {@code KeyInfo} element is
	 * added to the generated signature, exposing only the signing certificate's subject Common Name and serial number (via {@code X509SubjectName} and
	 * {@code X509IssuerSerial}). Neither the certificate nor the public key itself is embedded. The {@code KeyInfo} is identifying metadata only; it is
	 * not used for signature verification.
	 *
	 * @param document           the xml document to be signed. Must be non-null.
	 * @param privateKey         the keypair to be used for signing the xml document. Must be non-null.
	 * @param signingCertificate the certificate whose subject Common Name and serial number identify the signer, or null to omit the {@code KeyInfo}.
	 * @param signatureLocation  the parent element of the signature. If null, the signature will be added to the end of the xml document.
	 * @return the signed xml document.
	 */
	public Document genXMLSignature(final Document document, final PrivateKey privateKey, final X509Certificate signingCertificate,
			final String... signatureLocation) {
		// Input.
		final Document D = checkNotNull(document);
		final PrivateKey sk = checkNotNull(privateKey);

		// Operation.
		final SignedInfo SI = createSignedInfo();

		/*
		 Equivalent to:
		   - D ← PrepareSignatureLocation(D, loc)
		   - T ← ApplyTransforms(D)
		   - d ← Digest(T, digestAlg)
		   - SI ← Update(SI, d)
		   - SI_can ← Canonicalize(SI)
		   - SV ← Sign(SI_can, sk, sigAlg)
		   - D_signed ← EmbedSignature(D, SI, SV, cert, loc)

		  PrepareSignatureLocation is performed in the sign method before signing. The other steps are performed and defined in the library
		  {@link javax.xml.crypto.dsig}.
		 */
		return sign(SI, sk, D, signingCertificate, signatureLocation); // D_signed
	}

	private SignedInfo createSignedInfo() {
		try {
			//indicate that the entire document is signed
			final String referenceURI = "";
			final CanonicalizationMethod canonicalizationMethod = xmlSignatureFactory.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE,
					(C14NMethodParameterSpec) null);
			final Transform transforms = xmlSignatureFactory.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null);
			final DigestMethod digestMethod = xmlSignatureFactory.newDigestMethod(DigestMethod.SHA256, null);
			final SignatureMethod signatureMethod = xmlSignatureFactory.newSignatureMethod(SignatureMethod.RSA_PSS, null);

			return xmlSignatureFactory.newSignedInfo(
					canonicalizationMethod,
					signatureMethod,
					List.of(xmlSignatureFactory.newReference(referenceURI, digestMethod, List.of(transforms), null, null))
			);

		} catch (
				final NoSuchAlgorithmException e) {
			throw new IllegalStateException("The specified algorithm does not exist.", e);
		} catch (
				final InvalidAlgorithmParameterException e) {
			throw new IllegalStateException("Cannot invoke the specified algorithm.", e);
		}
	}

	private Document sign(final SignedInfo SI, final PrivateKey sk, final Document D, final X509Certificate signingCertificate,
			final String... signatureLocation) {
		// PrepareSignatureLocation: create the missing elements of the signature location and remove an existing signature before signing, so that
		// the digest covers the document as it is embedded.
		final Node parentNode = getParentNode(signatureLocation, D);
		removeSignatureIfPresent(parentNode);
		final DOMSignContext domSignContext = new DOMSignContext(sk, parentNode);
		domSignContext.setDefaultNamespacePrefix(defaultNamespacePrefix);
		final KeyInfo keyInfo = createKeyInfo(signingCertificate);

		try {
			/*
			 Create the signature element and insert it at the specified position in the document.
			 The document is inferred from the parent node provided in the context.
			 Only the referenced parts (as defined in the SignedInfo references) will be signed.
			 */
			xmlSignatureFactory.newXMLSignature(SI, keyInfo).sign(domSignContext);
		} catch (final MarshalException e) {
			throw new IllegalStateException("Exception occurred while marshalling", e);
		} catch (final XMLSignatureException e) {
			throw new IllegalStateException("Exception occurred while generating the signature", e);
		}
		return D;
	}

	private KeyInfo createKeyInfo(final X509Certificate signingCertificate) {
		if (signingCertificate == null) {
			return null;
		}

		final KeyInfoFactory keyInfoFactory = xmlSignatureFactory.getKeyInfoFactory();
		final String subjectCommonName = getSubjectCommonName(signingCertificate);
		final X509IssuerSerial x509IssuerSerial = keyInfoFactory.newX509IssuerSerial(
				signingCertificate.getIssuerX500Principal().getName(X500Principal.RFC2253),
				signingCertificate.getSerialNumber());
		return keyInfoFactory.newKeyInfo(List.of(keyInfoFactory.newX509Data(List.of(subjectCommonName, x509IssuerSerial))));
	}

	// Returns the subject Common Name as a minimal RFC 2253 distinguished name (e.g. "CN=canton"), so the KeyInfo exposes only the signer's Common
	// Name and not the remaining subject attributes.
	private static String getSubjectCommonName(final X509Certificate signingCertificate) {
		final String subjectName = signingCertificate.getSubjectX500Principal().getName(X500Principal.RFC2253);
		try {
			for (final Rdn rdn : new LdapName(subjectName).getRdns()) {
				if ("CN".equalsIgnoreCase(rdn.getType())) {
					return rdn.toString();
				}
			}
		} catch (final InvalidNameException e) {
			throw new IllegalArgumentException("The signing certificate subject is not a valid distinguished name.", e);
		}
		throw new IllegalArgumentException("The signing certificate subject does not contain a Common Name (CN).");
	}

	private static Node getParentNode(final String[] signatureParentElementNames, final Document D) {
		Node parentNode = D.getDocumentElement();
		if (signatureParentElementNames == null) {
			return parentNode;
		}
		for (final String qualifiedChildName : signatureParentElementNames) {
			parentNode = findOrCreateChild(D, parentNode, qualifiedChildName);
		}
		return parentNode;
	}

	private static Node findOrCreateChild(final Document D, final Node parentNode, final String qualifiedChildName) {
		final int colonIndex = qualifiedChildName.indexOf(':');
		final String prefix = colonIndex < 0 ? null : qualifiedChildName.substring(0, colonIndex);
		final String localName = colonIndex < 0 ? qualifiedChildName : qualifiedChildName.substring(colonIndex + 1);
		final String expectedNamespaceUri = parentNode.lookupNamespaceURI(prefix);

		final List<Node> matchingChildren = findMatchingChildren(parentNode, localName, expectedNamespaceUri);
		if (matchingChildren.size() > 1) {
			throw new IllegalArgumentException(String.format(
					"Expected at most one matching child element at the expected location [childName: %s, namespaceURI: %s, matchCount: %d].",
					qualifiedChildName,
					expectedNamespaceUri,
					matchingChildren.size()));
		}
		if (matchingChildren.size() == 1) {
			return matchingChildren.get(0);
		}
		return appendChildElement(D, parentNode, qualifiedChildName, expectedNamespaceUri);
	}

	private static List<Node> findMatchingChildren(final Node parentNode, final String localName, final String expectedNamespaceUri) {
		final NodeList childNodes = parentNode.getChildNodes();
		final List<Node> matchingChildren = new ArrayList<>();
		for (int i = 0; i < childNodes.getLength(); i++) {
			final Node childNode = childNodes.item(i);
			if (childNode.getNodeType() == Node.ELEMENT_NODE
					&& localName.equals(getLocalName(childNode))
					&& Objects.equals(expectedNamespaceUri, childNode.getNamespaceURI())) {
				matchingChildren.add(childNode);
			}
		}
		return matchingChildren;
	}

	private static String getLocalName(final Node node) {
		return node.getLocalName() != null ? node.getLocalName() : node.getNodeName();
	}

	private static Element appendChildElement(final Document document, final Node parentNode, final String qualifiedChildName,
			final String expectedNamespaceUri) {
		final Element childElement = expectedNamespaceUri == null ? document.createElement(qualifiedChildName)
				: document.createElementNS(expectedNamespaceUri, qualifiedChildName);
		parentNode.appendChild(childElement);
		return childElement;
	}

	// Removes an existing enveloped signature located directly under the expected parent node, so that re-signing replaces it instead of appending a
	// second signature. The lookup is scoped to the expected location to avoid matching unrelated signature elements elsewhere in the document.
	private void removeSignatureIfPresent(final Node parentNode) {
		final List<Node> signatureNodes = findMatchingChildren(parentNode, XML_SIGNATURE_LOCAL_NAME, XML_SIGNATURE_NAMESPACE_URI);
		if (signatureNodes.size() > 1) {
			throw new IllegalArgumentException(String.format(
					"Expected at most one XML signature element at the expected location [namespaceURI: %s, localName: %s, matchCount: %d].",
					XML_SIGNATURE_NAMESPACE_URI,
					XML_SIGNATURE_LOCAL_NAME,
					signatureNodes.size()));
		}
		for (final Node signatureNode : signatureNodes) {
			parentNode.removeChild(signatureNode);
		}
	}
}
