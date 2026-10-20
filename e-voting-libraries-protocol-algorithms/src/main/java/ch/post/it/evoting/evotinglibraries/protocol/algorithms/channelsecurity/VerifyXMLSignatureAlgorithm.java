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
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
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
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.spec.RSAPSSParameterSpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

class VerifyXMLSignatureAlgorithm {

	private static final Logger LOGGER = LoggerFactory.getLogger(VerifyXMLSignatureAlgorithm.class);

	private static final String EXPECTED_REFERENCE_URI = "";
	private static final String EXPECTED_PSS_DIGEST_ALGORITHM = "SHA-256";
	private static final String EXPECTED_PSS_MGF_ALGORITHM = "MGF1";
	private static final String EXPECTED_PSS_MGF_DIGEST_ALGORITHM = "SHA-256";
	private static final int EXPECTED_PSS_SALT_LENGTH = 32;
	private static final int EXPECTED_PSS_TRAILER_FIELD = PSSParameterSpec.TRAILER_FIELD_BC;

	private final String defaultNamespacePrefix;
	private final XMLSignatureFactory xmlSignatureFactory;

	public VerifyXMLSignatureAlgorithm(final String defaultNamespacePrefix) {
		this.defaultNamespacePrefix = defaultNamespacePrefix;
		xmlSignatureFactory = XMLSignatureFactory.getInstance("DOM");
	}

	/**
	 * Verifies the signature of a xml document.
	 * <p>
	 * Before validating the signature, the following signature parameters are checked. If any of them does not match, the verification fails:
	 * <ul>
	 *     <li>Canonicalization method algorithm: <a href="http://www.w3.org/2001/10/xml-exc-c14n#">Exclusive C14N</a></li>
	 *     <li>Signature method: <a href="http://www.w3.org/2007/05/xmldsig-more#rsa-pss">RSA-PSS</a> with SHA-256, MGF1 with SHA-256, a salt length
	 *     of 32 bytes and the trailer field 1</li>
	 *     <li>Exactly one reference, with the URI {@code ""} (the entire document)</li>
	 *     <li>Exactly one transform: <a href="http://www.w3.org/2000/09/xmldsig#enveloped-signature">enveloped signature</a></li>
	 *     <li>Digest method algorithm: <a href="http://www.w3.org/2001/04/xmlenc#sha256">sha256</a></li>
	 * </ul>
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
		   - CheckSignatureParameters(SI)
		   - SI_can ← Canonicalize(SI)
		   - T ← ApplyTransforms(D_signed)
		   - d' ← Digest(T, digestAlg)
		   - d ← ExtractDigest(SI)
		   - SV ← ExtractSignatureValue(D_signed)

		  The signature parameters are checked below, the remaining steps are done inside the signing lib.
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

		if (!hasExpectedSignatureParameters(signature.getSignedInfo())) {
			return false;
		}

		try {
			return signature.validate(domValidateContext);
		} catch (final XMLSignatureException e) {
			throw new IllegalStateException(
					"An error occurred while verifying the xml signature.", e);
		}
	}

	private static boolean hasExpectedSignatureParameters(final SignedInfo signedInfo) {
		final String canonicalizationAlgorithm = signedInfo.getCanonicalizationMethod().getAlgorithm();
		if (!CanonicalizationMethod.EXCLUSIVE.equals(canonicalizationAlgorithm)) {
			LOGGER.warn("Unexpected XML signature canonicalization method. [expected: {}, actual: {}]", CanonicalizationMethod.EXCLUSIVE,
					canonicalizationAlgorithm);
			return false;
		}

		final SignatureMethod signatureMethod = signedInfo.getSignatureMethod();
		if (!SignatureMethod.RSA_PSS.equals(signatureMethod.getAlgorithm())) {
			LOGGER.warn("Unexpected XML signature method. [expected: {}, actual: {}]", SignatureMethod.RSA_PSS, signatureMethod.getAlgorithm());
			return false;
		}
		if (!hasExpectedRsaPssParameters(signatureMethod.getParameterSpec())) {
			LOGGER.warn("Unexpected XML signature RSA-PSS parameters.");
			return false;
		}

		final List<?> references = signedInfo.getReferences();
		if (references.size() != 1) {
			LOGGER.warn("Unexpected number of XML signature references. [expected: 1, actual: {}]", references.size());
			return false;
		}
		final Reference reference = (Reference) references.getFirst();
		if (!EXPECTED_REFERENCE_URI.equals(reference.getURI())) {
			LOGGER.warn("Unexpected XML signature reference URI. [expected: \"{}\", actual: {}]", EXPECTED_REFERENCE_URI, reference.getURI());
			return false;
		}
		final String digestAlgorithm = reference.getDigestMethod().getAlgorithm();
		if (!DigestMethod.SHA256.equals(digestAlgorithm)) {
			LOGGER.warn("Unexpected XML signature digest method. [expected: {}, actual: {}]", DigestMethod.SHA256, digestAlgorithm);
			return false;
		}

		final List<?> transforms = reference.getTransforms();
		if (transforms.size() != 1 || !Transform.ENVELOPED.equals(((Transform) transforms.getFirst()).getAlgorithm())) {
			LOGGER.warn("Unexpected XML signature transforms. [expected: exactly one {} transform]", Transform.ENVELOPED);
			return false;
		}

		return true;
	}

	private static boolean hasExpectedRsaPssParameters(final AlgorithmParameterSpec parameterSpec) {
		if (!(parameterSpec instanceof final RSAPSSParameterSpec rsaPssParameterSpec)) {
			return false;
		}
		final PSSParameterSpec pssParameterSpec = rsaPssParameterSpec.getPSSParameterSpec();
		return EXPECTED_PSS_DIGEST_ALGORITHM.equals(pssParameterSpec.getDigestAlgorithm())
				&& EXPECTED_PSS_MGF_ALGORITHM.equals(pssParameterSpec.getMGFAlgorithm())
				&& pssParameterSpec.getMGFParameters() instanceof final MGF1ParameterSpec mgf1ParameterSpec
				&& EXPECTED_PSS_MGF_DIGEST_ALGORITHM.equals(mgf1ParameterSpec.getDigestAlgorithm())
				&& pssParameterSpec.getSaltLength() == EXPECTED_PSS_SALT_LENGTH
				&& pssParameterSpec.getTrailerField() == EXPECTED_PSS_TRAILER_FIELD;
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
