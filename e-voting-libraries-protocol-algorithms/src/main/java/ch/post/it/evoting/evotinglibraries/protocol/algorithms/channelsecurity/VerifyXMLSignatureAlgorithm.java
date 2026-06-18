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

import java.security.PublicKey;

import javax.xml.crypto.MarshalException;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureException;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

class VerifyXMLSignatureAlgorithm {

	private final String defaultNamespacePrefix;
	private final XMLSignatureFactory xmlSignatureFactory;

	public VerifyXMLSignatureAlgorithm(final String defaultNamespacePrefix) {
		this.defaultNamespacePrefix = defaultNamespacePrefix;
		xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
	}

	/**
	 * Verifies the signature of a xml document.
	 *
	 * @param signedDocument the signed xml document to validate. Must be non-null.
	 * @param publicKey      the public key to be used for the signature verification. Must be non-null.
	 * @return true if the verification is successful, false otherwise.
	 */
	@SuppressWarnings("java:S117")
	public boolean verifyXMLSignature(final Document signedDocument, final PublicKey publicKey) {

		// Input.
		final Document D_signed = checkNotNull(signedDocument);
		final PublicKey pk = checkNotNull(publicKey);

		// Operation.

		final Node SI = extractSignedInfo(D_signed);

		/*
		 Equivalent to:
		   - SI_can ← Canonicalize(SI)
		   - T ← ApplyTransforms(D_signed)
		   - d' ← Digest(T, digestAlg)
		   - d ← ExtractDigest(SI)
		   - SV ← ExtractSignatureValue(D_signed)

		  Those steps are done inside the signing lib.
		 */
		return verify(SI, pk);
	}

	@SuppressWarnings("java:S117")
	private boolean verify(final Node SI, final PublicKey pk) {
		final DOMValidateContext domValidateContext = new DOMValidateContext(pk, SI);
		domValidateContext.setProperty("org.jcp.xml.dsig.secureValidation", Boolean.TRUE);
		domValidateContext.setDefaultNamespacePrefix(defaultNamespacePrefix);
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

	@SuppressWarnings("java:S117")
	private static Node extractSignedInfo(final Document D_signed) {
		final NodeList nodeList = D_signed.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature");
		if (nodeList.getLength() == 0) {
			throw new IllegalArgumentException("Cannot find Signature element");
		}
		return nodeList.item(0);
	}
}
