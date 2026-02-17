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

import static com.google.common.base.Preconditions.checkNotNull;

import java.security.InvalidAlgorithmParameterException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.util.List;

import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@SuppressWarnings("java:S117")
// To facilitate reading with the specifications, we deliberately use the same names for the local variables on which we perform checks.
class GenXMLSignatureAlgorithm {

	private final String defaultNamespacePrefix;
	private final XMLSignatureFactory xmlSignatureFactory;

	public GenXMLSignatureAlgorithm(final String defaultNamespacePrefix) {
		this.defaultNamespacePrefix = defaultNamespacePrefix;
		this.xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
	}

	/**
	 * Generates a signature for a xml document.
	 * <p>
	 * The generated signature is generated as an enveloped signature and will be added to the end of the xml (or at the position specified in
	 * signatureLocation) with the following info:
	 * <ul>
	 *     <li>Canonicalization method algorithm: <a href="http://www.w3.org/2001/10/xml-exc-c14n#">Exclusive C14N</a></li>
	 *     <li>Signature method: <a href="http://www.w3.org/2007/05/xmldsig-more#rsa-pss">RSA-PSS</a></li>
	 *     <li>Transform algorithm: <a href="http://www.w3.org/2000/09/xmldsig#enveloped-signature">enveloped signature</a></li>
	 *     <li>Digest method algorithm: <a href="http://www.w3.org/2001/04/xmlenc#sha256">sha256</a></li>
	 * </ul>
	 *
	 * @param document          the xml document to be signed. Must be non-null.
	 * @param privateKey        the keypair to be used for signing the xml document. Must be non-null.
	 * @param signatureLocation the parent element of the signature. If null, the signature will be added to the end of the xml document.
	 * @return the signed xml document.
	 */
	@SuppressWarnings("java:S1488")
	// We deliberately create a variable to match with the specification.
	public Document genXMLSignature(final Document document, final PrivateKey privateKey, final String... signatureLocation) {

		// Input.
		final Document D = checkNotNull(document);
		final PrivateKey sk = checkNotNull(privateKey);

		// Operation.

		final SignedInfo SI = createSignedInfo(); // D is not used here because, it is not needed by the signing lib

		/*
		 Equivalent to:
		   - SI_can ← Canonicalize(SI)
		   - T ← ApplyTransforms(D)
		   - d ← Digest(T, digestAlg)
		   - SI ← Update(SI, d)
		   - SV ← Sign(SI_can, sk, sigAlg)
		   - D_signed ← EmbedSignature(D, SI, SV)

		  The steps are performed and defined in the library {@link javax.xml.crypto.dsig}.
		 */
		final Document D_signed = sign(SI, sk, D, signatureLocation);

		return D_signed;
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

	private Document sign(final SignedInfo SI, final PrivateKey sk, final Document D, final String... signatureLocation) {
		// Specify the location where the signature element will be inserted in the document
		removeSignatureIfPresent(D);
		final DOMSignContext domSignContext = new DOMSignContext(sk, getParentNode(signatureLocation, D));
		domSignContext.setDefaultNamespacePrefix(defaultNamespacePrefix);

		try {
			/*
			 Create the signature element and insert it at the specified position in the document.
			 The document is inferred from the parent node provided in the context.
			 Only the referenced parts (as defined in the SignedInfo references) will be signed.
			 */
			xmlSignatureFactory.newXMLSignature(SI, null).sign(domSignContext);
		} catch (final MarshalException e) {
			throw new IllegalStateException("Exception occurred while marshalling", e);
		} catch (final XMLSignatureException e) {
			throw new IllegalStateException("Exception occurred while generating the signature", e);
		}
		return D;
	}

	private static Node getParentNode(final String[] signatureParentElementNames, final Document D) {
		Node parentNode = D.getDocumentElement();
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

	private void removeSignatureIfPresent(final Document document) {
		final NodeList signatureNodes = document.getElementsByTagName("ds:Signature");
		if (signatureNodes.getLength() > 0) {
			final Node signatureNode = signatureNodes.item(0);
			if (signatureNode.getParentNode() != null) {
				signatureNode.getParentNode().removeChild(signatureNode);
			}
		}
	}
}
